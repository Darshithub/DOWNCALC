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
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.download_time_calculator.domain.engine.NumberFormatter
import com.example.download_time_calculator.domain.model.FileSizeUnit
import com.example.download_time_calculator.domain.model.NumberFormatPreference
import com.example.download_time_calculator.domain.model.SpeedFinderResult
import com.example.download_time_calculator.ui.components.DownCalcCard
import com.example.download_time_calculator.ui.components.DurationThreePartInput
import com.example.download_time_calculator.ui.components.EfficiencyAdjustmentSection
import com.example.download_time_calculator.ui.components.ErrorBanner
import com.example.download_time_calculator.ui.components.FileSizeUnitDropdown
import com.example.download_time_calculator.ui.components.MetricKeyValueRow
import com.example.download_time_calculator.ui.components.NumericInputWithUnitRow
import com.example.download_time_calculator.ui.components.ProminentCalculateButton
import com.example.download_time_calculator.ui.components.ShareAndCopyHelper
import com.example.download_time_calculator.ui.components.SpeedUnitDropdown
import com.example.download_time_calculator.ui.components.triggerIfEnabled
import com.example.download_time_calculator.ui.theme.DownCalcTheme
import com.example.download_time_calculator.ui.viewmodel.DownCalcViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpeedFinderScreen(
    viewModel: DownCalcViewModel,
    contentPadding: PaddingValues,
    onBack: () -> Unit
) {
    val state by viewModel.speedFinderState.collectAsStateWithLifecycle()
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
                title = "Reverse Speed Finder",
                subtitle = "Calculate required speed from file size and target duration",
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
                    onValueChange = viewModel::updateSpeedFinderFileSize,
                    label = "File Size",
                    placeholder = "e.g. 10"
                ) {
                    FileSizeUnitDropdown(
                        selectedUnit = state.fileSizeUnit,
                        unitSystem = prefs.unitSystem,
                        onUnitSelected = viewModel::updateSpeedFinderFileUnit
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Target Download Duration",
                    style = MaterialTheme.typography.titleMedium,
                    color = DownCalcTheme.colors.primaryText
                )
                Spacer(modifier = Modifier.height(8.dp))
                DurationThreePartInput(
                    hours = state.hoursInput,
                    minutes = state.minutesInput,
                    seconds = state.secondsInput,
                    onTimeChanged = viewModel::updateSpeedFinderTime
                )
            }
        }

        if (state.errorMessage != null) {
            item { ErrorBanner(message = state.errorMessage!!) }
        }

        item {
            ProminentCalculateButton(
                text = "Calculate Required Speed",
                icon = Icons.Default.Calculate,
                onClick = {
                    haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                    viewModel.calculateSpeedFinder()
                }
            )
        }

        state.result?.let { result ->
            item {
                RequiredSpeedResultCard(
                    title = "REQUIRED DOWNLOAD SPEED",
                    result = result,
                    numberFormat = prefs.numberFormat,
                    savedToHistory = state.savedToHistory,
                    onCopy = {
                        haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                        ShareAndCopyHelper.copyText(
                            context,
                            "Required Speed",
                            formatSpeedFinderShare(result, prefs.numberFormat)
                        )
                    },
                    onShare = {
                        haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                        ShareAndCopyHelper.shareText(
                            context,
                            "DownCalc Required Speed",
                            formatSpeedFinderShare(result, prefs.numberFormat)
                        )
                    },
                    onSaveHistory = {
                        haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                        viewModel.saveSpeedFinderToHistory()
                    }
                )
            }
        }
    }
}

