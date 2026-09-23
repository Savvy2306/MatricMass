package com.sarnoetics.matricmass.domain.usecase

import com.sarnoetics.matricmass.domain.model.WorkoutSession
import com.sarnoetics.matricmass.domain.model.WorkoutSessionExercise
import com.sarnoetics.matricmass.domain.repository.FitnessRepository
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
