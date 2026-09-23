package com.sarnoetics.matricmass.domain.usecase

import com.sarnoetics.matricmass.domain.model.NutritionEntry
import com.sarnoetics.matricmass.domain.repository.FitnessRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class NutritionStats(
    val date: String,
    val entries: List<NutritionEntry>,
    val targetCalories: Int = 2200,
    val targetProtein: Int = 150,
    val targetCarbs: Int = 240,
    val targetFat: Int = 70,
    val consumedCalories: Int,
    val consumedProtein: Int,
    val consumedCarbs: Int,
    val consumedFat: Int
)

class GetNutritionStatsUseCase(private val repository: FitnessRepository) {

    operator fun invoke(date: String): Flow<NutritionStats> {
        return combine(
            repository.getNutritionEntries(date),
            repository.getUserProfile()
        ) { entries, profile ->
            val calories = entries.sumOf { it.calories }
            val protein = entries.sumOf { it.protein }
            val carbs = entries.sumOf { it.carbs }
            val fat = entries.sumOf { it.fat }

            NutritionStats(
                date = date,
                entries = entries,
                targetCalories = profile.targetCalories,
                targetProtein = profile.targetProtein,
                targetCarbs = profile.targetCarbs,
                targetFat = profile.targetFat,
                consumedCalories = calories,
                consumedProtein = protein,
                consumedCarbs = carbs,
                consumedFat = fat
            )
        }
    }
}
