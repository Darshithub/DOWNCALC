package com.example.download_time_calculator

import com.example.download_time_calculator.domain.engine.DownloadCalculatorEngine
import com.example.download_time_calculator.domain.engine.NumberFormatter
import com.example.download_time_calculator.domain.model.BatchFileEntry
import com.example.download_time_calculator.domain.model.BatchMode
import com.example.download_time_calculator.domain.model.FileSizeUnit
import com.example.download_time_calculator.domain.model.FluctuationProfile
import com.example.download_time_calculator.domain.model.NumberFormatPreference
import com.example.download_time_calculator.domain.model.SpeedUnit
import com.example.download_time_calculator.domain.model.UnitSystem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.math.BigInteger

class DownloadCalculatorEngineTest {

    // --- Section 19 Reference Test Cases ---

    @Test
    fun referenceTest1_1GB_at_8Mbps() {
        val result = DownloadCalculatorEngine.calculateDownloadTime(
            fileSize = BigDecimal("1"),
            fileSizeUnit = FileSizeUnit.GIGABYTE,
            speed = BigDecimal("8"),
            speedUnit = SpeedUnit.MBPS,
            unitSystem = UnitSystem.DECIMAL_SI
        )
        assertEquals(BigInteger.valueOf(1000), result.duration.roundedTotalSeconds)
        assertEquals(BigInteger.ZERO, result.duration.hours)
        assertEquals(16, result.duration.minutes)
        assertEquals(40, result.duration.seconds)
        assertEquals("16 minutes, 40 seconds", result.duration.toReadableSentence())
    }

    @Test
    fun referenceTest2_10GB_at_80Mbps() {
        val result = DownloadCalculatorEngine.calculateDownloadTime(
            fileSize = BigDecimal("10"),
            fileSizeUnit = FileSizeUnit.GIGABYTE,
            speed = BigDecimal("80"),
            speedUnit = SpeedUnit.MBPS,
            unitSystem = UnitSystem.DECIMAL_SI
        )
        assertEquals(BigInteger.valueOf(1000), result.duration.roundedTotalSeconds)
        assertEquals("16 minutes, 40 seconds", result.duration.toReadableSentence())
    }

    @Test
    fun referenceTest3_100GB_at_100Mbps() {
        val result = DownloadCalculatorEngine.calculateDownloadTime(
            fileSize = BigDecimal("100"),
            fileSizeUnit = FileSizeUnit.GIGABYTE,
            speed = BigDecimal("100"),
            speedUnit = SpeedUnit.MBPS,
            unitSystem = UnitSystem.DECIMAL_SI
        )
        assertEquals(BigInteger.valueOf(8000), result.duration.roundedTotalSeconds)
        assertEquals(BigInteger.valueOf(2), result.duration.hours)
        assertEquals(13, result.duration.minutes)
        assertEquals(20, result.duration.seconds)
        assertEquals("2 hours, 13 minutes, 20 seconds", result.duration.toReadableSentence())
    }

    @Test
    fun referenceTest4_10GB_speedRange_20to100Mbps() {
        val rangeResult = DownloadCalculatorEngine.calculateSpeedRange(
            fileSize = BigDecimal("10"),
            fileSizeUnit = FileSizeUnit.GIGABYTE,
            minSpeed = BigDecimal("20"),
            minSpeedUnit = SpeedUnit.MBPS,
            maxSpeed = BigDecimal("100"),
            maxSpeedUnit = SpeedUnit.MBPS,
            unitSystem = UnitSystem.DECIMAL_SI
        ).getOrThrow()

        val slowest = rangeResult.slowest!!
        val average = rangeResult.average!!
        val fastest = rangeResult.fastest!!

        assertEquals(0, average.speedMbps.compareTo(BigDecimal("60")))
        assertEquals("1 hour, 6 minutes, 40 seconds", slowest.duration.toReadableSentence())
        assertEquals("22 minutes, 13 seconds", average.duration.toReadableSentence())
        assertEquals("13 minutes, 20 seconds", fastest.duration.toReadableSentence())
    }

    @Test
    fun referenceTest5_1GB_at_8MBps() {
        val result = DownloadCalculatorEngine.calculateDownloadTime(
            fileSize = BigDecimal("1"),
            fileSizeUnit = FileSizeUnit.GIGABYTE,
            speed = BigDecimal("8"),
            speedUnit = SpeedUnit.MB_PER_SEC,
            unitSystem = UnitSystem.DECIMAL_SI
        )
        assertEquals(BigInteger.valueOf(125), result.duration.roundedTotalSeconds)
        assertEquals("2 minutes, 5 seconds", result.duration.toReadableSentence())
    }

