package com.sarnoetics.matricmass.data.db

import android.content.Context
import com.sarnoetics.matricmass.domain.model.Exercise
import com.sarnoetics.matricmass.domain.model.UserProfile
import com.sarnoetics.matricmass.domain.model.WorkoutPlanDay
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.InputStreamReader

object AssetLoader {
    private val gson = Gson()

    fun loadUserProfile(context: Context): UserProfile? {
        return try {
            context.assets.open("user_profile.json").use { inputStream ->
                InputStreamReader(inputStream).use { reader ->
                    gson.fromJson(reader, UserProfile::class.java)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun loadExerciseLibrary(context: Context): List<Exercise> {
        return try {
            context.assets.open("exercise_library.json").use { inputStream ->
                InputStreamReader(inputStream).use { reader ->
                    val type = object : TypeToken<List<ExerciseJson>>() {}.type
                    val list: List<ExerciseJson> = gson.fromJson(reader, type)
                    list.map {
                        Exercise(
                            id = it.id,
                            name = it.name,
                            targetMuscle = it.targetMuscle,
                            equipment = it.equipment,
                            category = it.category,
                            isFavorite = false
                        )
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun loadWorkoutTemplate(context: Context): List<WorkoutPlanDay> {
        return try {
            context.assets.open("workout_template.json").use { inputStream ->
                InputStreamReader(inputStream).use { reader ->
                    val type = object : TypeToken<List<WorkoutTemplateJson>>() {}.type
                    val list: List<WorkoutTemplateJson> = gson.fromJson(reader, type)
                    list.map {
                        WorkoutPlanDay(
                            day = it.day,
                            bodyPart = it.bodyPart,
                            exercises = it.exercises
                        )
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    private data class ExerciseJson(
        val id: Long,
        val name: String,
        val targetMuscle: String,
        val equipment: String,
        val category: String
    )

    private data class WorkoutTemplateJson(
        val day: Int,
        val bodyPart: String,
        val exercises: List<String>
    )
}
