package com.example.download_time_calculator.domain.engine

import com.example.download_time_calculator.domain.model.FileSizeUnit
import com.example.download_time_calculator.domain.model.NumberFormatPreference
import com.example.download_time_calculator.domain.model.UnitSystem
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object NumberFormatter {

    fun formatDecimal(
        value: BigDecimal,
        preference: NumberFormatPreference = NumberFormatPreference.STANDARD,
        overrideMaxDecimals: Int? = null
    ): String {
        val absVal = value.abs()
        val maxDecimals = overrideMaxDecimals ?: when {
            absVal == BigDecimal.ZERO -> 0
            absVal < BigDecimal("0.0001") -> 6
            absVal < BigDecimal("0.01") -> maxOf(preference.maxFractionDigits, 4)
            else -> preference.maxFractionDigits
        }

        val rounded = value.setScale(maxDecimals, RoundingMode.HALF_UP).stripTrailingZeros()
        val normalized = if (rounded.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO else rounded

        // Avoid scientific notation for normal numbers; only use compact scientific for huge values >= 1e15
        if (normalized.abs() >= BigDecimal("1000000000000000")) {
            val sci = DecimalFormat("0.###E0", DecimalFormatSymbols(Locale.US))
            return sci.format(normalized)
        }

        val symbols = DecimalFormatSymbols(Locale.US)
        val pattern = buildString {
            append(if (preference.useGrouping) "#,##0" else "0")
            if (maxDecimals > 0) {
                append(".")
                repeat(maxDecimals) { append("#") }
            }
        }
        val df = DecimalFormat(pattern, symbols)
        df.roundingMode = RoundingMode.HALF_UP
        return df.format(normalized)
    }

    fun formatFileSizeFromBits(
        bits: BigDecimal,
        unitSystem: UnitSystem,
        preference: NumberFormatPreference = NumberFormatPreference.STANDARD
    ): String {
        val byteUnits = listOf(
            FileSizeUnit.PETABYTE,
            FileSizeUnit.TERABYTE,
            FileSizeUnit.GIGABYTE,
            FileSizeUnit.MEGABYTE,
            FileSizeUnit.KILOBYTE,
            FileSizeUnit.BYTE
        )
        for (unit in byteUnits) {
            val multiplier = unit.bitsMultiplier(unitSystem)
            if (bits >= multiplier || unit == FileSizeUnit.BYTE) {
                val converted = bits.divide(multiplier, MathContext.DECIMAL128)
                return "${formatDecimal(converted, preference)} ${unit.displaySymbol(unitSystem)}"
            }
        }
        return "${formatDecimal(bits, preference)} b"
    }
}
