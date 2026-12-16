package com.example.download_time_calculator.domain.engine

import com.example.download_time_calculator.domain.model.BatchDownloadResult
import com.example.download_time_calculator.domain.model.BatchFileEntry
import com.example.download_time_calculator.domain.model.BatchFileResult
import com.example.download_time_calculator.domain.model.BatchMode
import com.example.download_time_calculator.domain.model.CapacityResult
import com.example.download_time_calculator.domain.model.ComparisonRow
import com.example.download_time_calculator.domain.model.DownloadTimeResult
import com.example.download_time_calculator.domain.model.DurationBreakdown
import com.example.download_time_calculator.domain.model.FileSizeUnit
import com.example.download_time_calculator.domain.model.FluctuationProfile
import com.example.download_time_calculator.domain.model.FluctuationSimulationResult
import com.example.download_time_calculator.domain.model.FluctuationStep
import com.example.download_time_calculator.domain.model.NumberFormatPreference
import com.example.download_time_calculator.domain.model.PauseResumeResult
import com.example.download_time_calculator.domain.model.SpeedConversionItem
import com.example.download_time_calculator.domain.model.SpeedFinderResult
import com.example.download_time_calculator.domain.model.SpeedRangeEntry
import com.example.download_time_calculator.domain.model.SpeedRangeResult
import com.example.download_time_calculator.domain.model.SpeedUnit
import com.example.download_time_calculator.domain.model.UnitSystem
import java.math.BigDecimal
import java.math.BigInteger
import java.math.MathContext
import java.math.RoundingMode
import kotlin.random.Random

object DownloadCalculatorEngine {

    private val MC = MathContext.DECIMAL128
    private val SIXTY = BigDecimal(60)
    private val THREE_SIXTY_ZERO = BigDecimal(3600)
    private val HUNDRED = BigDecimal(100)
    private val HALF = BigDecimal("0.5")

    fun parsePositiveDecimal(input: String): BigDecimal? {
        val parsed = parseDecimal(input) ?: return null
        return if (parsed > BigDecimal.ZERO) parsed else null
    }

    fun parseNonNegativeDecimal(input: String): BigDecimal? {
        val parsed = parseDecimal(input) ?: return null
        return if (parsed >= BigDecimal.ZERO) parsed else null
    }

    fun parseDecimal(input: String): BigDecimal? {
        val cleaned = input.trim().replace(",", "")
        if (cleaned.isEmpty()) return null
        return try {
            BigDecimal(cleaned)
        } catch (_: NumberFormatException) {
            null
        }
    }

    fun toBits(value: BigDecimal, unit: FileSizeUnit, unitSystem: UnitSystem): BigDecimal {
        return value.multiply(unit.bitsMultiplier(unitSystem), MC)
    }

    fun fromBits(bits: BigDecimal, unit: FileSizeUnit, unitSystem: UnitSystem): BigDecimal {
        return bits.divide(unit.bitsMultiplier(unitSystem), MC)
    }

    fun toBps(value: BigDecimal, unit: SpeedUnit): BigDecimal {
        return value.multiply(unit.bpsMultiplier(), MC)
    }

    fun fromBps(bps: BigDecimal, unit: SpeedUnit): BigDecimal {
        return bps.divide(unit.bpsMultiplier(), MC)
    }

