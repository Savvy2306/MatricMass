package com.sarnoetics.matricmass.data.db

import android.content.Context
import com.sarnoetics.matricmass.data.repository.FitnessRepositoryImpl
import com.sarnoetics.matricmass.domain.repository.FitnessRepository
import com.sarnoetics.matricmass.domain.usecase.*

interface AppContainer {
    val database: MetricMassDatabase
    val repository: FitnessRepository
    val getDashboardDataUseCase: GetDashboardDataUseCase
    val getWorkoutLogUseCase: GetWorkoutLogUseCase
    val getExerciseLibraryUseCase: GetExerciseLibraryUseCase
    val getNutritionStatsUseCase: GetNutritionStatsUseCase
    val getPlannerUseCase: GetPlannerUseCase
}

class AppContainerImpl(private val context: Context) : AppContainer {
    override val database: MetricMassDatabase by lazy {
        MetricMassDatabase(context).apply {
            seedInitialData()
        }
    }

    override val repository: FitnessRepository by lazy {
        FitnessRepositoryImpl(database)
    }

    override val getDashboardDataUseCase: GetDashboardDataUseCase by lazy {
        GetDashboardDataUseCase(repository)
    }

    override val getWorkoutLogUseCase: GetWorkoutLogUseCase by lazy {
        GetWorkoutLogUseCase(repository)
    }

    override val getExerciseLibraryUseCase: GetExerciseLibraryUseCase by lazy {
        GetExerciseLibraryUseCase(repository)
    }

    override val getNutritionStatsUseCase: GetNutritionStatsUseCase by lazy {
        GetNutritionStatsUseCase(repository)
    }

    override val getPlannerUseCase: GetPlannerUseCase by lazy {
        GetPlannerUseCase(repository)
    }
}
