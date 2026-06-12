package com.example.metricmass.domain.repository

import com.example.metricmass.domain.model.*
import kotlinx.coroutines.flow.Flow
import java.io.File

interface FitnessRepository {
    // Profile
    fun getUserProfile(): Flow<UserProfile>
    suspend fun saveUserProfile(profile: UserProfile)

    // Exercises
    fun getAllExercises(): Flow<List<Exercise>>
    suspend fun toggleExerciseFavorite(id: Long, isFavorite: Boolean)
    suspend fun addCustomExercise(name: String, targetMuscle: String, equipment: String, category: String)
    suspend fun reloadExerciseLibrary()

    // Planner
    fun getPlannerDays(): Flow<List<WorkoutPlanDay>>
    suspend fun savePlannerDay(day: WorkoutPlanDay)

    // Workout Sessions
    fun getAllWorkoutSessions(): Flow<List<WorkoutSession>>
    suspend fun insertWorkoutSession(session: WorkoutSession): Long
    suspend fun deleteWorkoutSession(sessionId: Long)
    suspend fun getLatestSessionForExercise(exerciseName: String): WorkoutSessionExercise?
    suspend fun getExerciseHistory(exerciseName: String): List<WorkoutSessionExercise>

    // Nutrition
    fun getNutritionEntries(date: String): Flow<List<NutritionEntry>>
    fun getAllLoggedNutritionDates(): Flow<List<String>>
    suspend fun insertNutritionEntry(entry: NutritionEntry)
    suspend fun deleteNutritionEntry(id: Long)

    // Measurements
    fun getBodyMeasurements(): Flow<List<BodyMeasurement>>
    suspend fun insertBodyMeasurement(m: BodyMeasurement)
    suspend fun deleteBodyMeasurement(id: Long)

    // Backup & Restore
    suspend fun backupData(): File?
    suspend fun restoreData(backupFile: File): Boolean
}
