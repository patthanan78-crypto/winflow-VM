package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DiscFull
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.VideogameAsset
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import com.example.R
import com.example.data.GpuDriverProfile
import com.example.data.HostHardwareTelemetry
import com.example.data.VmProfile
import com.example.ui.components.DriverBadgePill
import com.example.ui.components.MetricProgressRow
import com.example.online.OnlineGameRepository
import com.example.ui.screens.vm_apps.BLOCKCRAFT_SERVER_PORTAL_URL
import com.example.ui.screens.vm_apps.BrowserFlavor
import com.example.ui.screens.vm_apps.VmBrowserWindow
import com.example.ui.screens.vm_apps.VmGameMode
import com.example.ui.screens.vm_apps.VmGamesArcadeWindow
import com.example.ui.screens.vm_apps.VmGeminiWindow
import com.example.ui.screens.vm_apps.VmRobligStudioScreen
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch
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
    BLOCKCRAFT("BlockCraft 3D", Icons.Rounded.SportsEsports),
    OBBY_BLOX("Obby Blox 3D", Icons.Rounded.VideogameAsset),
    ROBLIG_STUDIO("Roblig Studio", Icons.Rounded.Build),
    APP_STORE("App Store (.wpk)", Icons.Rounded.Storefront),
    TASK_MANAGER("Task Manager & GPU", Icons.Rounded.Speed),
    TERMINAL("PowerShell / CMD", Icons.Rounded.Terminal),
    THIS_PC("This PC Explorer", Icons.Rounded.FolderOpen),
    DISPLAY_SETTINGS("GPU & Display", Icons.Rounded.DisplaySettings)
}