    fun formatDuration(totalSeconds: BigDecimal): DurationBreakdown {
        if (totalSeconds <= BigDecimal.ZERO) {
            return DurationBreakdown(
                totalSecondsExact = BigDecimal.ZERO,
                roundedTotalSeconds = BigInteger.ZERO,
                hours = BigInteger.ZERO,
                minutes = 0,
                seconds = 0,
                isSubSecond = false
            )
        }
        if (totalSeconds < HALF) {
            return DurationBreakdown(
                totalSecondsExact = totalSeconds,
                roundedTotalSeconds = BigInteger.ZERO,
                hours = BigInteger.ZERO,
                minutes = 0,
                seconds = 0,
                isSubSecond = true
            )
        }

        // Rounding totalSeconds consistently first naturally handles carry-over (e.g., 59m 59.8s -> 3600s -> 1h 0m 0s)
        val roundedTotal = totalSeconds.setScale(0, RoundingMode.HALF_UP).toBigInteger()
        val big3600 = BigInteger.valueOf(3600)
        val big60 = BigInteger.valueOf(60)
        val hours = roundedTotal.divide(big3600)
        val remainderAfterHours = roundedTotal.remainder(big3600)
        val minutes = remainderAfterHours.divide(big60).toInt()
        val seconds = remainderAfterHours.remainder(big60).toInt()

        return DurationBreakdown(
            totalSecondsExact = totalSeconds,
            roundedTotalSeconds = roundedTotal,
            hours = hours,
            minutes = minutes,
            seconds = seconds,
            isSubSecond = false
        )
    }

    fun calculateDownloadTime(
        fileSize: BigDecimal,
        fileSizeUnit: FileSizeUnit,
        speed: BigDecimal,
        speedUnit: SpeedUnit,
        unitSystem: UnitSystem,
        efficiencyPercent: Int = 100,
        numberFormat: NumberFormatPreference = NumberFormatPreference.STANDARD
    ): DownloadTimeResult {
        require(fileSize > BigDecimal.ZERO) { "File size must be positive." }
        require(speed > BigDecimal.ZERO) { "Speed must be positive." }
        val clampedEff = efficiencyPercent.coerceIn(1, 100)

        val fileSizeBits = toBits(fileSize, fileSizeUnit, unitSystem)
        val rawBps = toBps(speed, speedUnit)
        val effectiveBps = rawBps
            .multiply(BigDecimal(clampedEff), MC)
            .divide(HUNDRED, MC)

        val totalSeconds = fileSizeBits.divide(effectiveBps, MC)
        val duration = formatDuration(totalSeconds)
        val totalMinutes = totalSeconds.divide(SIXTY, MC)
        val totalHours = totalSeconds.divide(THREE_SIXTY_ZERO, MC)

        return DownloadTimeResult(
            fileSizeBits = fileSizeBits,
            fileSizeLabel = "${NumberFormatter.formatDecimal(fileSize, numberFormat)} ${fileSizeUnit.displaySymbol(unitSystem)}",
            rawSpeedBps = rawBps,
            effectiveSpeedBps = effectiveBps,
            speedLabel = "${NumberFormatter.formatDecimal(speed, numberFormat)} ${speedUnit.symbol}",
            efficiencyPercent = clampedEff,
            duration = duration,
            totalMinutes = totalMinutes,
            totalHours = totalHours,
            equivalentMbps = fromBps(rawBps, SpeedUnit.MBPS),
            equivalentMBps = fromBps(rawBps, SpeedUnit.MB_PER_SEC),
            effectiveMbps = fromBps(effectiveBps, SpeedUnit.MBPS),
            effectiveMBps = fromBps(effectiveBps, SpeedUnit.MB_PER_SEC)
        )
    }

