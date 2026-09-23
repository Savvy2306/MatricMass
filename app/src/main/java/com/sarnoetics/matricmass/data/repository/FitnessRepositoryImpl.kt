package com.sarnoetics.matricmass.data.repository

import com.sarnoetics.matricmass.data.db.MetricMassDatabase
import com.sarnoetics.matricmass.domain.model.*
import com.sarnoetics.matricmass.domain.repository.FitnessRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File

class FitnessRepositoryImpl(private val database: MetricMassDatabase) : FitnessRepository {

    override fun getUserProfile(): Flow<UserProfile> {
        return database.observeQuery { database.getUserProfile() }
    }

    override suspend fun saveUserProfile(profile: UserProfile) = withContext(Dispatchers.IO) {
        database.saveUserProfile(profile)
    }

    override fun getAllExercises(): Flow<List<Exercise>> {
        return database.observeQuery { database.getAllExercises() }
    }

    override suspend fun toggleExerciseFavorite(id: Long, isFavorite: Boolean) = withContext(Dispatchers.IO) {
        database.updateExerciseFavorite(id, isFavorite)
    }

    override suspend fun addCustomExercise(name: String, targetMuscle: String, equipment: String, category: String) = withContext(Dispatchers.IO) {
        database.addCustomExercise(name, targetMuscle, equipment, category)
    }

    override suspend fun reloadExerciseLibrary() = withContext(Dispatchers.IO) {
        database.reloadExerciseLibrary()
    }

    override fun getPlannerDays(): Flow<List<WorkoutPlanDay>> {
        return database.observeQuery { database.getPlannerDays() }
    }

    override suspend fun savePlannerDay(day: WorkoutPlanDay) = withContext(Dispatchers.IO) {
        database.savePlannerDay(day)
    }

    override fun getAllWorkoutSessions(): Flow<List<WorkoutSession>> {
        return database.observeQuery { database.getAllWorkoutSessions() }
    }

    override suspend fun insertWorkoutSession(session: WorkoutSession): Long = withContext(Dispatchers.IO) {
        database.insertWorkoutSession(session)
    }

    override suspend fun deleteWorkoutSession(sessionId: Long) = withContext(Dispatchers.IO) {
        database.deleteWorkoutSession(sessionId)
    }

    override suspend fun getLatestSessionForExercise(exerciseName: String): WorkoutSessionExercise? = withContext(Dispatchers.IO) {
        database.getLatestSessionForExercise(exerciseName)
    }

    override suspend fun getExerciseHistory(exerciseName: String): List<WorkoutSessionExercise> = withContext(Dispatchers.IO) {
        database.getExerciseHistory(exerciseName)
    }

    override suspend fun updateLoggedExercise(id: Long, weight: Float, sets: Int, reps: Int) = withContext(Dispatchers.IO) {
        database.updateLoggedExercise(id, weight, sets, reps)
    }

    override fun getNutritionEntries(date: String): Flow<List<NutritionEntry>> {
        return database.observeQuery { database.getNutritionEntries(date) }
    }

    override fun getAllLoggedNutritionDates(): Flow<List<String>> {
        return database.observeQuery { database.getAllLoggedNutritionDates() }
    }

    override suspend fun insertNutritionEntry(entry: NutritionEntry) = withContext(Dispatchers.IO) {
        database.insertNutritionEntry(entry)
    }

    override suspend fun deleteNutritionEntry(id: Long) = withContext(Dispatchers.IO) {
        database.deleteNutritionEntry(id)
    }

    override fun getBodyMeasurements(): Flow<List<BodyMeasurement>> {
        return database.observeQuery { database.getBodyMeasurements() }
    }

    override suspend fun insertBodyMeasurement(m: BodyMeasurement) = withContext(Dispatchers.IO) {
        database.insertBodyMeasurement(m)
    }

    override suspend fun deleteBodyMeasurement(id: Long) = withContext(Dispatchers.IO) {
        database.deleteBodyMeasurement(id)
    }

    override fun getWaterIntake(date: String): Flow<Int> {
        return database.observeQuery { database.getWaterIntake(date) }
    }

    override fun getWaterGoal(): Flow<Int> {
        return database.observeQuery { database.getWaterGoal() }
    }

    override suspend fun addWaterIntake(date: String, deltaMl: Int) = withContext(Dispatchers.IO) {
        database.addWaterIntake(date, deltaMl)
    }

    override suspend fun setWaterGoal(goalMl: Int) = withContext(Dispatchers.IO) {
        database.setWaterGoal(goalMl)
    }

    override suspend fun resetWaterIntake(date: String) = withContext(Dispatchers.IO) {
        database.setWaterIntake(date, 0)
    }

    override suspend fun backupData(): File? = withContext(Dispatchers.IO) {
        database.backupDatabase()
    }

    override suspend fun restoreData(backupFile: File): Boolean = withContext(Dispatchers.IO) {
        database.restoreDatabase(backupFile)
    }

    override suspend fun exportWorkoutSessionsAsCsv(): String = withContext(Dispatchers.IO) {
        database.exportWorkoutSessionsAsCsv()
    }

    override suspend fun exportCompleteDataAsJson(): String = withContext(Dispatchers.IO) {
        database.exportCompleteDataAsJson()
    }

    override suspend fun importCompleteDataFromJson(jsonStr: String): Boolean = withContext(Dispatchers.IO) {
        database.importCompleteDataFromJson(jsonStr)
    }
}
