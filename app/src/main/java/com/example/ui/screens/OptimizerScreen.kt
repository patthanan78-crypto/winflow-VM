package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CpuGovernorMode
import com.example.data.FramePacingMode
import com.example.data.GpuDriverProfile
import com.example.data.VmProfile
import com.example.ui.VmUiState
import com.example.ui.components.DriverBadgePill
import com.example.ui.components.MetricProgressRow
import com.example.ui.components.RatingRadialGauge
import com.example.ui.theme.AmberBoost
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.IndiviaEmerald
import com.example.ui.theme.SubtleBorder
import kotlin.math.roundToInt

@Composable
fun OptimizerScreen(
    uiState: VmUiState,
    onSelectVm: (Long) -> Unit,
    onReUpSingle: (Long) -> Unit,
    onReUpAll: () -> Unit,
    onUpdateVm: (
        vm: VmProfile,
        cpuCores: Int,
        ramMb: Int,
        gpuDriver: GpuDriverProfile,
        cpuGovernor: CpuGovernorMode,
        framePacing: FramePacingMode
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedVm = uiState.selectedOptimizerVm
    val telemetry = uiState.telemetry
    val pass = uiState.optimizationPass

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Rating & Driver Optimizer",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Set and re-up your VM rating system to the strongest CPU governor and RTX 2080 by Indivia GPU driver.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            IndiviaGpuShowcaseCard()
        }

        if (uiState.vms.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Target Virtual Machine",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(uiState.vms, key = { it.id }) { vm ->
                            val isSelected = vm.id == selectedVm?.id
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSelectVm(vm.id) },
                                label = { Text(vm.edition.shortName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricCyan.copy(alpha = 0.18f),
                                    selectedLabelColor = ElectricCyan
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = SubtleBorder,
                                    selectedBorderColor = ElectricCyan
                                ),
                                modifier = Modifier.testTag("optimizer_vm_chip_${vm.id}")
                            )
                        }
                    }
                }
            }
        }

        if (selectedVm != null) {
            item {
                val breakdown = remember(selectedVm, telemetry) {
                    selectedVm.computeRating(telemetry)
                }

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            RatingRadialGauge(
                                score = breakdown.overallScore,
                                tierLabel = breakdown.tierLabel,
                                size = 108.dp
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = selectedVm.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${selectedVm.edition.displayName} • ${breakdown.tierLabel}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (breakdown.isMaxedOut) IndiviaEmerald else ElectricCyan
                                )
                                if (selectedVm.edition.isWindows11) {
                                    DriverBadgePill(
                                        text = "WIN 11 DEFAULT: RTX 2080 BY INDIVIA",
                                        accentColor = IndiviaEmerald
                                    )
                                }
                            }
                        }

                        MetricProgressRow(
                            label = "CPU Execution & Thread Pinning",
                            valueText = "${selectedVm.cpuCores} vCPU",
                            score = breakdown.cpuScore,
                            accentColor = ElectricCyan
                        )
                        MetricProgressRow(
                            label = "Graphics Driver Pipeline",
                            valueText = selectedVm.gpuDriver.shortBadge,
                            score = breakdown.gpuScore,
                            accentColor = IndiviaEmerald
                        )
                        MetricProgressRow(
                            label = "Memory Allocation",
                            valueText = "${selectedVm.ramMb} MB",
                            score = breakdown.memoryScore,
                            accentColor = Color(0xFF60A5FA)
                        )
                        MetricProgressRow(
                            label = "Zero-Lag Frame Pacing",
                            valueText = "${selectedVm.framePacing.targetFps} Hz (${selectedVm.framePacing.frameTimeMs} ms)",
                            score = breakdown.latencyScore,
                            accentColor = AmberBoost
                        )

                        if (pass.isRunning) {
                            LinearProgressIndicator(
                                progress = { pass.progress },
                                color = IndiviaEmerald,
                                trackColor = SubtleBorder,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            )
                            Text(
                                text = pass.statusMessage,
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricCyan
                            )
                        }

                        Button(
                            onClick = { onReUpSingle(selectedVm.id) },
                            enabled = !pass.isRunning,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = IndiviaEmerald,
                                contentColor = Color(0xFF031A11)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("optimizer_reup_single_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Re-Up ${selectedVm.edition.shortName} to Max CPU & RTX 2080",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = onReUpAll,
                            enabled = !pass.isRunning,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("optimizer_reup_all_button")
                        ) {
                            Text(
                                text = "Re-Up ALL Windows VMs to Strongest Drivers",
                                color = ElectricCyan,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = IndiviaEmerald
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Graphics Driver Profile",
                                style = MaterialTheme.typography.titleLarge
                            )
                        }

                        GpuDriverProfile.entries.forEach { driver ->
                            val isSelected = selectedVm.gpuDriver == driver
                            val highlightWin11 = driver == GpuDriverProfile.INDIVIA_RTX_2080
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) {
                                    (if (highlightWin11) IndiviaEmerald else ElectricCyan).copy(alpha = 0.14f)
                                } else {
                                    ElevatedSurface
                                },
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        isSelected && highlightWin11 -> IndiviaEmerald
                                        isSelected -> ElectricCyan
                                        else -> SubtleBorder
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onUpdateVm(
                                            selectedVm,
                                            selectedVm.cpuCores,
                                            selectedVm.ramMb,
                                            driver,
                                            selectedVm.cpuGovernor,
                                            selectedVm.framePacing
                                        )
                                    }
                                    .testTag("gpu_driver_option_${driver.key}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = {
                                            onUpdateVm(
                                                selectedVm,
                                                selectedVm.cpuCores,
                                                selectedVm.ramMb,
                                                driver,
                                                selectedVm.cpuGovernor,
                                                selectedVm.framePacing
                                            )
                                        },
                                        colors = RadioButtonDefaults.colors(
                                            selectedColor = if (highlightWin11) IndiviaEmerald else ElectricCyan
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = driver.displayName,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (highlightWin11) IndiviaEmerald else MaterialTheme.colorScheme.onSurface
                                            )
                                            if (highlightWin11) {
                                                Spacer(modifier = Modifier.width(8.dp))
                                                DriverBadgePill(
                                                    text = "STRONGEST",
                                                    accentColor = IndiviaEmerald
                                                )
                                            }
                                        }
                                        Text(
                                            text = driver.driverDetail,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "${driver.score}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (highlightWin11) IndiviaEmerald else ElectricCyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Memory,
                                contentDescription = null,
                                tint = ElectricCyan
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "CPU Governor, Cores & Memory",
                                style = MaterialTheme.typography.titleLarge
                            )
                        }

                        CpuGovernorMode.entries.forEach { gov ->
                            val isSelected = selectedVm.cpuGovernor == gov
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) ElectricCyan.copy(alpha = 0.14f) else ElevatedSurface,
                                border = BorderStroke(1.dp, if (isSelected) ElectricCyan else SubtleBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onUpdateVm(
                                            selectedVm,
                                            selectedVm.cpuCores,
                                            selectedVm.ramMb,
                                            selectedVm.gpuDriver,
                                            gov,
                                            selectedVm.framePacing
                                        )
                                    }
                                    .testTag("cpu_governor_${gov.key}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = {
                                            onUpdateVm(
                                                selectedVm,
                                                selectedVm.cpuCores,
                                                selectedVm.ramMb,
                                                selectedVm.gpuDriver,
                                                gov,
                                                selectedVm.framePacing
                                            )
                                        },
                                        colors = RadioButtonDefaults.colors(selectedColor = ElectricCyan)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = gov.displayName,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = gov.detail,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        val maxCores = telemetry.recommendedMaxVmCores.coerceAtLeast(2)
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("vCPU Core Pinning", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${selectedVm.cpuCores} / $maxCores Cores",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ElectricCyan
                                )
                            }
                            Slider(
                                value = selectedVm.cpuCores.toFloat().coerceIn(1f, maxCores.toFloat()),
                                onValueChange = { value ->
                                    onUpdateVm(
                                        selectedVm,
                                        value.roundToInt().coerceIn(1, maxCores),
                                        selectedVm.ramMb,
                                        selectedVm.gpuDriver,
                                        selectedVm.cpuGovernor,
                                        selectedVm.framePacing
                                    )
                                },
                                valueRange = 1f..maxCores.toFloat(),
                                steps = (maxCores - 2).coerceAtLeast(0),
                                colors = SliderDefaults.colors(
                                    thumbColor = ElectricCyan,
                                    activeTrackColor = ElectricCyan
                                ),
                                modifier = Modifier.testTag("cpu_cores_slider")
                            )
                        }

                        val minRam = selectedVm.edition.minRamMb.coerceAtMost(telemetry.recommendedMaxVmRamMb)
                        val maxRam = telemetry.recommendedMaxVmRamMb.coerceAtLeast(minRam + 512)
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Allocated RAM", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${selectedVm.ramMb} MB",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ElectricCyan
                                )
                            }
                            Slider(
                                value = selectedVm.ramMb.toFloat().coerceIn(minRam.toFloat(), maxRam.toFloat()),
                                onValueChange = { value ->
                                    val snapped = ((value / 512f).roundToInt() * 512).coerceIn(minRam, maxRam)
                                    onUpdateVm(
                                        selectedVm,
                                        selectedVm.cpuCores,
                                        snapped,
                                        selectedVm.gpuDriver,
                                        selectedVm.cpuGovernor,
                                        selectedVm.framePacing
                                    )
                                },
                                valueRange = minRam.toFloat()..maxRam.toFloat(),
                                colors = SliderDefaults.colors(
                                    thumbColor = ElectricCyan,
                                    activeTrackColor = ElectricCyan
                                ),
                                modifier = Modifier.testTag("ram_mb_slider")
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Speed,
                                contentDescription = null,
                                tint = AmberBoost,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Frame Pacing Lock", style = MaterialTheme.typography.titleMedium)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FramePacingMode.entries.forEach { pacing ->
                                val active = selectedVm.framePacing == pacing
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) AmberBoost.copy(alpha = 0.16f) else ElevatedSurface,
                                    border = BorderStroke(1.dp, if (active) AmberBoost else SubtleBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            onUpdateVm(
                                                selectedVm,
                                                selectedVm.cpuCores,
                                                selectedVm.ramMb,
                                                selectedVm.gpuDriver,
                                                selectedVm.cpuGovernor,
                                                pacing
                                            )
                                        }
                                        .testTag("frame_pacing_${pacing.key}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "${pacing.targetFps} Hz",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (active) AmberBoost else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${pacing.frameTimeMs} ms",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun IndiviaGpuShowcaseCard() {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CarbonSurface),
        border = BorderStroke(1.dp, IndiviaEmerald.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_indivia_gpu),
                contentDescription = "Indivia RTX 2080 virtualized GPU bridge artwork",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF06101B).copy(alpha = 0.92f),
                                Color(0xFF06101B).copy(alpha = 0.58f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = IndiviaEmerald,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "WINDOWS 11 GRAPHICS ENGINE",
                        style = MaterialTheme.typography.labelSmall,
                        color = IndiviaEmerald,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "RTX 2080 by Indivia",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Text(
                    text = "8 GB Virtual VRAM • DX12 & Vulkan Async Shader Translation",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFCBD5E1)
                )
            }
        }
    }
}
