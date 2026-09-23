package com.sarnoetics.matricmass.presentation.ui

// --- BODY FAT AUTOMATIC CALCULATOR ---
fun calculateBodyFat(
    weightKg: Float,
    heightCm: Float,
    waistCm: Float,
    neckCm: Float,
    age: Int,
    sex: String
): Float {
    val isMale = sex.equals("Male", ignoreCase = true)
    return if (waistCm > 0f && neckCm > 0f && waistCm > neckCm && heightCm > 0f) {
        try {
            if (isMale) {
                val density = 1.0324 - 0.19077 * Math.log10((waistCm - neckCm).toDouble()) + 0.15456 * Math.log10(heightCm.toDouble())
                val bf = (495 / density) - 450
                if (bf.isNaN() || bf.isInfinite()) 15f else bf.toFloat().coerceIn(3f, 50f)
            } else {
                val hipCm = waistCm + 5f
                val density = 1.29579 - 0.35004 * Math.log10((waistCm + hipCm - neckCm).toDouble()) + 0.22100 * Math.log10(heightCm.toDouble())
                val bf = (495 / density) - 450
                if (bf.isNaN() || bf.isInfinite()) 22f else bf.toFloat().coerceIn(3f, 50f)
            }
        } catch (_: Exception) {
            calculateBmiBodyFat(weightKg, heightCm, age, isMale)
        }
    } else {
        calculateBmiBodyFat(weightKg, heightCm, age, isMale)
    }
}

private fun calculateBmiBodyFat(weightKg: Float, heightCm: Float, age: Int, isMale: Boolean): Float {
    if (heightCm <= 0f || weightKg <= 0f) return 15f
    val heightM = heightCm / 100f
    val bmi = weightKg / (heightM * heightM)
    val genderFactor = if (isMale) 1 else 0
    val bf = (1.20 * bmi) + (0.23 * age) - (10.8 * genderFactor) - 5.4
    return bf.toFloat().coerceIn(3f, 50f)
}
