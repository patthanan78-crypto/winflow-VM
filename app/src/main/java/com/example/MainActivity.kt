package com.example

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.DeveloperBoard
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ai.configureAppCheck
import com.example.ui.VmViewModel
import com.example.ui.screens.CreateVmDialog
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HardwareScreen
import com.example.ui.screens.MonitorScreen
import com.example.ui.screens.OptimizerScreen
import com.example.ui.screens.VmConsoleScreen
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.WinPulseTheme

private const val ROUTE_DASHBOARD = "dashboard"
private const val ROUTE_MONITOR = "monitor"
private const val ROUTE_OPTIMIZER = "optimizer"
private const val ROUTE_HARDWARE = "hardware"
private const val ROUTE_CONSOLE = "console/{vmId}"

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TopTabs = listOf(
    NavTab(
        route = ROUTE_DASHBOARD,
        label = "VMs",
        selectedIcon = Icons.Rounded.Computer,
        unselectedIcon = Icons.Outlined.Computer,
        testTag = "nav_tab_vms"
    ),
    NavTab(
        route = ROUTE_MONITOR,
        label = "Monitor",
        selectedIcon = Icons.Rounded.ShowChart,
        unselectedIcon = Icons.Outlined.ShowChart,
        testTag = "nav_tab_monitor"
    ),
    NavTab(
        route = ROUTE_OPTIMIZER,
        label = "Boost",
        selectedIcon = Icons.Rounded.Bolt,
        unselectedIcon = Icons.Outlined.Bolt,
        testTag = "nav_tab_optimizer"
    ),
    NavTab(
        route = ROUTE_HARDWARE,
        label = "Hardware",
        selectedIcon = Icons.Rounded.DeveloperBoard,
        unselectedIcon = Icons.Outlined.DeveloperBoard,
        testTag = "nav_tab_hardware"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        enableEdgeToEdge()
        setContent {
            WinPulseTheme(darkTheme = true) {
                WinPulseApp()
            }
        }
    }
}

@Composable
fun WinPulseApp(vmViewModel: VmViewModel = viewModel()) {
    val uiState by vmViewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isInConsole = currentRoute?.startsWith("console/") == true

    var showCreateDialog by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 700.dp && !isInConsole

        Scaffold(
            containerColor = ObsidianBg,
            contentWindowInsets = if (isInConsole) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing,
            bottomBar = {
                if (!isInConsole && !useNavigationRail) {
                    NavigationBar(
                        containerColor = CarbonSurface,
                        tonalElevation = 0.dp
                    ) {
                        TopTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (!selected) {
                                        navController.navigate(tab.route) {
                                            popUpTo(ROUTE_DASHBOARD) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ElectricCyan,
                                    selectedTextColor = ElectricCyan,
                                    indicatorColor = ElectricCyan.copy(alpha = 0.16f)
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(containerColor = CarbonSurface) {
                        TopTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    if (!selected) {
                                        navController.navigate(tab.route) {
                                            popUpTo(ROUTE_DASHBOARD) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ElectricCyan,
                                    selectedTextColor = ElectricCyan,
                                    indicatorColor = ElectricCyan.copy(alpha = 0.16f)
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(
                    contentAlignment = Alignment.TopCenter,
                    modifier = Modifier.fillMaxSize()
                ) {
                    val contentModifier = if (isInConsole) {
                        Modifier.fillMaxSize()
                    } else {
                        Modifier
                            .fillMaxSize()
                            .widthIn(max = 960.dp)
                    }

                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_DASHBOARD,
                        modifier = contentModifier
                    ) {
                        composable(ROUTE_DASHBOARD) {
                            DashboardScreen(
                                uiState = uiState,
                                onSelectCategory = vmViewModel::selectCategory,
                                onReUpAll = { vmViewModel.reUpRatingSystem(null) },
                                onDismissBanner = vmViewModel::dismissOptimizationBanner,
                                onBootVm = { vm ->
                                    vmViewModel.recordBootSession(vm)
                                    navController.navigate("console/${vm.id}")
                                },
                                onTuneVm = { vm ->
                                    vmViewModel.selectOptimizerVm(vm.id)
                                    navController.navigate(ROUTE_OPTIMIZER) {
                                        popUpTo(ROUTE_DASHBOARD) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onDeleteVm = vmViewModel::deleteVm,
                                onAttachIso = vmViewModel::attachIsoToVm,
                                resolveIsoMetadata = vmViewModel::resolveIsoMetadata,
                                onOpenCreateDialog = { showCreateDialog = true }
                            )
                        }

                        composable(ROUTE_MONITOR) {
                            MonitorScreen(
                                uiState = uiState,
                                onSelectVm = vmViewModel::selectOptimizerVm,
                                onSelectWorkload = vmViewModel::selectWorkload,
                                onReUpVm = { id -> vmViewModel.reUpRatingSystem(id) }
                            )
                        }

                        composable(ROUTE_OPTIMIZER) {
                            OptimizerScreen(
                                uiState = uiState,
                                onSelectVm = vmViewModel::selectOptimizerVm,
                                onReUpSingle = { id -> vmViewModel.reUpRatingSystem(id) },
                                onReUpAll = { vmViewModel.reUpRatingSystem(null) },
                                onUpdateVm = { vm, cores, ram, gpu, gov, pacing ->
                                    vmViewModel.updateVmSettings(
                                        vm = vm,
                                        cpuCores = cores,
                                        ramMb = ram,
                                        gpuDriver = gpu,
                                        cpuGovernor = gov,
                                        framePacing = pacing
                                    )
                                }
                            )
                        }

                        composable(ROUTE_HARDWARE) {
                            HardwareScreen(telemetry = uiState.telemetry)
                        }

                        composable(
                            route = ROUTE_CONSOLE,
                            arguments = listOf(navArgument("vmId") { type = NavType.LongType })
                        ) { entry ->
                            val vmId = entry.arguments?.getLong("vmId") ?: -1L
                            val activeVm = uiState.vms.firstOrNull { it.id == vmId } ?: uiState.vms.firstOrNull()
                            if (activeVm != null) {
                                VmConsoleScreen(
                                    vm = activeVm,
                                    telemetry = uiState.telemetry,
                                    onReUpVm = { vmViewModel.reUpRatingSystem(activeVm.id) },
                                    onUpdateResolution = { res ->
                                        vmViewModel.updateVmSettings(activeVm, displayResolution = res)
                                    },
                                    onInstallPackage = { pkgId ->
                                        vmViewModel.installVmPackage(activeVm, pkgId)
                                    },
                                    onUninstallPackage = { pkgId ->
                                        vmViewModel.uninstallVmPackage(activeVm, pkgId)
                                    },
                                    onSaveNotes = { notes ->
                                        vmViewModel.saveVmNotes(activeVm, notes)
                                    },
                                    readTextFromUri = vmViewModel::readTextFromUri,
                                    onPowerOff = {
                                        navController.popBackStack()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateVmDialog(
            telemetry = uiState.telemetry,
            resolveIsoMetadata = vmViewModel::resolveIsoMetadata,
            onDismiss = { showCreateDialog = false },
            onCreate = { name, edition, cores, ram, storage, gpu, autoOpt, iso ->
                vmViewModel.createVm(
                    name = name,
                    edition = edition,
                    cpuCores = cores,
                    ramMb = ram,
                    storageGb = storage,
                    gpuDriver = gpu,
                    autoMaxOptimize = autoOpt,
                    isoInfo = iso
                )
                showCreateDialog = false
            }
        )
    }
}
