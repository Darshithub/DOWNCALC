package com.example.download_time_calculator.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.DataUsage
import androidx.compose.material.icons.filled.PauseCircleOutline
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.download_time_calculator.domain.model.CalculationMode
import com.example.download_time_calculator.ui.components.DownCalcCard
import com.example.download_time_calculator.ui.theme.DownCalcTheme

private data class CalculatorToolItem(
    val mode: CalculationMode,
    val title: String,
    val subtitle: String,
    val badge: String,
    val icon: ImageVector,
    val accentColor: @Composable () -> Color
)

@Composable
fun CalculatorsHubScreen(
    contentPadding: PaddingValues,
    onSelectMode: (CalculationMode) -> Unit
) {
    val tools = listOf(
        CalculatorToolItem(
            mode = CalculationMode.SPEED_RANGE,
            title = "Min / Avg / Max Speed",
            subtitle = "Estimate slowest, average, and fastest download times for fluctuating speeds",
            badge = "Popular",
            icon = Icons.Default.Speed,
            accentColor = { DownCalcTheme.colors.primaryAccent }
        ),
        CalculatorToolItem(
            mode = CalculationMode.SPEED_FINDER,
            title = "Reverse Speed Finder",
            subtitle = "Find the internet speed needed to finish a file in your target duration",
            badge = "Reverse",
            icon = Icons.AutoMirrored.Filled.CompareArrows,
            accentColor = { DownCalcTheme.colors.secondaryAccent }
        ),
        CalculatorToolItem(
            mode = CalculationMode.TIME_FINDER,
            title = "Download Capacity Finder",
            subtitle = "See how much data (KB, MB, GB, TB) you can download in a time window",
            badge = "Estimator",
            icon = Icons.Default.DataUsage,
            accentColor = { DownCalcTheme.colors.success }
        ),
        CalculatorToolItem(
            mode = CalculationMode.BATCH,
            title = "Batch Download Queue",
            subtitle = "Calculate multiple files sequentially or in parallel with equal bandwidth split",
            badge = "Multi-File",
            icon = Icons.AutoMirrored.Filled.QueueMusic,
            accentColor = { DownCalcTheme.colors.primaryAccent }
        ),
        CalculatorToolItem(
            mode = CalculationMode.SIMULATOR,
            title = "Speed Fluctuation Simulator",
            subtitle = "Simulate variable connection profiles with reproducible seeded modeling",
            badge = "Simulation",
            icon = Icons.AutoMirrored.Filled.ShowChart,
            accentColor = { DownCalcTheme.colors.warning }
        ),
        CalculatorToolItem(
            mode = CalculationMode.CONVERTER,
            title = "Internet Speed Converter",
            subtitle = "Convert bps, Kbps, Mbps, Gbps, B/s, KB/s, MB/s, GB/s simultaneously",
            badge = "Converter",
            icon = Icons.Default.SwapHoriz,
            accentColor = { DownCalcTheme.colors.secondaryAccent }
        ),
        CalculatorToolItem(
            mode = CalculationMode.PAUSE_RESUME,
            title = "Pause & Resume Estimator",
            subtitle = "Calculate remaining time from an already partially downloaded file",
            badge = "Resume",
            icon = Icons.Default.PauseCircleOutline,
            accentColor = { DownCalcTheme.colors.success }
        ),
        CalculatorToolItem(
            mode = CalculationMode.DEADLINE,
            title = "Download Deadline Speed",
            subtitle = "Find minimum average speed required to finish before your deadline",
            badge = "Deadline",
            icon = Icons.Default.AccessTime,
            accentColor = { DownCalcTheme.colors.warning }
        ),
        CalculatorToolItem(
            mode = CalculationMode.COMPARISON,
            title = "Speed Comparison Mode",
            subtitle = "Compare 10, 30, 50, 100 Mbps or custom speeds side by side",
            badge = "Compare",
            icon = Icons.Default.Compare,
            accentColor = { DownCalcTheme.colors.primaryAccent }
        )
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Calculators & Tools",
                    style = MaterialTheme.typography.headlineMedium,
                    color = DownCalcTheme.colors.primaryText
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "All offline network math utilities in one place",
                    style = MaterialTheme.typography.bodySmall,
                    color = DownCalcTheme.colors.secondaryText
                )
            }
        }

        items(tools, key = { it.mode.name }) { tool ->
            val accent = tool.accentColor()
            DownCalcCard(
                modifier = Modifier.clickable { onSelectMode(tool.mode) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = accent.copy(alpha = 0.16f),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = tool.icon,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = tool.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = DownCalcTheme.colors.primaryText
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = tool.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = DownCalcTheme.colors.secondaryText
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Open ${tool.title}",
                        tint = DownCalcTheme.colors.secondaryText
                    )
                }
            }
        }
    }
}
