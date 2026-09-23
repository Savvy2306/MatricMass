package com.sarnoetics.matricmass.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarnoetics.matricmass.domain.model.WorkoutPlanDay
import com.sarnoetics.matricmass.domain.repository.FitnessRepository
import com.sarnoetics.matricmass.domain.usecase.GetPlannerUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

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