    @Test
    fun referenceTest6_5GB_at_40Mbps() {
        val result = DownloadCalculatorEngine.calculateDownloadTime(
            fileSize = BigDecimal("5"),
            fileSizeUnit = FileSizeUnit.GIGABYTE,
            speed = BigDecimal("40"),
            speedUnit = SpeedUnit.MBPS,
            unitSystem = UnitSystem.DECIMAL_SI
        )
        assertEquals(BigInteger.valueOf(1000), result.duration.roundedTotalSeconds)
        assertEquals("16 minutes, 40 seconds", result.duration.toReadableSentence())
    }

    // --- Unit Conversion & Binary vs Decimal Tests ---

    @Test
    fun unitConversions_bitsAndBytes_decimalVsBinary() {
        val siKbBits = DownloadCalculatorEngine.toBits(BigDecimal.ONE, FileSizeUnit.KILOBYTE, UnitSystem.DECIMAL_SI)
        val iecKibBits = DownloadCalculatorEngine.toBits(BigDecimal.ONE, FileSizeUnit.KILOBYTE, UnitSystem.BINARY_IEC)
        assertEquals(0, siKbBits.compareTo(BigDecimal("8000")))
        assertEquals(0, iecKibBits.compareTo(BigDecimal("8192")))

        val pbBits = DownloadCalculatorEngine.toBits(BigDecimal.ONE, FileSizeUnit.PETABYTE, UnitSystem.DECIMAL_SI)
        assertEquals(0, pbBits.compareTo(BigDecimal("8000000000000000")))

        // Speed conversion factor of 8
        val conversions = DownloadCalculatorEngine.convertAllSpeeds(BigDecimal("80"), SpeedUnit.MBPS)
        val mbPerSec = conversions.first { it.unit == SpeedUnit.MB_PER_SEC }.value
        assertEquals(0, mbPerSec.compareTo(BigDecimal("10")))
    }

    // --- Duration Formatting & Carry-Over Rounding ---

    @Test
    fun durationFormatting_roundingCarryOverAndEdgeCases() {
        // 59m 59.8s = 3599.8s -> rounds to 3600s -> 1 hour, 0 minutes
        val carryOver = DownloadCalculatorEngine.formatDuration(BigDecimal("3599.8"))
        assertEquals(BigInteger.ONE, carryOver.hours)
        assertEquals(0, carryOver.minutes)
        assertEquals(0, carryOver.seconds)
        assertEquals("01:00:00", carryOver.toClockString())
        assertEquals("1 hour, 0 minutes", carryOver.toReadableSentence())

        // 59.6s -> 1 minute
        val minCarry = DownloadCalculatorEngine.formatDuration(BigDecimal("59.6"))
        assertEquals(BigInteger.ZERO, minCarry.hours)
        assertEquals(1, minCarry.minutes)
        assertEquals(0, minCarry.seconds)

        // Sub-second
        val subSec = DownloadCalculatorEngine.formatDuration(BigDecimal("0.2"))
        assertTrue(subSec.isSubSecond)
        assertEquals("< 1 second", subSec.toReadableSentence())

        // Zero
        val zeroDur = DownloadCalculatorEngine.formatDuration(BigDecimal.ZERO)
        assertFalse(zeroDur.isSubSecond)
        assertEquals("0 seconds", zeroDur.toReadableSentence())
    }

    // --- Network Efficiency Adjustment ---

    @Test
    fun efficiencyAdjustment_95PercentReducesEffectiveSpeed() {
        val result = DownloadCalculatorEngine.calculateDownloadTime(
            fileSize = BigDecimal("95"),
            fileSizeUnit = FileSizeUnit.MEGABYTE,
            speed = BigDecimal("8"),
            speedUnit = SpeedUnit.MBPS,
            unitSystem = UnitSystem.DECIMAL_SI,
            efficiencyPercent = 95
        )
        // 95 MB = 760 Mb. 8 Mbps * 0.95 = 7.6 Mbps. 760 / 7.6 = 100s = 1m 40s.
        assertEquals(BigInteger.valueOf(100), result.duration.roundedTotalSeconds)
        assertEquals("1 minute, 40 seconds", result.duration.toReadableSentence())
    }

