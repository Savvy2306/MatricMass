package com.sarnoetics.matricmass.data.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.sarnoetics.matricmass.domain.model.*
import com.google.gson.Gson
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

class MetricMassDatabase(private val context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "metric_mass.db"
        const val DATABASE_VERSION = 3

        // Tables
        const val TABLE_PROFILE = "profile"
        const val TABLE_EXERCISES = "exercises"
        const val TABLE_PLANNER = "planner"
        const val TABLE_SESSIONS = "sessions"
        const val TABLE_SESSION_EXERCISES = "session_exercises"
        const val TABLE_NUTRITION = "nutrition"
        const val TABLE_MEASUREMENTS = "measurements"
        const val TABLE_WATER = "water"

        private val gson = Gson()
    }

    val databaseUpdates = MutableStateFlow(0)

    fun triggerUpdate() {
        databaseUpdates.value = databaseUpdates.value + 1
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Profile
        db.execSQL("""
            CREATE TABLE $TABLE_PROFILE (
                id INTEGER PRIMARY KEY DEFAULT 1,
                name TEXT,
                age INTEGER,
                sex TEXT,
                heightCm REAL,
                weightKg REAL,
                profileImage TEXT,
                targetCalories INTEGER DEFAULT 2200,
                targetProtein INTEGER DEFAULT 150,
                targetCarbs INTEGER DEFAULT 240,
                targetFat INTEGER DEFAULT 70
            )
        """)

        // Exercises
        db.execSQL("""
            CREATE TABLE $TABLE_EXERCISES (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT UNIQUE,
                targetMuscle TEXT,
                equipment TEXT,
                category TEXT,
                isFavorite INTEGER DEFAULT 0
            )
        """)

        // Planner
        db.execSQL("""
            CREATE TABLE $TABLE_PLANNER (
                day INTEGER PRIMARY KEY,
                bodyPart TEXT,
                exercises TEXT
            )
        """)

        // Sessions
        db.execSQL("""
            CREATE TABLE $TABLE_SESSIONS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                date TEXT,
                category TEXT,
                durationSeconds INTEGER
            )
        """)

        // Session Exercises
        db.execSQL("""
            CREATE TABLE $TABLE_SESSION_EXERCISES (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                sessionId INTEGER,
                exerciseName TEXT,
                targetMuscle TEXT,
                equipment TEXT,
                weightKg REAL,
                sets INTEGER,
                reps INTEGER,
                notes TEXT,
                setType TEXT DEFAULT 'Normal'
            )
        """)

        // Nutrition
        db.execSQL("""
            CREATE TABLE $TABLE_NUTRITION (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                date TEXT,
                foodName TEXT,
                calories INTEGER,
                protein INTEGER,
                carbs INTEGER,
                fat INTEGER
            )
        """)

        // Measurements
        db.execSQL("""
            CREATE TABLE $TABLE_MEASUREMENTS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                date TEXT,
                weight REAL,
                waist REAL,
                biceps REAL,
                bodyFat REAL,
                chest REAL,
                neck REAL,
                height REAL,
                age INTEGER,
                sex TEXT
            )
        """)

        // Water
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS $TABLE_WATER (
                date TEXT PRIMARY KEY,
                milliliters INTEGER DEFAULT 0
            )
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 3) {
            try {
                db.execSQL("ALTER TABLE $TABLE_SESSION_EXERCISES ADD COLUMN setType TEXT DEFAULT 'Normal'")
            } catch (_: Exception) {}
            try {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS $TABLE_WATER (
                        date TEXT PRIMARY KEY,
                        milliliters INTEGER DEFAULT 0
                    )
                """)
            } catch (_: Exception) {}
        }
    }

    // --- RECTIVE QUERY HELPER ---
    fun <T> observeQuery(query: () -> T): Flow<T> {
        return databaseUpdates.map {
            query()
        }
    }

    // --- SEED DATA ON INITIALIZATION ---
    fun seedInitialData() {
        val db = writableDatabase
        // Check if seeded already
        val cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_EXERCISES", null)
        var count = 0
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0)
        }
        cursor.close()

        if (count == 0) {
            // Load from assets
            val profile = AssetLoader.loadUserProfile(context) ?: UserProfile()
            saveUserProfileDirect(db, profile)

            val exercises = AssetLoader.loadExerciseLibrary(context)
            for (ex in exercises) {
                insertExerciseDirect(db, ex)
            }

            val planner = AssetLoader.loadWorkoutTemplate(context)
            for (day in planner) {
                savePlannerDayDirect(db, day)
            }

            // Fresh launch: We do NOT seed any dummy measurements, nutrition entries, or workout sessions!
            triggerUpdate()
        }
    }

    private fun saveUserProfileDirect(db: SQLiteDatabase, profile: UserProfile) {
        val values = ContentValues().apply {
            put("id", 1)
            put("name", profile.name)
            put("age", profile.age)
            put("sex", profile.sex)
            put("heightCm", profile.heightCm)
            put("weightKg", profile.weightKg)
            put("profileImage", profile.profileImage)
            put("targetCalories", profile.targetCalories)
            put("targetProtein", profile.targetProtein)
            put("targetCarbs", profile.targetCarbs)
            put("targetFat", profile.targetFat)
        }
        db.insertWithOnConflict(TABLE_PROFILE, null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    private fun insertExerciseDirect(db: SQLiteDatabase, ex: Exercise) {
        val values = ContentValues().apply {
            put("name", ex.name)
            put("targetMuscle", ex.targetMuscle)
            put("equipment", ex.equipment)
            put("category", ex.category)
            put("isFavorite", if (ex.isFavorite) 1 else 0)
        }
        db.insertWithOnConflict(TABLE_EXERCISES, null, values, SQLiteDatabase.CONFLICT_IGNORE)
    }

    private fun savePlannerDayDirect(db: SQLiteDatabase, day: WorkoutPlanDay) {
        val values = ContentValues().apply {
            put("day", day.day)
            put("bodyPart", day.bodyPart)
            put("exercises", gson.toJson(day.exercises))
        }
        db.insertWithOnConflict(TABLE_PLANNER, null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    // --- RE-LOAD EXERCISES FROM JSON ---
    fun reloadExerciseLibrary() {
        val db = writableDatabase
        db.execSQL("DELETE FROM $TABLE_EXERCISES")
        val exercises = AssetLoader.loadExerciseLibrary(context)
        for (ex in exercises) {
            insertExerciseDirect(db, ex)
        }
        triggerUpdate()
    }

    // --- BACKUP & RESTORE DATABASE ---
    fun backupDatabase(): File? {
        return try {
            val dbFile = context.getDatabasePath(DATABASE_NAME)
            if (!dbFile.exists()) return null
            val backupFile = File(context.getExternalFilesDir(null), "backup_$DATABASE_NAME")
            FileInputStream(dbFile).use { input ->
                FileOutputStream(backupFile).use { output ->
                    input.copyTo(output)
                }
            }
            backupFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun restoreDatabase(backupFile: File): Boolean {
        return try {
            val dbFile = context.getDatabasePath(DATABASE_NAME)
            if (!backupFile.exists()) return false
            close() // Close DB connections
            FileInputStream(backupFile).use { input ->
                FileOutputStream(dbFile).use { output ->
                    input.copyTo(output)
                }
            }
            triggerUpdate()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // --- USER PROFILE OPERATIONS ---
    fun getUserProfile(): UserProfile {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_PROFILE WHERE id = 1", null)
        var profile = UserProfile()
        if (cursor.moveToFirst()) {
            profile = UserProfile(
                name = cursor.getString(cursor.getColumnIndexOrThrow("name")),
                age = cursor.getInt(cursor.getColumnIndexOrThrow("age")),
                sex = cursor.getString(cursor.getColumnIndexOrThrow("sex")),
                heightCm = cursor.getDouble(cursor.getColumnIndexOrThrow("heightCm")),
                weightKg = cursor.getDouble(cursor.getColumnIndexOrThrow("weightKg")),
                profileImage = cursor.getString(cursor.getColumnIndexOrThrow("profileImage")),
                targetCalories = cursor.getInt(cursor.getColumnIndexOrThrow("targetCalories")),
                targetProtein = cursor.getInt(cursor.getColumnIndexOrThrow("targetProtein")),
                targetCarbs = cursor.getInt(cursor.getColumnIndexOrThrow("targetCarbs")),
                targetFat = cursor.getInt(cursor.getColumnIndexOrThrow("targetFat"))
            )
        }
        cursor.close()
        return profile
    }

    fun saveUserProfile(profile: UserProfile) {
        val db = writableDatabase
        saveUserProfileDirect(db, profile)
        triggerUpdate()
    }

    // --- EXERCISE OPERATIONS ---
    fun getAllExercises(): List<Exercise> {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_EXERCISES ORDER BY name ASC", null)
        val list = mutableListOf<Exercise>()
        while (cursor.moveToNext()) {
            list.add(
                Exercise(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                    name = cursor.getString(cursor.getColumnIndexOrThrow("name")),
                    targetMuscle = cursor.getString(cursor.getColumnIndexOrThrow("targetMuscle")),
                    equipment = cursor.getString(cursor.getColumnIndexOrThrow("equipment")),
                    category = cursor.getString(cursor.getColumnIndexOrThrow("category")),
                    isFavorite = cursor.getInt(cursor.getColumnIndexOrThrow("isFavorite")) == 1
                )
            )
        }
        cursor.close()
        return list
    }

    fun updateExerciseFavorite(id: Long, isFavorite: Boolean) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("isFavorite", if (isFavorite) 1 else 0)
        }
        db.update(TABLE_EXERCISES, values, "id = ?", arrayOf(id.toString()))
        triggerUpdate()
    }

    fun addCustomExercise(name: String, targetMuscle: String, equipment: String, category: String) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("name", name)
            put("targetMuscle", targetMuscle)
            put("equipment", equipment)
            put("category", category)
            put("isFavorite", 0)
        }
        db.insertWithOnConflict(TABLE_EXERCISES, null, values, SQLiteDatabase.CONFLICT_IGNORE)
        triggerUpdate()
    }

    // --- PLANNER OPERATIONS ---
    fun getPlannerDays(): List<WorkoutPlanDay> {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_PLANNER ORDER BY day ASC", null)
        val list = mutableListOf<WorkoutPlanDay>()
        while (cursor.moveToNext()) {
            val exercisesJson = cursor.getString(cursor.getColumnIndexOrThrow("exercises"))
            val type = object : TypeToken<List<String>>() {}.type
            val exercises: List<String> = gson.fromJson(exercisesJson, type) ?: emptyList()
            list.add(
                WorkoutPlanDay(
                    day = cursor.getInt(cursor.getColumnIndexOrThrow("day")),
                    bodyPart = cursor.getString(cursor.getColumnIndexOrThrow("bodyPart")),
                    exercises = exercises
                )
            )
        }
        cursor.close()
        return list
    }

    fun savePlannerDay(day: WorkoutPlanDay) {
        val db = writableDatabase
        savePlannerDayDirect(db, day)
        triggerUpdate()
    }

    // --- WORKOUT SESSION OPERATIONS ---
    fun getAllWorkoutSessions(): List<WorkoutSession> {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_SESSIONS ORDER BY id DESC", null)
        val list = mutableListOf<WorkoutSession>()
        while (cursor.moveToNext()) {
            val id = cursor.getLong(cursor.getColumnIndexOrThrow("id"))
            val date = cursor.getString(cursor.getColumnIndexOrThrow("date"))
            val category = cursor.getString(cursor.getColumnIndexOrThrow("category"))
            val duration = cursor.getInt(cursor.getColumnIndexOrThrow("durationSeconds"))
            val exercises = getSessionExercises(id)
            list.add(WorkoutSession(id, date, category, duration, exercises))
        }
        cursor.close()
        return list
    }

    fun getSessionExercises(sessionId: Long): List<WorkoutSessionExercise> {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_SESSION_EXERCISES WHERE sessionId = ?", arrayOf(sessionId.toString()))
        val list = mutableListOf<WorkoutSessionExercise>()
        while (cursor.moveToNext()) {
            val setTypeCol = cursor.getColumnIndex("setType")
            val setTypeValue = if (setTypeCol != -1) cursor.getString(setTypeCol) ?: "Normal" else "Normal"
            list.add(
                WorkoutSessionExercise(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                    sessionId = sessionId,
                    exerciseName = cursor.getString(cursor.getColumnIndexOrThrow("exerciseName")),
                    targetMuscle = cursor.getString(cursor.getColumnIndexOrThrow("targetMuscle")),
                    equipment = cursor.getString(cursor.getColumnIndexOrThrow("equipment")),
                    weightKg = cursor.getFloat(cursor.getColumnIndexOrThrow("weightKg")),
                    sets = cursor.getInt(cursor.getColumnIndexOrThrow("sets")),
                    reps = cursor.getInt(cursor.getColumnIndexOrThrow("reps")),
                    notes = cursor.getString(cursor.getColumnIndexOrThrow("notes")),
                    setType = setTypeValue
                )
            )
        }
        cursor.close()
        return list
    }

    fun insertWorkoutSession(session: WorkoutSession): Long {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val values = ContentValues().apply {
                put("date", session.date)
                put("category", session.category)
                put("durationSeconds", session.durationSeconds)
            }
            val sessionId = db.insert(TABLE_SESSIONS, null, values)
            for (ex in session.exercises) {
                val exValues = ContentValues().apply {
                    put("sessionId", sessionId)
                    put("exerciseName", ex.exerciseName)
                    put("targetMuscle", ex.targetMuscle)
                    put("equipment", ex.equipment)
                    put("weightKg", ex.weightKg)
                    put("sets", ex.sets)
                    put("reps", ex.reps)
                    put("notes", ex.notes)
                    put("setType", ex.setType)
                }
                db.insert(TABLE_SESSION_EXERCISES, null, exValues)
            }
            db.setTransactionSuccessful()
            triggerUpdate()
            return sessionId
        } finally {
            db.endTransaction()
        }
    }

    fun deleteWorkoutSession(sessionId: Long) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete(TABLE_SESSIONS, "id = ?", arrayOf(sessionId.toString()))
            db.delete(TABLE_SESSION_EXERCISES, "sessionId = ?", arrayOf(sessionId.toString()))
            db.setTransactionSuccessful()
            triggerUpdate()
        } finally {
            db.endTransaction()
        }
    }

    fun getLatestSessionForExercise(exerciseName: String): WorkoutSessionExercise? {
        val db = readableDatabase
        val cursor = db.rawQuery("""
            SELECT * FROM $TABLE_SESSION_EXERCISES 
            WHERE exerciseName = ? 
            ORDER BY id DESC LIMIT 1
        """, arrayOf(exerciseName))
        var ex: WorkoutSessionExercise? = null
        if (cursor.moveToFirst()) {
            val setTypeCol = cursor.getColumnIndex("setType")
            val setTypeValue = if (setTypeCol != -1) cursor.getString(setTypeCol) ?: "Normal" else "Normal"
            ex = WorkoutSessionExercise(
                id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                sessionId = cursor.getLong(cursor.getColumnIndexOrThrow("sessionId")),
                exerciseName = exerciseName,
                targetMuscle = cursor.getString(cursor.getColumnIndexOrThrow("targetMuscle")),
                equipment = cursor.getString(cursor.getColumnIndexOrThrow("equipment")),
                weightKg = cursor.getFloat(cursor.getColumnIndexOrThrow("weightKg")),
                sets = cursor.getInt(cursor.getColumnIndexOrThrow("sets")),
                reps = cursor.getInt(cursor.getColumnIndexOrThrow("reps")),
                notes = cursor.getString(cursor.getColumnIndexOrThrow("notes")),
                setType = setTypeValue
            )
        }
        cursor.close()
        return ex
    }

    fun getExerciseHistory(exerciseName: String): List<WorkoutSessionExercise> {
        val db = readableDatabase
        val cursor = db.rawQuery("""
            SELECT se.*, s.date FROM $TABLE_SESSION_EXERCISES se
            JOIN $TABLE_SESSIONS s ON se.sessionId = s.id
            WHERE se.exerciseName = ?
            ORDER BY se.id ASC
        """, arrayOf(exerciseName))
        val list = mutableListOf<WorkoutSessionExercise>()
        while (cursor.moveToNext()) {
            val setTypeCol = cursor.getColumnIndex("setType")
            val setTypeValue = if (setTypeCol != -1) cursor.getString(setTypeCol) ?: "Normal" else "Normal"
            list.add(
                WorkoutSessionExercise(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                    sessionId = cursor.getLong(cursor.getColumnIndexOrThrow("sessionId")),
                    exerciseName = exerciseName,
                    targetMuscle = cursor.getString(cursor.getColumnIndexOrThrow("targetMuscle")),
                    equipment = cursor.getString(cursor.getColumnIndexOrThrow("equipment")),
                    weightKg = cursor.getFloat(cursor.getColumnIndexOrThrow("weightKg")),
                    sets = cursor.getInt(cursor.getColumnIndexOrThrow("sets")),
                    reps = cursor.getInt(cursor.getColumnIndexOrThrow("reps")),
                    notes = cursor.getString(cursor.getColumnIndexOrThrow("notes")),
                    date = cursor.getString(cursor.getColumnIndexOrThrow("date")),
                    setType = setTypeValue
                )
            )
        }
        cursor.close()
        return list
    }

    // --- NUTRITION OPERATIONS ---
    fun getNutritionEntries(date: String): List<NutritionEntry> {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_NUTRITION WHERE date = ?", arrayOf(date))
        val list = mutableListOf<NutritionEntry>()
        while (cursor.moveToNext()) {
            list.add(
                NutritionEntry(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                    date = date,
                    foodName = cursor.getString(cursor.getColumnIndexOrThrow("foodName")),
                    calories = cursor.getInt(cursor.getColumnIndexOrThrow("calories")),
                    protein = cursor.getInt(cursor.getColumnIndexOrThrow("protein")),
                    carbs = cursor.getInt(cursor.getColumnIndexOrThrow("carbs")),
                    fat = cursor.getInt(cursor.getColumnIndexOrThrow("fat"))
                )
            )
        }
        cursor.close()
        return list
    }

    fun getAllLoggedNutritionDates(): List<String> {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT DISTINCT date FROM $TABLE_NUTRITION", null)
        val list = mutableListOf<String>()
        while (cursor.moveToNext()) {
            list.add(cursor.getString(0))
        }
        cursor.close()
        return list
    }

    fun insertNutritionEntry(entry: NutritionEntry) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("date", entry.date)
            put("foodName", entry.foodName)
            put("calories", entry.calories)
            put("protein", entry.protein)
            put("carbs", entry.carbs)
            put("fat", entry.fat)
        }
        db.insert(TABLE_NUTRITION, null, values)
        triggerUpdate()
    }

    fun deleteNutritionEntry(id: Long) {
        val db = writableDatabase
        db.delete(TABLE_NUTRITION, "id = ?", arrayOf(id.toString()))
        triggerUpdate()
    }

    // --- BODY MEASUREMENT OPERATIONS ---
    fun getBodyMeasurements(): List<BodyMeasurement> {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_MEASUREMENTS ORDER BY id DESC", null)
        val list = mutableListOf<BodyMeasurement>()
        while (cursor.moveToNext()) {
            list.add(
                BodyMeasurement(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                    date = cursor.getString(cursor.getColumnIndexOrThrow("date")),
                    weight = cursor.getFloat(cursor.getColumnIndexOrThrow("weight")),
                    waist = cursor.getFloat(cursor.getColumnIndexOrThrow("waist")),
                    biceps = cursor.getFloat(cursor.getColumnIndexOrThrow("biceps")),
                    bodyFat = cursor.getFloat(cursor.getColumnIndexOrThrow("bodyFat")),
                    chest = cursor.getFloat(cursor.getColumnIndexOrThrow("chest")),
                    neck = cursor.getFloat(cursor.getColumnIndexOrThrow("neck")),
                    height = cursor.getFloat(cursor.getColumnIndexOrThrow("height")),
                    age = cursor.getInt(cursor.getColumnIndexOrThrow("age")),
                    sex = cursor.getString(cursor.getColumnIndexOrThrow("sex"))
                )
            )
        }
        cursor.close()
        return list
    }

    fun insertBodyMeasurement(m: BodyMeasurement) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("date", m.date)
            put("weight", m.weight)
            put("waist", m.waist)
            put("biceps", m.biceps)
            put("bodyFat", m.bodyFat)
            put("chest", m.chest)
            put("neck", m.neck)
            put("height", m.height)
            put("age", m.age)
            put("sex", m.sex)
        }
        db.insert(TABLE_MEASUREMENTS, null, values)
        triggerUpdate()
    }

    fun deleteBodyMeasurement(id: Long) {
        val db = writableDatabase
        db.delete(TABLE_MEASUREMENTS, "id = ?", arrayOf(id.toString()))
        triggerUpdate()
    }

    fun updateLoggedExercise(id: Long, weight: Float, sets: Int, reps: Int) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("weightKg", weight)
            put("sets", sets)
            put("reps", reps)
        }
        db.update(TABLE_SESSION_EXERCISES, values, "id = ?", arrayOf(id.toString()))
        triggerUpdate()
    }

    // --- WATER TRACKING OPERATIONS ---
    fun getWaterIntake(date: String): Int {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT milliliters FROM $TABLE_WATER WHERE date = ?", arrayOf(date))
        var ml = 0
        if (cursor.moveToFirst()) {
            ml = cursor.getInt(0)
        }
        cursor.close()
        return ml
    }

    fun setWaterIntake(date: String, milliliters: Int) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("date", date)
            put("milliliters", milliliters)
        }
        db.insertWithOnConflict(TABLE_WATER, null, values, SQLiteDatabase.CONFLICT_REPLACE)
        triggerUpdate()
    }

    fun addWaterIntake(date: String, deltaMl: Int) {
        val current = getWaterIntake(date)
        val newAmount = (current + deltaMl).coerceAtLeast(0)
        setWaterIntake(date, newAmount)
    }

    fun getWaterGoal(): Int {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT milliliters FROM $TABLE_WATER WHERE date = '__daily_target__'", null)
        var goal = 3000
        if (cursor.moveToFirst()) {
            val dbGoal = cursor.getInt(0)
            if (dbGoal > 0) goal = dbGoal
        }
        cursor.close()
        return goal
    }

    fun setWaterGoal(goalMl: Int) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("date", "__daily_target__")
            put("milliliters", goalMl)
        }
        db.insertWithOnConflict(TABLE_WATER, null, values, SQLiteDatabase.CONFLICT_REPLACE)
        triggerUpdate()
    }

    // --- CSV & JSON EXPORT UTILITIES ---
    fun exportWorkoutSessionsAsCsv(): String {
        val sessions = getAllWorkoutSessions()
        val sb = StringBuilder()
        sb.append("SessionId,Date,Category,Exercise,TargetMuscle,Equipment,WeightKg,Sets,Reps,SetType,Notes\n")
        for (session in sessions) {
            for (ex in session.exercises) {
                sb.append("${session.id},")
                sb.append("\"${session.date}\",")
                sb.append("\"${session.category}\",")
                sb.append("\"${ex.exerciseName}\",")
                sb.append("\"${ex.targetMuscle}\",")
                sb.append("\"${ex.equipment}\",")
                sb.append("${ex.weightKg},")
                sb.append("${ex.sets},")
                sb.append("${ex.reps},")
                sb.append("\"${ex.setType}\",")
                sb.append("\"${ex.notes.replace("\"", "\"\"")}\"\n")
            }
        }
        return sb.toString()
    }

    fun exportCompleteDataAsJson(): String {
        val data = mapOf(
            "profile" to getUserProfile(),
            "sessions" to getAllWorkoutSessions(),
            "measurements" to getBodyMeasurements()
        )
        return gson.toJson(data)
    }

    fun importCompleteDataFromJson(jsonStr: String): Boolean {
        return try {
            val jsonObject = JsonParser.parseString(jsonStr).asJsonObject
            val db = writableDatabase
            db.beginTransaction()
            try {
                if (jsonObject.has("profile")) {
                    val profile = gson.fromJson(jsonObject.get("profile"), UserProfile::class.java)
                    saveUserProfileDirect(db, profile)
                }
                if (jsonObject.has("measurements")) {
                    val type = object : TypeToken<List<BodyMeasurement>>() {}.type
                    val measurements: List<BodyMeasurement> = gson.fromJson(jsonObject.get("measurements"), type)
                    for (m in measurements) {
                        val values = ContentValues().apply {
                            put("date", m.date)
                            put("weight", m.weight)
                            put("waist", m.waist)
                            put("biceps", m.biceps)
                            put("bodyFat", m.bodyFat)
                            put("chest", m.chest)
                            put("neck", m.neck)
                            put("height", m.height)
                            put("age", m.age)
                            put("sex", m.sex)
                        }
                        db.insert(TABLE_MEASUREMENTS, null, values)
                    }
                }
                if (jsonObject.has("sessions")) {
                    val type = object : TypeToken<List<WorkoutSession>>() {}.type
                    val sessions: List<WorkoutSession> = gson.fromJson(jsonObject.get("sessions"), type)
                    for (s in sessions) {
                        val sValues = ContentValues().apply {
                            put("date", s.date)
                            put("category", s.category)
                            put("durationSeconds", s.durationSeconds)
                        }
                        val sId = db.insert(TABLE_SESSIONS, null, sValues)
                        for (ex in s.exercises) {
                            val exValues = ContentValues().apply {
                                put("sessionId", sId)
                                put("exerciseName", ex.exerciseName)
                                put("targetMuscle", ex.targetMuscle)
                                put("equipment", ex.equipment)
                                put("weightKg", ex.weightKg)
                                put("sets", ex.sets)
                                put("reps", ex.reps)
                                put("notes", ex.notes)
                                put("setType", ex.setType)
                            }
                            db.insert(TABLE_SESSION_EXERCISES, null, exValues)
                        }
                    }
                }
                db.setTransactionSuccessful()
                true
            } finally {
                db.endTransaction()
                triggerUpdate()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
