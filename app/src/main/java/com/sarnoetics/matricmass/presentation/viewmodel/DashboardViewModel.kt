package com.sarnoetics.matricmass.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarnoetics.matricmass.domain.repository.FitnessRepository
import com.sarnoetics.matricmass.domain.usecase.DashboardData
import com.sarnoetics.matricmass.domain.usecase.DateUtils
import com.sarnoetics.matricmass.domain.usecase.GetDashboardDataUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel(
    private val getDashboardDataUseCase: GetDashboardDataUseCase,
    private val repository: FitnessRepository
) : ViewModel() {

    private val _selectedFilter = MutableStateFlow("7 Days")
    val selectedFilter: StateFlow<String> = _selectedFilter.asStateFlow()

    val dashboardData: StateFlow<DashboardData?> = _selectedFilter
        .flatMapLatest { filter ->
            getDashboardDataUseCase(filter)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val waterIntakeMl: StateFlow<Int> = repository.getWaterIntake(DateUtils.getTodayDateOnly())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val waterGoalMl: StateFlow<Int> = repository.getWaterGoal()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 3000)

    fun addWater(deltaMl: Int) {
        viewModelScope.launch {
            repository.addWaterIntake(DateUtils.getTodayDateOnly(), deltaMl)
        }
    }

    fun setWaterGoal(goalMl: Int) {
        viewModelScope.launch {
            repository.setWaterGoal(goalMl)
        }
    }

    fun resetWater() {
        viewModelScope.launch {
            repository.resetWaterIntake(DateUtils.getTodayDateOnly())
        }
    }

    fun setFilter(filter: String) {
        _selectedFilter.value = filter
    }
}
