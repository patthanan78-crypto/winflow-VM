package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DiscFull
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.GpuDriverProfile
import com.example.data.HostHardwareTelemetry
import com.example.data.WindowsEdition
import com.example.ui.IsoSelectionInfo
import com.example.ui.components.DriverBadgePill
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.IndiviaEmerald
import com.example.ui.theme.SubtleBorder
import kotlin.math.roundToInt

@Composable
fun CreateVmDialog(
    telemetry: HostHardwareTelemetry,
    resolveIsoMetadata: (android.net.Uri) -> IsoSelectionInfo,
    onDismiss: () -> Unit,
    onCreate: (
        name: String,
        edition: WindowsEdition,
        cpuCores: Int,
        ramMb: Int,
        storageGb: Int,
        gpuDriver: GpuDriverProfile,
        autoMaxOptimize: Boolean,
        isoInfo: IsoSelectionInfo?
    ) -> Unit
) {
    var selectedEdition by remember { mutableStateOf(WindowsEdition.WIN_11_PRO) }
    var vmName by remember { mutableStateOf("Windows 11 Pro VM") }
    var cpuCores by remember { mutableIntStateOf(telemetry.recommendedMaxVmCores) }
    var ramMb by remember {
        mutableIntStateOf(
            selectedEdition.defaultRamMb.coerceAtMost(telemetry.recommendedMaxVmRamMb)
        )
    }
    var storageGb by remember { mutableIntStateOf(selectedEdition.defaultStorageGb) }
    var selectedGpu by remember { mutableStateOf(GpuDriverProfile.INDIVIA_RTX_2080) }
    var autoMaxOptimize by remember { mutableStateOf(true) }
    var selectedIso by remember { mutableStateOf<IsoSelectionInfo?>(null) }

    val isoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            selectedIso = resolveIsoMetadata(uri)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CarbonSurface,
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 680.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "New Virtual Machine",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Select Windows or Custom Winflow OS Edition",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(WindowsEdition.entries) { edition ->
                        val active = edition == selectedEdition
                        FilterChip(
                            selected = active,
                            onClick = {
                                selectedEdition = edition
                                vmName = "${edition.shortName} VM"
                                ramMb = edition.defaultRamMb
                                    .coerceAtMost(telemetry.recommendedMaxVmRamMb)
                                    .coerceAtLeast(edition.minRamMb.coerceAtMost(telemetry.recommendedMaxVmRamMb))
                                storageGb = edition.defaultStorageGb
                                if (edition.isWindows11 || edition.winflowVersion >= 16) {
                                    selectedGpu = GpuDriverProfile.INDIVIA_RTX_2080
                                }
                            },
                            label = { Text(edition.shortName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (edition.isWinflow) IndiviaEmerald.copy(alpha = 0.22f) else ElectricCyan.copy(alpha = 0.2f),
                                selectedLabelColor = if (edition.isWinflow) IndiviaEmerald else ElectricCyan
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = active,
                                borderColor = SubtleBorder,
                                selectedBorderColor = if (edition.isWinflow) IndiviaEmerald else ElectricCyan
                            ),
                            modifier = Modifier.testTag("create_edition_${edition.key}")
                        )
                    }
                }

                if (selectedEdition.usesFloatingTaskbar) {
                    Text(
                        text = "${selectedEdition.displayName} includes the custom Floating Taskbar and Windflow Boot Screen.",
                        style = MaterialTheme.typography.labelSmall,
                        color = IndiviaEmerald
                    )
                }

                OutlinedTextField(
                    value = vmName,
                    onValueChange = { vmName = it },
                    label = { Text("VM Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_vm_name_input")
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = IndiviaEmerald.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, IndiviaEmerald.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = IndiviaEmerald,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Auto Re-Up to Max Rating",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = IndiviaEmerald
                                )
                            }
                            Text(
                                text = "Pins max CPU cores & RTX 2080 by Indivia driver",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = autoMaxOptimize,
                            onCheckedChange = {
                                autoMaxOptimize = it
                                if (it) {
                                    cpuCores = telemetry.recommendedMaxVmCores
                                    selectedGpu = GpuDriverProfile.INDIVIA_RTX_2080
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = IndiviaEmerald
                            ),
                            modifier = Modifier.testTag("create_vm_auto_optimize_switch")
                        )
                    }
                }

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("GPU Driver", style = MaterialTheme.typography.labelLarge)
                        if (selectedEdition.isWindows11) {
                            DriverBadgePill(
                                text = "WIN 11: RTX 2080 BY INDIVIA",
                                accentColor = IndiviaEmerald
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    GpuDriverProfile.entries.take(3).forEach { driver ->
                        val active = selectedGpu == driver
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) ElectricCyan.copy(alpha = 0.14f) else ElevatedSurface,
                            border = BorderStroke(
                                1.dp,
                                if (active) {
                                    if (driver == GpuDriverProfile.INDIVIA_RTX_2080) IndiviaEmerald else ElectricCyan
                                } else SubtleBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clickable { selectedGpu = driver }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = driver.displayName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (driver == GpuDriverProfile.INDIVIA_RTX_2080) {
                                        IndiviaEmerald
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                                )
                                Text(
                                    text = "${driver.vramGb} GB",
                                    style = MaterialTheme.typography.labelSmall,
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
                        Text("vCPU Cores", style = MaterialTheme.typography.labelLarge)
                        Text("$cpuCores Cores", color = ElectricCyan, style = MaterialTheme.typography.labelLarge)
                    }
                    Slider(
                        value = cpuCores.toFloat(),
                        onValueChange = { cpuCores = it.roundToInt().coerceIn(1, maxCores) },
                        valueRange = 1f..maxCores.toFloat(),
                        colors = SliderDefaults.colors(thumbColor = ElectricCyan, activeTrackColor = ElectricCyan)
                    )
                }

                val minRam = selectedEdition.minRamMb.coerceAtMost(telemetry.recommendedMaxVmRamMb)
                val maxRam = telemetry.recommendedMaxVmRamMb.coerceAtLeast(minRam + 512)
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Virtual RAM", style = MaterialTheme.typography.labelLarge)
                        Text("$ramMb MB", color = ElectricCyan, style = MaterialTheme.typography.labelLarge)
                    }
                    Slider(
                        value = ramMb.toFloat().coerceIn(minRam.toFloat(), maxRam.toFloat()),
                        onValueChange = {
                            ramMb = ((it / 512f).roundToInt() * 512).coerceIn(minRam, maxRam)
                        },
                        valueRange = minRam.toFloat()..maxRam.toFloat(),
                        colors = SliderDefaults.colors(thumbColor = ElectricCyan, activeTrackColor = ElectricCyan)
                    )
                }

                OutlinedButton(
                    onClick = { isoLauncher.launch(arrayOf("*/*")) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("create_vm_attach_iso_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DiscFull,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = selectedIso?.let { "${it.fileName} (${it.sizeLabel})" }
                            ?: "Attach .ISO / .IMG File (Optional)"
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onCreate(
                                vmName,
                                selectedEdition,
                                cpuCores,
                                ramMb,
                                storageGb,
                                selectedGpu,
                                autoMaxOptimize,
                                selectedIso
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCyan,
                            contentColor = Color(0xFF04131D)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("confirm_create_vm_button")
                    ) {
                        Text("Create VM", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
