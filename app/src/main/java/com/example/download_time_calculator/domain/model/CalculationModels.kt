package com.example.download_time_calculator.domain.model

import java.math.BigDecimal
import java.math.BigInteger

data class DurationBreakdown(
    val totalSecondsExact: BigDecimal,
    val roundedTotalSeconds: BigInteger,
    val hours: BigInteger,
    val minutes: Int,
    val seconds: Int,
    val isSubSecond: Boolean
) {
    fun toClockString(): String {
        if (isSubSecond) return "00:00:00"
        val hStr = hours.toString().padStart(2, '0')
        val mStr = minutes.toString().padStart(2, '0')
        val sStr = seconds.toString().padStart(2, '0')
        return "$hStr:$mStr:$sStr"
    }

    fun toReadableSentence(): String {
        if (totalSecondsExact.compareTo(BigDecimal.ZERO) == 0) {
            return "0 seconds"
        }
        if (isSubSecond) {
            return "< 1 second"
        }
        val parts = mutableListOf<String>()
        if (hours > BigInteger.ZERO) {
            parts += "$hours ${if (hours == BigInteger.ONE) "hour" else "hours"}"
        }
        if (minutes > 0 || hours > BigInteger.ZERO) {
            if (minutes > 0 || seconds > 0 || hours > BigInteger.ZERO) {
                if (hours > BigInteger.ZERO && minutes == 0 && seconds == 0) {
                    parts += "0 minutes"
                } else if (minutes > 0) {
                    parts += "$minutes ${if (minutes == 1) "minute" else "minutes"}"
                }
            }
        }
        if (seconds > 0 || parts.isEmpty()) {
            parts += "$seconds ${if (seconds == 1) "second" else "seconds"}"
        }
        return parts.joinToString(", ")
    }
}

data class DownloadTimeResult(
    val fileSizeBits: BigDecimal,
    val fileSizeLabel: String,
    val rawSpeedBps: BigDecimal,
    val effectiveSpeedBps: BigDecimal,
    val speedLabel: String,
    val efficiencyPercent: Int,
    val duration: DurationBreakdown,
    val totalMinutes: BigDecimal,
    val totalHours: BigDecimal,
    val equivalentMbps: BigDecimal,
    val equivalentMBps: BigDecimal,
    val effectiveMbps: BigDecimal,
    val effectiveMBps: BigDecimal
)

data class SpeedRangeEntry(
    val label: String,
    val speedBps: BigDecimal,
    val speedMbps: BigDecimal,
    val speedMBps: BigDecimal,
    val duration: DurationBreakdown
)

data class SpeedRangeResult(
    val slowest: SpeedRangeEntry?,
    val average: SpeedRangeEntry?,
    val fastest: SpeedRangeEntry?,
    val summaryRangeText: String
)

data class SpeedConversionItem(
    val unit: SpeedUnit,
    val value: BigDecimal,
    val isHighlighted: Boolean = false
)

data class SpeedFinderResult(
    val requiredBps: BigDecimal,
    val totalSeconds: BigDecimal,
    val allConversions: List<SpeedConversionItem>,
    val primaryBitConversion: SpeedConversionItem,
    val primaryByteConversion: SpeedConversionItem
)

data class CapacityResult(
    val totalBits: BigDecimal,
    val unitSystem: UnitSystem,
    val effectiveSpeedBps: BigDecimal,
    val duration: DurationBreakdown,
    val inKilobytes: BigDecimal,
    val inMegabytes: BigDecimal,
    val inGigabytes: BigDecimal,
    val inTerabytes: BigDecimal
)

enum class BatchMode(val displayName: String, val description: String) {
    SEQUENTIAL(
        displayName = "Sequential",
        description = "Files download one after another using 100% of available bandwidth per file."
    ),
    PARALLEL_EQUAL(
        displayName = "Parallel (Equal Split)",
        description = "All files download simultaneously. Available bandwidth is divided equally across active downloads; as faster files finish, remaining files assume equal shares."
    )
}

