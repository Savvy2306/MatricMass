package com.sarnoetics.matricmass.presentation.ui

import android.content.Context
import android.media.ToneGenerator
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object RestTimerManager {
    private val _remainingSeconds = MutableStateFlow(0)
    val remainingSeconds: StateFlow<Int> = _remainingSeconds.asStateFlow()

    private val _totalDuration = MutableStateFlow(60)
    val totalDuration: StateFlow<Int> = _totalDuration.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private var timerJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    fun startTimer(durationSeconds: Int, context: Context? = null) {
        timerJob?.cancel()
        _totalDuration.value = durationSeconds
        _remainingSeconds.value = durationSeconds
        _isRunning.value = true

        timerJob = scope.launch {
            while (_remainingSeconds.value > 0) {
                delay(1000)
                _remainingSeconds.value -= 1
            }
            _isRunning.value = false
            context?.let { triggerAlert(it) }
        }
    }

    fun addTime(seconds: Int) {
        if (_isRunning.value) {
            _remainingSeconds.value = (_remainingSeconds.value + seconds).coerceAtLeast(0)
            _totalDuration.value = (_totalDuration.value + seconds).coerceAtLeast(_remainingSeconds.value)
        }
    }

    fun stopTimer() {
        timerJob?.cancel()
        _remainingSeconds.value = 0
        _isRunning.value = false
    }

    private fun triggerAlert(context: Context) {
        try {
            // Play audio beep
            val toneG = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 90)
            toneG.startTone(ToneGenerator.TONE_PROP_BEEP, 400)
        } catch (_: Exception) {}

        try {
            // Haptic vibration
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator?.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0, 200, 100, 250), -1)
                )
            } else {
                @Suppress("DEPRECATION")
                val v = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 200, 100, 250), -1))
                } else {
                    @Suppress("DEPRECATION")
                    v?.vibrate(longArrayOf(0, 200, 100, 250), -1)
                }
            }
        } catch (_: Exception) {}
    }
}
