package com.example.metricmass.domain.usecase

import com.example.metricmass.domain.model.WorkoutPlanDay
import com.example.metricmass.domain.repository.FitnessRepository
import kotlinx.coroutines.flow.Flow

class GetPlannerUseCase(private val repository: FitnessRepository) {

    operator fun invoke(): Flow<List<WorkoutPlanDay>> {
        return repository.getPlannerDays()
    }
}
