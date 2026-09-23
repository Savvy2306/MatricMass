package com.sarnoetics.matricmass.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.sarnoetics.matricmass.domain.repository.FitnessRepository
import com.sarnoetics.matricmass.domain.usecase.*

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
