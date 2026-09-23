package com.sarnoetics.matricmass.domain.usecase

import com.sarnoetics.matricmass.domain.model.WorkoutPlanDay
import com.sarnoetics.matricmass.domain.repository.FitnessRepository
import kotlinx.coroutines.flow.Flow

class GetPlannerUseCase(private val repository: FitnessRepository) {

    operator fun invoke(): Flow<List<WorkoutPlanDay>> {
        return repository.getPlannerDays()
    }
}
