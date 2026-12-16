package com.example.download_time_calculator.data

import com.example.download_time_calculator.domain.model.FileSizePreset
import com.example.download_time_calculator.domain.model.FileSizeUnit
import com.example.download_time_calculator.domain.model.NumberFormatPreference
import com.example.download_time_calculator.domain.model.SpeedPreset
import com.example.download_time_calculator.domain.model.SpeedUnit
import com.example.download_time_calculator.domain.model.UnitSystem

data class UserPreferences(
    val darkTheme: Boolean = true,
    val unitSystem: UnitSystem = UnitSystem.DECIMAL_SI,
    val defaultSpeedUnit: SpeedUnit = SpeedUnit.MBPS,
    val defaultFileSizeUnit: FileSizeUnit = FileSizeUnit.GIGABYTE,
    val hapticFeedbackEnabled: Boolean = true,
    val numberFormat: NumberFormatPreference = NumberFormatPreference.STANDARD
)

object DefaultPresets {
    val speedPresets: List<SpeedPreset> = listOf(
        SpeedPreset("sp_2", "2", SpeedUnit.MBPS),
        SpeedPreset("sp_5", "5", SpeedUnit.MBPS),
        SpeedPreset("sp_10", "10", SpeedUnit.MBPS),
        SpeedPreset("sp_20", "20", SpeedUnit.MBPS),
        SpeedPreset("sp_30", "30", SpeedUnit.MBPS),
        SpeedPreset("sp_40", "40", SpeedUnit.MBPS),
        SpeedPreset("sp_50", "50", SpeedUnit.MBPS),
        SpeedPreset("sp_100", "100", SpeedUnit.MBPS),
        SpeedPreset("sp_200", "200", SpeedUnit.MBPS),
        SpeedPreset("sp_500", "500", SpeedUnit.MBPS),
        SpeedPreset("sp_1g", "1", SpeedUnit.GBPS)
    )

    val fileSizePresets: List<FileSizePreset> = listOf(
        FileSizePreset("fs_100m", "100", FileSizeUnit.MEGABYTE),
        FileSizePreset("fs_500m", "500", FileSizeUnit.MEGABYTE),
        FileSizePreset("fs_1g", "1", FileSizeUnit.GIGABYTE),
        FileSizePreset("fs_5g", "5", FileSizeUnit.GIGABYTE),
        FileSizePreset("fs_10g", "10", FileSizeUnit.GIGABYTE),
        FileSizePreset("fs_25g", "25", FileSizeUnit.GIGABYTE),
        FileSizePreset("fs_50g", "50", FileSizeUnit.GIGABYTE),
        FileSizePreset("fs_100g", "100", FileSizeUnit.GIGABYTE),
        FileSizePreset("fs_150g", "150", FileSizeUnit.GIGABYTE),
        FileSizePreset("fs_500g", "500", FileSizeUnit.GIGABYTE),
        FileSizePreset("fs_1t", "1", FileSizeUnit.TERABYTE)
    )
}
