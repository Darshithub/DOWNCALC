package com.example.download_time_calculator.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.download_time_calculator.domain.model.FileSizeUnit
import com.example.download_time_calculator.domain.model.SpeedUnit
import com.example.download_time_calculator.domain.model.UnitSystem
import com.example.download_time_calculator.ui.theme.DownCalcTheme

fun HapticFeedback.triggerIfEnabled(enabled: Boolean) {
    if (enabled) {
        performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
}

@Composable
fun DownCalcCard(
    modifier: Modifier = Modifier,
    containerColor: Color = DownCalcTheme.colors.cardBackground,
    borderColor: Color = DownCalcTheme.colors.subtleBorder,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun UnitSystemBadge(
    unitSystem: UnitSystem,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBinary = unitSystem == UnitSystem.BINARY_IEC
    val accent = if (isBinary) DownCalcTheme.colors.secondaryAccent else DownCalcTheme.colors.primaryAccent
    Surface(
        modifier = modifier
            .heightIn(min = 40.dp)
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = unitSystem.shortLabel,
                style = MaterialTheme.typography.labelMedium,
                color = accent,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun NumericInputWithUnitRow(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "0",
    imeAction: ImeAction = ImeAction.Done,
    onDone: () -> Unit = {},
    unitContent: @Composable () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = { raw ->
                val filtered = raw.filter { it.isDigit() || it == '.' || it == ',' }
                onValueChange(filtered)
            },
            label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            placeholder = { Text(placeholder) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = imeAction
            ),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            trailingIcon = {
                if (value.isNotEmpty()) {
                    IconButton(onClick = { onValueChange("") }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = DownCalcTheme.colors.primaryAccent,
                unfocusedBorderColor = DownCalcTheme.colors.subtleBorder,
                focusedContainerColor = DownCalcTheme.colors.secondaryBackground,
                unfocusedContainerColor = DownCalcTheme.colors.secondaryBackground
            ),
            modifier = Modifier
                .weight(1.35f)
                .heightIn(min = 56.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            unitContent()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileSizeUnitDropdown(
    selectedUnit: FileSizeUnit,
    unitSystem: UnitSystem,
    onUnitSelected: (FileSizeUnit) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedUnit.displaySymbol(unitSystem),
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text("Unit", maxLines = 1) },
            trailingIcon = {
                Icon(Icons.Default.ArrowDropDown, contentDescription = "Select file size unit")
            },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = DownCalcTheme.colors.primaryAccent,
                unfocusedBorderColor = DownCalcTheme.colors.subtleBorder,
                focusedContainerColor = DownCalcTheme.colors.secondaryBackground,
                unfocusedContainerColor = DownCalcTheme.colors.secondaryBackground
            ),
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
                .heightIn(min = 56.dp)
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = DownCalcTheme.colors.cardElevated,
            modifier = Modifier.widthIn(min = 230.dp)
        ) {
            FileSizeUnit.entries.forEach { unit ->
                val isSelected = unit == selectedUnit
                val bitOrByteTag = if (unit.isBit) "bits" else "bytes"
                DropdownMenuItem(
                    text = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${unit.displaySymbol(unitSystem)} — ${unit.displayName(unitSystem)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) DownCalcTheme.colors.primaryAccent else DownCalcTheme.colors.primaryText
                                )
                                Text(
                                    text = bitOrByteTag,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DownCalcTheme.colors.secondaryText
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = DownCalcTheme.colors.primaryAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    onClick = {
                        onUnitSelected(unit)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpeedUnitDropdown(
    selectedUnit: SpeedUnit,
    onUnitSelected: (SpeedUnit) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedUnit.symbol,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text("Speed Unit", maxLines = 1, overflow = TextOverflow.Ellipsis) },
            trailingIcon = {
                Icon(Icons.Default.ArrowDropDown, contentDescription = "Select speed unit")
            },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = DownCalcTheme.colors.primaryAccent,
                unfocusedBorderColor = DownCalcTheme.colors.subtleBorder,
                focusedContainerColor = DownCalcTheme.colors.secondaryBackground,
                unfocusedContainerColor = DownCalcTheme.colors.secondaryBackground
            ),
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
                .heightIn(min = 56.dp)
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = DownCalcTheme.colors.cardElevated,
            modifier = Modifier.widthIn(min = 250.dp)
        ) {
            SpeedUnit.entries.forEach { unit ->
                val isSelected = unit == selectedUnit
                val tag = if (unit.isBit) "bits/sec" else "bytes/sec (×8 bits)"
                DropdownMenuItem(
                    text = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${unit.symbol} — ${unit.fullName}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) DownCalcTheme.colors.primaryAccent else DownCalcTheme.colors.primaryText
                                )
                                Text(
                                    text = tag,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (unit.isBit) DownCalcTheme.colors.primaryAccent else DownCalcTheme.colors.secondaryAccent
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = DownCalcTheme.colors.primaryAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    onClick = {
                        onUnitSelected(unit)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EfficiencyAdjustmentSection(
    efficiencyPercent: Int,
    onEfficiencyChange: (Int) -> Unit
) {
    val quickValues = listOf(100, 95, 90, 85, 80)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Network Overhead / Efficiency",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = DownCalcTheme.colors.primaryText
            )
            Text(
                text = "$efficiencyPercent%",
                style = MaterialTheme.typography.titleSmall,
                color = if (efficiencyPercent == 100) DownCalcTheme.colors.success else DownCalcTheme.colors.warning,
                fontWeight = FontWeight.Bold
            )
        }
        Slider(
            value = efficiencyPercent.toFloat(),
            onValueChange = { onEfficiencyChange(it.toInt().coerceIn(10, 100)) },
            valueRange = 10f..100f,
            colors = SliderDefaults.colors(
                thumbColor = DownCalcTheme.colors.primaryAccent,
                activeTrackColor = DownCalcTheme.colors.primaryAccent,
                inactiveTrackColor = DownCalcTheme.colors.subtleBorder
            )
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            quickValues.forEach { pct ->
                val selected = efficiencyPercent == pct
                FilterChip(
                    selected = selected,
                    onClick = { onEfficiencyChange(pct) },
                    label = { Text("$pct%") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DownCalcTheme.colors.primaryAccent.copy(alpha = 0.2f),
                        selectedLabelColor = DownCalcTheme.colors.primaryAccent
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }
        if (efficiencyPercent < 100) {
            Text(
                text = "Applying $efficiencyPercent% usable throughput after protocol & Wi-Fi overhead.",
                style = MaterialTheme.typography.bodySmall,
                color = DownCalcTheme.colors.secondaryText
            )
        }
    }
}

@Composable
fun ProminentCalculateButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = DownCalcTheme.colors.primaryAccent,
            contentColor = Color(0xFF061626)
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ErrorBanner(message: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = DownCalcTheme.colors.danger.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, DownCalcTheme.colors.danger.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = DownCalcTheme.colors.danger,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
        )
    }
}

@Composable
fun MetricKeyValueRow(
    label: String,
    value: String,
    valueColor: Color = DownCalcTheme.colors.primaryText
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = DownCalcTheme.colors.secondaryText,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = valueColor
        )
    }
}

@Composable
fun DurationThreePartInput(
    hours: String,
    minutes: String,
    seconds: String,
    onTimeChanged: (hours: String, minutes: String, seconds: String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TimeUnitField(
            value = hours,
            label = "Hours",
            onValueChange = { onTimeChanged(it, minutes, seconds) },
            modifier = Modifier.weight(1f)
        )
        TimeUnitField(
            value = minutes,
            label = "Minutes",
            onValueChange = { onTimeChanged(hours, it, seconds) },
            modifier = Modifier.weight(1f)
        )
        TimeUnitField(
            value = seconds,
            label = "Seconds",
            onValueChange = { onTimeChanged(hours, minutes, it) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TimeUnitField(
    value: String,
    label: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { raw ->
            onValueChange(raw.filter { it.isDigit() || it == '.' })
        },
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = DownCalcTheme.colors.primaryAccent,
            unfocusedBorderColor = DownCalcTheme.colors.subtleBorder,
            focusedContainerColor = DownCalcTheme.colors.secondaryBackground,
            unfocusedContainerColor = DownCalcTheme.colors.secondaryBackground
        ),
        modifier = modifier.heightIn(min = 56.dp)
    )
}