private data class VmWindowState(
    val target: ConsoleWindowTarget,
    val isMinimized: Boolean = false,
    val isMaximized: Boolean = true,
    val widthFrac: Float = 0.72f,
    val heightFrac: Float = 0.78f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val zOrder: Int = 0
)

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

    // Multitasking window list (multiple apps can stay open, minimized in taskbar, shrunk, resized & moved!)
    val openWindows = remember(vm.id) {
        mutableStateListOf(
            VmWindowState(
                target = ConsoleWindowTarget.BuiltIn(VmAppWindow.APP_STORE),
                isMinimized = false,
                isMaximized = true,
                zOrder = 1
            )
        )
    }
    var nextZOrder by remember(vm.id) { mutableIntStateOf(2) }
    var browserInitialUrl by remember(vm.id) { mutableStateOf<String?>(null) }
    var autoOpenMcMultiplayer by remember(vm.id) { mutableStateOf(false) }
    val consoleScope = rememberCoroutineScope()
    val appContext = androidx.compose.ui.platform.LocalContext.current
    var startMenuOpen by remember(vm.id) { mutableStateOf(false) }

    // Back-screen Display Scaling & Eye-Comfort Zoom (shrink safely down to 14dp on pure black back screen!)
    var displayWidthFrac by remember(vm.id) { mutableFloatStateOf(1.0f) }
    var displayHeightFrac by remember(vm.id) { mutableFloatStateOf(1.0f) }
    var eyeZoomScale by remember(vm.id) { mutableFloatStateOf(1.0f) }
    var showDisplayPopup by remember(vm.id) { mutableStateOf(false) }
    var tiny14pxMode by remember(vm.id) { mutableStateOf(false) }

    fun openOrFocusWindow(target: ConsoleWindowTarget) {
        val existingIdx = openWindows.indexOfFirst { it.target == target }
        if (existingIdx >= 0) {
            openWindows[existingIdx] = openWindows[existingIdx].copy(
                isMinimized = false,
                zOrder = nextZOrder++
            )
        } else {
            val cascade = (openWindows.size % 4) * 18f
            openWindows.add(
                VmWindowState(
                    target = target,
                    isMinimized = false,
                    isMaximized = openWindows.isEmpty(),
                    widthFrac = 0.72f,
                    heightFrac = 0.78f,
                    offsetX = cascade,
                    offsetY = cascade,
                    zOrder = nextZOrder++
                )
            )
        }
        startMenuOpen = false
    }

    fun closeWindow(target: ConsoleWindowTarget) {
        openWindows.removeAll { it.target == target }
    }

    fun minimizeWindow(target: ConsoleWindowTarget) {
        val idx = openWindows.indexOfFirst { it.target == target }
        if (idx >= 0) {
            openWindows[idx] = openWindows[idx].copy(isMinimized = true)
        }
    }

    fun toggleShrinkWindow(target: ConsoleWindowTarget) {
        val idx = openWindows.indexOfFirst { it.target == target }
        if (idx >= 0) {
            val cur = openWindows[idx]
            openWindows[idx] = if (cur.isMaximized) {
                cur.copy(isMaximized = false, widthFrac = 0.66f, heightFrac = 0.72f, zOrder = nextZOrder++)
            } else {
                cur.copy(isMaximized = true, offsetX = 0f, offsetY = 0f, zOrder = nextZOrder++)
            }
        }
    }

    val topFocusedWindow = openWindows.filter { !it.isMinimized }.maxByOrNull { it.zOrder }?.target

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

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = { showDisplayPopup = !showDisplayPopup },
                        shape = RoundedCornerShape(10.dp),
                        color = if (showDisplayPopup || tiny14pxMode || displayWidthFrac < 0.99f || displayHeightFrac < 0.99f || eyeZoomScale != 1f) {
                            ElectricCyan.copy(alpha = 0.22f)
                        } else {
                            ElevatedSurface
                        },
                        border = BorderStroke(1.dp, if (showDisplayPopup) ElectricCyan else SubtleBorder),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("console_display_scale_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.ZoomIn, contentDescription = "Resize display", tint = ElectricCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (tiny14pxMode) "14px" else "${(displayWidthFrac * 100).roundToInt()}%•${"%.1f".format(eyeZoomScale)}x",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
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
        }

        // Pure Black Back Screen holding the resizable VM Display Viewport!
        val baseDensity = LocalDensity.current
        BoxWithConstraints(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color.Black)
        ) {
            val targetWidth = if (tiny14pxMode) 14.dp else (maxWidth * displayWidthFrac).coerceIn(14.dp, maxWidth)
            val targetHeight = if (tiny14pxMode) 14.dp else (maxHeight * displayHeightFrac).coerceIn(14.dp, maxHeight)
            val isScaledDown = tiny14pxMode || displayWidthFrac < 0.99f || displayHeightFrac < 0.99f

            Box(
                modifier = Modifier
                    .size(width = targetWidth, height = targetHeight)
                    .clip(RoundedCornerShape(if (isScaledDown) 6.dp else 0.dp))
                    .background(Color.Black)
                    .then(
                        if (isScaledDown) {
                            Modifier.background(Color.Black)
                        } else Modifier
                    )
            ) {
                CompositionLocalProvider(
                    LocalDensity provides Density(
                        density = baseDensity.density * eyeZoomScale,
                        fontScale = baseDensity.fontScale * eyeZoomScale
                    )
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (isBooting) {
                            OsBootScreen(
                                vm = vm,
                                progress = bootProgress,
                                logs = bootLogs,
                                onSkip = { isBooting = false }
                            )
                        } else {
                            // Wallpaper Layer (custom aurora backdrop for Winflow!)
                            if (vm.edition.isWinflow) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.linearGradient(
                                                if (vm.edition.usesFloatingTaskbar) {
                                                    listOf(Color(0xFF06162A), Color(0xFF0B3B4F), Color(0xFF082032))
                                                } else {
                                                    listOf(Color(0xFF071A1E), Color(0xFF0C4A52), Color(0xFF041117))
                                                }
                                            )
                                        )
                                )
                            } else {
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
                            }

                // Desktop Icons (left vertical column) + True Resizable Multitasking Area
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            start = 10.dp,
                            end = 10.dp,
                            top = 8.dp,
                            bottom = if (vm.edition.usesFloatingTaskbar) 68.dp else 58.dp
                        ),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Left Desktop Icon Column
                    Column(
                        modifier = Modifier
                            .width(146.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        allDesktopApps.forEach { target ->
                            val isOpen = openWindows.any { it.target == target }
                            val isFocused = topFocusedWindow == target
                            Surface(
                                onClick = { openOrFocusWindow(target) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isFocused) {
                                    ElectricCyan.copy(alpha = 0.30f)
                                } else if (isOpen) {
                                    IndiviaEmerald.copy(alpha = 0.20f)
                                } else {
                                    Color.Black.copy(alpha = 0.45f)
                                },
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        isFocused -> ElectricCyan
                                        isOpen -> IndiviaEmerald
                                        else -> Color.White.copy(alpha = 0.16f)
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("desktop_icon_${target.testTagKey}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = target.icon,
                                        contentDescription = target.title,
                                        tint = if (target is ConsoleWindowTarget.InstalledPkg) target.pkg.accent else Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(7.dp))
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

                    // Multitasking Window Workspace
                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    ) {
                        val areaW = maxWidth
                        val areaH = maxHeight
                        val visibleWindows = openWindows.filter { !it.isMinimized }.sortedBy { it.zOrder }

                        visibleWindows.forEach { winState ->
                            val window = winState.target
                            val isTop = winState.target == topFocusedWindow
                            val wDp = if (winState.isMaximized) areaW else (areaW * winState.widthFrac).coerceIn(180.dp, areaW)
                            val hDp = if (winState.isMaximized) areaH else (areaH * winState.heightFrac).coerceIn(130.dp, areaH)
                            val offX = if (winState.isMaximized) 0 else winState.offsetX.roundToInt()
                            val offY = if (winState.isMaximized) 0 else winState.offsetY.roundToInt()

                            Surface(
                                shape = RoundedCornerShape(if (winState.isMaximized) 14.dp else 16.dp),
                                color = Color(0xFF0C1322).copy(alpha = 0.95f),
                                border = BorderStroke(
                                    if (isTop) 1.5.dp else 1.dp,
                                    if (isTop) ElectricCyan.copy(alpha = 0.65f) else SubtleBorder
                                ),
                                shadowElevation = if (isTop) 10.dp else 4.dp,
                                modifier = Modifier
                                    .offset { IntOffset(offX, offY) }
                                    .size(width = wDp, height = hDp)
                                    .clickable {
                                        val idx = openWindows.indexOfFirst { it.target == window }
                                        if (idx >= 0) openWindows[idx] = openWindows[idx].copy(zOrder = nextZOrder++)
                                    }
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        // Draggable Title Bar with all 3 buttons: Taskbar (Minimize), Shrink/Expand, Exit
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(if (isTop) ElevatedSurface else Color(0xFF10192C))
                                                .pointerInput(window, winState.isMaximized) {
                                                    if (!winState.isMaximized) {
                                                        detectDragGestures { change, drag ->
                                                            change.consume()
                                                            val idx = openWindows.indexOfFirst { it.target == window }
                                                            if (idx >= 0) {
                                                                val cur = openWindows[idx]
                                                                openWindows[idx] = cur.copy(
                                                                    offsetX = (cur.offsetX + drag.x).coerceIn(-80f, 360f),
                                                                    offsetY = (cur.offsetY + drag.y).coerceIn(0f, 240f),
                                                                    zOrder = nextZOrder++
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                                .padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    imageVector = window.icon,
                                                    contentDescription = null,
                                                    tint = ElectricCyan,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "${window.title} — ${vm.edition.shortName}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (!winState.isMaximized) {
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = "${(winState.widthFrac * 100).roundToInt()}×${(winState.heightFrac * 100).roundToInt()}%",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color(0xFF94A3B8)
                                                    )
                                                }
                                            }

                                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                                                // Button 1: Put in Taskbar (Minimize)
                                                IconButton(
                                                    onClick = { minimizeWindow(window) },
                                                    modifier = Modifier
                                                        .size(32.dp)
                                                        .testTag("minimize_vm_window_button")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Remove,
                                                        contentDescription = "Put in taskbar",
                                                        tint = AmberBoost,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                // Button 2: Shrink / Expand (Resizable Window Toggle)
                                                IconButton(
                                                    onClick = { toggleShrinkWindow(window) },
                                                    modifier = Modifier
                                                        .size(32.dp)
                                                        .testTag("shrink_vm_window_button")
                                                ) {
                                                    Icon(
                                                        imageVector = if (winState.isMaximized) Icons.Rounded.CloseFullscreen else Icons.Rounded.OpenInFull,
                                                        contentDescription = if (winState.isMaximized) "Shrink window" else "Maximize window",
                                                        tint = ElectricCyan,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                                // Button 3: Exit (Close Window)
                                                IconButton(
                                                    onClick = { closeWindow(window) },
                                                    modifier = Modifier
                                                        .size(32.dp)
                                                        .testTag("close_vm_window_button")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Close,
                                                        contentDescription = "Exit window",
                                                        tint = Color(0xFFFCA5A5),
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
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
                                                        initialFlavor = BrowserFlavor.CHROME,
                                                        initialUrl = browserInitialUrl,
                                                        onCreateServerFromWeb = { name, mode, seed, maxPlayers, motd, joinCode ->
                                                            val user = Firebase.auth.currentUser
                                                            if (user == null) {
                                                                consoleScope.launch {
                                                                    autoOpenMcMultiplayer = true
                                                                    openOrFocusWindow(ConsoleWindowTarget.BuiltIn(VmAppWindow.BLOCKCRAFT))
                                                                }
                                                                "Sign in with Google inside BlockCraft Multiplayer to launch your free server!"
                                                            } else {
                                                                val repo = OnlineGameRepository(appContext)
                                                                val ownerName = user.displayName?.takeIf { it.isNotBlank() }
                                                                    ?: user.email?.substringBefore("@")
                                                                    ?: "Host"
                                                                consoleScope.launch {
                                                                    repo.createServer(
                                                                        name = name,
                                                                        mode = mode,
                                                                        seed = seed,
                                                                        maxPlayers = maxPlayers,
                                                                        motd = motd,
                                                                        ownerName = ownerName,
                                                                        requestedJoinCode = joinCode
                                                                    )
                                                                    autoOpenMcMultiplayer = true
                                                                    openOrFocusWindow(ConsoleWindowTarget.BuiltIn(VmAppWindow.BLOCKCRAFT))
                                                                }
                                                                "OK"
                                                            }
                                                        }
                                                    )
                                                    VmAppWindow.FIREFOX -> VmBrowserWindow(
                                                        initialFlavor = BrowserFlavor.FIREFOX,
                                                        initialUrl = browserInitialUrl
                                                    )
                                                    VmAppWindow.GEMINI -> VmGeminiWindow(vm = vm)
                                                    VmAppWindow.BLOCKCRAFT -> VmGamesArcadeWindow(
                                                        vm = vm,
                                                        initialMode = VmGameMode.BLOCKCRAFT,
                                                        onOpenServerWebsite = {
                                                            browserInitialUrl = BLOCKCRAFT_SERVER_PORTAL_URL
                                                            openOrFocusWindow(ConsoleWindowTarget.BuiltIn(VmAppWindow.CHROME))
                                                        },
                                                        onOpenRobligStudio = {
                                                            openOrFocusWindow(ConsoleWindowTarget.BuiltIn(VmAppWindow.ROBLIG_STUDIO))
                                                        },
                                                        autoOpenMcMultiplayer = autoOpenMcMultiplayer,
                                                        onConsumeAutoOpenMc = { autoOpenMcMultiplayer = false }
                                                    )
                                                    VmAppWindow.OBBY_BLOX -> VmGamesArcadeWindow(
                                                        vm = vm,
                                                        initialMode = VmGameMode.OBBY_BLOX,
                                                        onOpenServerWebsite = {
                                                            browserInitialUrl = BLOCKCRAFT_SERVER_PORTAL_URL
                                                            openOrFocusWindow(ConsoleWindowTarget.BuiltIn(VmAppWindow.CHROME))
                                                        },
                                                        onOpenRobligStudio = {
                                                            openOrFocusWindow(ConsoleWindowTarget.BuiltIn(VmAppWindow.ROBLIG_STUDIO))
                                                        }
                                                    )
                                                    VmAppWindow.ROBLIG_STUDIO -> VmRobligStudioScreen(
                                                        onOpenObbyBlox = {
                                                            openOrFocusWindow(ConsoleWindowTarget.BuiltIn(VmAppWindow.OBBY_BLOX))
                                                        }
                                                    )
                                                    VmAppWindow.APP_STORE -> VmAppStoreWindow(
                                                        vm = vm,
                                                        onInstallPackage = onInstallPackage,
                                                        onUninstallPackage = { pkgId ->
                                                            openWindows.removeAll { (it.target as? ConsoleWindowTarget.InstalledPkg)?.pkg?.id == pkgId }
                                                            onUninstallPackage(pkgId)
                                                        },
                                                        onLaunchPackage = { pkg ->
                                                            openOrFocusWindow(ConsoleWindowTarget.InstalledPkg(pkg))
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
                                                        displayWidthFrac = displayWidthFrac,
                                                        displayHeightFrac = displayHeightFrac,
                                                        eyeZoomScale = eyeZoomScale,
                                                        tiny14pxMode = tiny14pxMode,
                                                        onChangeDisplayScale = { w, h, z, tiny ->
                                                            displayWidthFrac = w
                                                            displayHeightFrac = h
                                                            eyeZoomScale = z
                                                            tiny14pxMode = tiny
                                                        },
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

                                    // Interactive Bottom-Right Resize Grip (always resize any shrunk/floating window!)
                                    if (!winState.isMaximized) {
                                        Surface(
                                            shape = RoundedCornerShape(topStart = 10.dp),
                                            color = ElectricCyan.copy(alpha = 0.25f),
                                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .size(28.dp)
                                                .pointerInput(window) {
                                                    detectDragGestures { change, drag ->
                                                        change.consume()
                                                        val idx = openWindows.indexOfFirst { it.target == window }
                                                        if (idx >= 0) {
                                                            val cur = openWindows[idx]
                                                            openWindows[idx] = cur.copy(
                                                                widthFrac = (cur.widthFrac + drag.x / 600f).coerceIn(0.32f, 1.0f),
                                                                heightFrac = (cur.heightFrac + drag.y / 380f).coerceIn(0.32f, 1.0f),
                                                                zOrder = nextZOrder++
                                                            )
                                                        }
                                                    }
                                                }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DragHandle,
                                                    contentDescription = "Drag to resize window",
                                                    tint = ElectricCyan,
                                                    modifier = Modifier.size(16.dp)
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
                        .align(if (vm.edition.usesModernDesktop || vm.edition.usesFloatingTaskbar) Alignment.BottomCenter else Alignment.BottomStart)
                        .padding(start = 12.dp, end = 12.dp, bottom = if (vm.edition.usesFloatingTaskbar) 72.dp else 62.dp)
                ) {
                    StartMenuPanel(
                        vm = vm,
                        apps = allDesktopApps,
                        onOpenApp = { app -> openOrFocusWindow(app) },
                        onRestart = {
                            startMenuOpen = false
                            isBooting = true
                        },
                        onPowerOff = onPowerOff
                    )
                }

                // Taskbar: FLOATING glass dock on Winflow 16–19, docked bar on Windows & Winflow 1!
                val timeString = remember(liveFps) {
                    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                }
                val isFloating = vm.edition.usesFloatingTaskbar
                Surface(
                    shape = RoundedCornerShape(if (isFloating) 22.dp else 0.dp),
                    color = if (isFloating) Color(0xFF0A162B).copy(alpha = 0.88f) else Color(0xFF080D18).copy(alpha = 0.90f),
                    border = BorderStroke(
                        1.dp,
                        if (isFloating) ElectricCyan.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.12f)
                    ),
                    shadowElevation = if (isFloating) 12.dp else 0.dp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .then(
                            if (isFloating) {
                                Modifier
                                    .padding(horizontal = 20.dp, vertical = 10.dp)
                                    .fillMaxWidth(0.92f)
                                    .height(54.dp)
                            } else {
                                Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            }
                        )
                        .testTag(if (isFloating) "vm_floating_taskbar" else "vm_docked_taskbar")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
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
                                shape = RoundedCornerShape(if (isFloating) 14.dp else 10.dp),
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
                                        tint = if (vm.edition.isWinflow) IndiviaEmerald else ElectricCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (vm.edition.isWinflow) "Winflow" else "Start",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                }
                            }

                            // Open & Minimized windows pinned directly on Taskbar (click to restore/focus!)
                            openWindows.forEach { winState ->
                                val app = winState.target
                                val isFocused = app == topFocusedWindow && !winState.isMinimized
                                Surface(
                                    onClick = {
                                        if (winState.isMinimized) {
                                            openOrFocusWindow(app)
                                        } else if (isFocused) {
                                            minimizeWindow(app)
                                        } else {
                                            openOrFocusWindow(app)
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = when {
                                        isFocused -> ElectricCyan.copy(alpha = 0.24f)
                                        winState.isMinimized -> AmberBoost.copy(alpha = 0.16f)
                                        else -> ElevatedSurface
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (winState.isMinimized) AmberBoost.copy(alpha = 0.6f) else ElectricCyan.copy(alpha = 0.45f)
                                    ),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(app.icon, contentDescription = app.title, tint = if (winState.isMinimized) AmberBoost else ElectricCyan, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = app.title.substringBefore(" "),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            maxLines = 1
                                        )
                                    }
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

            // Always-accessible Back-Screen Display Size / Zoom Control Drawer
            if (showDisplayPopup) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF0A1221).copy(alpha = 0.96f),
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .width(300.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Display Resize & Zoom", color = ElectricCyan, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                            IconButton(onClick = { showDisplayPopup = false }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                Surface(onClick = { displayWidthFrac = 1f; displayHeightFrac = 1f; eyeZoomScale = 1f; tiny14pxMode = false }, shape = RoundedCornerShape(8.dp), color = IndiviaEmerald) {
                                    Text("Full", color = Color(0xFF031A11), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                                }
                            }
                            item {
                                Surface(onClick = { displayWidthFrac = 1f; displayHeightFrac = 0.72f; eyeZoomScale = 1.0f; tiny14pxMode = false }, shape = RoundedCornerShape(8.dp), color = ElevatedSurface, border = BorderStroke(1.dp, SubtleBorder)) {
                                    Text("Wide", color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                                }
                            }
                            item {
                                Surface(onClick = { displayWidthFrac = 1f; displayHeightFrac = 1f; eyeZoomScale = 1.35f; tiny14pxMode = false }, shape = RoundedCornerShape(8.dp), color = ElectricCyan) {
                                    Text("Big Eyes", color = Color(0xFF03141E), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                                }
                            }
                            item {
                                Surface(onClick = { displayWidthFrac = 0.45f; displayHeightFrac = 0.45f; eyeZoomScale = 0.85f; tiny14pxMode = false }, shape = RoundedCornerShape(8.dp), color = ElevatedSurface, border = BorderStroke(1.dp, SubtleBorder)) {
                                    Text("Mini", color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                                }
                            }
                            item {
                                Surface(onClick = { tiny14pxMode = true }, shape = RoundedCornerShape(8.dp), color = AmberBoost) {
                                    Text("14px Min", color = Color(0xFF1F1300), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                                }
                            }
                        }
                        Text("Width: ${if (tiny14pxMode) "14px" else "${(displayWidthFrac * 100).roundToInt()}%"}", color = Color.White, style = MaterialTheme.typography.labelSmall)
                        Slider(value = displayWidthFrac, onValueChange = { displayWidthFrac = it; tiny14pxMode = false }, valueRange = 0.15f..1f, colors = SliderDefaults.colors(thumbColor = ElectricCyan, activeTrackColor = ElectricCyan))
                        Text("Height: ${if (tiny14pxMode) "14px" else "${(displayHeightFrac * 100).roundToInt()}%"}", color = Color.White, style = MaterialTheme.typography.labelSmall)
                        Slider(value = displayHeightFrac, onValueChange = { displayHeightFrac = it; tiny14pxMode = false }, valueRange = 0.15f..1f, colors = SliderDefaults.colors(thumbColor = ElectricCyan, activeTrackColor = ElectricCyan))
                        Text("Eye Zoom: ${"%.2f".format(eyeZoomScale)}x", color = IndiviaEmerald, style = MaterialTheme.typography.labelSmall)
                        Slider(value = eyeZoomScale, onValueChange = { eyeZoomScale = it }, valueRange = 0.70f..1.60f, colors = SliderDefaults.colors(thumbColor = IndiviaEmerald, activeTrackColor = IndiviaEmerald))
                    }
                }
            }

            // Safety restore pill when user shrinks display all the way down to 14px!
            if (tiny14pxMode) {
                Surface(
                    onClick = { tiny14pxMode = false; displayWidthFrac = 1f; displayHeightFrac = 1f; eyeZoomScale = 1f },
                    shape = RoundedCornerShape(12.dp),
                    color = ElectricCyan,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(14.dp)
                        .testTag("restore_full_display_button")
                ) {
                    Text(
                        text = "14px Display Mode Active — Tap to Restore Full Screen",
                        color = Color(0xFF03141E),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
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
    displayWidthFrac: Float,
    displayHeightFrac: Float,
    eyeZoomScale: Float,
    tiny14pxMode: Boolean,
    onChangeDisplayScale: (Float, Float, Float, Boolean) -> Unit,
    onSelectResolution: (String) -> Unit,
    onReUpVm: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Active Display Adapter: ${vm.gpuDriver.displayName}",
            style = MaterialTheme.typography.titleMedium,
            color = IndiviaEmerald
        )
        Text(
            text = "Resize the VM Display on the Black Back Screen or boost zoom for easier reading:",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF94A3B8)
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item {
                Button(onClick = { onChangeDisplayScale(1f, 1f, 1f, false) }) { Text("Full Screen") }
            }
            item {
                Button(onClick = { onChangeDisplayScale(1f, 1f, 1.35f, false) }) { Text("Big Eyes 1.35x") }
            }
            item {
                Button(onClick = { onChangeDisplayScale(1f, 0.72f, 1.0f, false) }) { Text("Widescreen") }
            }
            item {
                Button(onClick = { onChangeDisplayScale(0.45f, 0.45f, 0.85f, false) }) { Text("Mini") }
            }
            item {
                Button(onClick = { onChangeDisplayScale(0.15f, 0.15f, 1f, true) }) { Text("14px Min") }
            }
        }
        Text("Width: ${if (tiny14pxMode) "14px" else "${(displayWidthFrac * 100).roundToInt()}%"}", color = Color.White, style = MaterialTheme.typography.labelSmall)
        Slider(value = displayWidthFrac, onValueChange = { onChangeDisplayScale(it, displayHeightFrac, eyeZoomScale, false) }, valueRange = 0.15f..1f)
        Text("Height: ${if (tiny14pxMode) "14px" else "${(displayHeightFrac * 100).roundToInt()}%"}", color = Color.White, style = MaterialTheme.typography.labelSmall)
        Slider(value = displayHeightFrac, onValueChange = { onChangeDisplayScale(displayWidthFrac, it, eyeZoomScale, false) }, valueRange = 0.15f..1f)
        Text("Eye-Comfort Zoom: ${"%.2f".format(eyeZoomScale)}x", color = ElectricCyan, style = MaterialTheme.typography.labelSmall)
        Slider(value = eyeZoomScale, onValueChange = { onChangeDisplayScale(displayWidthFrac, displayHeightFrac, it, tiny14pxMode) }, valueRange = 0.70f..1.60f)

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