    // --- Reverse Speed Finder & Capacity Finder ---

    @Test
    fun speedFinder_10GB_in_30Minutes() {
        val result = DownloadCalculatorEngine.calculateRequiredSpeed(
            fileSize = BigDecimal("10"),
            fileSizeUnit = FileSizeUnit.GIGABYTE,
            hours = BigDecimal.ZERO,
            minutes = BigDecimal("30"),
            seconds = BigDecimal.ZERO,
            unitSystem = UnitSystem.DECIMAL_SI
        ).getOrThrow()

        // 80,000 Mb / 1800 s = 44.4444... Mbps
        val mbps = result.allConversions.first { it.unit == SpeedUnit.MBPS }.value
        assertTrue(mbps > BigDecimal("44.44") && mbps < BigDecimal("44.45"))
        assertEquals(SpeedUnit.MBPS, result.primaryBitConversion.unit)
        assertEquals(SpeedUnit.MB_PER_SEC, result.primaryByteConversion.unit)
    }

    @Test
    fun capacityFinder_100Mbps_for_1Hour() {
        val result = DownloadCalculatorEngine.calculateDownloadableCapacity(
            speed = BigDecimal("100"),
            speedUnit = SpeedUnit.MBPS,
            hours = BigDecimal.ONE,
            minutes = BigDecimal.ZERO,
            seconds = BigDecimal.ZERO,
            unitSystem = UnitSystem.DECIMAL_SI
        ).getOrThrow()

        // 100 Mbps = 12.5 MB/s -> 12.5 * 3600 = 45,000 MB = 45 GB
        assertEquals(0, result.inGigabytes.compareTo(BigDecimal("45")))
    }

    // --- Batch Download Calculator ---

    @Test
    fun batchDownload_sequentialAndParallelEqualSplit() {
        val entries = listOf(
            BatchFileEntry("1", "Game", "85", FileSizeUnit.GIGABYTE),
            BatchFileEntry("2", "Update", "12", FileSizeUnit.GIGABYTE),
            BatchFileEntry("3", "DLC", "8", FileSizeUnit.GIGABYTE)
        )
        // Total = 105 GB = 840,000 Mb. At 100 Mbps -> 8400 s = 2 hours, 20 minutes
        val seq = DownloadCalculatorEngine.calculateBatchDownload(
            entries = entries,
            speed = BigDecimal("100"),
            speedUnit = SpeedUnit.MBPS,
            unitSystem = UnitSystem.DECIMAL_SI,
            mode = BatchMode.SEQUENTIAL
        ).getOrThrow()
        assertEquals(BigInteger.valueOf(8400), seq.totalDuration.roundedTotalSeconds)

        val par = DownloadCalculatorEngine.calculateBatchDownload(
            entries = entries,
            speed = BigDecimal("100"),
            speedUnit = SpeedUnit.MBPS,
            unitSystem = UnitSystem.DECIMAL_SI,
            mode = BatchMode.PARALLEL_EQUAL
        ).getOrThrow()
        assertEquals(BigInteger.valueOf(8400), par.totalDuration.roundedTotalSeconds)
        // Smallest file (DLC, 8 GB) finishes before largest file (Game, 85 GB)
        val dlcTime = par.fileResults[2].duration.roundedTotalSeconds
        val gameTime = par.fileResults[0].duration.roundedTotalSeconds
        assertTrue(dlcTime < gameTime)
    }

    // --- Speed Fluctuation Simulator ---