@Composable
fun RequiredSpeedResultCard(
    title: String,
    result: SpeedFinderResult,
    numberFormat: NumberFormatPreference,
    savedToHistory: Boolean? = null,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onSaveHistory: (() -> Unit)? = null
) {
    DownCalcCard(
        containerColor = DownCalcTheme.colors.cardElevated,
        borderColor = DownCalcTheme.colors.secondaryAccent.copy(alpha = 0.5f)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = DownCalcTheme.colors.secondaryAccent
        )
        Spacer(modifier = Modifier.height(8.dp))

        val primaryBit = result.primaryBitConversion
        val primaryByte = result.primaryByteConversion

        Text(
            text = "${NumberFormatter.formatDecimal(primaryBit.value, numberFormat)} ${primaryBit.unit.symbol}",
            style = MaterialTheme.typography.displayMedium,
            color = DownCalcTheme.colors.primaryText
        )
        Text(
            text = "Equivalent: ${NumberFormatter.formatDecimal(primaryByte.value, numberFormat)} ${primaryByte.unit.symbol}",
            style = MaterialTheme.typography.titleMedium,
            color = DownCalcTheme.colors.success
        )

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = DownCalcTheme.colors.subtleBorder)
        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "All Speed Units (Recommended Highlighted)",
            style = MaterialTheme.typography.labelMedium,
            color = DownCalcTheme.colors.secondaryText
        )
        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            result.allConversions.forEach { item ->
                val highlighted = item.isHighlighted
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (highlighted) {
                        DownCalcTheme.colors.primaryAccent.copy(alpha = 0.14f)
                    } else {
                        DownCalcTheme.colors.secondaryBackground
                    },
                    border = if (highlighted) {
                        BorderStroke(1.dp, DownCalcTheme.colors.primaryAccent.copy(alpha = 0.5f))
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${item.unit.symbol} (${item.unit.fullName})",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (highlighted) DownCalcTheme.colors.primaryAccent else DownCalcTheme.colors.secondaryText,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = NumberFormatter.formatDecimal(item.value, numberFormat),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = DownCalcTheme.colors.primaryText
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onCopy,
                modifier = Modifier.heightIn(min = 48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Copy")
            }
            OutlinedButton(
                onClick = onShare,
                modifier = Modifier.heightIn(min = 48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share")
            }
            if (onSaveHistory != null && savedToHistory != null) {
                OutlinedButton(
                    onClick = onSaveHistory,
                    modifier = Modifier.heightIn(min = 48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = if (savedToHistory) Icons.Default.BookmarkAdded else Icons.Default.BookmarkAdd,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (savedToHistory) "Saved" else "Save")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CapacityFinderScreen(
    viewModel: DownCalcViewModel,
    contentPadding: PaddingValues,
    onBack: () -> Unit
) {
    val state by viewModel.capacityState.collectAsStateWithLifecycle()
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
                title = "Download Capacity Finder",
                subtitle = "Maximum data downloadable within an available time window",
                onBack = onBack
            )
        }

        item {
            DownCalcCard {
                Text(
                    text = "Internet Speed",
                    style = MaterialTheme.typography.titleMedium,
                    color = DownCalcTheme.colors.primaryText
                )
                Spacer(modifier = Modifier.height(8.dp))
                NumericInputWithUnitRow(
                    value = state.speedInput,
                    onValueChange = viewModel::updateCapacitySpeed,
                    label = "Speed",
                    placeholder = "e.g. 50"
                ) {
                    SpeedUnitDropdown(
                        selectedUnit = state.speedUnit,
                        onUnitSelected = viewModel::updateCapacitySpeedUnit
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Available Time Window",
                    style = MaterialTheme.typography.titleMedium,
                    color = DownCalcTheme.colors.primaryText
                )
                Spacer(modifier = Modifier.height(8.dp))
                DurationThreePartInput(
                    hours = state.hoursInput,
                    minutes = state.minutesInput,
                    seconds = state.secondsInput,
                    onTimeChanged = viewModel::updateCapacityTime
                )

                Spacer(modifier = Modifier.height(12.dp))
                EfficiencyAdjustmentSection(
                    efficiencyPercent = state.efficiencyPercent,
                    onEfficiencyChange = viewModel::updateCapacityEfficiency
                )
            }
        }

        if (state.errorMessage != null) {
            item { ErrorBanner(message = state.errorMessage!!) }
        }

        item {
            ProminentCalculateButton(
                text = "Estimate Downloadable Size",
                icon = Icons.Default.Calculate,
                onClick = {
                    haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                    viewModel.calculateCapacity()
                }
            )
        }

        state.result?.let { result ->
            item {
                DownCalcCard(
                    containerColor = DownCalcTheme.colors.cardElevated,
                    borderColor = DownCalcTheme.colors.success.copy(alpha = 0.5f)
                ) {
                    Text(
                        text = "MAXIMUM DOWNLOADABLE DATA (${result.unitSystem.shortLabel})",
                        style = MaterialTheme.typography.labelLarge,
                        color = DownCalcTheme.colors.success
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = NumberFormatter.formatFileSizeFromBits(
                            result.totalBits,
                            result.unitSystem,
                            prefs.numberFormat
                        ),
                        style = MaterialTheme.typography.displayMedium,
                        color = DownCalcTheme.colors.primaryText
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = DownCalcTheme.colors.subtleBorder)
                    Spacer(modifier = Modifier.height(10.dp))

                    val kbSym = FileSizeUnit.KILOBYTE.displaySymbol(result.unitSystem)
                    val mbSym = FileSizeUnit.MEGABYTE.displaySymbol(result.unitSystem)
                    val gbSym = FileSizeUnit.GIGABYTE.displaySymbol(result.unitSystem)
                    val tbSym = FileSizeUnit.TERABYTE.displaySymbol(result.unitSystem)

                    MetricKeyValueRow(
                        label = "In $kbSym",
                        value = "${NumberFormatter.formatDecimal(result.inKilobytes, prefs.numberFormat)} $kbSym"
                    )
                    MetricKeyValueRow(
                        label = "In $mbSym",
                        value = "${NumberFormatter.formatDecimal(result.inMegabytes, prefs.numberFormat)} $mbSym"
                    )
                    MetricKeyValueRow(
                        label = "In $gbSym",
                        value = "${NumberFormatter.formatDecimal(result.inGigabytes, prefs.numberFormat)} $gbSym",
                        valueColor = DownCalcTheme.colors.primaryAccent
                    )
                    MetricKeyValueRow(
                        label = "In $tbSym",
                        value = "${NumberFormatter.formatDecimal(result.inTerabytes, prefs.numberFormat)} $tbSym"
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val shareSummary =
                            "In ${result.duration.toReadableSentence()} at ${state.speedInput} ${state.speedUnit.symbol}, you can download up to ${
                                NumberFormatter.formatFileSizeFromBits(result.totalBits, result.unitSystem, prefs.numberFormat)
                            }."
                        OutlinedButton(
                            onClick = {
                                haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                                ShareAndCopyHelper.copyText(context, "Download Capacity", shareSummary)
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
                                ShareAndCopyHelper.shareText(context, "DownCalc Capacity", shareSummary)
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
                                viewModel.saveCapacityToHistory()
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
}

@Composable
fun DeadlineScreen(
    viewModel: DownCalcViewModel,
    contentPadding: PaddingValues,
    onBack: () -> Unit
) {
    val state by viewModel.deadlineState.collectAsStateWithLifecycle()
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
                title = "Download Deadline Speed",
                subtitle = "Minimum average speed needed to finish before a deadline",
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
                    onValueChange = { viewModel.updateDeadlineInputs(fileSize = it) },
                    label = "File Size",
                    placeholder = "e.g. 20"
                ) {
                    FileSizeUnitDropdown(
                        selectedUnit = state.fileSizeUnit,
                        unitSystem = prefs.unitSystem,
                        onUnitSelected = { viewModel.updateDeadlineInputs(fileUnit = it) }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Time Remaining Until Deadline",
                    style = MaterialTheme.typography.titleMedium,
                    color = DownCalcTheme.colors.primaryText
                )
                Spacer(modifier = Modifier.height(8.dp))
                DurationThreePartInput(
                    hours = state.deadlineHoursInput,
                    minutes = state.deadlineMinutesInput,
                    seconds = "0",
                    onTimeChanged = { h, m, _ -> viewModel.updateDeadlineInputs(hours = h, minutes = m) }
                )
            }
        }

        if (state.errorMessage != null) {
            item { ErrorBanner(message = state.errorMessage!!) }
        }

        item {
            ProminentCalculateButton(
                text = "Calculate Minimum Speed",
                icon = Icons.Default.Calculate,
                onClick = {
                    haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                    viewModel.calculateDeadline()
                }
            )
        }

        state.result?.let { result ->
            item {
                RequiredSpeedResultCard(
                    title = "MINIMUM AVERAGE SPEED FOR DEADLINE",
                    result = result,
                    numberFormat = prefs.numberFormat,
                    onCopy = {
                        haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                        ShareAndCopyHelper.copyText(
                            context,
                            "Deadline Required Speed",
                            formatSpeedFinderShare(result, prefs.numberFormat)
                        )
                    },
                    onShare = {
                        haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                        ShareAndCopyHelper.shareText(
                            context,
                            "DownCalc Deadline Speed",
                            formatSpeedFinderShare(result, prefs.numberFormat)
                        )
                    }
                )
            }
        }
    }
}

private fun formatSpeedFinderShare(
    result: SpeedFinderResult,
    numberFormat: NumberFormatPreference
): String = buildString {
    appendLine("DownCalc — Required Speed Estimate")
    appendLine(
        "Primary: ${NumberFormatter.formatDecimal(result.primaryBitConversion.value, numberFormat)} ${result.primaryBitConversion.unit.symbol} (${
            NumberFormatter.formatDecimal(result.primaryByteConversion.value, numberFormat)
        } ${result.primaryByteConversion.unit.symbol})"
    )
}.trim()
