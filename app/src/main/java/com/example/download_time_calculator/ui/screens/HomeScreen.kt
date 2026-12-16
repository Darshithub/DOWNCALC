package com.example.download_time_calculator.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.download_time_calculator.R
import com.example.download_time_calculator.domain.engine.NumberFormatter
import com.example.download_time_calculator.domain.model.DownloadTimeResult
import com.example.download_time_calculator.domain.model.FileSizePreset
import com.example.download_time_calculator.domain.model.FileSizeUnit
import com.example.download_time_calculator.domain.model.NumberFormatPreference
import com.example.download_time_calculator.domain.model.SpeedPreset
import com.example.download_time_calculator.domain.model.SpeedUnit
import com.example.download_time_calculator.domain.model.UnitSystem
import com.example.download_time_calculator.ui.components.DownCalcCard
import com.example.download_time_calculator.ui.components.EfficiencyAdjustmentSection
import com.example.download_time_calculator.ui.components.ErrorBanner
import com.example.download_time_calculator.ui.components.FileSizeUnitDropdown
import com.example.download_time_calculator.ui.components.MetricKeyValueRow
import com.example.download_time_calculator.ui.components.NumericInputWithUnitRow
import com.example.download_time_calculator.ui.components.ProminentCalculateButton
import com.example.download_time_calculator.ui.components.ShareAndCopyHelper
import com.example.download_time_calculator.ui.components.SpeedUnitDropdown
import com.example.download_time_calculator.ui.components.UnitSystemBadge
import com.example.download_time_calculator.ui.components.triggerIfEnabled
import com.example.download_time_calculator.ui.theme.DownCalcTheme
import com.example.download_time_calculator.ui.viewmodel.DownCalcViewModel
import java.math.BigInteger

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    viewModel: DownCalcViewModel,
    contentPadding: PaddingValues,
    onOpenSpeedRange: () -> Unit
) {
    val state by viewModel.mainState.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val customSpeedPresets by viewModel.customSpeedPresets.collectAsStateWithLifecycle()
    val customFilePresets by viewModel.customFilePresets.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val haptics = LocalHapticFeedback.current

    val allSpeedPresets = remember(customSpeedPresets) { viewModel.allSpeedPresets() }
    val allFilePresets = remember(customFilePresets) { viewModel.allFilePresets() }

    var showEfficiencyCard by remember { mutableStateOf(false) }
    var showSaveSpeedPresetDialog by remember { mutableStateOf(false) }
    var showSaveFilePresetDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.downcalc_logo),
                        contentDescription = "DownCalc Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Column {
                        Text(
                            text = "DownCalc",
                            style = MaterialTheme.typography.headlineMedium,
                            color = DownCalcTheme.colors.primaryText
                        )
                        Text(
                            text = "Know Before You Download.",
                            style = MaterialTheme.typography.bodySmall,
                            color = DownCalcTheme.colors.secondaryText
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                UnitSystemBadge(
                    unitSystem = prefs.unitSystem,
                    onToggle = {
                        haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                        val next = if (prefs.unitSystem == UnitSystem.DECIMAL_SI) {
                            UnitSystem.BINARY_IEC
                        } else {
                            UnitSystem.DECIMAL_SI
                        }
                        viewModel.setUnitSystem(next)
                    }
                )
            }
        }

        // Unit System Banner
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DownCalcTheme.colors.secondaryBackground,
                border = BorderStroke(1.dp, DownCalcTheme.colors.subtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "${prefs.unitSystem.displayName}: ${prefs.unitSystem.description}",
                    style = MaterialTheme.typography.bodySmall,
                    color = DownCalcTheme.colors.secondaryText,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                )
            }
        }

        // File Size Input Card
        item {
            DownCalcCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "File Size",
                        style = MaterialTheme.typography.titleMedium,
                        color = DownCalcTheme.colors.primaryText
                    )
                    TextButton(
                        onClick = { showSaveFilePresetDialog = true },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save Preset", style = MaterialTheme.typography.labelMedium)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                NumericInputWithUnitRow(
                    value = state.fileSizeInput,
                    onValueChange = viewModel::updateMainFileSize,
                    label = "Size",
                    placeholder = "e.g. 50",
                    onDone = {
                        focusManager.clearFocus()
                        viewModel.calculateMain()
                    }
                ) {
                    FileSizeUnitDropdown(
                        selectedUnit = state.fileSizeUnit,
                        unitSystem = prefs.unitSystem,
                        onUnitSelected = viewModel::updateMainFileSizeUnit
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "File Size Presets",
                    style = MaterialTheme.typography.labelMedium,
                    color = DownCalcTheme.colors.secondaryText
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(allFilePresets, key = { it.id }) { preset ->
                        FilePresetChip(
                            preset = preset,
                            unitSystem = prefs.unitSystem,
                            selected = state.fileSizeInput == preset.value && state.fileSizeUnit == preset.unit,
                            onClick = {
                                haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                                viewModel.applyFilePreset(preset)
                            },
                            onRemoveCustom = if (preset.isCustom) {
                                { viewModel.removeCustomFilePreset(preset.id) }
                            } else null
                        )
                    }
                }
            }
        }

        // Download Speed Input Card
        item {
            DownCalcCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Internet Download Speed",
                            style = MaterialTheme.typography.titleMedium,
                            color = DownCalcTheme.colors.primaryText
                        )
                        Text(
                            text = if (state.speedUnit.isBit) {
                                "Bit-rate (${state.speedUnit.symbol}) • 8 Mbps = 1 MB/s"
                            } else {
                                "Byte-rate (${state.speedUnit.symbol}) • 1 MB/s = 8 Mbps"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (state.speedUnit.isBit) {
                                DownCalcTheme.colors.primaryAccent
                            } else {
                                DownCalcTheme.colors.secondaryAccent
                            }
                        )
                    }
                    TextButton(
                        onClick = { showSaveSpeedPresetDialog = true },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save Preset", style = MaterialTheme.typography.labelMedium)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                NumericInputWithUnitRow(
                    value = state.speedInput,
                    onValueChange = viewModel::updateMainSpeed,
                    label = "Speed",
                    placeholder = "e.g. 100",
                    onDone = {
                        focusManager.clearFocus()
                        viewModel.calculateMain()
                    }
                ) {
                    SpeedUnitDropdown(
                        selectedUnit = state.speedUnit,
                        onUnitSelected = viewModel::updateMainSpeedUnit
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Speed Presets",
                    style = MaterialTheme.typography.labelMedium,
                    color = DownCalcTheme.colors.secondaryText
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(allSpeedPresets, key = { it.id }) { preset ->
                        SpeedPresetChip(
                            preset = preset,
                            selected = state.speedInput == preset.value && state.speedUnit == preset.unit,
                            onClick = {
                                haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                                viewModel.applySpeedPreset(preset)
                            },
                            onRemoveCustom = if (preset.isCustom) {
                                { viewModel.removeCustomSpeedPreset(preset.id) }
                            } else null
                        )
                    }
                }
            }
        }

        // Network Overhead Adjustment Collapsible Card
        item {
            DownCalcCard(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable { showEfficiencyCard = !showEfficiencyCard },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = null,
                            tint = DownCalcTheme.colors.primaryAccent
                        )
                        Column {
                            Text(
                                text = "Network Efficiency Adjustment",
                                style = MaterialTheme.typography.titleSmall,
                                color = DownCalcTheme.colors.primaryText
                            )
                            Text(
                                text = if (state.efficiencyPercent == 100) {
                                    "100% (Theoretical full speed)"
                                } else {
                                    "${state.efficiencyPercent}% usable bandwidth"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = DownCalcTheme.colors.secondaryText
                            )
                        }
                    }
                    Icon(
                        imageVector = if (showEfficiencyCard) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (showEfficiencyCard) "Collapse" else "Expand",
                        tint = DownCalcTheme.colors.secondaryText
                    )
                }

                AnimatedVisibility(
                    visible = showEfficiencyCard,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(modifier = Modifier.padding(top = 10.dp)) {
                        EfficiencyAdjustmentSection(
                            efficiencyPercent = state.efficiencyPercent,
                            onEfficiencyChange = viewModel::updateMainEfficiency
                        )
                    }
                }
            }
        }

        // Error Banner
        if (state.errorMessage != null) {
            item {
                ErrorBanner(message = state.errorMessage!!)
            }
        }

        // Calculate Button
        item {
            ProminentCalculateButton(
                text = "Calculate Download Time",
                icon = Icons.Default.Calculate,
                onClick = {
                    focusManager.clearFocus()
                    haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                    viewModel.calculateMain()
                }
            )
        }

        // Smart Result Card
        state.result?.let { result ->
            item {
                SmartResultCard(
                    result = result,
                    isDetailed = state.isDetailedView,
                    savedToHistory = state.savedToHistory,
                    numberFormat = prefs.numberFormat,
                    onToggleDetail = viewModel::toggleMainResultDetail,
                    onCopy = {
                        haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                        val summary = buildShareText(result, prefs.numberFormat)
                        ShareAndCopyHelper.copyText(context, "DownCalc Result", summary)
                    },
                    onShare = {
                        haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                        val summary = buildShareText(result, prefs.numberFormat)
                        ShareAndCopyHelper.shareText(context, "DownCalc Estimate", summary)
                    },
                    onSaveHistory = {
                        haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                        viewModel.saveMainToHistory()
                    },
                    onRecalculate = {
                        focusManager.clearFocus()
                        haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                        viewModel.calculateMain()
                    }
                )
            }
        }

        // Quick Calculations
        item {
            DownCalcCard {
                Text(
                    text = "Quick Calculations",
                    style = MaterialTheme.typography.titleMedium,
                    color = DownCalcTheme.colors.primaryText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Tap any scenario for instant download time",
                    style = MaterialTheme.typography.bodySmall,
                    color = DownCalcTheme.colors.secondaryText
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickScenarioChip("1 GB @ 10 Mbps") {
                        haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                        viewModel.applyQuickCalculation("1", FileSizeUnit.GIGABYTE, "10", SpeedUnit.MBPS)
                    }
                    QuickScenarioChip("10 GB @ 50 Mbps") {
                        haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                        viewModel.applyQuickCalculation("10", FileSizeUnit.GIGABYTE, "50", SpeedUnit.MBPS)
                    }
                    QuickScenarioChip("50 GB @ 100 Mbps") {
                        haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                        viewModel.applyQuickCalculation("50", FileSizeUnit.GIGABYTE, "100", SpeedUnit.MBPS)
                    }
                    QuickScenarioChip("100 GB @ 200 Mbps") {
                        haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                        viewModel.applyQuickCalculation("100", FileSizeUnit.GIGABYTE, "200", SpeedUnit.MBPS)
                    }
                }
            }
        }

        // Shortcut to Min/Avg/Max Speed Range
        item {
            DownCalcCard(
                containerColor = DownCalcTheme.colors.secondaryBackground,
                modifier = Modifier.clickable { onOpenSpeedRange() }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DownCalcTheme.colors.secondaryAccent.copy(alpha = 0.18f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Speed,
                                    contentDescription = null,
                                    tint = DownCalcTheme.colors.secondaryAccent
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Speed Fluctuates? Try Min / Avg / Max",
                                style = MaterialTheme.typography.titleSmall,
                                color = DownCalcTheme.colors.primaryText
                            )
                            Text(
                                text = "Compare slowest, average, and fastest connection times",
                                style = MaterialTheme.typography.bodySmall,
                                color = DownCalcTheme.colors.secondaryText
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSaveSpeedPresetDialog) {
        ConfirmSavePresetDialog(
            title = "Save Speed Preset",
            body = "Save ${state.speedInput} ${state.speedUnit.symbol} as a quick one-tap preset?",
            onConfirm = {
                viewModel.addCustomSpeedPreset(state.speedInput, state.speedUnit)
                showSaveSpeedPresetDialog = false
            },
            onDismiss = { showSaveSpeedPresetDialog = false }
        )
    }

    if (showSaveFilePresetDialog) {
        ConfirmSavePresetDialog(
            title = "Save File Size Preset",
            body = "Save ${state.fileSizeInput} ${state.fileSizeUnit.displaySymbol(prefs.unitSystem)} as a quick one-tap preset?",
            onConfirm = {
                viewModel.addCustomFilePreset(state.fileSizeInput, state.fileSizeUnit)
                showSaveFilePresetDialog = false
            },
            onDismiss = { showSaveFilePresetDialog = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SmartResultCard(
    result: DownloadTimeResult,
    isDetailed: Boolean,
    savedToHistory: Boolean,
    numberFormat: NumberFormatPreference,
    onToggleDetail: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onSaveHistory: () -> Unit,
    onRecalculate: () -> Unit
) {
    DownCalcCard(
        containerColor = DownCalcTheme.colors.cardElevated,
        borderColor = DownCalcTheme.colors.primaryAccent.copy(alpha = 0.45f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "DOWNLOAD TIME",
                style = MaterialTheme.typography.labelLarge,
                color = DownCalcTheme.colors.primaryAccent,
                letterSpacing = 1.sp
            )
            FilterChip(
                selected = isDetailed,
                onClick = onToggleDetail,
                label = {
                    Text(if (isDetailed) "Detailed" else "Compact")
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = DownCalcTheme.colors.primaryAccent.copy(alpha = 0.2f),
                    selectedLabelColor = DownCalcTheme.colors.primaryAccent
                ),
                modifier = Modifier.heightIn(min = 40.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Large Primary Result
        if (result.duration.isSubSecond) {
            Text(
                text = "< 1 SECOND",
                style = MaterialTheme.typography.displayMedium,
                color = DownCalcTheme.colors.success
            )
            Text(
                text = "${NumberFormatter.formatDecimal(result.duration.totalSecondsExact, numberFormat, 3)} seconds",
                style = MaterialTheme.typography.bodyMedium,
                color = DownCalcTheme.colors.secondaryText
            )
        } else {
            val dur = result.duration
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (dur.hours > BigInteger.ZERO) {
                    DurationHeroLine(
                        value = dur.hours.toString().padStart(2, '0'),
                        label = if (dur.hours == BigInteger.ONE) "HOUR" else "HOURS"
                    )
                }
                if (dur.minutes > 0 || dur.hours > BigInteger.ZERO) {
                    DurationHeroLine(
                        value = dur.minutes.toString().padStart(2, '0'),
                        label = if (dur.minutes == 1) "MINUTE" else "MINUTES"
                    )
                }
                DurationHeroLine(
                    value = dur.seconds.toString().padStart(2, '0'),
                    label = if (dur.seconds == 1) "SECOND" else "SECONDS"
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${dur.toReadableSentence()} (${dur.toClockString()})",
                style = MaterialTheme.typography.bodyMedium,
                color = DownCalcTheme.colors.success,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = DownCalcTheme.colors.subtleBorder)
        Spacer(modifier = Modifier.height(10.dp))

        MetricKeyValueRow("File Size", result.fileSizeLabel)
        MetricKeyValueRow("Download Speed", result.speedLabel)
        MetricKeyValueRow(
            label = "Equivalent Speed",
            value = "${NumberFormatter.formatDecimal(result.equivalentMbps, numberFormat)} Mbps • ${NumberFormatter.formatDecimal(result.equivalentMBps, numberFormat)} MB/s",
            valueColor = DownCalcTheme.colors.primaryAccent
        )

        AnimatedVisibility(visible = isDetailed) {
            Column(modifier = Modifier.padding(top = 4.dp)) {
                if (result.efficiencyPercent < 100) {
                    MetricKeyValueRow(
                        label = "Effective (${result.efficiencyPercent}%)",
                        value = "${NumberFormatter.formatDecimal(result.effectiveMbps, numberFormat)} Mbps • ${NumberFormatter.formatDecimal(result.effectiveMBps, numberFormat)} MB/s",
                        valueColor = DownCalcTheme.colors.warning
                    )
                }
                MetricKeyValueRow(
                    label = "Total Seconds",
                    value = "${NumberFormatter.formatDecimal(result.duration.totalSecondsExact, numberFormat)} s"
                )
                MetricKeyValueRow(
                    label = "Total Minutes",
                    value = "${NumberFormatter.formatDecimal(result.totalMinutes, numberFormat)} min"
                )
                MetricKeyValueRow(
                    label = "Total Hours",
                    value = "${NumberFormatter.formatDecimal(result.totalHours, numberFormat)} hr"
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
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
            OutlinedButton(
                onClick = onSaveHistory,
                modifier = Modifier.heightIn(min = 48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = if (savedToHistory) Icons.Default.BookmarkAdded else Icons.Default.BookmarkAdd,
                    contentDescription = null,
                    tint = if (savedToHistory) DownCalcTheme.colors.success else DownCalcTheme.colors.primaryAccent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (savedToHistory) "Saved" else "Save")
            }
            OutlinedButton(
                onClick = onRecalculate,
                modifier = Modifier.heightIn(min = 48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Recalc")
            }
        }
    }
}

@Composable
private fun DurationHeroLine(value: String, label: String) {
    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.displayMedium,
            color = DownCalcTheme.colors.primaryText
        )
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = DownCalcTheme.colors.secondaryText,
            modifier = Modifier.padding(bottom = 5.dp)
        )
    }
}

@Composable
private fun SpeedPresetChip(
    preset: SpeedPreset,
    selected: Boolean,
    onClick: () -> Unit,
    onRemoveCustom: (() -> Unit)?
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(preset.label) },
        trailingIcon = if (onRemoveCustom != null) {
            {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Remove preset",
                    modifier = Modifier
                        .size(16.dp)
                        .clickable { onRemoveCustom() }
                )
            }
        } else null,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = DownCalcTheme.colors.primaryAccent.copy(alpha = 0.22f),
            selectedLabelColor = DownCalcTheme.colors.primaryAccent
        ),
        modifier = Modifier.heightIn(min = 48.dp)
    )
}

@Composable
private fun FilePresetChip(
    preset: FileSizePreset,
    unitSystem: UnitSystem,
    selected: Boolean,
    onClick: () -> Unit,
    onRemoveCustom: (() -> Unit)?
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(preset.label(unitSystem)) },
        trailingIcon = if (onRemoveCustom != null) {
            {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Remove preset",
                    modifier = Modifier
                        .size(16.dp)
                        .clickable { onRemoveCustom() }
                )
            }
        } else null,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = DownCalcTheme.colors.secondaryAccent.copy(alpha = 0.22f),
            selectedLabelColor = DownCalcTheme.colors.secondaryAccent
        ),
        modifier = Modifier.heightIn(min = 48.dp)
    )
}