    fun calculateSpeedRange(
        fileSize: BigDecimal,
        fileSizeUnit: FileSizeUnit,
        minSpeed: BigDecimal?,
        minSpeedUnit: SpeedUnit,
        maxSpeed: BigDecimal?,
        maxSpeedUnit: SpeedUnit,
        unitSystem: UnitSystem,
        efficiencyPercent: Int = 100
    ): Result<SpeedRangeResult> {
        if (fileSize <= BigDecimal.ZERO) {
            return Result.failure(IllegalArgumentException("Enter a file size greater than 0."))
        }
        if (minSpeed == null && maxSpeed == null) {
            return Result.failure(IllegalArgumentException("Enter at least a minimum or maximum speed."))
        }
        if (minSpeed != null && minSpeed <= BigDecimal.ZERO) {
            return Result.failure(IllegalArgumentException("Minimum speed must be greater than 0."))
        }
        if (maxSpeed != null && maxSpeed <= BigDecimal.ZERO) {
            return Result.failure(IllegalArgumentException("Maximum speed must be greater than 0."))
        }

        val clampedEff = efficiencyPercent.coerceIn(1, 100)
        val effFactor = BigDecimal(clampedEff).divide(HUNDRED, MC)
        val fileSizeBits = toBits(fileSize, fileSizeUnit, unitSystem)

        val minRawBps = minSpeed?.let { toBps(it, minSpeedUnit) }
        val maxRawBps = maxSpeed?.let { toBps(it, maxSpeedUnit) }

        if (minRawBps != null && maxRawBps != null && minRawBps > maxRawBps) {
            return Result.failure(
                IllegalArgumentException("Minimum speed cannot exceed maximum speed.")
            )
        }

        fun buildEntry(label: String, rawBps: BigDecimal): SpeedRangeEntry {
            val effBps = rawBps.multiply(effFactor, MC)
            val secs = fileSizeBits.divide(effBps, MC)
            return SpeedRangeEntry(
                label = label,
                speedBps = rawBps,
                speedMbps = fromBps(rawBps, SpeedUnit.MBPS),
                speedMBps = fromBps(rawBps, SpeedUnit.MB_PER_SEC),
                duration = formatDuration(secs)
            )
        }

        val slowest = minRawBps?.let { buildEntry("Slowest Connection", it) }
        val fastest = maxRawBps?.let { buildEntry("Fastest Connection", it) }
        val average = if (minRawBps != null && maxRawBps != null) {
            val avgBps = minRawBps.add(maxRawBps, MC).divide(BigDecimal(2), MC)
            buildEntry("Average Connection", avgBps)
        } else {
            null
        }

        val summaryText = when {
            slowest != null && fastest != null -> {
                "Your download could take approximately ${fastest.duration.toReadableSentence()} to ${slowest.duration.toReadableSentence()}."
            }
            slowest != null -> {
                "At minimum speed, your download will take approximately ${slowest.duration.toReadableSentence()}."
            }
            fastest != null -> {
                "At maximum speed, your download will take approximately ${fastest.duration.toReadableSentence()}."
            }
            else -> ""
        }

        return Result.success(
            SpeedRangeResult(
                slowest = slowest,
                average = average,
                fastest = fastest,
                summaryRangeText = summaryText
            )
        )
    }

    fun calculateRequiredSpeed(
        fileSize: BigDecimal,
        fileSizeUnit: FileSizeUnit,
        hours: BigDecimal,
        minutes: BigDecimal,
        seconds: BigDecimal,
        unitSystem: UnitSystem
    ): Result<SpeedFinderResult> {
        if (fileSize <= BigDecimal.ZERO) {
            return Result.failure(IllegalArgumentException("File size must be greater than 0."))
        }
        val totalSeconds = hours.multiply(THREE_SIXTY_ZERO, MC)
            .add(minutes.multiply(SIXTY, MC), MC)
            .add(seconds, MC)
        if (totalSeconds <= BigDecimal.ZERO) {
            return Result.failure(IllegalArgumentException("Download duration must be greater than 0."))
        }

        val fileSizeBits = toBits(fileSize, fileSizeUnit, unitSystem)
        val requiredBps = fileSizeBits.divide(totalSeconds, MC)

        val bitUnit = pickBestSpeedUnit(requiredBps, isBit = true)
        val byteUnit = pickBestSpeedUnit(requiredBps, isBit = false)

        val conversions = SpeedUnit.entries.map { unit ->
            SpeedConversionItem(
                unit = unit,
                value = fromBps(requiredBps, unit),
                isHighlighted = (unit == bitUnit || unit == byteUnit)
            )
        }

        return Result.success(
            SpeedFinderResult(
                requiredBps = requiredBps,
                totalSeconds = totalSeconds,
                allConversions = conversions,
                primaryBitConversion = conversions.first { it.unit == bitUnit },
                primaryByteConversion = conversions.first { it.unit == byteUnit }
            )
        )
    }

