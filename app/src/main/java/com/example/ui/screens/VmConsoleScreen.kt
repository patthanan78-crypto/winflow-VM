package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import android.net.Uri
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DiscFull
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.VideogameAsset
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GpuDriverProfile
import com.example.data.HostHardwareTelemetry
import com.example.data.VmProfile
import com.example.ui.components.DriverBadgePill
import com.example.ui.components.MetricProgressRow
import com.example.ui.screens.vm_apps.BrowserFlavor
import com.example.ui.screens.vm_apps.VmBrowserWindow
import com.example.ui.screens.vm_apps.VmGameMode
import com.example.ui.screens.vm_apps.VmGamesArcadeWindow
import com.example.ui.screens.vm_apps.VmGeminiWindow
import com.example.ui.theme.AmberBoost
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.IndiviaEmerald
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SubtleBorder
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

private sealed interface ConsoleWindowTarget {
    val title: String
    val icon: ImageVector
    val testTagKey: String

    data class BuiltIn(val window: VmAppWindow) : ConsoleWindowTarget {
        override val title: String get() = window.title
        override val icon: ImageVector get() = window.icon
        override val testTagKey: String get() = window.name.lowercase()
    }

    data class InstalledPkg(val pkg: VmPackageApp) : ConsoleWindowTarget {
        override val title: String get() = pkg.title
        override val icon: ImageVector get() = pkg.icon
        override val testTagKey: String get() = pkg.id
    }
}

private enum class VmAppWindow(val title: String, val icon: ImageVector) {
    CHROME("Google Chrome", Icons.Rounded.Public),
    FIREFOX("Mozilla Firefox", Icons.Rounded.Language),
    GEMINI("Gemini AI", Icons.Rounded.AutoAwesome),
    BLOCKCRAFT("BlockCraft (Voxel)", Icons.Rounded.SportsEsports),
    OBBY_BLOX("Obby Blox (Parkour)", Icons.Rounded.VideogameAsset),
    APP_STORE("App Store (.wpk)", Icons.Rounded.Storefront),
    TASK_MANAGER("Task Manager & GPU", Icons.Rounded.Speed),
    TERMINAL("PowerShell / CMD", Icons.Rounded.Terminal),
    THIS_PC("This PC Explorer", Icons.Rounded.FolderOpen),
    DISPLAY_SETTINGS("GPU & Display", Icons.Rounded.DisplaySettings)
}

