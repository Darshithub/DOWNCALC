package com.example.download_time_calculator.ui.screens.calculators

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.download_time_calculator.domain.engine.NumberFormatter
import com.example.download_time_calculator.domain.model.NumberFormatPreference
import com.example.download_time_calculator.domain.model.SpeedRangeEntry
import com.example.download_time_calculator.domain.model.SpeedRangeResult
import com.example.download_time_calculator.ui.components.DownCalcCard
import com.example.download_time_calculator.ui.components.EfficiencyAdjustmentSection
import com.example.download_time_calculator.ui.components.ErrorBanner
import com.example.download_time_calculator.ui.components.FileSizeUnitDropdown
import com.example.download_time_calculator.ui.components.NumericInputWithUnitRow
import com.example.download_time_calculator.ui.components.ProminentCalculateButton
import com.example.download_time_calculator.ui.components.ShareAndCopyHelper
import com.example.download_time_calculator.ui.components.SpeedUnitDropdown
import com.example.download_time_calculator.ui.components.triggerIfEnabled
import com.example.download_time_calculator.ui.theme.DownCalcTheme
import com.example.download_time_calculator.ui.viewmodel.DownCalcViewModel

@Composable
fun CalculatorSubScreenHeader(
    title: String,
    subtitle: String,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = DownCalcTheme.colors.primaryText
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = DownCalcTheme.colors.primaryText
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = DownCalcTheme.colors.secondaryText
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpeedRangeScreen(
    viewModel: DownCalcViewModel,
    contentPadding: PaddingValues,
    onBack: () -> Unit
) {
    val state by viewModel.speedRangeState.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            CalculatorSubScreenHeader(
                title = "Min / Avg / Max Speed",
                subtitle = "Plan for real-world connection fluctuations",
                onBack = onBack
            )
        }

        item {
            DownCalcCard {
                Text(
                    text = "File Size (${prefs.unitSystem.shortLabel})",
                    style = MaterialTheme.typography.titleMedium,
                    color = DownCalcTheme.colors.primaryText
                )
                Spacer(modifier = Modifier.height(8.dp))
                NumericInputWithUnitRow(
                    value = state.fileSizeInput,
                    onValueChange = viewModel::updateSpeedRangeFileSize,
                    label = "File Size",
                    placeholder = "e.g. 10"
                ) {
                    FileSizeUnitDropdown(
                        selectedUnit = state.fileSizeUnit,
                        unitSystem = prefs.unitSystem,
                        onUnitSelected = viewModel::updateSpeedRangeFileUnit
                    )
                }
            }
        }

        item {
            DownCalcCard {
                Text(
                    text = "Speed Range",
                    style = MaterialTheme.typography.titleMedium,
                    color = DownCalcTheme.colors.primaryText
                )
                Text(
                    text = "Enter both speeds for full range, or either one for a single-speed estimate.",
                    style = MaterialTheme.typography.bodySmall,
                    color = DownCalcTheme.colors.secondaryText
                )
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Minimum Expected Speed",
                    style = MaterialTheme.typography.labelLarge,
                    color = DownCalcTheme.colors.warning
                )
                Spacer(modifier = Modifier.height(6.dp))
                NumericInputWithUnitRow(
                    value = state.minSpeedInput,
                    onValueChange = viewModel::updateMinSpeed,
                    label = "Min Speed",
                    placeholder = "Optional"
                ) {
                    SpeedUnitDropdown(
                        selectedUnit = state.minSpeedUnit,
                        onUnitSelected = viewModel::updateMinSpeedUnit
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Maximum Expected Speed",
                    style = MaterialTheme.typography.labelLarge,
                    color = DownCalcTheme.colors.success
                )
                Spacer(modifier = Modifier.height(6.dp))
                NumericInputWithUnitRow(
                    value = state.maxSpeedInput,
                    onValueChange = viewModel::updateMaxSpeed,
                    label = "Max Speed",
                    placeholder = "Optional"
                ) {
                    SpeedUnitDropdown(
                        selectedUnit = state.maxSpeedUnit,
                        onUnitSelected = viewModel::updateMaxSpeedUnit
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                EfficiencyAdjustmentSection(
                    efficiencyPercent = state.efficiencyPercent,
                    onEfficiencyChange = viewModel::updateSpeedRangeEfficiency
                )
            }
        }

        if (state.errorMessage != null) {
            item {
                ErrorBanner(message = state.errorMessage!!)
            }
        }

        item {
            ProminentCalculateButton(
                text = "Calculate Speed Range",
                icon = Icons.Default.Calculate,
                onClick = {
                    haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                    viewModel.calculateSpeedRange()
                }
            )
        }

        state.result?.let { result ->
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DownCalcTheme.colors.primaryAccent.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, DownCalcTheme.colors.primaryAccent.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = result.summaryRangeText,
                            style = MaterialTheme.typography.titleMedium,
                            color = DownCalcTheme.colors.primaryText
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = DownCalcTheme.colors.secondaryText,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "These are mathematical estimates based on entered speeds, not guaranteed network durations.",
                                style = MaterialTheme.typography.bodySmall,
                                color = DownCalcTheme.colors.secondaryText
                            )
                        }
                    }
                }
            }

            result.slowest?.let { entry ->
                item {
                    RangeResultCard(
                        badge = "CARD 1 • SLOWEST CONNECTION",
                        entry = entry,
                        accent = DownCalcTheme.colors.warning,
                        numberFormat = prefs.numberFormat
                    )
                }
            }

            result.average?.let { entry ->
                item {
                    RangeResultCard(
                        badge = "CARD 2 • AVERAGE CONNECTION",
                        entry = entry,
                        accent = DownCalcTheme.colors.primaryAccent,
                        numberFormat = prefs.numberFormat
                    )
                }
            }

            result.fastest?.let { entry ->
                item {
                    RangeResultCard(
                        badge = "CARD 3 • FASTEST CONNECTION",
                        entry = entry,
                        accent = DownCalcTheme.colors.success,
                        numberFormat = prefs.numberFormat
                    )
                }
            }

            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                            ShareAndCopyHelper.copyText(
                                context,
                                "DownCalc Speed Range",
                                formatRangeShareText(result, prefs.numberFormat)
                            )
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy")
                    }
                    OutlinedButton(
                        onClick = {
                            haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                            ShareAndCopyHelper.shareText(
                                context,
                                "DownCalc Speed Range",
                                formatRangeShareText(result, prefs.numberFormat)
                            )
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share")
                    }
                    OutlinedButton(
                        onClick = {
                            haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                            viewModel.saveSpeedRangeToHistory()
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = if (state.savedToHistory) Icons.Default.BookmarkAdded else Icons.Default.BookmarkAdd,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (state.savedToHistory) "Saved" else "Save")
                    }
                }
            }
        }
    }
}

