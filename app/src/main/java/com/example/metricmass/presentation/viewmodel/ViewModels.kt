package com.example.metricmass.presentation.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.metricmass.MetricMassApplication
import com.example.metricmass.domain.model.*
import com.example.metricmass.domain.repository.FitnessRepository
import com.example.metricmass.domain.usecase.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

// --- VIEW MODEL FACTORY ---
class ViewModelFactory(
    private val repository: FitnessRepository,
    private val getDashboardDataUseCase: GetDashboardDataUseCase,
    private val getWorkoutLogUseCase: GetWorkoutLogUseCase,
    private val getExerciseLibraryUseCase: GetExerciseLibraryUseCase,
    private val getNutritionStatsUseCase: GetNutritionStatsUseCase,
    private val getPlannerUseCase: GetPlannerUseCase
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(DashboardViewModel::class.java) ->
                DashboardViewModel(getDashboardDataUseCase, repository) as T
            modelClass.isAssignableFrom(WorkoutViewModel::class.java) ->
                WorkoutViewModel(getWorkoutLogUseCase, repository) as T
            modelClass.isAssignableFrom(ExerciseViewModel::class.java) ->
                ExerciseViewModel(getExerciseLibraryUseCase, repository) as T
            modelClass.isAssignableFrom(NutritionViewModel::class.java) ->
                NutritionViewModel(getNutritionStatsUseCase, repository) as T
            modelClass.isAssignableFrom(MeasurementViewModel::class.java) ->
                MeasurementViewModel(repository) as T
            modelClass.isAssignableFrom(PlannerViewModel::class.java) ->
                PlannerViewModel(getPlannerUseCase, repository) as T
            modelClass.isAssignableFrom(ProfileViewModel::class.java) ->
                ProfileViewModel(repository) as T
            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(repository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}

// --- 1. DASHBOARD VIEW MODEL ---
@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel(
    private val getDashboardDataUseCase: GetDashboardDataUseCase,
    private val repository: FitnessRepository
) : ViewModel() {

    private val _selectedFilter = MutableStateFlow("7 Days")
    val selectedFilter: StateFlow<String> = _selectedFilter.asStateFlow()

    val dashboardData: StateFlow<DashboardData?> = _selectedFilter
        .flatMapLatest { filter ->
            getDashboardDataUseCase(filter)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun setFilter(filter: String) {
        _selectedFilter.value = filter
    }
}

// --- 2. WORKOUT VIEW MODEL ---
@OptIn(ExperimentalCoroutinesApi::class)
class WorkoutViewModel(
    private val getWorkoutLogUseCase: GetWorkoutLogUseCase,
    private val repository: FitnessRepository
) : ViewModel() {

    private val _selectedCategory = MutableStateFlow("Push")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    val workoutLogState: StateFlow<WorkoutLogState?> = _selectedCategory
        .flatMapLatest { category ->
            getWorkoutLogUseCase(category)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _activeSessionExercises = MutableStateFlow<List<WorkoutSessionExercise>>(emptyList())
    val activeSessionExercises: StateFlow<List<WorkoutSessionExercise>> = _activeSessionExercises.asStateFlow()

    // Flag to track whether the user is adding a dynamic exercise
    var isAddMode by mutableStateOf(false)

    // Current exercise name being added/edited
    var activeExerciseName by mutableStateOf("")
    var activeExerciseCategory by mutableStateOf("Push")
    var activeExerciseMuscle by mutableStateOf("Chest")
    var activeExerciseEquipment by mutableStateOf("Barbell")

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun startNewSession(category: String, defaultExercises: List<String>) {
        viewModelScope.launch {
            val sessionExercises = defaultExercises.map { exName ->
                val prev = repository.getLatestSessionForExercise(exName)
                WorkoutSessionExercise(
                    exerciseName = exName,
                    targetMuscle = prev?.targetMuscle ?: "Chest",
                    equipment = prev?.equipment ?: "Barbell",
                    weightKg = prev?.weightKg ?: 60f,
                    sets = prev?.sets ?: 3,
                    reps = prev?.reps ?: 8,
                    notes = ""
                )
            }
            _activeSessionExercises.value = sessionExercises
        }
    }

    fun prepareExerciseLog(exerciseName: String, muscle: String, equipment: String, category: String) {
        activeExerciseName = exerciseName
        activeExerciseMuscle = muscle
        activeExerciseEquipment = equipment
        activeExerciseCategory = category

        viewModelScope.launch {
            val prev = repository.getLatestSessionForExercise(exerciseName)
            _activeSessionExercises.value = listOf(
                WorkoutSessionExercise(
                    exerciseName = exerciseName,
                    targetMuscle = muscle,
                    equipment = equipment,
                    weightKg = prev?.weightKg ?: 80f,
                    sets = prev?.sets ?: 3,
                    reps = prev?.reps ?: 8,
                    notes = ""
                )
            )
        }
    }

    fun updateActiveExercise(index: Int, weight: Float, sets: Int, reps: Int, notes: String) {
        val list = _activeSessionExercises.value.toMutableList()
        if (index in list.indices) {
            list[index] = list[index].copy(
                weightKg = weight,
                sets = sets,
                reps = reps,
                notes = notes
            )
            _activeSessionExercises.value = list
        }
    }

    fun addExerciseToActiveSession(exercise: Exercise) {
        val newList = _activeSessionExercises.value.toMutableList()
        newList.add(
            WorkoutSessionExercise(
                exerciseName = exercise.name,
                targetMuscle = exercise.targetMuscle,
                equipment = exercise.equipment,
                weightKg = 60f,
                sets = 3,
                reps = 8,
                notes = ""
            )
        )
        _activeSessionExercises.value = newList
    }

    fun completeWorkoutSession(onComplete: () -> Unit) {
        viewModelScope.launch {
            val exercises = _activeSessionExercises.value
            if (exercises.isNotEmpty()) {
                val session = WorkoutSession(
                    date = "Today, 23 Apr 2025",
                    category = _selectedCategory.value,
                    durationSeconds = 4534, // 01:15:34
                    exercises = exercises
                )
                repository.insertWorkoutSession(session)
            }
            _activeSessionExercises.value = emptyList()
            onComplete()
        }
    }

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch {
            repository.deleteWorkoutSession(sessionId)
        }
    }
}

// --- 3. EXERCISE VIEW MODEL ---
@OptIn(ExperimentalCoroutinesApi::class)
class ExerciseViewModel(
    private val getExerciseLibraryUseCase: GetExerciseLibraryUseCase,
    private val repository: FitnessRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedMuscle = MutableStateFlow("All")
    val selectedMuscle: StateFlow<String> = _selectedMuscle.asStateFlow()

    val exerciseList: StateFlow<List<Exercise>> = combine(_searchQuery, _selectedMuscle) { query, muscle ->
        Pair(query, muscle)
    }.flatMapLatest { (query, muscle) ->
        getExerciseLibraryUseCase(query, muscle)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedExerciseForAnalytics = MutableStateFlow<String>("Bench Press")
    val selectedExerciseForAnalytics: StateFlow<String> = _selectedExerciseForAnalytics.asStateFlow()

    val exerciseHistory: StateFlow<List<WorkoutSessionExercise>> = _selectedExerciseForAnalytics
        .flatMapLatest { name ->
            flow {
                emit(repository.getExerciseHistory(name))
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedMuscle(muscle: String) {
        _selectedMuscle.value = muscle
    }

    fun selectExerciseForAnalytics(name: String) {
        _selectedExerciseForAnalytics.value = name
    }

    fun toggleFavorite(exercise: Exercise) {
        viewModelScope.launch {
            repository.toggleExerciseFavorite(exercise.id, !exercise.isFavorite)
        }
    }

    fun addCustomExercise(name: String, muscle: String, equipment: String, category: String) {
        viewModelScope.launch {
            repository.addCustomExercise(name, muscle, equipment, category)
        }
    }
}

// --- 4. NUTRITION VIEW MODEL ---
@OptIn(ExperimentalCoroutinesApi::class)
class NutritionViewModel(
    private val getNutritionStatsUseCase: GetNutritionStatsUseCase,
    private val repository: FitnessRepository
) : ViewModel() {

    private val _todayDate = MutableStateFlow("Today, 23 Apr 2025")
    val todayDate: StateFlow<String> = _todayDate.asStateFlow()

    val nutritionStats: StateFlow<NutritionStats?> = _todayDate
        .flatMapLatest { date ->
            getNutritionStatsUseCase(date)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun addFood(name: String, calories: Int, protein: Int, carbs: Int, fat: Int) {
        viewModelScope.launch {
            repository.insertNutritionEntry(
                NutritionEntry(
                    date = _todayDate.value,
                    foodName = name,
                    calories = calories,
                    protein = protein,
                    carbs = carbs,
                    fat = fat
                )
            )
        }
    }

    fun deleteFood(id: Long) {
        viewModelScope.launch {
            repository.deleteNutritionEntry(id)
        }
    }

    fun adjustDate(daysOffset: Int) {
        val cleanDate = _todayDate.value.replace("Today, ", "").trim()
        val sdf = SimpleDateFormat("d MMM yyyy", Locale.US)
        try {
            val date = sdf.parse(cleanDate) ?: Date()
            val cal = Calendar.getInstance().apply {
                time = date
                add(Calendar.DAY_OF_YEAR, daysOffset)
            }
            val newDateStr = sdf.format(cal.time)
            
            // If the calculated date matches 23 Apr 2025 (today), format as "Today, 23 Apr 2025"
            if (newDateStr == "23 Apr 2025") {
                _todayDate.value = "Today, 23 Apr 2025"
            } else {
                _todayDate.value = newDateStr
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

// --- 5. MEASUREMENT VIEW MODEL ---
class MeasurementViewModel(
    private val repository: FitnessRepository
) : ViewModel() {

    val measurements: StateFlow<List<BodyMeasurement>> = repository.getBodyMeasurements()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addMeasurement(
        weight: Float,
        waist: Float,
        biceps: Float,
        bodyFat: Float,
        chest: Float,
        neck: Float,
        height: Float,
        age: Int,
        sex: String
    ) {
        viewModelScope.launch {
            repository.insertBodyMeasurement(
                BodyMeasurement(
                    date = "Today, 23 Apr 2025",
                    weight = weight,
                    waist = waist,
                    biceps = biceps,
                    bodyFat = bodyFat,
                    chest = chest,
                    neck = neck,
                    height = height,
                    age = age,
                    sex = sex
                )
            )
        }
    }

    fun deleteMeasurement(id: Long) {
        viewModelScope.launch {
            repository.deleteBodyMeasurement(id)
        }
    }
}

// --- 6. PLANNER VIEW MODEL ---
class PlannerViewModel(
    private val getPlannerUseCase: GetPlannerUseCase,
    private val repository: FitnessRepository
) : ViewModel() {

    val plannerDays: StateFlow<List<WorkoutPlanDay>> = getPlannerUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updatePlannerDay(day: WorkoutPlanDay) {
        viewModelScope.launch {
            repository.savePlannerDay(day)
        }
    }

    fun addExerciseToDay(day: Int, exerciseName: String) {
        viewModelScope.launch {
            val currentDays = plannerDays.value
            val match = currentDays.find { it.day == day }
            if (match != null) {
                val newList = match.exercises.toMutableList()
                if (!newList.contains(exerciseName)) {
                    newList.add(exerciseName)
                    repository.savePlannerDay(match.copy(exercises = newList))
                }
            } else {
                repository.savePlannerDay(WorkoutPlanDay(day, "Custom", listOf(exerciseName)))
            }
        }
    }

    fun removeExerciseFromDay(day: Int, exerciseName: String) {
        viewModelScope.launch {
            val currentDays = plannerDays.value
            val match = currentDays.find { it.day == day }
            if (match != null) {
                val newList = match.exercises.toMutableList()
                newList.remove(exerciseName)
                repository.savePlannerDay(match.copy(exercises = newList))
            }
        }
    }

    fun moveExercise(day: Int, fromIndex: Int, toIndex: Int) {
        viewModelScope.launch {
            val currentDays = plannerDays.value
            val match = currentDays.find { it.day == day }
            if (match != null && fromIndex in match.exercises.indices && toIndex in match.exercises.indices) {
                val newList = match.exercises.toMutableList()
                val item = newList.removeAt(fromIndex)
                newList.add(toIndex, item)
                repository.savePlannerDay(match.copy(exercises = newList))
            }
        }
    }
}

// --- 7. PROFILE VIEW MODEL ---
class ProfileViewModel(
    private val repository: FitnessRepository
) : ViewModel() {

    val profile: StateFlow<UserProfile> = repository.getUserProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfile())

    val totalWorkouts: StateFlow<Int> = repository.getAllWorkoutSessions()
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val workoutStreak: StateFlow<Int> = repository.getAllWorkoutSessions()
        .map { sessions ->
            StreakCalculator.calculateStreak(sessions.map { it.date })
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val dietStreak: StateFlow<Int> = repository.getAllLoggedNutritionDates()
        .map { dates ->
            StreakCalculator.calculateStreak(dates)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalWeightLifted: StateFlow<Float> = repository.getAllWorkoutSessions()
        .map { sessions ->
            var total = 0f
            for (s in sessions) {
                for (e in s.exercises) {
                    total += (e.weightKg * e.sets * e.reps)
                }
            }
            total
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0f)

    val favoriteMuscle: StateFlow<String> = repository.getAllWorkoutSessions()
        .map { sessions ->
            val muscles = sessions.flatMap { it.exercises }.map { it.targetMuscle }
            if (muscles.isEmpty()) "None yet" else {
                muscles.groupBy { it }.maxByOrNull { it.value.size }?.key ?: "None yet"
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "None yet")

    fun updateProfile(
        name: String,
        age: Int,
        sex: String,
        heightCm: Double,
        weightKg: Double, // Added weightKg parameter
        targetCalories: Int,
        targetProtein: Int,
        targetCarbs: Int,
        targetFat: Int
    ) {
        viewModelScope.launch {
            repository.saveUserProfile(
                UserProfile(
                    name = name,
                    age = age,
                    sex = sex,
                    heightCm = heightCm,
                    weightKg = weightKg,
                    targetCalories = targetCalories,
                    targetProtein = targetProtein,
                    targetCarbs = targetCarbs,
                    targetFat = targetFat
                )
            )
        }
    }
}

// --- 8. SETTINGS VIEW MODEL ---
class SettingsViewModel(
    private val repository: FitnessRepository
) : ViewModel() {

    private val _isDarkMode = MutableStateFlow(true)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _weightUnit = MutableStateFlow("kg")
    val weightUnit: StateFlow<String> = _weightUnit.asStateFlow()

    private val _backupMessage = MutableStateFlow<String?>(null)
    val backupMessage: StateFlow<String?> = _backupMessage.asStateFlow()

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun toggleWeightUnit() {
        _weightUnit.value = if (_weightUnit.value == "kg") "lb" else "kg"
    }

    fun backupData() {
        viewModelScope.launch {
            val file = repository.backupData()
            if (file != null) {
                _backupMessage.value = "Backup created successfully at: ${file.name}"
            } else {
                _backupMessage.value = "Backup creation failed"
            }
        }
    }

    fun restoreData(context: Context) {
        viewModelScope.launch {
            val backupFile = File(context.getExternalFilesDir(null), "backup_metric_mass.db")
            if (backupFile.exists()) {
                val success = repository.restoreData(backupFile)
                if (success) {
                    _backupMessage.value = "Data restored successfully!"
                } else {
                    _backupMessage.value = "Restore failed"
                }
            } else {
                _backupMessage.value = "No backup file found to restore!"
            }
        }
    }

    fun reloadExerciseLibrary() {
        viewModelScope.launch {
            repository.reloadExerciseLibrary()
            _backupMessage.value = "Exercise Library reloaded from assets"
        }
    }

    fun clearBackupMessage() {
        _backupMessage.value = null
    }
}
