package com.example.metricmass.data.repository

import com.example.metricmass.data.db.MetricMassDatabase
import com.example.metricmass.domain.model.*
import com.example.metricmass.domain.repository.FitnessRepository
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

    override suspend fun backupData(): File? = withContext(Dispatchers.IO) {
        database.backupDatabase()
    }

    override suspend fun restoreData(backupFile: File): Boolean = withContext(Dispatchers.IO) {
        database.restoreDatabase(backupFile)
    }
}