    @Test
    fun simulator_reproducibleSeedAndBounds() {
        val sim1 = DownloadCalculatorEngine.simulateSpeedFluctuation(
            fileSize = BigDecimal("10"),
            fileSizeUnit = FileSizeUnit.GIGABYTE,
            minSpeed = BigDecimal("20"),
            minUnit = SpeedUnit.MBPS,
            avgSpeed = BigDecimal("50"),
            avgUnit = SpeedUnit.MBPS,
            maxSpeed = BigDecimal("100"),
            maxUnit = SpeedUnit.MBPS,
            unitSystem = UnitSystem.DECIMAL_SI,
            profile = FluctuationProfile.MODERATE,
            seed = 12345L
        ).getOrThrow()

        val sim2 = DownloadCalculatorEngine.simulateSpeedFluctuation(
            fileSize = BigDecimal("10"),
            fileSizeUnit = FileSizeUnit.GIGABYTE,
            minSpeed = BigDecimal("20"),
            minUnit = SpeedUnit.MBPS,
            avgSpeed = BigDecimal("50"),
            avgUnit = SpeedUnit.MBPS,
            maxSpeed = BigDecimal("100"),
            maxUnit = SpeedUnit.MBPS,
            unitSystem = UnitSystem.DECIMAL_SI,
            profile = FluctuationProfile.MODERATE,
            seed = 12345L
        ).getOrThrow()

        assertEquals(sim1.simulatedDuration.roundedTotalSeconds, sim2.simulatedDuration.roundedTotalSeconds)
        assertEquals(20, sim1.steps.size)
        assertTrue(sim1.minObservedMbps >= BigDecimal("20"))
        assertTrue(sim1.maxObservedMbps <= BigDecimal("100"))
    }

    // --- Pause & Resume and Validation Edge Cases ---

    @Test
    fun pauseResume_and_validationEdgeCases() {
        val pr = DownloadCalculatorEngine.calculatePauseResume(
            originalSize = BigDecimal("50"),
            originalUnit = FileSizeUnit.GIGABYTE,
            downloadedSize = BigDecimal("25"),
            downloadedUnit = FileSizeUnit.GIGABYTE,
            speed = BigDecimal("50"),
            speedUnit = SpeedUnit.MBPS,
            unitSystem = UnitSystem.DECIMAL_SI
        ).getOrThrow()
        assertEquals(0, pr.completionPercent.compareTo(BigDecimal("50")))
        // Remaining 25 GB = 200,000 Mb at 50 Mbps = 4000s = 1h 6m 40s
        assertEquals(BigInteger.valueOf(4000), pr.remainingDuration.roundedTotalSeconds)

        // Downloaded > Original fails safely
        val invalidPr = DownloadCalculatorEngine.calculatePauseResume(
            originalSize = BigDecimal("10"),
            originalUnit = FileSizeUnit.GIGABYTE,
            downloadedSize = BigDecimal("15"),
            downloadedUnit = FileSizeUnit.GIGABYTE,
            speed = BigDecimal("50"),
            speedUnit = SpeedUnit.MBPS,
            unitSystem = UnitSystem.DECIMAL_SI
        )
        assertTrue(invalidPr.isFailure)

        // Min speed > Max speed fails safely
        val invalidRange = DownloadCalculatorEngine.calculateSpeedRange(
            fileSize = BigDecimal("10"),
            fileSizeUnit = FileSizeUnit.GIGABYTE,
            minSpeed = BigDecimal("100"),
            minSpeedUnit = SpeedUnit.MBPS,
            maxSpeed = BigDecimal("20"),
            maxSpeedUnit = SpeedUnit.MBPS,
            unitSystem = UnitSystem.DECIMAL_SI
        )
        assertTrue(invalidRange.isFailure)

        // Independent single speed works
        val singleMin = DownloadCalculatorEngine.calculateSpeedRange(
            fileSize = BigDecimal("1"),
            fileSizeUnit = FileSizeUnit.GIGABYTE,
            minSpeed = BigDecimal("8"),
            minSpeedUnit = SpeedUnit.MBPS,
            maxSpeed = null,
            maxSpeedUnit = SpeedUnit.MBPS,
            unitSystem = UnitSystem.DECIMAL_SI
        ).getOrThrow()
        assertNull(singleMin.average)
        assertNull(singleMin.fastest)
        assertEquals("16 minutes, 40 seconds", singleMin.slowest!!.duration.toReadableSentence())

        // Invalid input parsing
        assertNull(DownloadCalculatorEngine.parsePositiveDecimal(""))
        assertNull(DownloadCalculatorEngine.parsePositiveDecimal("0"))
        assertNull(DownloadCalculatorEngine.parsePositiveDecimal("-5"))
        assertNull(DownloadCalculatorEngine.parsePositiveDecimal("abc"))

        // Number formatting
        assertEquals(
            "1,234.57",
            NumberFormatter.formatDecimal(BigDecimal("1234.567"), NumberFormatPreference.STANDARD)
        )
        assertEquals(
            "1234.57",
            NumberFormatter.formatDecimal(BigDecimal("1234.567"), NumberFormatPreference.COMPACT)
        )
    }
}
