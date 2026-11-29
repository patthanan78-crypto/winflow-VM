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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.example.data.HostHardwareTelemetry
import com.example.ui.components.DriverBadgePill
import com.example.ui.components.MetricProgressRow
import com.example.ui.components.RatingRadialGauge
import com.example.ui.theme.AmberBoost
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.IndiviaEmerald
import com.example.ui.theme.SubtleBorder

@Composable
fun HardwareScreen(
    telemetry: HostHardwareTelemetry,
    modifier: Modifier = Modifier
) {
    val usedRamMb = (telemetry.totalRamMb - telemetry.availableRamMb).coerceAtLeast(0)
    val ramUsagePct = ((usedRamMb.toFloat() / telemetry.totalRamMb.coerceAtLeast(1)) * 100f).toInt()
    val usedStorageGb = (telemetry.totalStorageGb - telemetry.availableStorageGb).coerceAtLeast(0)
    val storageUsagePct = ((usedStorageGb.toFloat() / telemetry.totalStorageGb.coerceAtLeast(1)) * 100f).toInt()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Host Hardware Telemetry",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Live Android SoC, memory, Vulkan pipeline, and thermal sensors measured directly from this device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    RatingRadialGauge(
                        score = telemetry.hostReadinessScore,
                        tierLabel = if (telemetry.hostReadinessScore >= 85) "READY" else "CAPABLE",
                        size = 104.dp
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DriverBadgePill(
                            text = telemetry.primaryAbi.uppercase(),
                            accentColor = ElectricCyan
                        )
                        Text(
                            text = "${telemetry.manufacturer} ${telemetry.deviceModel}",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "${telemetry.androidVersion}\nSoC: ${telemetry.socInfo}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            TelemetrySectionCard(
                title = "CPU Topology & Live Clocks",
                icon = Icons.Rounded.DeveloperBoard,
                accentColor = ElectricCyan
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InfoTile(
                        label = "Logical Cores",
                        value = "${telemetry.cpuCoreCount} Cores",
                        modifier = Modifier.weight(1f)
                    )
                    InfoTile(
                        label = "Peak Clock",
                        value = "${telemetry.maxCpuFreqMhz} MHz",
                        modifier = Modifier.weight(1f)
                    )
                    InfoTile(
                        label = "Active Clock",
                        value = "${telemetry.currentCpuFreqMhz} MHz",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                telemetry.perCoreCurrentMhz.take(8).forEachIndexed { index, mhz ->
                    val pct = ((mhz.toFloat() / telemetry.maxCpuFreqMhz.coerceAtLeast(1000)) * 100f)
                        .toInt()
                        .coerceIn(12, 100)
                    MetricProgressRow(
                        label = "Core $index",
                        valueText = "$mhz MHz",
                        score = pct,
                        accentColor = if (pct > 75) IndiviaEmerald else ElectricCyan
                    )
                }
            }
        }

        item {
            TelemetrySectionCard(
                title = "Memory & Virtual Storage",
                icon = Icons.Rounded.Memory,
                accentColor = IndiviaEmerald
            ) {
                MetricProgressRow(
                    label = "System RAM Used",
                    valueText = "$usedRamMb / ${telemetry.totalRamMb} MB",
                    score = ramUsagePct,
                    accentColor = ElectricCyan
                )
                MetricProgressRow(
                    label = "Internal Flash Used",
                    valueText = "$usedStorageGb / ${telemetry.totalStorageGb} GB",
                    score = storageUsagePct,
                    accentColor = IndiviaEmerald
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InfoTile(
                        label = "Safe VM RAM Cap",
                        value = "${telemetry.recommendedMaxVmRamMb} MB",
                        modifier = Modifier.weight(1f)
                    )
                    InfoTile(
                        label = "Free Flash",
                        value = "${telemetry.availableStorageGb} GB",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            TelemetrySectionCard(
                title = "Graphics Acceleration & Thermals",
                icon = Icons.Rounded.Thermostat,
                accentColor = AmberBoost
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InfoTile(
                        label = "Vulkan Hardware",
                        value = if (telemetry.vulkanSupported) "Supported" else "Fallback",
                        modifier = Modifier.weight(1f)
                    )
                    InfoTile(
                        label = "OpenGL ES",
                        value = "v${telemetry.glEsVersion}",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InfoTile(
                        label = "Battery Temp",
                        value = "${telemetry.batteryTempCelsius}°C",
                        modifier = Modifier.weight(1f)
                    )
                    InfoTile(
                        label = "Battery Level",
                        value = "${telemetry.batteryLevelPercent}%",
                        modifier = Modifier.weight(1f)
                    )
                }
                InfoTile(
                    label = "Supported Instruction ABIs",
                    value = telemetry.supportedAbis.joinToString(" • "),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TelemetrySectionCard(
    title: String,
    icon: ImageVector,
    accentColor: Color,
    content: @Composable () -> Unit
) {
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
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge
                )
            }
            content()
        }
    }
}

@Composable
private fun InfoTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ElevatedSurface,
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
