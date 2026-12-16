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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.download_time_calculator.domain.engine.NumberFormatter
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
fun SpeedConverterScreen(
    viewModel: DownCalcViewModel,
    contentPadding: PaddingValues,
    onBack: () -> Unit
) {
    val state by viewModel.converterState.collectAsStateWithLifecycle()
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
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CalculatorSubScreenHeader(
                title = "Internet Speed Converter",
                subtitle = "Convert between bits/sec and bytes/sec (1 Byte = 8 bits)",
                onBack = onBack
            )
        }

        item {
            DownCalcCard {
                NumericInputWithUnitRow(
                    value = state.valueInput,
                    onValueChange = { viewModel.updateConverterInput(it, state.fromUnit) },
                    label = "Speed Value",
                    placeholder = "e.g. 100"
                ) {
                    SpeedUnitDropdown(
                        selectedUnit = state.fromUnit,
                        onUnitSelected = { viewModel.updateConverterInput(state.valueInput, it) }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                            viewModel.quickSwapMbpsAndMBps(toMBps = true)
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Mbps → MB/s")
                    }
                    OutlinedButton(
                        onClick = {
                            haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                            viewModel.quickSwapMbpsAndMBps(toMBps = false)
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("MB/s → Mbps")
                    }
                }
            }
        }

        if (state.errorMessage != null) {
            item { ErrorBanner(message = state.errorMessage!!) }
        }

        items(state.conversions, key = { it.unit.name }) { item ->
            val formatted = NumberFormatter.formatDecimal(item.value, prefs.numberFormat)
            val isSource = item.isHighlighted
            DownCalcCard(
                containerColor = if (isSource) DownCalcTheme.colors.cardElevated else DownCalcTheme.colors.cardBackground,
                borderColor = if (isSource) DownCalcTheme.colors.primaryAccent.copy(alpha = 0.5f) else DownCalcTheme.colors.subtleBorder,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${item.unit.symbol} — ${item.unit.fullName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (item.unit.isBit) DownCalcTheme.colors.primaryAccent else DownCalcTheme.colors.secondaryAccent
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "$formatted ${item.unit.symbol}",
                            style = MaterialTheme.typography.titleLarge,
                            color = DownCalcTheme.colors.primaryText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(
                        onClick = {
                            haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                            ShareAndCopyHelper.copyText(
                                context,
                                item.unit.symbol,
                                "$formatted ${item.unit.symbol}"
                            )
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy ${item.unit.symbol}",
                            tint = DownCalcTheme.colors.primaryText
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PauseResumeScreen(
    viewModel: DownCalcViewModel,
    contentPadding: PaddingValues,
    onBack: () -> Unit
) {
    val state by viewModel.pauseResumeState.collectAsStateWithLifecycle()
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
                title = "Pause & Resume Estimator",
                subtitle = "Calculate remaining time for a partially completed download",
                onBack = onBack
            )
        }

        item {
            DownCalcCard {
                Text(
                    text = "Download Progress (${prefs.unitSystem.shortLabel})",
                    style = MaterialTheme.typography.titleMedium,
                    color = DownCalcTheme.colors.primaryText
                )
                Spacer(modifier = Modifier.height(8.dp))
                NumericInputWithUnitRow(
                    value = state.originalSizeInput,
                    onValueChange = { viewModel.updatePauseResume(originalSize = it) },
                    label = "Original File Size",
                    placeholder = "e.g. 50"
                ) {
                    FileSizeUnitDropdown(
                        selectedUnit = state.originalUnit,
                        unitSystem = prefs.unitSystem,
                        onUnitSelected = { viewModel.updatePauseResume(originalUnit = it) }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                NumericInputWithUnitRow(
                    value = state.downloadedSizeInput,
                    onValueChange = { viewModel.updatePauseResume(downloadedSize = it) },
                    label = "Already Downloaded",
                    placeholder = "e.g. 18.5"
                ) {
                    FileSizeUnitDropdown(
                        selectedUnit = state.downloadedUnit,
                        unitSystem = prefs.unitSystem,
                        onUnitSelected = { viewModel.updatePauseResume(downloadedUnit = it) }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                NumericInputWithUnitRow(
                    value = state.speedInput,
                    onValueChange = { viewModel.updatePauseResume(speed = it) },
                    label = "Current Speed",
                    placeholder = "e.g. 50"
                ) {
                    SpeedUnitDropdown(
                        selectedUnit = state.speedUnit,
                        onUnitSelected = { viewModel.updatePauseResume(speedUnit = it) }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                EfficiencyAdjustmentSection(
                    efficiencyPercent = state.efficiencyPercent,
                    onEfficiencyChange = { viewModel.updatePauseResume(efficiency = it) }
                )
            }
        }

        if (state.errorMessage != null) {
            item { ErrorBanner(message = state.errorMessage!!) }
        }

        item {
            ProminentCalculateButton(
                text = "Calculate Remaining Time",
                icon = Icons.Default.Calculate,
                onClick = {
                    haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                    viewModel.calculatePauseResume()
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
                        text = "REMAINING DOWNLOAD TIME",
                        style = MaterialTheme.typography.labelLarge,
                        color = DownCalcTheme.colors.success
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = result.remainingDuration.toReadableSentence(),
                        style = MaterialTheme.typography.displaySmall,
                        color = DownCalcTheme.colors.primaryText
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    val progressFloat = (result.completionPercent.toFloat() / 100f).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { progressFloat },
                        color = DownCalcTheme.colors.success,
                        trackColor = DownCalcTheme.colors.subtleBorder,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${NumberFormatter.formatDecimal(result.completionPercent, prefs.numberFormat)}% completed",
                        style = MaterialTheme.typography.bodySmall,
                        color = DownCalcTheme.colors.success
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = DownCalcTheme.colors.subtleBorder)
                    Spacer(modifier = Modifier.height(8.dp))

                    MetricKeyValueRow(
                        label = "Remaining Size",
                        value = NumberFormatter.formatFileSizeFromBits(
                            result.remainingSizeBits,
                            prefs.unitSystem,
                            prefs.numberFormat
                        ),
                        valueColor = DownCalcTheme.colors.primaryAccent
                    )
                    MetricKeyValueRow(
                        label = "Downloaded",
                        value = NumberFormatter.formatFileSizeFromBits(
                            result.downloadedSizeBits,
                            prefs.unitSystem,
                            prefs.numberFormat
                        )
                    )
                    MetricKeyValueRow(
                        label = "Resume Speed",
                        value = "${NumberFormatter.formatDecimal(result.speedMbps, prefs.numberFormat)} Mbps (${
                            NumberFormatter.formatDecimal(result.speedMBps, prefs.numberFormat)
                        } MB/s)"
                    )
                }
            }
        }
    }
}

@Composable
fun SpeedComparisonScreen(
    viewModel: DownCalcViewModel,
    contentPadding: PaddingValues,
    onBack: () -> Unit
) {
    val state by viewModel.comparisonState.collectAsStateWithLifecycle()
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
                title = "Speed Comparison Mode",
                subtitle = "Compare download durations side by side for the same file",
                onBack = onBack
            )
        }

        item {
            DownCalcCard {
                Text(
                    text = "Target File (${prefs.unitSystem.shortLabel})",
                    style = MaterialTheme.typography.titleMedium,
                    color = DownCalcTheme.colors.primaryText
                )
                Spacer(modifier = Modifier.height(8.dp))
                NumericInputWithUnitRow(
                    value = state.fileSizeInput,
                    onValueChange = { viewModel.updateComparisonFileSize(it, state.fileSizeUnit) },
                    label = "File Size",
                    placeholder = "e.g. 50"
                ) {
                    FileSizeUnitDropdown(
                        selectedUnit = state.fileSizeUnit,
                        unitSystem = prefs.unitSystem,
                        onUnitSelected = { viewModel.updateComparisonFileSize(state.fileSizeInput, it) }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Add Speed to Compare",
                    style = MaterialTheme.typography.labelLarge,
                    color = DownCalcTheme.colors.primaryText
                )
                Spacer(modifier = Modifier.height(6.dp))
                NumericInputWithUnitRow(
                    value = state.newSpeedInput,
                    onValueChange = { viewModel.updateComparisonNewSpeed(it, state.newSpeedUnit) },
                    label = "Speed",
                    placeholder = "e.g. 250"
                ) {
                    SpeedUnitDropdown(
                        selectedUnit = state.newSpeedUnit,
                        onUnitSelected = { viewModel.updateComparisonNewSpeed(state.newSpeedInput, it) }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                        viewModel.addComparisonSpeed()
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DownCalcTheme.colors.primaryAccent,
                        contentColor = Color(0xFF061626)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Speed", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (state.errorMessage != null) {
            item { ErrorBanner(message = state.errorMessage!!) }
        }

        items(state.rows, key = { it.id }) { row ->
            val isFastest = row == state.rows.firstOrNull()
            DownCalcCard(
                containerColor = if (isFastest) DownCalcTheme.colors.cardElevated else DownCalcTheme.colors.cardBackground,
                borderColor = if (isFastest) DownCalcTheme.colors.success.copy(alpha = 0.55f) else DownCalcTheme.colors.subtleBorder
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${NumberFormatter.formatDecimal(row.speedValue, prefs.numberFormat)} ${row.speedUnit.symbol}",
                                style = MaterialTheme.typography.titleLarge,
                                color = if (isFastest) DownCalcTheme.colors.success else DownCalcTheme.colors.primaryAccent
                            )
                            if (isFastest) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = DownCalcTheme.colors.success.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, DownCalcTheme.colors.success.copy(alpha = 0.4f))
                                ) {
                                    Text(
                                        text = "FASTEST",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DownCalcTheme.colors.success,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = row.duration.toReadableSentence(),
                            style = MaterialTheme.typography.titleMedium,
                            color = DownCalcTheme.colors.primaryText
                        )
                        Text(
                            text = "${NumberFormatter.formatDecimal(row.speedMbps, prefs.numberFormat)} Mbps • ${
                                NumberFormatter.formatDecimal(row.speedMBps, prefs.numberFormat)
                            } MB/s",
                            style = MaterialTheme.typography.bodySmall,
                            color = DownCalcTheme.colors.secondaryText
                        )
                    }
                    if (state.rows.size > 1) {
                        IconButton(
                            onClick = { viewModel.removeComparisonSpeed(row.id) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Remove speed",
                                tint = DownCalcTheme.colors.secondaryText
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(DownCalcTheme.colors.secondaryBackground)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(row.relativeRatioToSlowest)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (isFastest) DownCalcTheme.colors.success else DownCalcTheme.colors.primaryAccent
                            )
                    )
                }
            }
        }
    }
}