    fun pickBestSpeedUnit(bps: BigDecimal, isBit: Boolean): SpeedUnit {
        val candidates = SpeedUnit.entries.filter { it.isBit == isBit }.sortedByDescending { it.powerIndex }
        for (unit in candidates) {
            val converted = fromBps(bps, unit)
            if (converted >= BigDecimal.ONE) return unit
        }
        return candidates.last()
    }

    fun calculateDownloadableCapacity(
        speed: BigDecimal,
        speedUnit: SpeedUnit,
        hours: BigDecimal,
        minutes: BigDecimal,
        seconds: BigDecimal,
        unitSystem: UnitSystem,
        efficiencyPercent: Int = 100
    ): Result<CapacityResult> {
        if (speed <= BigDecimal.ZERO) {
            return Result.failure(IllegalArgumentException("Internet speed must be greater than 0."))
        }
        val totalSeconds = hours.multiply(THREE_SIXTY_ZERO, MC)
            .add(minutes.multiply(SIXTY, MC), MC)
            .add(seconds, MC)
        if (totalSeconds <= BigDecimal.ZERO) {
            return Result.failure(IllegalArgumentException("Available time must be greater than 0."))
        }

        val clampedEff = efficiencyPercent.coerceIn(1, 100)
        val rawBps = toBps(speed, speedUnit)
        val effectiveBps = rawBps.multiply(BigDecimal(clampedEff), MC).divide(HUNDRED, MC)
        val totalBits = effectiveBps.multiply(totalSeconds, MC)

        return Result.success(
            CapacityResult(
                totalBits = totalBits,
                unitSystem = unitSystem,
                effectiveSpeedBps = effectiveBps,
                duration = formatDuration(totalSeconds),
                inKilobytes = fromBits(totalBits, FileSizeUnit.KILOBYTE, unitSystem),
                inMegabytes = fromBits(totalBits, FileSizeUnit.MEGABYTE, unitSystem),
                inGigabytes = fromBits(totalBits, FileSizeUnit.GIGABYTE, unitSystem),
                inTerabytes = fromBits(totalBits, FileSizeUnit.TERABYTE, unitSystem)
            )
        )
    }

