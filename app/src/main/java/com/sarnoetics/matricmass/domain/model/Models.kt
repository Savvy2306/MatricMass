package com.sarnoetics.matricmass.domain.model

data class UserProfile(
    val name: String = "",
    val age: Int = 0,
    val sex: String = "Male",
    val heightCm: Double = 0.0,
    val weightKg: Double = 0.0,
    val profileImage: String = "",
    val targetCalories: Int = 2000,
    val targetProtein: Int = 140,
    val targetCarbs: Int = 220,
    val targetFat: Int = 65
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
    val date: String = "",
    val setType: String = "Normal" // "Normal", "Warm-up", "Drop Set", "Failure"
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
