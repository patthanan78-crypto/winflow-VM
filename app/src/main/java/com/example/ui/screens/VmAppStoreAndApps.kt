package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.HostHardwareTelemetry
import com.example.data.VmProfile
import com.example.ui.components.DriverBadgePill
import com.example.ui.theme.AmberBoost
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.IndiviaEmerald
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SubtleBorder
import kotlinx.coroutines.delay

enum class VmPackageApp(
    val id: String,
    val fileName: String,
    val title: String,
    val description: String,
    val sizeLabel: String,
    val icon: ImageVector,
    val accent: Color
) {
    NOTEPAD_PRO(
        id = "notepad_pro",
        fileName = "notepad_pro.wpk",
        title = "Notepad Pro",
        description = "Text & code editor with device file import and VM persistence",
        sizeLabel = "2.4 MB",
        icon = Icons.Rounded.EditNote,
        accent = ElectricCyan
    ),
    CALCULATOR(
        id = "calculator",
        fileName = "calculator.wpk",
        title = "Scientific Calc",
        description = "Instant desktop arithmetic & memory calculator",
        sizeLabel = "1.1 MB",
        icon = Icons.Rounded.Calculate,
        accent = AmberBoost
    ),
    PAINT_STUDIO(
        id = "paint_studio",
        fileName = "paint_rtx.wpk",
        title = "Paint Studio",
        description = "Touch-accelerated canvas sketch & diagram pad",
        sizeLabel = "3.8 MB",
        icon = Icons.Rounded.Brush,
        accent = Color(0xFFF472B6)
    ),
    INDIVIA_BENCH(
        id = "indivia_bench",
        fileName = "rtx_bench.wpk",
        title = "Indivia RTX Bench",
        description = "Stress-test vCPU & RTX 2080 by Indivia frame pacing",
        sizeLabel = "4.6 MB",
        icon = Icons.Rounded.Speed,
        accent = IndiviaEmerald
    );

    companion object {
        fun fromId(id: String): VmPackageApp? = entries.firstOrNull { it.id == id }
    }
}