@Composable
private fun QuickScenarioChip(label: String, onClick: () -> Unit) {
    AssistChip(
        onClick = onClick,
        label = { Text(label) },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = DownCalcTheme.colors.secondaryBackground,
            labelColor = DownCalcTheme.colors.primaryText
        ),
        modifier = Modifier.heightIn(min = 48.dp)
    )
}

@Composable
private fun ConfirmSavePresetDialog(
    title: String,
    body: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DownCalcTheme.colors.cardElevated,
        title = { Text(title) },
        text = { Text(body) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Save", color = DownCalcTheme.colors.primaryAccent)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

private fun buildShareText(result: DownloadTimeResult, numberFormat: NumberFormatPreference): String {
    return buildString {
        appendLine("DownCalc — Download Estimate")
        appendLine("Download Time: ${result.duration.toReadableSentence()} (${result.duration.toClockString()})")
        appendLine("File Size: ${result.fileSizeLabel}")
        appendLine("Speed: ${result.speedLabel}")
        appendLine(
            "Equivalent: ${NumberFormatter.formatDecimal(result.equivalentMbps, numberFormat)} Mbps (${
                NumberFormatter.formatDecimal(
                    result.equivalentMBps,
                    numberFormat
                )
            } MB/s)"
        )
        if (result.efficiencyPercent < 100) {
            appendLine("Efficiency: ${result.efficiencyPercent}%")
        }
    }.trim()
}
