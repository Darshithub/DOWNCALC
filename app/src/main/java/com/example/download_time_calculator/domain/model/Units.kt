package com.example.download_time_calculator.domain.model

import java.math.BigDecimal

enum class UnitSystem(
    val displayName: String,
    val shortLabel: String,
    val description: String
) {
    DECIMAL_SI(
        displayName = "Decimal (SI)",
        shortLabel = "SI • 1,000",
        description = "1 KB = 1,000 bytes (storage & network standard)"
    ),
    BINARY_IEC(
        displayName = "Binary (IEC)",
        shortLabel = "IEC • 1,024",
        description = "1 KiB = 1,024 bytes (OS file sizes); speeds use standard SI base"
    )
}

enum class FileSizeUnit(
    val symbol: String,
    val iecSymbol: String,
    val fullName: String,
    val iecFullName: String,
    val isBit: Boolean,
    val powerIndex: Int
) {
    BIT("b", "b", "Bit", "Bit", true, 0),
    KILOBIT("Kb", "Kb", "Kilobit", "Kilobit", true, 1),
    MEGABIT("Mb", "Mb", "Megabit", "Megabit", true, 2),
    GIGABIT("Gb", "Gb", "Gigabit", "Gigabit", true, 3),
    TERABIT("Tb", "Tb", "Terabit", "Terabit", true, 4),
    BYTE("B", "B", "Byte", "Byte", false, 0),
    KILOBYTE("KB", "KiB", "Kilobyte", "Kibibyte", false, 1),
    MEGABYTE("MB", "MiB", "Megabyte", "Mebibyte", false, 2),
    GIGABYTE("GB", "GiB", "Gigabyte", "Gibibyte", false, 3),
    TERABYTE("TB", "TiB", "Terabyte", "Tebibyte", false, 4),
    PETABYTE("PB", "PiB", "Petabyte", "Pebibyte", false, 5);

    fun displaySymbol(unitSystem: UnitSystem): String {
        return if (unitSystem == UnitSystem.BINARY_IEC) iecSymbol else symbol
    }

    fun displayName(unitSystem: UnitSystem): String {
        return if (unitSystem == UnitSystem.BINARY_IEC) iecFullName else fullName
    }

    fun bitsMultiplier(unitSystem: UnitSystem): BigDecimal {
        if (isBit) {
            return TEN_THOUSAND_BASE.pow(powerIndex)
        }
        val base = if (unitSystem == UnitSystem.BINARY_IEC) BINARY_BASE else TEN_THOUSAND_BASE
        return EIGHT.multiply(base.pow(powerIndex))
    }

    companion object {
        private val EIGHT = BigDecimal(8)
        private val TEN_THOUSAND_BASE = BigDecimal(1000)
        private val BINARY_BASE = BigDecimal(1024)
    }
}

enum class SpeedUnit(
    val symbol: String,
    val fullName: String,
    val isBit: Boolean,
    val powerIndex: Int
) {
    BPS("bps", "Bits per second", true, 0),
    KBPS("Kbps", "Kilobits per second", true, 1),
    MBPS("Mbps", "Megabits per second", true, 2),
    GBPS("Gbps", "Gigabits per second", true, 3),
    BYTES_PER_SEC("B/s", "Bytes per second", false, 0),
    KB_PER_SEC("KB/s", "Kilobytes per second", false, 1),
    MB_PER_SEC("MB/s", "Megabytes per second", false, 2),
    GB_PER_SEC("GB/s", "Gigabytes per second", false, 3);

    fun bpsMultiplier(): BigDecimal {
        val unitFactor = if (isBit) BigDecimal.ONE else EIGHT
        return unitFactor.multiply(DECIMAL_BASE.pow(powerIndex))
    }

    companion object {
        private val EIGHT = BigDecimal(8)
        private val DECIMAL_BASE = BigDecimal(1000)
    }
}

enum class NumberFormatPreference(
    val displayName: String,
    val maxFractionDigits: Int,
    val useGrouping: Boolean
) {
    STANDARD("Standard (1,234.56)", 2, true),
    COMPACT("Compact (1234.56)", 2, false),
    HIGH_PRECISION("High Precision (1,234.5678)", 4, true)
}