data class BatchFileEntry(
    val id: String,
    val name: String,
    val sizeInput: String,
    val unit: FileSizeUnit
)

data class BatchFileResult(
    val entry: BatchFileEntry,
    val sizeBits: BigDecimal,
    val allocatedSpeedBps: BigDecimal,
    val duration: DurationBreakdown
)

data class BatchDownloadResult(
    val mode: BatchMode,
    val fileResults: List<BatchFileResult>,
    val totalSizeBits: BigDecimal,
    val totalDuration: DurationBreakdown,
    val averageSpeedMbps: BigDecimal,
    val averageSpeedMBps: BigDecimal,
    val assumptionNote: String
)

enum class FluctuationProfile(
    val displayName: String,
    val description: String,
    val jitterRatio: Double
) {
    STABLE("Stable Connection", "±5% minor variance", 0.05),
    SLIGHT("Slight Fluctuation", "±15% light variance", 0.15),
    MODERATE("Moderate Fluctuation", "±30% variable throughput", 0.30),
    HIGH("High Fluctuation", "±50% unstable connection", 0.50)
}

data class FluctuationStep(
    val stepIndex: Int,
    val elapsedSeconds: BigDecimal,
    val progressFraction: Float,
    val instantSpeedMbps: BigDecimal
)

data class FluctuationSimulationResult(
    val profile: FluctuationProfile,
    val seed: Long,
    val basicEstimatedDuration: DurationBreakdown,
    val simulatedDuration: DurationBreakdown,
    val averageSimulatedSpeedMbps: BigDecimal,
    val averageSimulatedSpeedMBps: BigDecimal,
    val minObservedMbps: BigDecimal,
    val maxObservedMbps: BigDecimal,
    val steps: List<FluctuationStep>
)

data class PauseResumeResult(
    val originalSizeBits: BigDecimal,
    val downloadedSizeBits: BigDecimal,
    val remainingSizeBits: BigDecimal,
    val completionPercent: BigDecimal,
    val remainingDuration: DurationBreakdown,
    val speedMbps: BigDecimal,
    val speedMBps: BigDecimal
)

data class ComparisonRow(
    val id: String,
    val speedValue: BigDecimal,
    val speedUnit: SpeedUnit,
    val speedMbps: BigDecimal,
    val speedMBps: BigDecimal,
    val duration: DurationBreakdown,
    val relativeRatioToSlowest: Float
)

enum class CalculationMode(val displayName: String) {
    DOWNLOAD_TIME("Download Time"),
    SPEED_RANGE("Min / Avg / Max"),
    SPEED_FINDER("Speed Finder"),
    TIME_FINDER("Capacity Finder"),
    BATCH("Batch Download"),
    SIMULATOR("Speed Simulator"),
    CONVERTER("Speed Converter"),
    PAUSE_RESUME("Pause & Resume"),
    DEADLINE("Deadline Speed"),
    COMPARISON("Speed Comparison")
}

data class HistoryEntry(
    val id: String,
    val timestampMillis: Long,
    val mode: CalculationMode,
    val fileSizeSummary: String,
    val speedSummary: String,
    val durationSummary: String,
    val reuseFileSizeInput: String = "",
    val reuseFileSizeUnit: FileSizeUnit = FileSizeUnit.GIGABYTE,
    val reuseSpeedInput: String = "",
    val reuseSpeedUnit: SpeedUnit = SpeedUnit.MBPS,
    val reuseUnitSystem: UnitSystem = UnitSystem.DECIMAL_SI,
    val reuseEfficiency: Int = 100
)

data class SpeedPreset(
    val id: String,
    val value: String,
    val unit: SpeedUnit,
    val isCustom: Boolean = false
) {
    val label: String get() = "$value ${unit.symbol}"
}

data class FileSizePreset(
    val id: String,
    val value: String,
    val unit: FileSizeUnit,
    val isCustom: Boolean = false
) {
    fun label(unitSystem: UnitSystem): String = "$value ${unit.displaySymbol(unitSystem)}"
}
