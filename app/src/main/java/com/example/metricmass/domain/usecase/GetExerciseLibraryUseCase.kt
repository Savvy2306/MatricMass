package com.example.metricmass.domain.usecase

import com.example.metricmass.domain.model.Exercise
import com.example.metricmass.domain.repository.FitnessRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetExerciseLibraryUseCase(private val repository: FitnessRepository) {

    operator fun invoke(query: String, targetMuscleFilter: String): Flow<List<Exercise>> {
        return repository.getAllExercises().map { list ->
            list.filter { ex ->
                val matchesQuery = ex.name.contains(query, ignoreCase = true) ||
                        ex.targetMuscle.contains(query, ignoreCase = true)
                val matchesMuscle = targetMuscleFilter == "All" ||
                        ex.targetMuscle.equals(targetMuscleFilter, ignoreCase = true)
                matchesQuery && matchesMuscle
            }
        }
    }
}
