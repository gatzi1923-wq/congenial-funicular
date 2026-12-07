package com.nutrilearn.app.ui.components

import com.nutrilearn.app.domain.model.NutrientType
import java.util.Locale
import kotlin.math.roundToInt

object NutrientFormatters {
    fun formatNumber(value: Double): String = when {
        value >= 100.0 -> value.roundToInt().toString()
        value >= 10.0 -> String.format(Locale.US, "%.1f", value)
        value >= 1.0 -> String.format(Locale.US, "%.1f", value)
        value > 0.0 -> String.format(Locale.US, "%.2f", value)
        else -> "0"
    }

    fun formatNutrientAmount(value: Double, type: NutrientType): String =
        "${formatNumber(value)} ${type.unit.symbol}"
}
