package com.example.metricmass.domain.usecase

import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

object StreakCalculator {

    private val dateFormat = SimpleDateFormat("d MMM yyyy", Locale.US)

    // Base today date fixed to 23 Apr 2025 matching the premium images
    private val fixedToday: Date by lazy {
        Calendar.getInstance().apply {
            set(2025, Calendar.APRIL, 23, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.time
    }

    /**
     * Parse date string into a Date object.
     * Handles "Today, 23 Apr 2025" and other standard formats like "23 Apr 2025".
     */
    fun parseDate(dateStr: String): Date {
        val cleanStr = dateStr.replace("Today, ", "").trim()
        return try {
            dateFormat.parse(cleanStr) ?: fixedToday
        } catch (e: Exception) {
            fixedToday
        }
    }

    /**
     * Calculates the streak of logged dates.
     * Rule: In any rolling 7-day period, if the user performs the action on at least 6 days,
     * the gap day (rest day) is counted as part of the streak. If they perform < 6 days, the streak is broken.
     */
    fun calculateStreak(loggedDateStrings: List<String>): Int {
        if (loggedDateStrings.isEmpty()) return 0

        // Parse unique dates sorted descending (newest first)
        val activeDates = loggedDateStrings
            .map { parseDate(it) }
            .map { stripTime(it) }
            .distinct()
            .sortedDescending()

        if (activeDates.isEmpty()) return 0

        // Let's build a set of absolute epoch days for O(1) lookup
        val activeEpochDays = activeDates.map { TimeUnit.MILLISECONDS.toDays(it.time) }.toSet()

        // Today's epoch day
        val todayEpoch = TimeUnit.MILLISECONDS.toDays(stripTime(fixedToday).time)

        var streak = 0
        var currentDay = todayEpoch

        // We traverse backward from today.
        // For each day, we verify if the streak is alive.
        // The streak is alive if in the 7-day period [currentDay - 6, currentDay] there are at least 6 active days.
        // If it is alive, we increment our streak and move back.
        // Otherwise, the streak breaks.
        while (true) {
            var activeCountInWindow = 0
            for (offset in 0..6) {
                if (activeEpochDays.contains(currentDay - offset)) {
                    activeCountInWindow++
                }
            }

            // If they did at least 6 days in this 7-day window, the day is active & we continue the streak
            if (activeCountInWindow >= 6) {
                // Count the current day if it's logged, or if it's a valid gap day
                streak++
                currentDay--
            } else {
                // Check if they at least logged today or yesterday to start a streak.
                // If the loop hasn't run yet, let's check standard consecutive day streak as fallback.
                if (streak == 0) {
                    // Fallback to simple consecutive day tracking
                    var consecutive = 0
                    var checkDay = todayEpoch
                    // Allow 1 day gap (e.g. rest day yesterday)
                    if (!activeEpochDays.contains(checkDay) && activeEpochDays.contains(checkDay - 1)) {
                        checkDay--
                    }
                    while (activeEpochDays.contains(checkDay)) {
                        consecutive++
                        checkDay--
                    }
                    return consecutive
                }
                break
            }
        }

        return streak
    }

    private fun stripTime(date: Date): Date {
        val cal = Calendar.getInstance()
        cal.time = date
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.time
    }
}
