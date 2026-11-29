package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GpuDriverProfile
import com.example.ui.VmUiState
import com.example.ui.components.DriverBadgePill
import com.example.ui.components.MiniSparklineChart
import com.example.ui.components.RealtimeMultiSeriesChart
import com.example.ui.components.WorkloadPreset
import com.example.ui.theme.AmberBoost
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.IndiviaEmerald
import com.example.ui.theme.SubtleBorder
import kotlin.math.roundToInt

@Composable
fun MonitorScreen(
    uiState: VmUiState,
    onSelectVm: (Long) -> Unit,
    onSelectWorkload: (WorkloadPreset) -> Unit,
    onReUpVm: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeVm = uiState.selectedOptimizerVm
    val telemetry = uiState.telemetry
    val samples = uiState.telemetryHistory
    val latest = samples.lastOrNull()

    var showCpu by remember { mutableStateOf(true) }
    var showRam by remember { mutableStateOf(true) }
    var showGpu by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Real-Time VM Monitor",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    DriverBadgePill(
                        text = "LIVE 1s",
                        accentColor = IndiviaEmerald
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Streaming CPU, RAM, and GPU telemetry across the active virtual machine environment. Drag chart to inspect history.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (uiState.vms.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Monitored VM Environment",
                        style = MaterialTheme.typography.titleMedium
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(uiState.vms, key = { it.id }) { vm ->
                            val selected = vm.id == activeVm?.id
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectVm(vm.id) },
                                label = { Text(vm.edition.shortName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricCyan.copy(alpha = 0.18f),
                                    selectedLabelColor = ElectricCyan
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = SubtleBorder,
                                    selectedBorderColor = ElectricCyan
                                ),
                                modifier = Modifier.testTag("monitor_vm_chip_${vm.id}")
                            )
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Workload Profile",
                    style = MaterialTheme.typography.titleMedium
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(WorkloadPreset.entries) { preset ->
                        val selected = uiState.selectedWorkload == preset
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectWorkload(preset) },
                            label = { Text(preset.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = IndiviaEmerald.copy(alpha = 0.18f),
                                selectedLabelColor = IndiviaEmerald
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = SubtleBorder,
                                selectedBorderColor = IndiviaEmerald
                            ),
                            modifier = Modifier.testTag("monitor_workload_${preset.name.lowercase()}")
                        )
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = activeVm?.name ?: "WinPulse VM Environment",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = activeVm?.gpuDriver?.displayName ?: "RTX 2080 by Indivia",
                                style = MaterialTheme.typography.labelMedium,
                                color = IndiviaEmerald
                            )
                        }
                        if (activeVm != null && !activeVm.computeRating(telemetry).isMaxedOut) {
                            Button(
                                onClick = { onReUpVm(activeVm.id) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = IndiviaEmerald,
                                    contentColor = Color(0xFF031A11)
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .height(40.dp)
                                    .testTag("monitor_reup_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Re-Up Max", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SeriesToggleChip(
                            label = "CPU",
                            selected = showCpu,
                            color = ElectricCyan,
                            onClick = { showCpu = !showCpu },
                            tag = "toggle_cpu_series"
                        )
                        SeriesToggleChip(
                            label = "RAM",
                            selected = showRam,
                            color = AmberBoost,
                            onClick = { showRam = !showRam },
                            tag = "toggle_ram_series"
                        )
                        SeriesToggleChip(
                            label = "GPU",
                            selected = showGpu,
                            color = IndiviaEmerald,
                            onClick = { showGpu = !showGpu },
                            tag = "toggle_gpu_series"
                        )
                    }

                    RealtimeMultiSeriesChart(
                        samples = samples,
                        showCpu = showCpu,
                        showRam = showRam,
                        showGpu = showGpu,
                        modifier = Modifier.testTag("realtime_resource_chart")
                    )
                }
            }
        }

        item {
            val cpuPct = latest?.cpuPercent?.roundToInt() ?: 0
            SubsystemLiveCard(
                title = "CPU Utilization",
                headline = "$cpuPct%",
                subtitle = "${activeVm?.cpuCores ?: telemetry.cpuCoreCount} vCPU Pinned • Host ${telemetry.currentCpuFreqMhz}/${telemetry.maxCpuFreqMhz} MHz",
                badge = activeVm?.cpuGovernor?.shortLabel ?: "Max Turbo JIT",
                icon = Icons.Rounded.Memory,
                accentColor = ElectricCyan,
                values = samples.map { it.cpuPercent }
            )
        }

        item {
            val ramPct = latest?.ramPercent?.roundToInt() ?: 0
            val allocatedMb = activeVm?.ramMb ?: telemetry.recommendedMaxVmRamMb
            val usedMb = ((allocatedMb * ramPct) / 100f).roundToInt()
            SubsystemLiveCard(
                title = "RAM Allocation",
                headline = "$ramPct%",
                subtitle = "$usedMb / $allocatedMb MB VM RAM • Host Free: ${telemetry.availableRamMb} MB",
                badge = "Zero-Copy Pages",
                icon = Icons.Rounded.Storage,
                accentColor = AmberBoost,
                values = samples.map { it.ramPercent }
            )
        }

        item {
            val gpuPct = latest?.gpuPercent?.roundToInt() ?: 0
            val gpuDriver = activeVm?.gpuDriver ?: GpuDriverProfile.INDIVIA_RTX_2080
            val vramUsed = String.format("%.1f", (gpuDriver.vramGb * gpuPct) / 100f)
            SubsystemLiveCard(
                title = "GPU Engine (${gpuDriver.displayName})",
                headline = "$gpuPct%",
                subtitle = "$vramUsed / ${gpuDriver.vramGb}.0 GB VRAM • ${activeVm?.framePacing?.targetFps ?: 120} FPS (${activeVm?.framePacing?.frameTimeMs ?: 0.8f} ms)",
                badge = gpuDriver.apiBridge,
                icon = Icons.Rounded.GraphicEq,
                accentColor = IndiviaEmerald,
                values = samples.map { it.gpuPercent }
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ElevatedSurface,
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Simulation Scope: Host CPU clocks, RAM availability, and Vulkan/OpenGL ES stats come from live Android hardware APIs. The Windows desktop, driver profiles, and VM workload telemetry are simulated and do not boot a native Windows kernel or execute .exe binaries.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SeriesToggleChip(
    label: String,
    selected: Boolean,
    color: Color,
    onClick: () -> Unit,
    tag: String
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = color.copy(alpha = 0.2f),
            selectedLabelColor = color
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = SubtleBorder,
            selectedBorderColor = color
        ),
        modifier = Modifier.testTag(tag)
    )
}

@Composable
private fun SubsystemLiveCard(
    title: String,
    headline: String,
    subtitle: String,
    badge: String,
    icon: ImageVector,
    accentColor: Color,
    values: List<Float>
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CarbonSurface),
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Text(
                    text = headline,
                    style = MaterialTheme.typography.headlineMedium,
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                DriverBadgePill(text = badge, accentColor = accentColor)
            }

            MiniSparklineChart(
                values = values,
                color = accentColor
            )
        }
    }
}
