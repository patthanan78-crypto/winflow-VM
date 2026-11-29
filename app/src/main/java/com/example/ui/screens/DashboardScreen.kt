package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DiscFull
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GpuDriverProfile
import com.example.data.HostHardwareTelemetry
import com.example.data.OsCategory
import com.example.data.VmProfile
import com.example.ui.IsoSelectionInfo
import com.example.ui.VmUiState
import com.example.ui.components.DriverBadgePill
import com.example.ui.components.RatingRadialGauge
import com.example.ui.theme.AmberBoost
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.IndiviaEmerald
import com.example.ui.theme.SubtleBorder

@Composable
fun DashboardScreen(
    uiState: VmUiState,
    onSelectCategory: (OsCategory) -> Unit,
    onReUpAll: () -> Unit,
    onDismissBanner: () -> Unit,
    onBootVm: (VmProfile) -> Unit,
    onTuneVm: (VmProfile) -> Unit,
    onDeleteVm: (Long) -> Unit,
    onAttachIso: (VmProfile, IsoSelectionInfo) -> Unit,
    resolveIsoMetadata: (android.net.Uri) -> IsoSelectionInfo,
    onOpenCreateDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingDeleteVm by remember { mutableStateOf<VmProfile?>(null) }
    var pendingIsoTargetVm by remember { mutableStateOf<VmProfile?>(null) }

    val isoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        val target = pendingIsoTargetVm
        if (uri != null && target != null) {
            onAttachIso(target, resolveIsoMetadata(uri))
        }
        pendingIsoTargetVm = null
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 680.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                DashboardHeader(
                    telemetry = uiState.telemetry,
                    onCreateVm = onOpenCreateDialog
                )
            }

            item {
                HeroRatingCard(
                    uiState = uiState,
                    onReUpAll = onReUpAll,
                    onDismissBanner = onDismissBanner
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Windows Virtual Machines (${uiState.filteredVms.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TextButton(
                        onClick = onOpenCreateDialog,
                        modifier = Modifier.testTag("add_vm_text_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add OS")
                    }
                }
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(OsCategory.entries) { category ->
                        val selected = uiState.selectedCategory == category
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCategory(category) },
                            label = {
                                Text(
                                    text = category.label,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricCyan.copy(alpha = 0.18f),
                                selectedLabelColor = ElectricCyan
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = SubtleBorder,
                                selectedBorderColor = ElectricCyan.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.testTag("category_chip_${category.name.lowercase()}")
                        )
                    }
                }
            }

            if (uiState.filteredVms.isEmpty()) {
                item {
                    EmptyVmCard(onCreateVm = onOpenCreateDialog)
                }
            } else if (isWide) {
                val chunked = uiState.filteredVms.chunked(2)
                items(chunked) { rowVms ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowVms.forEach { vm ->
                            VmProfileCard(
                                vm = vm,
                                telemetry = uiState.telemetry,
                                onBoot = { onBootVm(vm) },
                                onTune = { onTuneVm(vm) },
                                onAttachIso = {
                                    pendingIsoTargetVm = vm
                                    isoPickerLauncher.launch(arrayOf("*/*"))
                                },
                                onDelete = { pendingDeleteVm = vm },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowVms.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                items(uiState.filteredVms, key = { it.id }) { vm ->
                    VmProfileCard(
                        vm = vm,
                        telemetry = uiState.telemetry,
                        onBoot = { onBootVm(vm) },
                        onTune = { onTuneVm(vm) },
                        onAttachIso = {
                            pendingIsoTargetVm = vm
                            isoPickerLauncher.launch(arrayOf("*/*"))
                        },
                        onDelete = { pendingDeleteVm = vm },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    pendingDeleteVm?.let { vm ->
        AlertDialog(
            onDismissRequest = { pendingDeleteVm = null },
            containerColor = CarbonSurface,
            title = { Text("Remove Virtual Machine?") },
            text = {
                Text(
                    "Delete \"${vm.name}\" (${vm.edition.displayName}) from your VM library? Attached disk references will be unlinked."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteVm(vm.id)
                        pendingDeleteVm = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_delete_vm_button")
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteVm = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun DashboardHeader(
    telemetry: HostHardwareTelemetry,
    onCreateVm: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "WinPulse VM",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.width(8.dp))
                DriverBadgePill(
                    text = "HYPERVISOR",
                    accentColor = ElectricCyan
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${telemetry.manufacturer} ${telemetry.deviceModel} • ${telemetry.cpuCoreCount} Cores • ${telemetry.totalRamMb / 1024} GB RAM",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Surface(
            shape = CircleShape,
            color = ElectricCyan.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f))
        ) {
            IconButton(
                onClick = onCreateVm,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("header_create_vm_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Create new Windows VM",
                    tint = ElectricCyan
                )
            }
        }
    }
}

@Composable
private fun HeroRatingCard(
    uiState: VmUiState,
    onReUpAll: () -> Unit,
    onDismissBanner: () -> Unit
) {
    val pass = uiState.optimizationPass
    val peakScore = uiState.peakVmRating
    val tierLabel = when {
        peakScore >= 96 -> "S+ ZERO-LAG"
        peakScore >= 88 -> "S ULTRA"
        else -> "A FAST"
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CarbonSurface),
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_indivia_gpu),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.22f,
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(22.dp))
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                CarbonSurface.copy(alpha = 0.94f),
                                CarbonSurface.copy(alpha = 0.78f),
                                CarbonSurface.copy(alpha = 0.90f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    RatingRadialGauge(
                        score = peakScore,
                        tierLabel = tierLabel,
                        size = 104.dp
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DriverBadgePill(
                            text = "WIN 11: RTX 2080 BY INDIVIA",
                            accentColor = IndiviaEmerald
                        )
                        Text(
                            text = if (uiState.allMaxedOut) {
                                "Zero-Lag Rating Locked at Peak"
                            } else {
                                "Re-Up Rating for Zero Lag"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (uiState.allMaxedOut) {
                                "All Windows VMs pinned to strongest ${uiState.telemetry.recommendedMaxVmCores}-core CPU & RTX 2080 by Indivia driver."
                            } else {
                                "Boost all VMs to ${uiState.telemetry.recommendedMaxVmCores} vCPU Turbo JIT, 120Hz zero-copy, and Indivia RTX 2080."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                AnimatedVisibility(
                    visible = pass.isRunning,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                }

                AnimatedVisibility(
                    visible = pass.lastCompletedBanner != null && !pass.isRunning
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = IndiviaEmerald.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, IndiviaEmerald.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = IndiviaEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = pass.lastCompletedBanner.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = IndiviaEmerald,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = onDismissBanner,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Dismiss notification",
                                    tint = IndiviaEmerald,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = onReUpAll,
                    enabled = !pass.isRunning,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (uiState.allMaxedOut) IndiviaEmerald else ElectricCyan,
                        contentColor = Color(0xFF04131D)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("hero_reup_rating_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (pass.isRunning) {
                            "Re-Upping CPU & GPU Drivers..."
                        } else if (uiState.allMaxedOut) {
                            "Re-Verify Strongest CPU & RTX 2080 Driver"
                        } else {
                            "Re-Up Rating to Strongest CPU & GPU Driver"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun VmProfileCard(
    vm: VmProfile,
    telemetry: HostHardwareTelemetry,
    onBoot: () -> Unit,
    onTune: () -> Unit,
    onAttachIso: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rating = remember(vm, telemetry) { vm.computeRating(telemetry) }
    val wallpaperRes = if (vm.edition.usesModernDesktop) {
        R.drawable.img_win11_wallpaper
    } else {
        R.drawable.img_classic_wallpaper
    }
    val isIndiviaRtx = vm.gpuDriver == GpuDriverProfile.INDIVIA_RTX_2080

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CarbonSurface),
        border = BorderStroke(
            1.dp,
            if (rating.isMaxedOut) IndiviaEmerald.copy(alpha = 0.45f) else SubtleBorder
        ),
        modifier = modifier.testTag("vm_card_${vm.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
            ) {
                Image(
                    painter = painterResource(id = wallpaperRes),
                    contentDescription = "${vm.edition.displayName} preview banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.20f),
                                    CarbonSurface.copy(alpha = 0.94f)
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
                    ) {
                        Text(
                            text = "${vm.edition.shortName} • ${vm.edition.buildTag}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (rating.overallScore >= 95) {
                            IndiviaEmerald.copy(alpha = 0.22f)
                        } else {
                            AmberBoost.copy(alpha = 0.22f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (rating.overallScore >= 95) IndiviaEmerald else AmberBoost
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Speed,
                                contentDescription = null,
                                tint = if (rating.overallScore >= 95) IndiviaEmerald else AmberBoost,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${rating.overallScore} ${rating.tierLabel.substringBefore(" ")}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (rating.overallScore >= 95) IndiviaEmerald else AmberBoost,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = vm.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpecChip(
                        label = "CPU",
                        value = "${vm.cpuCores} vCPU • ${vm.cpuGovernor.shortLabel}",
                        modifier = Modifier.weight(1f)
                    )
                    SpecChip(
                        label = "RAM / Hz",
                        value = "${String.format("%.1f", vm.ramMb / 1024f)} GB • ${vm.framePacing.targetFps}Hz",
                        modifier = Modifier.weight(1f)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isIndiviaRtx) IndiviaEmerald.copy(alpha = 0.11f) else ElevatedSurface,
                    border = BorderStroke(
                        1.dp,
                        if (isIndiviaRtx) IndiviaEmerald.copy(alpha = 0.35f) else SubtleBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "GPU DRIVER",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = vm.gpuDriver.displayName,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isIndiviaRtx) IndiviaEmerald else ElectricCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "${vm.gpuDriver.vramGb} GB VRAM",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    onClick = onAttachIso,
                    shape = RoundedCornerShape(10.dp),
                    color = ElevatedSurface,
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("attach_iso_vm_${vm.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DiscFull,
                            contentDescription = null,
                            tint = if (vm.isoFileName != null) ElectricCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = vm.isoFileName?.let { "$it (${vm.isoSizeLabel ?: "ISO"})" }
                                ?: "Built-in Hypervisor Image • Tap to attach .ISO",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (vm.isoFileName != null) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onBoot,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCyan,
                            contentColor = Color(0xFF04131D)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("boot_vm_button_${vm.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Boot VM",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    FilledTonalButton(
                        onClick = onTune,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("tune_vm_button_${vm.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Tune rating & drivers",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tune")
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("delete_vm_button_${vm.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete VM",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = ElevatedSurface,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EmptyVmCard(onCreateVm: () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CarbonSurface),
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Memory,
                contentDescription = null,
                tint = ElectricCyan,
                modifier = Modifier.size(40.dp)
            )
            Text(
                text = "No Windows VMs in this category",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Create a Windows 11, 10, 7, or XP virtual machine with Indivia RTX 2080 driver acceleration.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = onCreateVm,
                modifier = Modifier.height(48.dp)
            ) {
                Text("Create Windows VM")
            }
        }
    }
}
