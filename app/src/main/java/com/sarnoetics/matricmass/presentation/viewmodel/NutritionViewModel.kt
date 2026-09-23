package com.sarnoetics.matricmass.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarnoetics.matricmass.domain.model.NutritionEntry
import com.sarnoetics.matricmass.domain.repository.FitnessRepository
import com.sarnoetics.matricmass.domain.usecase.DateUtils
import com.sarnoetics.matricmass.domain.usecase.GetNutritionStatsUseCase
import com.sarnoetics.matricmass.domain.usecase.NutritionStats
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class NutritionViewModel(
    private val getNutritionStatsUseCase: GetNutritionStatsUseCase,
    private val repository: FitnessRepository
) : ViewModel() {

    private val _todayDate = MutableStateFlow(DateUtils.getTodayString())
    val todayDate: StateFlow<String> = _todayDate.asStateFlow()

    val nutritionStats: StateFlow<NutritionStats?> = _todayDate
        .flatMapLatest { date ->
            getNutritionStatsUseCase(date)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun addFood(name: String, calories: Int, protein: Int, carbs: Int, fat: Int) {
        viewModelScope.launch {
            repository.insertNutritionEntry(
                NutritionEntry(
                    date = _todayDate.value,
                    foodName = name,
                    calories = calories,
                    protein = protein,
                    carbs = carbs,
                    fat = fat
                )
            )
        }
    }

    fun deleteFood(id: Long) {
        viewModelScope.launch {
            repository.deleteNutritionEntry(id)
        }
    }

    fun adjustDate(daysOffset: Int) {
        _todayDate.value = DateUtils.adjustDate(_todayDate.value, daysOffset)
    }
}