    fun calculateBatchDownload(
        entries: List<BatchFileEntry>,
        speed: BigDecimal,
        speedUnit: SpeedUnit,
        unitSystem: UnitSystem,
        mode: BatchMode,
        efficiencyPercent: Int = 100
    ): Result<BatchDownloadResult> {
        if (entries.isEmpty()) {
            return Result.failure(IllegalArgumentException("Add at least one file to calculate."))
        }
        if (speed <= BigDecimal.ZERO) {
            return Result.failure(IllegalArgumentException("Download speed must be greater than 0."))
        }

        val parsedEntries = mutableListOf<Pair<BatchFileEntry, BigDecimal>>()
        for (entry in entries) {
            val sizeVal = parsePositiveDecimal(entry.sizeInput)
                ?: return Result.failure(
                    IllegalArgumentException("Invalid file size for \"${entry.name.ifBlank { "File" }}\".")
                )
            parsedEntries += entry to toBits(sizeVal, entry.unit, unitSystem)
        }

        val clampedEff = efficiencyPercent.coerceIn(1, 100)
        val rawBps = toBps(speed, speedUnit)
        val effectiveTotalBps = rawBps.multiply(BigDecimal(clampedEff), MC).divide(HUNDRED, MC)

        val totalSizeBits = parsedEntries.fold(BigDecimal.ZERO) { acc, pair -> acc.add(pair.second, MC) }

        return when (mode) {
            BatchMode.SEQUENTIAL -> {
                val fileResults = parsedEntries.map { (entry, bits) ->
                    val secs = bits.divide(effectiveTotalBps, MC)
                    BatchFileResult(
                        entry = entry,
                        sizeBits = bits,
                        allocatedSpeedBps = effectiveTotalBps,
                        duration = formatDuration(secs)
                    )
                }
                val totalSeconds = totalSizeBits.divide(effectiveTotalBps, MC)
                Result.success(
                    BatchDownloadResult(
                        mode = mode,
                        fileResults = fileResults,
                        totalSizeBits = totalSizeBits,
                        totalDuration = formatDuration(totalSeconds),
                        averageSpeedMbps = fromBps(effectiveTotalBps, SpeedUnit.MBPS),
                        averageSpeedMBps = fromBps(effectiveTotalBps, SpeedUnit.MB_PER_SEC),
                        assumptionNote = "Sequential queue: 100% of effective bandwidth (${NumberFormatter.formatDecimal(fromBps(effectiveTotalBps, SpeedUnit.MBPS))} Mbps) is dedicated to one file at a time."
                    )
                )
            }

            BatchMode.PARALLEL_EQUAL -> {
                // Simulate concurrent downloads where equal bandwidth is dynamically redistributed as smaller files finish.
                // Total combined data divided by total effective speed yields the exact total completion time when
                // bandwidth remains saturated across remaining files.
                val count = BigDecimal(parsedEntries.size)
                val initialShareBps = effectiveTotalBps.divide(count, MC)

                // Exact finish time per file under water-filling equal-split progression:
                val sortedIndices = parsedEntries.indices.sortedBy { parsedEntries[it].second }
                val finishSecondsByIndex = Array(parsedEntries.size) { BigDecimal.ZERO }
                val remainingBitsList = parsedEntries.map { it.second }.toMutableList()
                var elapsed = BigDecimal.ZERO
                var activeCount = parsedEntries.size

                for (idx in sortedIndices) {
                    val bitsNeededForNext = remainingBitsList[idx]
                    if (bitsNeededForNext > BigDecimal.ZERO && activeCount > 0) {
                        val perFileRate = effectiveTotalBps.divide(BigDecimal(activeCount), MC)
                        val deltaT = bitsNeededForNext.divide(perFileRate, MC)
                        elapsed = elapsed.add(deltaT, MC)
                        val downloadedInDelta = perFileRate.multiply(deltaT, MC)
                        for (j in remainingBitsList.indices) {
                            if (remainingBitsList[j] > BigDecimal.ZERO) {
                                remainingBitsList[j] = (remainingBitsList[j].subtract(downloadedInDelta, MC))
                                    .max(BigDecimal.ZERO)
                            }
                        }
                    }
                    finishSecondsByIndex[idx] = elapsed
                    remainingBitsList[idx] = BigDecimal.ZERO
                    activeCount = remainingBitsList.count { it > BigDecimal.ZERO }
                }

                val fileResults = parsedEntries.mapIndexed { index, (entry, bits) ->
                    val secs = finishSecondsByIndex[index]
                    val avgAllocatedBps = if (secs > BigDecimal.ZERO) bits.divide(secs, MC) else initialShareBps
                    BatchFileResult(
                        entry = entry,
                        sizeBits = bits,
                        allocatedSpeedBps = avgAllocatedBps,
                        duration = formatDuration(secs)
                    )
                }

                val totalSeconds = totalSizeBits.divide(effectiveTotalBps, MC)
                Result.success(
                    BatchDownloadResult(
                        mode = mode,
                        fileResults = fileResults,
                        totalSizeBits = totalSizeBits,
                        totalDuration = formatDuration(totalSeconds),
                        averageSpeedMbps = fromBps(effectiveTotalBps, SpeedUnit.MBPS),
                        averageSpeedMBps = fromBps(effectiveTotalBps, SpeedUnit.MB_PER_SEC),
                        assumptionNote = "Parallel equal split: ${parsedEntries.size} concurrent files start at ${NumberFormatter.formatDecimal(fromBps(initialShareBps, SpeedUnit.MBPS))} Mbps each. As smaller files complete, freed bandwidth is redistributed equally among remaining active downloads."
                    )
                )
            }
        }
    }

