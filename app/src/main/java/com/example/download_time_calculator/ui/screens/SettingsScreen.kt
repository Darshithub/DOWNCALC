package com.example.download_time_calculator.ui.screens

import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.download_time_calculator.R
import com.example.download_time_calculator.domain.model.NumberFormatPreference
import com.example.download_time_calculator.domain.model.UnitSystem
import com.example.download_time_calculator.ui.components.DownCalcCard
import com.example.download_time_calculator.ui.components.FileSizeUnitDropdown
import com.example.download_time_calculator.ui.components.MetricKeyValueRow
import com.example.download_time_calculator.ui.components.SpeedUnitDropdown
import com.example.download_time_calculator.ui.components.triggerIfEnabled
import com.example.download_time_calculator.ui.theme.DownCalcTheme
import com.example.download_time_calculator.ui.viewmodel.DownCalcViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: DownCalcViewModel,
    contentPadding: PaddingValues
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    var showClearDialog by remember { mutableStateOf(false) }

    val appVersion = remember(context) {
        try {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
            info.versionName ?: "1.0.0"
        } catch (_: Exception) {
            "1.0.0"
        }
    }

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
        item {
            Column {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineMedium,
                    color = DownCalcTheme.colors.primaryText
                )
                Text(
                    text = "Customize units, theme, formatting, and local data",
                    style = MaterialTheme.typography.bodySmall,
                    color = DownCalcTheme.colors.secondaryText
                )
            }
        }

        // Appearance & Feedback
        item {
            DownCalcCard {
                Text(
                    text = "Appearance & Interaction",
                    style = MaterialTheme.typography.titleMedium,
                    color = DownCalcTheme.colors.primaryText
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Dark Theme",
                            style = MaterialTheme.typography.bodyLarge,
                            color = DownCalcTheme.colors.primaryText
                        )
                        Text(
                            text = "Deep obsidian dark dashboard (recommended)",
                            style = MaterialTheme.typography.bodySmall,
                            color = DownCalcTheme.colors.secondaryText
                        )
                    }
                    Switch(
                        checked = prefs.darkTheme,
                        onCheckedChange = {
                            haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                            viewModel.setDarkTheme(it)
                        }
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(color = DownCalcTheme.colors.subtleBorder)
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Haptic Feedback",
                            style = MaterialTheme.typography.bodyLarge,
                            color = DownCalcTheme.colors.primaryText
                        )
                        Text(
                            text = "Subtle tactile response on buttons and presets",
                            style = MaterialTheme.typography.bodySmall,
                            color = DownCalcTheme.colors.secondaryText
                        )
                    }
                    Switch(
                        checked = prefs.hapticFeedbackEnabled,
                        onCheckedChange = { viewModel.setHapticFeedback(it) }
                    )
                }
            }
        }

        // Unit System & Default Units
        item {
            DownCalcCard {
                Text(
                    text = "Units & Calculation Defaults",
                    style = MaterialTheme.typography.titleMedium,
                    color = DownCalcTheme.colors.primaryText
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "File Size Unit System",
                    style = MaterialTheme.typography.labelLarge,
                    color = DownCalcTheme.colors.primaryText
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    UnitSystem.entries.forEach { sys ->
                        FilterChip(
                            selected = prefs.unitSystem == sys,
                            onClick = {
                                haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                                viewModel.setUnitSystem(sys)
                            },
                            label = { Text(sys.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DownCalcTheme.colors.primaryAccent.copy(alpha = 0.22f),
                                selectedLabelColor = DownCalcTheme.colors.primaryAccent
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                Text(
                    text = prefs.unitSystem.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = DownCalcTheme.colors.secondaryText
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Default File Size Unit",
                    style = MaterialTheme.typography.labelLarge,
                    color = DownCalcTheme.colors.primaryText
                )
                Spacer(modifier = Modifier.height(6.dp))
                FileSizeUnitDropdown(
                    selectedUnit = prefs.defaultFileSizeUnit,
                    unitSystem = prefs.unitSystem,
                    onUnitSelected = viewModel::setDefaultFileSizeUnit
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Default Download Speed Unit",
                    style = MaterialTheme.typography.labelLarge,
                    color = DownCalcTheme.colors.primaryText
                )
                Spacer(modifier = Modifier.height(6.dp))
                SpeedUnitDropdown(
                    selectedUnit = prefs.defaultSpeedUnit,
                    onUnitSelected = viewModel::setDefaultSpeedUnit
                )
            }
        }

        // Number Formatting
        item {
            DownCalcCard {
                Text(
                    text = "Number Formatting",
                    style = MaterialTheme.typography.titleMedium,
                    color = DownCalcTheme.colors.primaryText
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumberFormatPreference.entries.forEach { pref ->
                        FilterChip(
                            selected = prefs.numberFormat == pref,
                            onClick = {
                                haptics.triggerIfEnabled(prefs.hapticFeedbackEnabled)
                                viewModel.setNumberFormat(pref)
                            },
                            label = { Text(pref.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DownCalcTheme.colors.secondaryAccent.copy(alpha = 0.22f),
                                selectedLabelColor = DownCalcTheme.colors.secondaryAccent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        )
                    }
                }
            }
        }

        // Data & History
        item {
            DownCalcCard {
                Text(
                    text = "Local Data",
                    style = MaterialTheme.typography.titleMedium,
                    color = DownCalcTheme.colors.primaryText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${history.size} saved calculation entries stored locally.",
                    style = MaterialTheme.typography.bodySmall,
                    color = DownCalcTheme.colors.secondaryText
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { showClearDialog = true },
                    enabled = history.isNotEmpty(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = DownCalcTheme.colors.danger
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Clear Calculation History", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // About DownCalc
        item {
            DownCalcCard(containerColor = DownCalcTheme.colors.secondaryBackground) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.downcalc_logo),
                        contentDescription = "DownCalc Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Column {
                        Text(
                            text = "About DownCalc",
                            style = MaterialTheme.typography.titleMedium,
                            color = DownCalcTheme.colors.primaryText
                        )
                        Text(
                            text = "Know Before You Download.",
                            style = MaterialTheme.typography.bodySmall,
                            color = DownCalcTheme.colors.primaryAccent
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "DownCalc is an offline-first, ad-free download time and bandwidth calculator engineered for high-precision bit/byte conversions (SI & IEC) without network permissions or tracking.",
                    style = MaterialTheme.typography.bodySmall,
                    color = DownCalcTheme.colors.secondaryText
                )
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = DownCalcTheme.colors.subtleBorder)
                Spacer(modifier = Modifier.height(8.dp))
                MetricKeyValueRow("Application Version", appVersion)
                MetricKeyValueRow("Offline Mode", "100% Local (No Internet Permission)")
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = DownCalcTheme.colors.cardElevated,
            title = { Text("Clear All History?") },
            text = { Text("All saved calculation history will be permanently removed.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearAllHistory()
                        showClearDialog = false
                    }
                ) {
                    Text("Clear", color = DownCalcTheme.colors.danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
