package com.example.download_time_calculator.ui.viewmodel

import com.example.download_time_calculator.domain.model.BatchDownloadResult
import com.example.download_time_calculator.domain.model.BatchFileEntry
import com.example.download_time_calculator.domain.model.BatchMode
import com.example.download_time_calculator.domain.model.CapacityResult
import com.example.download_time_calculator.domain.model.ComparisonRow
import com.example.download_time_calculator.domain.model.DownloadTimeResult
import com.example.download_time_calculator.domain.model.FileSizeUnit
import com.example.download_time_calculator.domain.model.FluctuationProfile
import com.example.download_time_calculator.domain.model.FluctuationSimulationResult
import com.example.download_time_calculator.domain.model.PauseResumeResult
import com.example.download_time_calculator.domain.model.SpeedConversionItem
import com.example.download_time_calculator.domain.model.SpeedFinderResult
import com.example.download_time_calculator.domain.model.SpeedRangeResult
import com.example.download_time_calculator.domain.model.SpeedUnit

data class MainCalculatorUiState(
    val fileSizeInput: String = "10",
    val fileSizeUnit: FileSizeUnit = FileSizeUnit.GIGABYTE,
    val speedInput: String = "50",
    val speedUnit: SpeedUnit = SpeedUnit.MBPS,
    val efficiencyPercent: Int = 100,
    val isDetailedView: Boolean = true,
    val result: DownloadTimeResult? = null,
    val errorMessage: String? = null,
    val savedToHistory: Boolean = false
)

data class SpeedRangeUiState(
    val fileSizeInput: String = "10",
    val fileSizeUnit: FileSizeUnit = FileSizeUnit.GIGABYTE,
    val minSpeedInput: String = "20",
    val minSpeedUnit: SpeedUnit = SpeedUnit.MBPS,
    val maxSpeedInput: String = "100",
    val maxSpeedUnit: SpeedUnit = SpeedUnit.MBPS,
    val efficiencyPercent: Int = 100,
    val result: SpeedRangeResult? = null,
    val errorMessage: String? = null,
    val savedToHistory: Boolean = false
)

data class SpeedFinderUiState(
    val fileSizeInput: String = "10",
    val fileSizeUnit: FileSizeUnit = FileSizeUnit.GIGABYTE,
    val hoursInput: String = "0",
    val minutesInput: String = "30",
    val secondsInput: String = "0",
    val result: SpeedFinderResult? = null,
    val errorMessage: String? = null,
    val savedToHistory: Boolean = false
)

data class CapacityFinderUiState(
    val speedInput: String = "50",
    val speedUnit: SpeedUnit = SpeedUnit.MBPS,
    val hoursInput: String = "1",
    val minutesInput: String = "0",
    val secondsInput: String = "0",
    val efficiencyPercent: Int = 100,
    val result: CapacityResult? = null,
    val errorMessage: String? = null,
    val savedToHistory: Boolean = false
)

data class BatchCalculatorUiState(
    val entries: List<BatchFileEntry> = listOf(
        BatchFileEntry("b1", "Game", "85", FileSizeUnit.GIGABYTE),
        BatchFileEntry("b2", "Update", "12", FileSizeUnit.GIGABYTE),
        BatchFileEntry("b3", "DLC", "8", FileSizeUnit.GIGABYTE)
    ),
    val newFileName: String = "",
    val newFileSize: String = "",
    val newFileUnit: FileSizeUnit = FileSizeUnit.GIGABYTE,
    val speedInput: String = "100",
    val speedUnit: SpeedUnit = SpeedUnit.MBPS,
    val mode: BatchMode = BatchMode.SEQUENTIAL,
    val efficiencyPercent: Int = 100,
    val result: BatchDownloadResult? = null,
    val errorMessage: String? = null,
    val savedToHistory: Boolean = false
)

data class SimulatorUiState(
    val fileSizeInput: String = "25",
    val fileSizeUnit: FileSizeUnit = FileSizeUnit.GIGABYTE,
    val minSpeedInput: String = "25",
    val minSpeedUnit: SpeedUnit = SpeedUnit.MBPS,
    val avgSpeedInput: String = "60",
    val avgSpeedUnit: SpeedUnit = SpeedUnit.MBPS,
    val maxSpeedInput: String = "100",
    val maxSpeedUnit: SpeedUnit = SpeedUnit.MBPS,
    val profile: FluctuationProfile = FluctuationProfile.MODERATE,
    val seedInput: String = "42",
    val useAdvancedModel: Boolean = true,
    val result: FluctuationSimulationResult? = null,
    val errorMessage: String? = null,
    val savedToHistory: Boolean = false
)

data class SpeedConverterUiState(
    val valueInput: String = "100",
    val fromUnit: SpeedUnit = SpeedUnit.MBPS,
    val conversions: List<SpeedConversionItem> = emptyList(),
    val errorMessage: String? = null
)

data class PauseResumeUiState(
    val originalSizeInput: String = "50",
    val originalUnit: FileSizeUnit = FileSizeUnit.GIGABYTE,
    val downloadedSizeInput: String = "18.5",
    val downloadedUnit: FileSizeUnit = FileSizeUnit.GIGABYTE,
    val speedInput: String = "50",
    val speedUnit: SpeedUnit = SpeedUnit.MBPS,
    val efficiencyPercent: Int = 100,
    val result: PauseResumeResult? = null,
    val errorMessage: String? = null,
    val savedToHistory: Boolean = false
)

data class DeadlineUiState(
    val fileSizeInput: String = "20",
    val fileSizeUnit: FileSizeUnit = FileSizeUnit.GIGABYTE,
    val deadlineHoursInput: String = "1",
    val deadlineMinutesInput: String = "30",
    val result: SpeedFinderResult? = null,
    val errorMessage: String? = null,
    val savedToHistory: Boolean = false
)

data class ComparisonSpeedInput(
    val id: String,
    val value: String,
    val unit: SpeedUnit
)

data class ComparisonUiState(
    val fileSizeInput: String = "50",
    val fileSizeUnit: FileSizeUnit = FileSizeUnit.GIGABYTE,
    val efficiencyPercent: Int = 100,
    val speeds: List<ComparisonSpeedInput> = listOf(
        ComparisonSpeedInput("c1", "10", SpeedUnit.MBPS),
        ComparisonSpeedInput("c2", "30", SpeedUnit.MBPS),
        ComparisonSpeedInput("c3", "50", SpeedUnit.MBPS),
        ComparisonSpeedInput("c4", "100", SpeedUnit.MBPS)
    ),
    val newSpeedInput: String = "",
    val newSpeedUnit: SpeedUnit = SpeedUnit.MBPS,
    val rows: List<ComparisonRow> = emptyList(),
    val errorMessage: String? = null
)