    fun simulateSpeedFluctuation(
        fileSize: BigDecimal,
        fileSizeUnit: FileSizeUnit,
        minSpeed: BigDecimal,
        minUnit: SpeedUnit,
        avgSpeed: BigDecimal,
        avgUnit: SpeedUnit,
        maxSpeed: BigDecimal,
        maxUnit: SpeedUnit,
        unitSystem: UnitSystem,
        profile: FluctuationProfile,
        seed: Long = 42L
    ): Result<FluctuationSimulationResult> {
        if (fileSize <= BigDecimal.ZERO) {
            return Result.failure(IllegalArgumentException("File size must be greater than 0."))
        }
        if (minSpeed <= BigDecimal.ZERO || avgSpeed <= BigDecimal.ZERO || maxSpeed <= BigDecimal.ZERO) {
            return Result.failure(IllegalArgumentException("All speed values must be greater than 0."))
        }

        val minBps = toBps(minSpeed, minUnit)
        val avgBps = toBps(avgSpeed, avgUnit)
        val maxBps = toBps(maxSpeed, maxUnit)

        if (minBps > maxBps) {
            return Result.failure(IllegalArgumentException("Minimum speed cannot exceed maximum speed."))
        }
        if (avgBps < minBps || avgBps > maxBps) {
            return Result.failure(IllegalArgumentException("Expected average speed must be between minimum and maximum speed."))
        }

        val totalBits = toBits(fileSize, fileSizeUnit, unitSystem)
        val basicSeconds = totalBits.divide(avgBps, MC)
        val basicDuration = formatDuration(basicSeconds)

        // Run a 20-chunk seeded simulation around avgBps bounded by [minBps, maxBps]
        val rng = Random(seed)
        val chunkCount = 20
        val chunkBits = totalBits.divide(BigDecimal(chunkCount), MC)
        val steps = mutableListOf<FluctuationStep>()

        var elapsed = BigDecimal.ZERO
        var minObsBps = maxBps
        var maxObsBps = minBps
        var currentBps = avgBps

        val minD = minBps.toDouble()
        val maxD = maxBps.toDouble()
        val avgD = avgBps.toDouble()

        for (i in 1..chunkCount) {
            val swing = (rng.nextDouble() * 2.0 - 1.0) * profile.jitterRatio
            // Mean-reverting step towards expected average
            val targetD = avgD * (1.0 + swing)
            val blendedD = (currentBps.toDouble() * 0.35 + targetD * 0.65).coerceIn(minD, maxD)
            currentBps = BigDecimal.valueOf(blendedD.coerceAtLeast(1.0))

            if (currentBps < minObsBps) minObsBps = currentBps
            if (currentBps > maxObsBps) maxObsBps = currentBps

            val stepSeconds = chunkBits.divide(currentBps, MC)
            elapsed = elapsed.add(stepSeconds, MC)

            steps += FluctuationStep(
                stepIndex = i,
                elapsedSeconds = elapsed,
                progressFraction = i.toFloat() / chunkCount.toFloat(),
                instantSpeedMbps = fromBps(currentBps, SpeedUnit.MBPS)
            )
        }

        val avgSimulatedBps = if (elapsed > BigDecimal.ZERO) totalBits.divide(elapsed, MC) else avgBps

        return Result.success(
            FluctuationSimulationResult(
                profile = profile,
                seed = seed,
                basicEstimatedDuration = basicDuration,
                simulatedDuration = formatDuration(elapsed),
                averageSimulatedSpeedMbps = fromBps(avgSimulatedBps, SpeedUnit.MBPS),
                averageSimulatedSpeedMBps = fromBps(avgSimulatedBps, SpeedUnit.MB_PER_SEC),
                minObservedMbps = fromBps(minObsBps, SpeedUnit.MBPS),
                maxObservedMbps = fromBps(maxObsBps, SpeedUnit.MBPS),
                steps = steps
            )
        )
    }

    fun convertAllSpeeds(value: BigDecimal, fromUnit: SpeedUnit): List<SpeedConversionItem> {
        val bps = toBps(value, fromUnit)
        return SpeedUnit.entries.map { unit ->
            SpeedConversionItem(
                unit = unit,
                value = fromBps(bps, unit),
                isHighlighted = unit == fromUnit
            )
        }
    }

