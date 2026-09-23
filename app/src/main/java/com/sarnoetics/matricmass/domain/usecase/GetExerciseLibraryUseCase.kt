package com.sarnoetics.matricmass.domain.usecase

import com.sarnoetics.matricmass.domain.model.Exercise
import com.sarnoetics.matricmass.domain.repository.FitnessRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetExerciseLibraryUseCase(private val repository: FitnessRepository) {

    operator fun invoke(query: String, categoryFilter: String): Flow<List<Exercise>> {
        return repository.getAllExercises().map { list ->
            list.filter { ex ->
                val matchesQuery = ex.name.contains(query, ignoreCase = true) ||
                        ex.targetMuscle.contains(query, ignoreCase = true) ||
                        ex.category.contains(query, ignoreCase = true)
                // Filter based on the "category" key instead of "targetMuscle" key!
                val matchesCategory = categoryFilter == "All" ||
                        ex.category.equals(categoryFilter, ignoreCase = true)
                matchesQuery && matchesCategory
            }
        }
    }
}
