package com.example.download_time_calculator.ui.screens.calculators

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.download_time_calculator.domain.engine.NumberFormatter
import com.example.download_time_calculator.domain.model.BatchMode
import com.example.download_time_calculator.domain.model.FluctuationProfile
import com.example.download_time_calculator.ui.components.DownCalcCard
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
fun BatchCalculatorScreen(
    viewModel: DownCalcViewModel,
    contentPadding: PaddingValues,
    onBack: () -> Unit
) {
    val state by viewModel.batchState.collectAsStateWithLifecycle()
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
                title = "Batch Download Queue",
                subtitle = "Calculate sequential or parallel multi-file downloads",
                onBack = onBack
            )
        }

        // Connection & Mode Card
        item {
            DownCalcCard {
                Text(
                    text = "Connection Speed & Mode",
                    style = MaterialTheme.typography.titleMedium,
                    color = DownCalcTheme.colors.primaryText
                )
                Spacer(modifier = Modifier.height(8.dp))
                NumericInputWithUnitRow(
                    value = state.speedInput,
                    onValueChange = { viewModel.updateBatchSpeed(it, state.speedUnit) },
                    label = "Total Speed",
                    placeholder = "e.g. 100"
                ) {
                    SpeedUnitDropdown(
                        selectedUnit = state.speedUnit,
                        onUnitSelected = { viewModel.updateBatchSpeed(state.speedInput, it) }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Download Mode",
                    style = MaterialTheme.typography.labelLarge,
                    color = DownCalcTheme.colors.primaryText
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BatchMode.entries.forEach { mode ->
                        FilterChip(
                            selected = state.mode == mode,
                            onClick = {
                                haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                                viewModel.updateBatchMode(mode)
                            },
                            label = { Text(mode.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DownCalcTheme.colors.primaryAccent.copy(alpha = 0.22f),
                                selectedLabelColor = DownCalcTheme.colors.primaryAccent
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = state.mode.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = DownCalcTheme.colors.secondaryText
                )

                Spacer(modifier = Modifier.height(10.dp))
                EfficiencyAdjustmentSection(
                    efficiencyPercent = state.efficiencyPercent,
                    onEfficiencyChange = viewModel::updateBatchEfficiency
                )
            }
        }

        // Add File Card
        item {
            DownCalcCard {
                Text(
                    text = "Add File to Queue",
                    style = MaterialTheme.typography.titleMedium,
                    color = DownCalcTheme.colors.primaryText
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = state.newFileName,
                    onValueChange = { viewModel.updateBatchNewFile(it, state.newFileSize, state.newFileUnit) },
                    label = { Text("File Name (e.g. Game, Patch, DLC)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DownCalcTheme.colors.primaryAccent,
                        unfocusedBorderColor = DownCalcTheme.colors.subtleBorder,
                        focusedContainerColor = DownCalcTheme.colors.secondaryBackground,
                        unfocusedContainerColor = DownCalcTheme.colors.secondaryBackground
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                NumericInputWithUnitRow(
                    value = state.newFileSize,
                    onValueChange = { viewModel.updateBatchNewFile(state.newFileName, it, state.newFileUnit) },
                    label = "File Size",
                    placeholder = "e.g. 25"
                ) {
                    FileSizeUnitDropdown(
                        selectedUnit = state.newFileUnit,
                        unitSystem = prefs.unitSystem,
                        onUnitSelected = { viewModel.updateBatchNewFile(state.newFileName, state.newFileSize, it) }
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                        viewModel.addBatchFile()
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DownCalcTheme.colors.secondaryAccent,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add File", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Queue Items
        items(state.entries, key = { it.id }) { entry ->
            val matchingResult = state.result?.fileResults?.find { it.entry.id == entry.id }
            DownCalcCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${entry.name} — ${entry.sizeInput} ${entry.unit.displaySymbol(prefs.unitSystem)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = DownCalcTheme.colors.primaryText
                        )
                        matchingResult?.let { fr ->
                            Text(
                                text = "Est. time: ${fr.duration.toReadableSentence()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = DownCalcTheme.colors.primaryAccent
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                            viewModel.removeBatchFile(entry.id)
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Remove ${entry.name}",
                            tint = DownCalcTheme.colors.danger
                        )
                    }
                }
            }
        }

        if (state.errorMessage != null) {
            item { ErrorBanner(message = state.errorMessage!!) }
        }

        item {
            ProminentCalculateButton(
                text = "Recalculate Batch",
                icon = Icons.Default.Calculate,
                onClick = {
                    haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                    viewModel.calculateBatch()
                }
            )
        }

        state.result?.let { result ->
            item {
                DownCalcCard(
                    containerColor = DownCalcTheme.colors.cardElevated,
                    borderColor = DownCalcTheme.colors.primaryAccent.copy(alpha = 0.45f)
                ) {
                    Text(
                        text = "BATCH SUMMARY (${result.mode.displayName.uppercase()})",
                        style = MaterialTheme.typography.labelLarge,
                        color = DownCalcTheme.colors.primaryAccent
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = result.totalDuration.toReadableSentence(),
                        style = MaterialTheme.typography.displaySmall,
                        color = DownCalcTheme.colors.primaryText
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = DownCalcTheme.colors.subtleBorder)
                    Spacer(modifier = Modifier.height(8.dp))

                    MetricKeyValueRow(
                        label = "Files in Queue",
                        value = "${result.fileResults.size}"
                    )
                    MetricKeyValueRow(
                        label = "Combined Size",
                        value = NumberFormatter.formatFileSizeFromBits(
                            result.totalSizeBits,
                            prefs.unitSystem,
                            prefs.numberFormat
                        )
                    )
                    MetricKeyValueRow(
                        label = "Effective Bandwidth",
                        value = "${NumberFormatter.formatDecimal(result.averageSpeedMbps, prefs.numberFormat)} Mbps (${
                            NumberFormatter.formatDecimal(result.averageSpeedMBps, prefs.numberFormat)
                        } MB/s)",
                        valueColor = DownCalcTheme.colors.success
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DownCalcTheme.colors.secondaryBackground,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = result.assumptionNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = DownCalcTheme.colors.secondaryText,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val shareSummary = buildString {
                            appendLine("DownCalc — Batch Download (${result.mode.displayName})")
                            appendLine("Total Time: ${result.totalDuration.toReadableSentence()}")
                            appendLine(
                                "Total Size: ${
                                    NumberFormatter.formatFileSizeFromBits(
                                        result.totalSizeBits,
                                        prefs.unitSystem,
                                        prefs.numberFormat
                                    )
                                }"
                            )
                            result.fileResults.forEach {
                                appendLine("• ${it.entry.name} (${it.entry.sizeInput} ${it.entry.unit.displaySymbol(prefs.unitSystem)}): ${it.duration.toReadableSentence()}")
                            }
                        }.trim()
                        OutlinedButton(
                            onClick = { ShareAndCopyHelper.copyText(context, "Batch Estimate", shareSummary) },
                            modifier = Modifier.heightIn(min = 48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy")
                        }
                        OutlinedButton(
                            onClick = { ShareAndCopyHelper.shareText(context, "DownCalc Batch", shareSummary) },
                            modifier = Modifier.heightIn(min = 48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share")
                        }
                        OutlinedButton(
                            onClick = { viewModel.saveBatchToHistory() },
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpeedSimulatorScreen(
    viewModel: DownCalcViewModel,
    contentPadding: PaddingValues,
    onBack: () -> Unit
) {
    val state by viewModel.simulatorState.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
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
                title = "Speed Fluctuation Simulator",
                subtitle = "Variable-speed download model (offline simulation)",
                onBack = onBack
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DownCalcTheme.colors.warning.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, DownCalcTheme.colors.warning.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = DownCalcTheme.colors.warning,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Simulation only — models theoretical fluctuations around your entered values, not live Wi-Fi or cellular measurements.",
                        style = MaterialTheme.typography.bodySmall,
                        color = DownCalcTheme.colors.primaryText
                    )
                }
            }
        }

        item {
            DownCalcCard {
                Text(
                    text = "File & Speed Parameters",
                    style = MaterialTheme.typography.titleMedium,
                    color = DownCalcTheme.colors.primaryText
                )
                Spacer(modifier = Modifier.height(8.dp))
                NumericInputWithUnitRow(
                    value = state.fileSizeInput,
                    onValueChange = { viewModel.updateSimulatorInputs(fileSize = it) },
                    label = "File Size",
                    placeholder = "e.g. 25"
                ) {
                    FileSizeUnitDropdown(
                        selectedUnit = state.fileSizeUnit,
                        unitSystem = prefs.unitSystem,
                        onUnitSelected = { viewModel.updateSimulatorInputs(fileUnit = it) }
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                NumericInputWithUnitRow(
                    value = state.minSpeedInput,
                    onValueChange = { viewModel.updateSimulatorInputs(minSpeed = it) },
                    label = "Minimum Speed",
                    placeholder = "e.g. 25"
                ) {
                    SpeedUnitDropdown(
                        selectedUnit = state.minSpeedUnit,
                        onUnitSelected = { viewModel.updateSimulatorInputs(minUnit = it) }
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                NumericInputWithUnitRow(
                    value = state.avgSpeedInput,
                    onValueChange = { viewModel.updateSimulatorInputs(avgSpeed = it) },
                    label = "Expected Avg Speed",
                    placeholder = "e.g. 60"
                ) {
                    SpeedUnitDropdown(
                        selectedUnit = state.avgSpeedUnit,
                        onUnitSelected = { viewModel.updateSimulatorInputs(avgUnit = it) }
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                NumericInputWithUnitRow(
                    value = state.maxSpeedInput,
                    onValueChange = { viewModel.updateSimulatorInputs(maxSpeed = it) },
                    label = "Maximum Speed",
                    placeholder = "e.g. 100"
                ) {
                    SpeedUnitDropdown(
                        selectedUnit = state.maxSpeedUnit,
                        onUnitSelected = { viewModel.updateSimulatorInputs(maxUnit = it) }
                    )
                }
            }
        }

        item {
            DownCalcCard {
                Text(
                    text = "Fluctuation Profile",
                    style = MaterialTheme.typography.titleMedium,
                    color = DownCalcTheme.colors.primaryText
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FluctuationProfile.entries.forEach { profile ->
                        FilterChip(
                            selected = state.profile == profile,
                            onClick = { viewModel.updateSimulatorInputs(profile = profile) },
                            label = { Text(profile.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DownCalcTheme.colors.warning.copy(alpha = 0.22f),
                                selectedLabelColor = DownCalcTheme.colors.warning
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = state.profile.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = DownCalcTheme.colors.secondaryText
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Variable-Speed Step Model",
                            style = MaterialTheme.typography.titleSmall,
                            color = DownCalcTheme.colors.primaryText
                        )
                        Text(
                            text = "Models 20 download chunks using a reproducible seed",
                            style = MaterialTheme.typography.bodySmall,
                            color = DownCalcTheme.colors.secondaryText
                        )
                    }
                    Switch(
                        checked = state.useAdvancedModel,
                        onCheckedChange = { viewModel.updateSimulatorInputs(useAdvanced = it) }
                    )
                }
                if (state.useAdvancedModel) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = state.seedInput,
                        onValueChange = { raw ->
                            viewModel.updateSimulatorInputs(seedInput = raw.filter { it.isDigit() })
                        },
                        label = { Text("Reproducible Random Seed") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        if (state.errorMessage != null) {
            item { ErrorBanner(message = state.errorMessage!!) }
        }

        item {
            ProminentCalculateButton(
                text = "Run Simulation",
                icon = Icons.Default.PlayArrow,
                onClick = {
                    haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                    viewModel.runSimulation()
                }
            )
        }

        state.result?.let { result ->
            item {
                DownCalcCard(
                    containerColor = DownCalcTheme.colors.cardElevated,
                    borderColor = DownCalcTheme.colors.warning.copy(alpha = 0.5f)
                ) {
                    Text(
                        text = if (state.useAdvancedModel) "SIMULATED DOWNLOAD RESULT" else "AVERAGE SPEED ESTIMATE",
                        style = MaterialTheme.typography.labelLarge,
                        color = DownCalcTheme.colors.warning
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val shownDuration = if (state.useAdvancedModel) {
                        result.simulatedDuration
                    } else {
                        result.basicEstimatedDuration
                    }
                    Text(
                        text = shownDuration.toReadableSentence(),
                        style = MaterialTheme.typography.displaySmall,
                        color = DownCalcTheme.colors.primaryText
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = DownCalcTheme.colors.subtleBorder)
                    Spacer(modifier = Modifier.height(8.dp))

                    MetricKeyValueRow(
                        label = "Baseline (Avg Speed)",
                        value = result.basicEstimatedDuration.toReadableSentence()
                    )
                    if (state.useAdvancedModel) {
                        MetricKeyValueRow(
                            label = "Simulated Completion",
                            value = result.simulatedDuration.toReadableSentence(),
                            valueColor = DownCalcTheme.colors.warning
                        )
                        MetricKeyValueRow(
                            label = "Avg Simulated Speed",
                            value = "${NumberFormatter.formatDecimal(result.averageSimulatedSpeedMbps, prefs.numberFormat)} Mbps (${
                                NumberFormatter.formatDecimal(result.averageSimulatedSpeedMBps, prefs.numberFormat)
                            } MB/s)",
                            valueColor = DownCalcTheme.colors.primaryAccent
                        )
                        MetricKeyValueRow(
                            label = "Observed Range",
                            value = "${NumberFormatter.formatDecimal(result.minObservedMbps, prefs.numberFormat)} – ${
                                NumberFormatter.formatDecimal(result.maxObservedMbps, prefs.numberFormat)
                            } Mbps"
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Simulated Speed Timeline (Seed #${result.seed})",
                            style = MaterialTheme.typography.labelMedium,
                            color = DownCalcTheme.colors.secondaryText
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        val maxMbps = result.maxObservedMbps.toFloat().coerceAtLeast(1f)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(68.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            result.steps.forEach { step ->
                                val barFraction = (step.instantSpeedMbps.toFloat() / maxMbps).coerceIn(0.12f, 1f)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height((60f * barFraction).dp)
                                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                        .background(DownCalcTheme.colors.primaryAccent.copy(alpha = 0.85f))
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { 1f },
                            color = DownCalcTheme.colors.success,
                            trackColor = DownCalcTheme.colors.subtleBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "100% simulated progress across ${result.steps.size} intervals",
                            style = MaterialTheme.typography.bodySmall,
                            color = DownCalcTheme.colors.success
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { viewModel.saveSimulationToHistory() },
                        modifier = Modifier.heightIn(min = 48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = if (state.savedToHistory) Icons.Default.BookmarkAdded else Icons.Default.BookmarkAdd,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (state.savedToHistory) "Saved to History" else "Save Simulation")
                    }
                }
            }
        }
    }
}
