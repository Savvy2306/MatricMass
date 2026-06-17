package com.example.metricmass.domain.model

data class UserProfile(
    val name: String = "Saurabh Singh",
    val age: Int = 28,
    val sex: String = "Male",
    val heightCm: Double = 175.0,
    val weightKg: Double = 82.4, // Added Weight in profile
    val profileImage: String = "",
    val targetCalories: Int = 2200,
    val targetProtein: Int = 150,
    val targetCarbs: Int = 240,
    val targetFat: Int = 70
)

data class Exercise(
    val id: Long = 0,
    val name: String,
    val targetMuscle: String,
    val equipment: String,
    val category: String,
    val isFavorite: Boolean = false
)

data class WorkoutPlanDay(
    val day: Int,
    val bodyPart: String,
    val exercises: List<String>
)

data class WorkoutSession(
    val id: Long = 0,
    val date: String,
    val category: String, // Push, Pull, Legs, Upper, Lower, etc.
    val durationSeconds: Int = 4534,
    val exercises: List<WorkoutSessionExercise> = emptyList()
)

data class WorkoutSessionExercise(
    val id: Long = 0,
    val sessionId: Long = 0,
    val exerciseName: String,
    val targetMuscle: String,
    val equipment: String,
    val weightKg: Float,
    val sets: Int,
    val reps: Int,
    val notes: String = "",
    val date: String = ""
)

data class NutritionEntry(
    val id: Long = 0,
    val date: String,
    val foodName: String,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int
)

data class BodyMeasurement(
    val id: Long = 0,
    val date: String,
    val weight: Float,
    val waist: Float,
    val biceps: Float,
    val bodyFat: Float,
    val chest: Float,
    val neck: Float,
    val height: Float,
    val age: Int,
    val sex: String
)