    fun calculatePauseResume(
        originalSize: BigDecimal,
        originalUnit: FileSizeUnit,
        downloadedSize: BigDecimal,
        downloadedUnit: FileSizeUnit,
        speed: BigDecimal,
        speedUnit: SpeedUnit,
        unitSystem: UnitSystem,
        efficiencyPercent: Int = 100
    ): Result<PauseResumeResult> {
        if (originalSize <= BigDecimal.ZERO) {
            return Result.failure(IllegalArgumentException("Original file size must be greater than 0."))
        }
        if (downloadedSize < BigDecimal.ZERO) {
            return Result.failure(IllegalArgumentException("Downloaded amount cannot be negative."))
        }
        if (speed <= BigDecimal.ZERO) {
            return Result.failure(IllegalArgumentException("Download speed must be greater than 0."))
        }

        val origBits = toBits(originalSize, originalUnit, unitSystem)
        val downBits = toBits(downloadedSize, downloadedUnit, unitSystem)

        if (downBits > origBits) {
            return Result.failure(IllegalArgumentException("Already downloaded amount cannot exceed original file size."))
        }

        val remainingBits = origBits.subtract(downBits, MC)
        val completionPct = downBits.multiply(HUNDRED, MC).divide(origBits, MC)

        val clampedEff = efficiencyPercent.coerceIn(1, 100)
        val effectiveBps = toBps(speed, speedUnit)
            .multiply(BigDecimal(clampedEff), MC)
            .divide(HUNDRED, MC)

        val remainingSecs = if (remainingBits == BigDecimal.ZERO) {
            BigDecimal.ZERO
        } else {
            remainingBits.divide(effectiveBps, MC)
        }

        return Result.success(
            PauseResumeResult(
                originalSizeBits = origBits,
                downloadedSizeBits = downBits,
                remainingSizeBits = remainingBits,
                completionPercent = completionPct,
                remainingDuration = formatDuration(remainingSecs),
                speedMbps = fromBps(effectiveBps, SpeedUnit.MBPS),
                speedMBps = fromBps(effectiveBps, SpeedUnit.MB_PER_SEC)
            )
        )
    }

    fun calculateComparison(
        fileSize: BigDecimal,
        fileSizeUnit: FileSizeUnit,
        speeds: List<Triple<String, BigDecimal, SpeedUnit>>,
        unitSystem: UnitSystem,
        efficiencyPercent: Int = 100
    ): Result<List<ComparisonRow>> {
        if (fileSize <= BigDecimal.ZERO) {
            return Result.failure(IllegalArgumentException("File size must be greater than 0."))
        }
        val validSpeeds = speeds.filter { it.second > BigDecimal.ZERO }
        if (validSpeeds.isEmpty()) {
            return Result.failure(IllegalArgumentException("Add at least one valid speed to compare."))
        }

        val fileBits = toBits(fileSize, fileSizeUnit, unitSystem)
        val effFactor = BigDecimal(efficiencyPercent.coerceIn(1, 100)).divide(HUNDRED, MC)

        val rawRows = validSpeeds.map { (id, value, unit) ->
            val rawBps = toBps(value, unit)
            val effBps = rawBps.multiply(effFactor, MC)
            val secs = fileBits.divide(effBps, MC)
            Triple(id, Triple(value, unit, rawBps), secs)
        }.sortedBy { it.third }

        val maxSeconds = rawRows.maxOf { it.third }
        return Result.success(
            rawRows.map { (id, speedTuple, secs) ->
                val (value, unit, rawBps) = speedTuple
                val ratio = if (maxSeconds > BigDecimal.ZERO) {
                    secs.divide(maxSeconds, MC).toFloat().coerceIn(0.05f, 1f)
                } else 1f
                ComparisonRow(
                    id = id,
                    speedValue = value,
                    speedUnit = unit,
                    speedMbps = fromBps(rawBps, SpeedUnit.MBPS),
                    speedMBps = fromBps(rawBps, SpeedUnit.MB_PER_SEC),
                    duration = formatDuration(secs),
                    relativeRatioToSlowest = ratio
                )
            }
        )
    }
}
