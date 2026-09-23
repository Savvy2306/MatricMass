package com.sarnoetics.matricmass.domain.usecase

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {
    private val displayFormat = SimpleDateFormat("d MMM yyyy", Locale.US)

    fun getTodayString(): String {
        return "Today, ${displayFormat.format(Date())}"
    }

    fun getTodayDateOnly(): String {
        return displayFormat.format(Date())
    }

    fun formatDisplayDate(dateStr: String): String {
        val clean = dateStr.replace("Today, ", "").trim()
        return if (clean == getTodayDateOnly()) {
            "Today, $clean"
        } else {
            clean
        }
    }

    fun adjustDate(currentDateStr: String, daysOffset: Int): String {
        val cleanDate = currentDateStr.replace("Today, ", "").trim()
        return try {
            val date = displayFormat.parse(cleanDate) ?: Date()
            val cal = Calendar.getInstance().apply {
                time = date
                add(Calendar.DAY_OF_YEAR, daysOffset)
            }
            val newDateStr = displayFormat.format(cal.time)
            
            if (newDateStr == getTodayDateOnly()) {
                getTodayString()
            } else {
                newDateStr
            }
        } catch (e: Exception) {
            e.printStackTrace()
            getTodayString()
        }
    }
}