@Composable
fun VmAppStoreWindow(
    vm: VmProfile,
    onInstallPackage: (String) -> Unit,
    onUninstallPackage: (String) -> Unit,
    onLaunchPackage: (VmPackageApp) -> Unit
) {
    var installingId by remember { mutableStateOf<String?>(null) }
    var installProgress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(installingId) {
        val pkgId = installingId ?: return@LaunchedEffect
        installProgress = 0.15f
        delay(220)
        installProgress = 0.55f
        delay(240)
        installProgress = 0.92f
        delay(200)
        onInstallPackage(pkgId)
        installingId = null
        installProgress = 0f
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ElectricCyan.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Storefront,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "WinPulse App Hub • .wpk Package Format",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = "Download & install built-in .wpk VM apps on ${vm.edition.shortName}. (Simulated VM packages; does not run external .exe or .apk binaries.)",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFCBD5E1)
                        )
                    }
                }
            }
        }

        items(VmPackageApp.entries, key = { it.id }) { pkg ->
            val isInstalled = vm.installedPackages.contains(pkg.id)
            val isInstalling = installingId == pkg.id

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ElevatedSurface,
                border = BorderStroke(
                    1.dp,
                    if (isInstalled) pkg.accent.copy(alpha = 0.45f) else SubtleBorder
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(pkg.accent.copy(alpha = 0.16f))
                        ) {
                            Icon(
                                imageVector = pkg.icon,
                                contentDescription = pkg.title,
                                tint = pkg.accent
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = pkg.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                DriverBadgePill(text = pkg.fileName, accentColor = pkg.accent)
                            }
                            Text(
                                text = "${pkg.sizeLabel} • ${pkg.description}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }

                    if (isInstalling) {
                        LinearProgressIndicator(
                            progress = { installProgress },
                            color = IndiviaEmerald,
                            trackColor = SubtleBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(6.dp))
                        )
                        Text(
                            text = "Downloading ${pkg.fileName} & unpacking into C:\\Program Files...",
                            fontFamily = JetBrainsMonoFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (isInstalled) {
                                Button(
                                    onClick = { onLaunchPackage(pkg) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = pkg.accent,
                                        contentColor = Color(0xFF06101B)
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                        .testTag("launch_pkg_${pkg.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Open App", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { onUninstallPackage(pkg.id) },
                                    border = BorderStroke(1.dp, SubtleBorder),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .height(42.dp)
                                        .testTag("uninstall_pkg_${pkg.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Uninstall",
                                        tint = Color(0xFF94A3B8),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else {
                                Button(
                                    onClick = { if (installingId == null) installingId = pkg.id },
                                    enabled = installingId == null,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = IndiviaEmerald,
                                        contentColor = Color(0xFF031A11)
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(42.dp)
                                        .testTag("download_pkg_${pkg.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Download,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Download & Install (${pkg.fileName})", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotepadProWindow(
    vm: VmProfile,
    onSaveNotes: (String) -> Unit,
    readTextFromUri: (Uri) -> String?
) {
    var text by remember(vm.id, vm.vmNotesText) {
        mutableStateOf(
            vm.vmNotesText.ifBlank {
                "Welcome to ${vm.edition.displayName}!\nGPU: ${vm.gpuDriver.displayName}\nWrite notes here or open a text file from your device."
            }
        )
    }
    var savedBanner by remember { mutableStateOf(false) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            readTextFromUri(uri)?.let { loaded ->
                text = loaded
                savedBanner = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { filePicker.launch(arrayOf("text/*", "application/json", "*/*")) },
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier.height(40.dp)
            ) {
                Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Open Text File")
            }
            Button(
                onClick = {
                    onSaveNotes(text)
                    savedBanner = true
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricCyan,
                    contentColor = Color(0xFF04131D)
                ),
                modifier = Modifier.height(40.dp)
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Save", fontWeight = FontWeight.Bold)
            }
            if (savedBanner) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Saved",
                    tint = IndiviaEmerald,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        OutlinedTextField(
            value = text,
            onValueChange = {
                text = it
                savedBanner = false
            },
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = JetBrainsMonoFamily,
                color = Color.White
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ElectricCyan,
                unfocusedBorderColor = SubtleBorder
            ),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )
    }
}

@Composable
fun CalculatorWindow() {
    var display by remember { mutableStateOf("0") }
    var firstOperand by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var resetOnNextDigit by remember { mutableStateOf(false) }

    fun pressKey(key: String) {
        when (key) {
            "C" -> {
                display = "0"
                firstOperand = null
                pendingOp = null
                resetOnNextDigit = false
            }
            "+", "-", "×", "÷" -> {
                firstOperand = display.toDoubleOrNull() ?: 0.0
                pendingOp = key
                resetOnNextDigit = true
            }
            "=" -> {
                val a = firstOperand ?: return
                val b = display.toDoubleOrNull() ?: return
                val res = when (pendingOp) {
                    "+" -> a + b
                    "-" -> a - b
                    "×" -> a * b
                    "÷" -> if (b != 0.0) a / b else Double.NaN
                    else -> b
                }
                display = if (res.isNaN()) {
                    "Error"
                } else if (res % 1.0 == 0.0) {
                    res.toLong().toString()
                } else {
                    String.format("%.4f", res).trimEnd('0').trimEnd('.')
                }
                firstOperand = null
                pendingOp = null
                resetOnNextDigit = true
            }
            "." -> {
                if (resetOnNextDigit) {
                    display = "0."
                    resetOnNextDigit = false
                } else if (!display.contains(".")) {
                    display += "."
                }
            }
            else -> {
                display = if (display == "0" || display == "Error" || resetOnNextDigit) {
                    resetOnNextDigit = false
                    key
                } else {
                    display + key
                }
            }
        }
    }

    val rows = listOf(
        listOf("7", "8", "9", "÷"),
        listOf("4", "5", "6", "×"),
        listOf("1", "2", "3", "-"),
        listOf("C", "0", ".", "+")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF060A12),
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = display,
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.headlineMedium,
                color = ElectricCyan,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }

        rows.forEach { row ->
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                row.forEach { key ->
                    val isOp = key in listOf("÷", "×", "-", "+", "C")
                    Surface(
                        onClick = { pressKey(key) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isOp) ElectricCyan.copy(alpha = 0.18f) else ElevatedSurface,
                        border = BorderStroke(1.dp, SubtleBorder),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = key,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isOp) ElectricCyan else Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = { pressKey("=") },
            colors = ButtonDefaults.buttonColors(
                containerColor = IndiviaEmerald,
                contentColor = Color(0xFF031A11)
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
        ) {
            Text("=", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}

private data class DrawStroke(val color: Color, val points: List<Offset>)

@Composable
fun PaintStudioWindow() {
    val strokes = remember { mutableStateListOf<DrawStroke>() }
    var activePoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var brushColor by remember { mutableStateOf(ElectricCyan) }
    val palette = listOf(ElectricCyan, IndiviaEmerald, AmberBoost, Color.White, CrimsonAlert)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                palette.forEach { color ->
                    Surface(
                        onClick = { brushColor = color },
                        shape = CircleShape,
                        color = color,
                        border = BorderStroke(
                            2.dp,
                            if (brushColor == color) Color.White else Color.Transparent
                        ),
                        modifier = Modifier.size(28.dp)
                    ) {}
                }
            }
            OutlinedButton(
                onClick = { strokes.clear() },
                border = BorderStroke(1.dp, SubtleBorder),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.height(34.dp)
            ) {
                Text("Clear Canvas", style = MaterialTheme.typography.labelSmall)
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF050810),
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(brushColor) {
                        detectDragGestures(
                            onDragStart = { start ->
                                activePoints = listOf(start)
                            },
                            onDrag = { change, _ ->
                                activePoints = activePoints + change.position
                            },
                            onDragEnd = {
                                if (activePoints.isNotEmpty()) {
                                    strokes += DrawStroke(brushColor, activePoints)
                                }
                                activePoints = emptyList()
                            },
                            onDragCancel = {
                                activePoints = emptyList()
                            }
                        )
                    }
            ) {
                fun drawStroke(pts: List<Offset>, col: Color) {
                    if (pts.size < 2) return
                    val path = Path().apply {
                        moveTo(pts.first().x, pts.first().y)
                        pts.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    drawPath(
                        path = path,
                        color = col,
                        style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
                strokes.forEach { drawStroke(it.points, it.color) }
                drawStroke(activePoints, brushColor)
            }
        }
    }
}

@Composable
fun IndiviaBenchWindow(
    vm: VmProfile,
    telemetry: HostHardwareTelemetry
) {
    var running by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    val rating = remember(vm, telemetry) { vm.computeRating(telemetry) }

    LaunchedEffect(running) {
        if (running) {
            progress = 0f
            repeat(12) { step ->
                delay(180)
                progress = (step + 1) / 12f
            }
            running = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Indivia RTX Benchmark Suite",
            style = MaterialTheme.typography.titleLarge,
            color = IndiviaEmerald
        )
        Text(
            text = "GPU: ${vm.gpuDriver.displayName} • CPU: ${vm.cpuCores} vCPU (${vm.cpuGovernor.shortLabel})",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFCBD5E1)
        )

        if (running) {
            LinearProgressIndicator(
                progress = { progress },
                color = IndiviaEmerald,
                trackColor = SubtleBorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Text(
                text = "Testing DX12 / Vulkan draw calls at ${vm.framePacing.targetFps} Hz...",
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.labelSmall,
                color = ElectricCyan
            )
        } else {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ElevatedSurface,
                border = BorderStroke(1.dp, IndiviaEmerald.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Benchmark Rating", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                        Text(
                            text = "${rating.overallScore * 142} pts (${rating.tierLabel})",
                            style = MaterialTheme.typography.titleLarge,
                            color = IndiviaEmerald,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "${vm.framePacing.targetFps} FPS",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ElectricCyan,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Button(
            onClick = { running = true },
            enabled = !running,
            colors = ButtonDefaults.buttonColors(
                containerColor = IndiviaEmerald,
                contentColor = Color(0xFF031A11)
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (running) "Benchmarking..." else "Run GPU & CPU Stress Benchmark", fontWeight = FontWeight.Bold)
        }
    }
}