@Composable
private fun RangeResultCard(
    badge: String,
    entry: SpeedRangeEntry,
    accent: Color,
    numberFormat: NumberFormatPreference
) {
    DownCalcCard(
        containerColor = DownCalcTheme.colors.cardElevated,
        borderColor = accent.copy(alpha = 0.55f)
    ) {
        Text(
            text = badge,
            style = MaterialTheme.typography.labelLarge,
            color = accent,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = entry.duration.toReadableSentence(),
            style = MaterialTheme.typography.displaySmall,
            color = DownCalcTheme.colors.primaryText
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Clock: ${entry.duration.toClockString()}  •  Speed: ${NumberFormatter.formatDecimal(entry.speedMbps, numberFormat)} Mbps (${NumberFormatter.formatDecimal(entry.speedMBps, numberFormat)} MB/s)",
            style = MaterialTheme.typography.bodyMedium,
            color = DownCalcTheme.colors.secondaryText
        )
    }
}

private fun formatRangeShareText(
    result: SpeedRangeResult,
    numberFormat: NumberFormatPreference
): String = buildString {
    appendLine("DownCalc — Min / Avg / Max Speed Estimate")
    appendLine(result.summaryRangeText)
    result.slowest?.let {
        appendLine("Slowest (${NumberFormatter.formatDecimal(it.speedMbps, numberFormat)} Mbps): ${it.duration.toReadableSentence()}")
    }
    result.average?.let {
        appendLine("Average (${NumberFormatter.formatDecimal(it.speedMbps, numberFormat)} Mbps): ${it.duration.toReadableSentence()}")
    }
    result.fastest?.let {
        appendLine("Fastest (${NumberFormatter.formatDecimal(it.speedMbps, numberFormat)} Mbps): ${it.duration.toReadableSentence()}")
    }
}.trim()
