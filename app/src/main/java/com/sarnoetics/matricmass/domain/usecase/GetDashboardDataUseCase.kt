package com.sarnoetics.matricmass.domain.usecase

import com.sarnoetics.matricmass.domain.model.BodyMeasurement
import com.sarnoetics.matricmass.domain.model.NutritionEntry
import com.sarnoetics.matricmass.domain.model.UserProfile
import com.sarnoetics.matricmass.domain.repository.FitnessRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.text.SimpleDateFormat
import java.util.*

data class DashboardData(
    val profile: UserProfile,
    val totalWorkouts: Int,
    val currentWeight: Float,
    val caloriesConsumed: Int,
    val proteinConsumed: Int,
    val weightTrend: List<TrendPoint>,
    val waistTrend: List<TrendPoint>,
    val bicepsTrend: List<TrendPoint>,
    val bodyFatTrend: List<TrendPoint>,
    val topImprovements: List<Improvement>,
    val workoutStreak: Int,
    val dietStreak: Int
)

data class TrendPoint(
    val label: String,
    val value: Float
)

data class Improvement(
    val exerciseName: String,
    val changeText: String,
    val iconResName: String = ""
)

class GetDashboardDataUseCase(private val repository: FitnessRepository) {

    operator fun invoke(filter: String): Flow<DashboardData> {
        return combine(
            repository.getUserProfile(),
            repository.getAllWorkoutSessions(),
            repository.getNutritionEntries(DateUtils.getTodayString()),
            repository.getBodyMeasurements(),
            repository.getAllLoggedNutritionDates()
        ) { profile, sessions, todayNutrition, measurements, loggedDietDates ->

            val totalWorkouts = sessions.size
            val currentWeight = measurements.firstOrNull()?.weight ?: profile.weightKg.toFloat() // Fallback to profile weight

            val calories = todayNutrition.sumOf { it.calories }
            val protein = todayNutrition.sumOf { it.protein }

            // Filter measurements for trends based on filter (7D, 30D, 90D, 1Y)
            val sortedMeasurements = measurements.sortedBy { it.id }
            
            val weightPoints = sortedMeasurements.map { TrendPoint(it.date.replace("Today, ", "").take(6), it.weight) }
            val waistPoints = sortedMeasurements.map { TrendPoint(it.date.replace("Today, ", "").take(6), it.waist) }
            val bicepsPoints = sortedMeasurements.map { TrendPoint(it.date.replace("Today, ", "").take(6), it.biceps) }
            val bodyFatPoints = sortedMeasurements.map { TrendPoint(it.date.replace("Today, ", "").take(6), it.bodyFat) }

            // Dynamic streaks
            val workoutStreak = StreakCalculator.calculateStreak(sessions.map { it.date })
            val dietStreak = StreakCalculator.calculateStreak(loggedDietDates)

            // Dynamic Top Improvements based on actual logged session data
            val sortedSessions = sessions.sortedBy { it.id } // Chronological order (oldest first)
            val allLoggedExercises = sortedSessions.flatMap { session ->
                session.exercises.map { it.copy(date = session.date) }
            }
            val groupedByExercise = allLoggedExercises.groupBy { it.exerciseName }

            val improvements = groupedByExercise.mapNotNull { (exerciseName, logs) ->
                if (logs.size > 1) {
                    val oldestWeight = logs.first().weightKg
                    val newestWeight = logs.last().weightKg
                    val diff = newestWeight - oldestWeight
                    if (diff > 0f) {
                        Improvement(exerciseName, "+${String.format(Locale.US, "%.1f", diff)} kg")
                    } else null
                } else null
            }.sortedByDescending { 
                val cleanText = it.changeText.replace("+", "").replace(" kg", "").trim()
                cleanText.toFloatOrNull() ?: 0f
            }.take(3)

            DashboardData(
                profile = profile,
                totalWorkouts = totalWorkouts,
                currentWeight = currentWeight,
                caloriesConsumed = calories,
                proteinConsumed = protein,
                weightTrend = weightPoints,
                waistTrend = waistPoints,
                bicepsTrend = bicepsPoints,
                bodyFatTrend = bodyFatPoints,
                topImprovements = improvements,
                workoutStreak = workoutStreak,
                dietStreak = dietStreak
            )
        }
    }
}
