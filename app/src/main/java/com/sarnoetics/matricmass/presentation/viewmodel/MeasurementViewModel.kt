package com.sarnoetics.matricmass.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarnoetics.matricmass.domain.model.BodyMeasurement
import com.sarnoetics.matricmass.domain.repository.FitnessRepository
import com.sarnoetics.matricmass.domain.usecase.DateUtils
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MeasurementViewModel(
    private val repository: FitnessRepository
) : ViewModel() {

    val measurements: StateFlow<List<BodyMeasurement>> = repository.getBodyMeasurements()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addMeasurement(
        weight: Float,
        waist: Float,
        biceps: Float,
        bodyFat: Float,
        chest: Float,
        neck: Float,
        height: Float,
        age: Int,
        sex: String
    ) {
        viewModelScope.launch {
            repository.insertBodyMeasurement(
                BodyMeasurement(
                    date = DateUtils.getTodayString(),
                    weight = weight,
                    waist = waist,
                    biceps = biceps,
                    bodyFat = bodyFat,
                    chest = chest,
                    neck = neck,
                    height = height,
                    age = age,
                    sex = sex
                )
            )
        }
    }

    fun deleteMeasurement(id: Long) {
        viewModelScope.launch {
            repository.deleteBodyMeasurement(id)
        }
    }
}
