package com.sarnoetics.matricmass.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarnoetics.matricmass.domain.repository.FitnessRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class SettingsViewModel(
    private val repository: FitnessRepository
) : ViewModel() {

    private val _isDarkMode = MutableStateFlow(true)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _weightUnit = MutableStateFlow("kg")
    val weightUnit: StateFlow<String> = _weightUnit.asStateFlow()

    private val _backupMessage = MutableStateFlow<String?>(null)
    val backupMessage: StateFlow<String?> = _backupMessage.asStateFlow()

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun toggleWeightUnit() {
        _weightUnit.value = if (_weightUnit.value == "kg") "lb" else "kg"
    }

    fun backupData() {
        viewModelScope.launch {
            val file = repository.backupData()
            if (file != null) {
                _backupMessage.value = "Backup created successfully at: ${file.name}"
            } else {
                _backupMessage.value = "Backup creation failed"
            }
        }
    }

    fun restoreData(context: Context) {
        viewModelScope.launch {
            val backupFile = File(context.getExternalFilesDir(null), "backup_metric_mass.db")
            if (backupFile.exists()) {
                val success = repository.restoreData(backupFile)
                if (success) {
                    _backupMessage.value = "Data restored successfully!"
                } else {
                    _backupMessage.value = "Restore failed"
                }
            } else {
                _backupMessage.value = "No backup file found to restore!"
            }
        }
    }

    fun reloadExerciseLibrary() {
        viewModelScope.launch {
            repository.reloadExerciseLibrary()
            _backupMessage.value = "Exercise Library reloaded from assets"
        }
    }

    suspend fun getCsvExportContent(): String {
        return repository.exportWorkoutSessionsAsCsv()
    }

    suspend fun getJsonBackupContent(): String {
        return repository.exportCompleteDataAsJson()
    }

    suspend fun importJsonBackup(jsonStr: String): Boolean {
        return repository.importCompleteDataFromJson(jsonStr)
    }

    fun clearBackupMessage() {
        _backupMessage.value = null
    }
}
