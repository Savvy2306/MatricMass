package com.sarnoetics.matricmass.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarnoetics.matricmass.domain.model.Exercise
import com.sarnoetics.matricmass.domain.model.WorkoutSessionExercise
import com.sarnoetics.matricmass.domain.repository.FitnessRepository
import com.sarnoetics.matricmass.domain.usecase.GetExerciseLibraryUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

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

    private val _selectedExerciseForAnalytics = MutableStateFlow("Bench Press")
    val selectedExerciseForAnalytics: StateFlow<String> = _selectedExerciseForAnalytics.asStateFlow()

    val exerciseHistory: StateFlow<List<WorkoutSessionExercise>> = _selectedExerciseForAnalytics
        .flatMapLatest { name ->
            flow {
                emit(repository.getExerciseHistory(name))
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Dynamically calculate the highest weight logged ever for this exercise (Personal Record!)
    val prWeight: StateFlow<Float> = exerciseHistory.map { history ->
        history.maxOfOrNull { it.weightKg } ?: 80f // Fallback to 80f standard if no history yet!
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 80f)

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
