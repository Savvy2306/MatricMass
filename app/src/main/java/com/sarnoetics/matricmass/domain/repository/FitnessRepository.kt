package com.sarnoetics.matricmass.domain.repository

import com.sarnoetics.matricmass.domain.model.*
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
    suspend fun updateLoggedExercise(id: Long, weight: Float, sets: Int, reps: Int)

    // Nutrition
    fun getNutritionEntries(date: String): Flow<List<NutritionEntry>>
    fun getAllLoggedNutritionDates(): Flow<List<String>>
    suspend fun insertNutritionEntry(entry: NutritionEntry)
    suspend fun deleteNutritionEntry(id: Long)

    // Measurements
    fun getBodyMeasurements(): Flow<List<BodyMeasurement>>
    suspend fun insertBodyMeasurement(m: BodyMeasurement)
    suspend fun deleteBodyMeasurement(id: Long)

    // Water Tracking
    fun getWaterIntake(date: String): Flow<Int>
    fun getWaterGoal(): Flow<Int>
    suspend fun addWaterIntake(date: String, deltaMl: Int)
    suspend fun setWaterGoal(goalMl: Int)
    suspend fun resetWaterIntake(date: String)

    // Backup, Export & Restore
    suspend fun backupData(): File?
    suspend fun restoreData(backupFile: File): Boolean
    suspend fun exportWorkoutSessionsAsCsv(): String
    suspend fun exportCompleteDataAsJson(): String
    suspend fun importCompleteDataFromJson(jsonStr: String): Boolean
}
