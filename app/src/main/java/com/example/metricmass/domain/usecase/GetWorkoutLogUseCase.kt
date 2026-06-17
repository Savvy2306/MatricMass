package com.example.metricmass.domain.usecase

import com.example.metricmass.domain.model.WorkoutSession
import com.example.metricmass.domain.model.WorkoutSessionExercise
import com.example.metricmass.domain.repository.FitnessRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class WorkoutLogState(
    val sessions: List<WorkoutSession>,
    val filteredSessions: List<WorkoutSession>
)

class GetWorkoutLogUseCase(private val repository: FitnessRepository) {

    operator fun invoke(dateFilter: String): Flow<WorkoutLogState> {
        return repository.getAllWorkoutSessions().map { sessions ->
            val filtered = sessions.filter { it.date == dateFilter }
            WorkoutLogState(
                sessions = sessions,
                filteredSessions = filtered
            )
        }
    }
}
