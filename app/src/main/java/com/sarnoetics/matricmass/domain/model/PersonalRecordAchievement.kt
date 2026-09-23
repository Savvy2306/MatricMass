package com.sarnoetics.matricmass.domain.model

data class PersonalRecordAchievement(
    val exerciseName: String,
    val targetMuscle: String,
    val bestWeightKg: Float,
    val bestReps: Int,
    val bestSets: Int,
    val date: String
)
