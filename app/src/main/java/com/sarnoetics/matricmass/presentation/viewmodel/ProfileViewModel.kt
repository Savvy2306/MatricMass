package com.sarnoetics.matricmass.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarnoetics.matricmass.domain.model.PersonalRecordAchievement
import com.sarnoetics.matricmass.domain.model.UserProfile
import com.sarnoetics.matricmass.domain.repository.FitnessRepository
import com.sarnoetics.matricmass.domain.usecase.StreakCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val repository: FitnessRepository
) : ViewModel() {

    val profile: StateFlow<UserProfile> = repository.getUserProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfile())

    val totalWorkouts: StateFlow<Int> = repository.getAllWorkoutSessions()
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val workoutStreak: StateFlow<Int> = repository.getAllWorkoutSessions()
        .map { sessions ->
            StreakCalculator.calculateStreak(sessions.map { it.date })
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val dietStreak: StateFlow<Int> = repository.getAllLoggedNutritionDates()
        .map { dates ->
            StreakCalculator.calculateStreak(dates)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalWeightLifted: StateFlow<Float> = repository.getAllWorkoutSessions()
        .map { sessions ->
            var total = 0f
            for (s in sessions) {
                for (e in s.exercises) {
                    total += (e.weightKg * e.sets * e.reps)
                }
            }
            total
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0f)

    val favoriteMuscle: StateFlow<String> = repository.getAllWorkoutSessions()
        .map { sessions ->
            val muscles = sessions.flatMap { it.exercises }.map { it.targetMuscle }
            if (muscles.isEmpty()) "None yet" else {
                muscles.groupBy { it }.maxByOrNull { it.value.size }?.key ?: "None yet"
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "None yet")

    // Personal Record Achievements calculated across all workout sessions, grouped by target muscle
    val achievementsByMuscle: StateFlow<Map<String, List<PersonalRecordAchievement>>> = repository.getAllWorkoutSessions()
        .map { sessions ->
            val exerciseRecords = mutableMapOf<String, PersonalRecordAchievement>()
            for (session in sessions) {
                for (exercise in session.exercises) {
                    val current = exerciseRecords[exercise.exerciseName]
                    if (current == null || exercise.weightKg > current.bestWeightKg) {
                        exerciseRecords[exercise.exerciseName] = PersonalRecordAchievement(
                            exerciseName = exercise.exerciseName,
                            targetMuscle = exercise.targetMuscle.ifBlank { "Other" },
                            bestWeightKg = exercise.weightKg,
                            bestReps = exercise.reps,
                            bestSets = exercise.sets,
                            date = session.date
                        )
                    }
                }
            }
            exerciseRecords.values
                .groupBy { it.targetMuscle }
                .toSortedMap()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    fun updateProfile(
        name: String,
        age: Int,
        sex: String,
        heightCm: Double,
        weightKg: Double,
        targetCalories: Int,
        targetProtein: Int,
        targetCarbs: Int,
        targetFat: Int
    ) {
        viewModelScope.launch {
            repository.saveUserProfile(
                UserProfile(
                    name = name,
                    age = age,
                    sex = sex,
                    heightCm = heightCm,
                    weightKg = weightKg,
                    targetCalories = targetCalories,
                    targetProtein = targetProtein,
                    targetCarbs = targetCarbs,
                    targetFat = targetFat
                )
            )
        }
    }
}
