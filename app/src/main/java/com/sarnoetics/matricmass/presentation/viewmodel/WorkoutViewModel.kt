package com.sarnoetics.matricmass.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarnoetics.matricmass.domain.model.*
import com.sarnoetics.matricmass.domain.repository.FitnessRepository
import com.sarnoetics.matricmass.domain.usecase.DateUtils
import com.sarnoetics.matricmass.domain.usecase.GetWorkoutLogUseCase
import com.sarnoetics.matricmass.domain.usecase.WorkoutLogState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class WorkoutViewModel(
    private val getWorkoutLogUseCase: GetWorkoutLogUseCase,
    private val repository: FitnessRepository
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(DateUtils.getTodayString())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    val workoutLogState: StateFlow<WorkoutLogState?> = _selectedDate
        .flatMapLatest { date ->
            getWorkoutLogUseCase(date)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _activeSessionExercises = MutableStateFlow<List<WorkoutSessionExercise>>(emptyList())
    val activeSessionExercises: StateFlow<List<WorkoutSessionExercise>> = _activeSessionExercises.asStateFlow()

    // Flag to track whether the user is adding a dynamic exercise
    var isAddMode by mutableStateOf(false)

    // Current exercise name being added/edited
    var activeExerciseName by mutableStateOf("")
    var activeExerciseCategory by mutableStateOf("Daily Workout")
    var activeExerciseMuscle by mutableStateOf("Chest")
    var activeExerciseEquipment by mutableStateOf("Barbell")

    // Previous session stats for currently active exercise (to avoid hardcoding!)
    private val _previousExerciseRecord = MutableStateFlow<WorkoutSessionExercise?>(null)
    val previousExerciseRecord: StateFlow<WorkoutSessionExercise?> = _previousExerciseRecord.asStateFlow()

    fun adjustDate(daysOffset: Int) {
        _selectedDate.value = DateUtils.adjustDate(_selectedDate.value, daysOffset)
    }

    fun startNewSession(category: String, defaultExercises: List<String>) {
        viewModelScope.launch {
            val sessionExercises = defaultExercises.map { exName ->
                val prev = repository.getLatestSessionForExercise(exName)
                WorkoutSessionExercise(
                    exerciseName = exName,
                    targetMuscle = prev?.targetMuscle ?: "Chest",
                    equipment = prev?.equipment ?: "Barbell",
                    weightKg = prev?.weightKg ?: 40f,
                    sets = prev?.sets ?: 3,
                    reps = prev?.reps ?: 10,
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
            _previousExerciseRecord.value = prev
            _activeSessionExercises.value = listOf(
                WorkoutSessionExercise(
                    exerciseName = exerciseName,
                    targetMuscle = muscle,
                    equipment = equipment,
                    weightKg = prev?.weightKg ?: 40f,
                    sets = prev?.sets ?: 3,
                    reps = prev?.reps ?: 10,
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

    data class ActiveSetInput(
        val weightKg: Float,
        val reps: Int,
        val setType: String = "Normal" // "Normal", "Warm-up", "Drop Set", "Failure"
    )

    fun saveActiveExerciseDetailedSets(index: Int, sets: List<ActiveSetInput>, notes: String) {
        val list = _activeSessionExercises.value.toMutableList()
        if (index in list.indices) {
            val template = list[index]
            list.removeAt(index)
            sets.forEachIndexed { setIdx, item ->
                list.add(
                    index + setIdx,
                    template.copy(
                        weightKg = item.weightKg,
                        sets = 1,
                        reps = item.reps,
                        notes = notes,
                        setType = item.setType
                    )
                )
            }
            _activeSessionExercises.value = list
        }
    }

    fun saveActiveExerciseSets(index: Int, sets: List<Pair<Float, Int>>, notes: String) {
        val list = _activeSessionExercises.value.toMutableList()
        if (index in list.indices) {
            val template = list[index]
            list.removeAt(index)
            // Add an individual WorkoutSessionExercise record for each set, preserving the set's order and distinct values
            sets.forEachIndexed { setIdx, (weight, reps) ->
                list.add(
                    index + setIdx,
                    template.copy(
                        weightKg = weight,
                        sets = 1,
                        reps = reps,
                        notes = notes,
                        setType = "Normal"
                    )
                )
            }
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
                    date = _selectedDate.value,
                    category = "Daily Workout",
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

    fun updateLoggedExercise(id: Long, weight: Float, sets: Int, reps: Int) {
        viewModelScope.launch {
            repository.updateLoggedExercise(id, weight, sets, reps)
        }
    }
}