@Composable
fun VmConsoleScreen(
    vm: VmProfile,
    telemetry: HostHardwareTelemetry,
    onReUpVm: () -> Unit,
    onUpdateResolution: (String) -> Unit,
    onInstallPackage: (String) -> Unit,
    onUninstallPackage: (String) -> Unit,
    onSaveNotes: (String) -> Unit,
    readTextFromUri: (Uri) -> String?,
    onPowerOff: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isBooting by remember(vm.id) { mutableStateOf(true) }
    var bootProgress by remember(vm.id) { mutableFloatStateOf(0f) }
    val bootLogs = remember(vm.id) { mutableStateListOf<String>() }

    var activeWindow by remember(vm.id) {
        mutableStateOf<ConsoleWindowTarget?>(ConsoleWindowTarget.BuiltIn(VmAppWindow.APP_STORE))
    }
    var startMenuOpen by remember(vm.id) { mutableStateOf(false) }

    val installedPkgApps = remember(vm.installedPackages) {
        vm.installedPackages.mapNotNull { VmPackageApp.fromId(it) }
    }
    val allDesktopApps: List<ConsoleWindowTarget> = remember(installedPkgApps) {
        VmAppWindow.entries.map { ConsoleWindowTarget.BuiltIn(it) } +
            installedPkgApps.map { ConsoleWindowTarget.InstalledPkg(it) }
    }

    val rating = remember(vm, telemetry) { vm.computeRating(telemetry) }
    var liveFps by remember { mutableIntStateOf(vm.framePacing.targetFps) }
    var cpuLoadPercent by remember { mutableIntStateOf(18) }
    var coreLoads by remember(vm.cpuCores) {
        mutableStateOf(List(vm.cpuCores.coerceAtLeast(1)) { Random.nextInt(10, 42) })
    }

    // Boot sequence
    LaunchedEffect(vm.id, isBooting) {
        if (isBooting) {
            bootLogs.clear()
            bootProgress = 0.1f
            bootLogs += "[HYPERVISOR] Allocating ${vm.cpuCores} pinned vCPU threads (${vm.cpuGovernor.shortLabel})"
            delay(280)
            bootProgress = 0.35f
            bootLogs += "[MEMORY] Locking ${vm.ramMb} MB zero-copy virtual RAM pages"
            delay(280)
            bootProgress = 0.62f
            bootLogs += "[GPU] Initializing ${vm.gpuDriver.displayName} (${vm.gpuDriver.apiBridge})"
            delay(320)
            bootProgress = 0.85f
            if (vm.isoFileName != null) {
                bootLogs += "[STORAGE] Mounting optical image D:\\ -> ${vm.isoFileName}"
            } else {
                bootLogs += "[STORAGE] Mounting NVMe virtual disk C:\\ (${vm.storageGb} GB NTFS)"
            }
            delay(280)
            bootProgress = 1f
            bootLogs += "[OS] Booting ${vm.edition.displayName} (${vm.edition.buildTag})... READY"
            delay(240)
            isBooting = false
        }
    }

    // Live frame pacing & CPU telemetry ticker while desktop is running
    LaunchedEffect(isBooting, vm.framePacing, vm.cpuCores) {
        while (!isBooting) {
            val target = vm.framePacing.targetFps
            liveFps = (target - Random.nextInt(0, 2)).coerceAtLeast(1)
            cpuLoadPercent = Random.nextInt(12, 34)
            coreLoads = List(vm.cpuCores.coerceAtLeast(1)) { Random.nextInt(8, 48) }
            delay(1000L)
        }
    }

    val wallpaperRes = if (vm.edition.usesModernDesktop) {
        R.drawable.img_win11_wallpaper
    } else {
        R.drawable.img_classic_wallpaper
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Hypervisor Control & Telemetry Bar
        Surface(
            color = CarbonSurface,
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onPowerOff,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("console_power_off_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PowerSettingsNew,
                            contentDescription = "Power off VM",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = vm.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$liveFps FPS • ${vm.framePacing.frameTimeMs}ms • ${vm.gpuDriver.shortBadge}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (vm.gpuDriver == GpuDriverProfile.INDIVIA_RTX_2080) {
                                IndiviaEmerald
                            } else {
                                ElectricCyan
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (!rating.isMaxedOut) {
                    Button(
                        onClick = onReUpVm,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = IndiviaEmerald,
                            contentColor = Color(0xFF031A11)
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("console_reup_boost_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Re-Up Max", style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    DriverBadgePill(
                        text = "S+ ${rating.overallScore}",
                        accentColor = IndiviaEmerald
                    )
                }
            }
        }

        // Main VM Viewport
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (isBooting) {
                BootConsoleView(
                    vm = vm,
                    progress = bootProgress,
                    logs = bootLogs,
                    onSkip = { isBooting = false }
                )
            } else {
                // Wallpaper Layer
                Image(
                    painter = painterResource(id = wallpaperRes),
                    contentDescription = "${vm.edition.displayName} virtual desktop wallpaper",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.25f))
                )

                // Desktop Icons (left vertical column in landscape) + Active Window Area
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 58.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Left Desktop Icon Column
                    Column(
                        modifier = Modifier
                            .width(152.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        allDesktopApps.forEach { target ->
                            val isOpen = activeWindow == target
                            Surface(
                                onClick = {
                                    activeWindow = target
                                    startMenuOpen = false
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isOpen) {
                                    ElectricCyan.copy(alpha = 0.28f)
                                } else {
                                    Color.Black.copy(alpha = 0.45f)
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (isOpen) ElectricCyan else Color.White.copy(alpha = 0.16f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("desktop_icon_${target.testTagKey}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = target.icon,
                                        contentDescription = target.title,
                                        tint = if (target is ConsoleWindowTarget.InstalledPkg) target.pkg.accent else Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = target.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // Active App Window
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    ) {
                    activeWindow?.let { window ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFF0C1322).copy(alpha = 0.94f),
                            border = BorderStroke(1.dp, SubtleBorder),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                // Window Title Bar
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(ElevatedSurface)
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = window.icon,
                                            contentDescription = null,
                                            tint = ElectricCyan,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "${window.title} — ${vm.edition.shortName}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White
                                        )
                                    }
                                    IconButton(
                                        onClick = { activeWindow = null },
                                        modifier = Modifier
                                            .size(32.dp)
                                            .testTag("close_vm_window_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Close window",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                ) {
                                    when (window) {
                                        is ConsoleWindowTarget.BuiltIn -> when (window.window) {
                                            VmAppWindow.CHROME -> VmBrowserWindow(
                                                initialFlavor = BrowserFlavor.CHROME
                                            )
                                            VmAppWindow.FIREFOX -> VmBrowserWindow(
                                                initialFlavor = BrowserFlavor.FIREFOX
                                            )
                                            VmAppWindow.GEMINI -> VmGeminiWindow(
                                                vm = vm
                                            )
                                            VmAppWindow.BLOCKCRAFT -> VmGamesArcadeWindow(
                                                vm = vm,
                                                initialMode = VmGameMode.BLOCKCRAFT
                                            )
                                            VmAppWindow.OBBY_BLOX -> VmGamesArcadeWindow(
                                                vm = vm,
                                                initialMode = VmGameMode.OBBY_BLOX
                                            )
                                            VmAppWindow.APP_STORE -> VmAppStoreWindow(
                                                vm = vm,
                                                onInstallPackage = onInstallPackage,
                                                onUninstallPackage = { pkgId ->
                                                    if ((activeWindow as? ConsoleWindowTarget.InstalledPkg)?.pkg?.id == pkgId) {
                                                        activeWindow = ConsoleWindowTarget.BuiltIn(VmAppWindow.APP_STORE)
                                                    }
                                                    onUninstallPackage(pkgId)
                                                },
                                                onLaunchPackage = { pkg ->
                                                    activeWindow = ConsoleWindowTarget.InstalledPkg(pkg)
                                                }
                                            )
                                            VmAppWindow.TASK_MANAGER -> TaskManagerWindow(
                                                vm = vm,
                                                liveFps = liveFps,
                                                cpuLoadPercent = cpuLoadPercent,
                                                coreLoads = coreLoads,
                                                ratingScore = rating.overallScore
                                            )
                                            VmAppWindow.TERMINAL -> TerminalWindow(
                                                vm = vm,
                                                telemetry = telemetry
                                            )
                                            VmAppWindow.THIS_PC -> ThisPcWindow(vm = vm)
                                            VmAppWindow.DISPLAY_SETTINGS -> DisplaySettingsWindow(
                                                vm = vm,
                                                isMaxed = rating.isMaxedOut,
                                                onSelectResolution = onUpdateResolution,
                                                onReUpVm = onReUpVm
                                            )
                                        }
                                        is ConsoleWindowTarget.InstalledPkg -> when (window.pkg) {
                                            VmPackageApp.NOTEPAD_PRO -> NotepadProWindow(
                                                vm = vm,
                                                onSaveNotes = onSaveNotes,
                                                readTextFromUri = readTextFromUri
                                            )
                                            VmPackageApp.CALCULATOR -> CalculatorWindow()
                                            VmPackageApp.PAINT_STUDIO -> PaintStudioWindow()
                                            VmPackageApp.INDIVIA_BENCH -> IndiviaBenchWindow(
                                                vm = vm,
                                                telemetry = telemetry
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    }
                }

                // Start Menu Overlay
                androidx.compose.animation.AnimatedVisibility(
                    visible = startMenuOpen,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(if (vm.edition.usesModernDesktop) Alignment.BottomCenter else Alignment.BottomStart)
                        .padding(start = 12.dp, end = 12.dp, bottom = 62.dp)
                ) {
                    StartMenuPanel(
                        vm = vm,
                        apps = allDesktopApps,
                        onOpenApp = { app ->
                            activeWindow = app
                            startMenuOpen = false
                        },
                        onRestart = {
                            startMenuOpen = false
                            isBooting = true
                        },
                        onPowerOff = onPowerOff
                    )
                }

                // Windows Taskbar at bottom of VM screen
                val timeString = remember(liveFps) {
                    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                }
                Surface(
                    color = Color(0xFF080D18).copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = if (vm.edition.usesModernDesktop) {
                            Arrangement.SpaceBetween
                        } else {
                            Arrangement.SpaceBetween
                        }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState())
                        ) {
                            Surface(
                                onClick = { startMenuOpen = !startMenuOpen },
                                shape = RoundedCornerShape(10.dp),
                                color = if (startMenuOpen) ElectricCyan.copy(alpha = 0.25f) else ElevatedSurface,
                                modifier = Modifier
                                    .height(38.dp)
                                    .testTag("vm_start_menu_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.GridView,
                                        contentDescription = "Start Menu",
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Start",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                }
                            }

                            allDesktopApps.forEach { app ->
                                val active = activeWindow == app
                                IconButton(
                                    onClick = {
                                        activeWindow = app
                                        startMenuOpen = false
                                    },
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Icon(
                                        imageVector = app.icon,
                                        contentDescription = app.title,
                                        tint = if (active) ElectricCyan else Color(0xFF94A3B8),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = vm.displayResolution,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF94A3B8)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = timeString,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BootConsoleView(
    vm: VmProfile,
    progress: Float,
    logs: List<String>,
    onSkip: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF04070D))
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Computer,
                    contentDescription = null,
                    tint = ElectricCyan,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "WinPulse Hypervisor BIOS",
                        style = MaterialTheme.typography.titleLarge,
                        color = ElectricCyan
                    )
                    Text(
                        text = "${vm.edition.displayName} • ${vm.gpuDriver.displayName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = IndiviaEmerald
                    )
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                color = ElectricCyan,
                trackColor = SubtleBorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(6.dp))
            )

            logs.forEach { line ->
                Text(
                    text = line,
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFE2E8F0)
                )
            }
        }

        TextButton(
            onClick = onSkip,
            modifier = Modifier
                .align(Alignment.End)
                .height(48.dp)
                .testTag("skip_boot_button")
        ) {
            Text("Fast-Forward Desktop →", color = ElectricCyan)
        }
    }
}

@Composable
private fun TaskManagerWindow(
    vm: VmProfile,
    liveFps: Int,
    cpuLoadPercent: Int,
    coreLoads: List<Int>,
    ratingScore: Int
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ConsoleStatBox(
                title = "Frame Rate",
                value = "$liveFps FPS",
                subtitle = "${vm.framePacing.frameTimeMs} ms pacing",
                accent = IndiviaEmerald,
                modifier = Modifier.weight(1f)
            )
            ConsoleStatBox(
                title = "CPU Load",
                value = "$cpuLoadPercent%",
                subtitle = "${vm.cpuCores} vCPU Pinned",
                accent = ElectricCyan,
                modifier = Modifier.weight(1f)
            )
            ConsoleStatBox(
                title = "VM Rating",
                value = "$ratingScore/100",
                subtitle = if (ratingScore >= 95) "S+ Zero-Lag" else "Active",
                accent = AmberBoost,
                modifier = Modifier.weight(1f)
            )
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = IndiviaEmerald.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, IndiviaEmerald.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "GPU 0: ${vm.gpuDriver.displayName}",
                    style = MaterialTheme.typography.titleMedium,
                    color = IndiviaEmerald
                )
                Text(
                    text = "${vm.gpuDriver.apiBridge} • ${vm.gpuDriver.vramGb} GB Dedicated Virtual VRAM",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFCBD5E1)
                )
                MetricProgressRow(
                    label = "Shader Cache Hit Rate",
                    valueText = "Zero-Copy",
                    score = if (vm.gpuDriver == GpuDriverProfile.INDIVIA_RTX_2080) 99 else 84,
                    accentColor = IndiviaEmerald
                )
            }
        }

        Text(
            text = "Virtual CPU Threads (${vm.cpuGovernor.shortLabel})",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White
        )
        coreLoads.forEachIndexed { idx, load ->
            MetricProgressRow(
                label = "vCPU $idx",
                valueText = "Pinned",
                score = load,
                accentColor = ElectricCyan
            )
        }
    }
}

@Composable
private fun TerminalWindow(
    vm: VmProfile,
    telemetry: HostHardwareTelemetry
) {
    var inputCommand by remember { mutableStateOf("") }
    val outputLines = remember(vm.id) {
        mutableStateListOf(
            "Microsoft Windows [${vm.edition.buildTag}]",
            "(c) WinPulse Virtual Workstation. GPU: ${vm.gpuDriver.displayName}",
            "Type 'help', 'indivia-smi', 'dxdiag', or 'systeminfo' below.",
            ""
        )
    }

    fun executeCommand(raw: String) {
        val cmd = raw.trim()
        if (cmd.isEmpty()) return
        outputLines += "C:\\Users\\Admin> $cmd"
        when (cmd.lowercase()) {
            "cls", "clear" -> outputLines.clear()
            "help" -> {
                outputLines += "Commands: indivia-smi | dxdiag | systeminfo | winver | tasklist | cls"
            }
            "indivia-smi", "nvidia-smi" -> {
                outputLines += "+--------------------------------------------------+"
                outputLines += "| GPU: ${vm.gpuDriver.displayName.padEnd(43)}|"
                outputLines += "| Bridge: ${vm.gpuDriver.apiBridge.padEnd(40)}|"
                outputLines += "| VRAM: ${vm.gpuDriver.vramGb}192 MiB | Pacing: ${vm.framePacing.targetFps} Hz Zero-Lag     |"
                outputLines += "+--------------------------------------------------+"
            }
            "dxdiag" -> {
                outputLines += "Operating System: ${vm.edition.displayName}"
                outputLines += "Processor: ${vm.cpuCores} vCPUs (${vm.cpuGovernor.shortLabel})"
                outputLines += "Memory: ${vm.ramMb} MB RAM"
                outputLines += "Display Device: ${vm.gpuDriver.displayName} (${vm.displayResolution})"
            }
            "systeminfo" -> {
                outputLines += "OS Name:       ${vm.edition.displayName}"
                outputLines += "Host Device:   ${telemetry.manufacturer} ${telemetry.deviceModel} (${telemetry.primaryAbi})"
                outputLines += "vCPU Cores:    ${vm.cpuCores} @ ${telemetry.maxCpuFreqMhz} MHz max"
                outputLines += "Virtual RAM:   ${vm.ramMb} MB"
                outputLines += "GPU Driver:    ${vm.gpuDriver.displayName}"
            }
            "winver" -> {
                outputLines += "${vm.edition.displayName} (${vm.edition.buildTag})"
            }
            "tasklist" -> {
                outputLines += "explorer.exe          1840 Console    124,400 K"
                outputLines += "indivia_rtx_bridge    2204 Services    88,120 K"
                outputLines += "dwm.exe               1120 Console     64,800 K"
                outputLines += "winpulse_jit.exe       904 System      42,000 K"
            }
            else -> {
                outputLines += "Executed '$cmd' in ${vm.edition.shortName} shell (0.4ms)"
            }
        }
        outputLines += ""
        inputCommand = ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050810))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(listOf("indivia-smi", "dxdiag", "systeminfo", "winver", "tasklist", "cls")) { quick ->
                Surface(
                    onClick = { executeCommand(quick) },
                    shape = RoundedCornerShape(8.dp),
                    color = ElevatedSurface,
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Text(
                        text = quick,
                        fontFamily = JetBrainsMonoFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            items(outputLines) { line ->
                Text(
                    text = line,
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (line.startsWith("C:\\")) IndiviaEmerald else Color(0xFFE2E8F0)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputCommand,
                onValueChange = { inputCommand = it },
                placeholder = { Text("Enter Windows command...", color = Color(0xFF64748B)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { executeCommand(inputCommand) }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricCyan,
                    unfocusedBorderColor = SubtleBorder,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("terminal_command_input")
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = { executeCommand(inputCommand) },
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ElectricCyan)
                    .testTag("terminal_send_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = "Run command",
                    tint = Color(0xFF04131D)
                )
            }
        }
    }
}

@Composable
private fun ThisPcWindow(vm: VmProfile) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Devices and Drives",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White
        )

        DriveTile(
            title = "Local Disk (C:) — ${vm.edition.shortName}",
            detail = "Virtual NVMe • ${vm.storageGb} GB Capacity • NTFS",
            icon = Icons.Rounded.Memory,
            accent = ElectricCyan
        )

        DriveTile(
            title = if (vm.isoFileName != null) {
                "Mounted ISO (D:) — ${vm.isoFileName}"
            } else {
                "Hypervisor Tools (D:)"
            },
            detail = vm.isoSizeLabel?.let { "User Image • $it" }
                ?: "Indivia RTX 2080 & VirtIO Driver ISO",
            icon = Icons.Rounded.DiscFull,
            accent = IndiviaEmerald
        )

        Text(
            text = "System Folders",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White
        )
        listOf(
            "C:\\Windows\\System32\\Drivers\\IndiviaRTX2080.sys",
            "C:\\Program Files\\WinPulse Guest Additions",
            "C:\\Users\\Admin\\Desktop"
        ).forEach { path ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ElevatedSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = path,
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFCBD5E1),
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

@Composable
private fun DisplaySettingsWindow(
    vm: VmProfile,
    isMaxed: Boolean,
    onSelectResolution: (String) -> Unit,
    onReUpVm: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Active Display Adapter: ${vm.gpuDriver.displayName}",
            style = MaterialTheme.typography.titleMedium,
            color = IndiviaEmerald
        )
        Text(
            text = "Select virtual framebuffer resolution:",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF94A3B8)
        )

        listOf("1920 x 1080", "2560 x 1440", "1600 x 900", "1280 x 720").forEach { res ->
            val selected = vm.displayResolution == res
            Surface(
                onClick = { onSelectResolution(res) },
                shape = RoundedCornerShape(10.dp),
                color = if (selected) ElectricCyan.copy(alpha = 0.18f) else ElevatedSurface,
                border = BorderStroke(1.dp, if (selected) ElectricCyan else SubtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(res, color = Color.White, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = if (selected) "ACTIVE" else "Apply",
                        color = if (selected) ElectricCyan else Color(0xFF94A3B8),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        if (!isMaxed) {
            Button(
                onClick = onReUpVm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = IndiviaEmerald,
                    contentColor = Color(0xFF031A11)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Rounded.Bolt, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Re-Up to Max CPU & RTX 2080 by Indivia", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun StartMenuPanel(
    vm: VmProfile,
    apps: List<ConsoleWindowTarget>,
    onOpenApp: (ConsoleWindowTarget) -> Unit,
    onRestart: () -> Unit,
    onPowerOff: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF0D1526).copy(alpha = 0.96f),
        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f)),
        modifier = Modifier
            .width(300.dp)
            .heightIn(max = 260.dp)
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = vm.edition.displayName,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
            Text(
                text = "GPU: ${vm.gpuDriver.displayName}",
                style = MaterialTheme.typography.labelSmall,
                color = IndiviaEmerald
            )

            apps.forEach { app ->
                Surface(
                    onClick = { onOpenApp(app) },
                    shape = RoundedCornerShape(10.dp),
                    color = ElevatedSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = app.icon,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(app.title, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = onRestart) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = ElectricCyan)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reboot", color = ElectricCyan)
                }
                TextButton(onClick = onPowerOff) {
                    Icon(Icons.Rounded.PowerSettingsNew, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Shut Down", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun ConsoleStatBox(
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ElevatedSurface,
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                color = accent,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFCBD5E1),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DriveTile(
    title: String,
    detail: String,
    icon: ImageVector,
    accent: Color
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ElevatedSurface,
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f))
            ) {
                Icon(icon, contentDescription = null, tint = accent)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text(detail, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF94A3B8))
            }
        }
    }
}
