package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.VmProfile
import com.example.data.WindowsEdition
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.IndiviaEmerald
import com.example.ui.theme.JetBrainsMonoFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun OsBootScreen(
    vm: VmProfile,
    progress: Float,
    logs: List<String>,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "os_boot_anim")
    val spinAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1700, easing = LinearEasing)),
        label = "spin_angle"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(900), repeatMode = RepeatMode.Reverse),
        label = "pulse"
    )
    val xpBarPos by infinite.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing)),
        label = "xp_bar"
    )

    val bgBrush = when {
        vm.edition.usesFloatingTaskbar -> Brush.verticalGradient(
            listOf(Color(0xFF040914), Color(0xFF081B33), Color(0xFF030711))
        )
        vm.edition.isWinflow -> Brush.verticalGradient(
            listOf(Color(0xFF041418), Color(0xFF062C30), Color(0xFF030B0E))
        )
        else -> Brush.verticalGradient(listOf(Color.Black, Color(0xFF050811)))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush)
            .padding(18.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // OS-authentic Animated Logo Emblem
            Canvas(modifier = Modifier.size(110.dp)) {
                val w = size.width
                val h = size.height
                when {
                    vm.edition.isWinflow -> {
                        // Custom Windflow wave emblem
                        val waveColor = if (vm.edition.usesFloatingTaskbar) ElectricCyan else IndiviaEmerald
                        drawCircle(
                            color = waveColor.copy(alpha = 0.16f * pulse),
                            radius = w * 0.48f
                        )
                        drawCircle(
                            color = waveColor.copy(alpha = 0.5f),
                            radius = w * 0.40f,
                            style = Stroke(width = 3f)
                        )
                        val wave = Path().apply {
                            moveTo(w * 0.18f, h * 0.54f)
                            cubicTo(w * 0.34f, h * 0.25f, w * 0.62f, h * 0.80f, w * 0.82f, h * 0.44f)
                        }
                        drawPath(wave, color = waveColor, style = Stroke(width = 12f))
                        val wave2 = Path().apply {
                            moveTo(w * 0.22f, h * 0.68f)
                            cubicTo(w * 0.40f, h * 0.42f, w * 0.66f, h * 0.90f, w * 0.80f, h * 0.58f)
                        }
                        drawPath(wave2, color = IndiviaEmerald.copy(alpha = pulse), style = Stroke(width = 7f))
                    }
                    vm.edition == WindowsEdition.WIN_XP_SP3 ||
                        vm.edition == WindowsEdition.WIN_7_ULTIMATE ||
                        vm.edition == WindowsEdition.WIN_VISTA -> {
                        // Classic 4-color Windows panes
                        val colors = listOf(
                            Color(0xFFEF4444).copy(alpha = pulse),
                            Color(0xFF22C55E).copy(alpha = pulse),
                            Color(0xFF3B82F6).copy(alpha = pulse),
                            Color(0xFFFACC15).copy(alpha = pulse)
                        )
                        val gap = w * 0.06f
                        val pane = w * 0.34f
                        val startX = (w - (pane * 2 + gap)) * 0.5f
                        val startY = (h - (pane * 2 + gap)) * 0.5f
                        drawRoundRect(colors[0], Offset(startX, startY), Size(pane, pane), CornerRadius(10f, 10f))
                        drawRoundRect(colors[1], Offset(startX + pane + gap, startY), Size(pane, pane), CornerRadius(10f, 10f))
                        drawRoundRect(colors[2], Offset(startX, startY + pane + gap), Size(pane, pane), CornerRadius(10f, 10f))
                        drawRoundRect(colors[3], Offset(startX + pane + gap, startY + pane + gap), Size(pane, pane), CornerRadius(10f, 10f))
                    }
                    else -> {
                        // Modern Windows 10 / 11 / 8.1 glowing 4-pane blue logo
                        val logoBlue = if (vm.edition.isWindows11) Color(0xFF0078D4) else Color(0xFF00ADEF)
                        drawCircle(
                            color = logoBlue.copy(alpha = 0.14f * pulse),
                            radius = w * 0.52f
                        )
                        val gap = w * 0.055f
                        val pane = w * 0.36f
                        val startX = (w - (pane * 2 + gap)) * 0.5f
                        val startY = (h - (pane * 2 + gap)) * 0.5f
                        drawRoundRect(logoBlue, Offset(startX, startY), Size(pane, pane), CornerRadius(6f, 6f))
                        drawRoundRect(logoBlue, Offset(startX + pane + gap, startY), Size(pane, pane), CornerRadius(6f, 6f))
                        drawRoundRect(logoBlue, Offset(startX, startY + pane + gap), Size(pane, pane), CornerRadius(6f, 6f))
                        drawRoundRect(logoBlue, Offset(startX + pane + gap, startY + pane + gap), Size(pane, pane), CornerRadius(6f, 6f))
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = vm.edition.displayName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = when {
                        vm.edition.usesFloatingTaskbar -> "Windflow Custom OS • Floating Taskbar Edition"
                        vm.edition.isWinflow -> "Windflow Custom OS • Classic Shell"
                        vm.edition == WindowsEdition.WIN_7_ULTIMATE || vm.edition == WindowsEdition.WIN_VISTA -> "Starting Windows"
                        vm.edition == WindowsEdition.WIN_XP_SP3 -> "Microsoft Windows XP"
                        else -> "Starting ${vm.edition.shortName} • ${vm.gpuDriver.shortBadge}"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (vm.edition.isWinflow) ElectricCyan else Color(0xFF94A3B8)
                )
            }

            // OS-specific loading indicator
            when {
                vm.edition == WindowsEdition.WIN_XP_SP3 || (vm.edition.isWinflow && !vm.edition.usesFloatingTaskbar) -> {
                    // Iconic sliding 3-block progress bar
                    Box(
                        modifier = Modifier
                            .width(190.dp)
                            .height(14.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF111827))
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val barColor = if (vm.edition.isWinflow) IndiviaEmerald else Color(0xFF3B82F6)
                            val xStart = size.width * xpBarPos
                            for (i in 0..2) {
                                drawRoundRect(
                                    color = barColor,
                                    topLeft = Offset(xStart + i * 20f, 3f),
                                    size = Size(14f, size.height - 6f),
                                    cornerRadius = CornerRadius(3f, 3f)
                                )
                            }
                        }
                    }
                }
                else -> {
                    // Spinning Windows orbital dots ring
                    Canvas(modifier = Modifier.size(44.dp)) {
                        val center = Offset(size.width * 0.5f, size.height * 0.5f)
                        val radius = size.minDimension * 0.38f
                        val dotColor = if (vm.edition.isWinflow) ElectricCyan else Color.White
                        for (i in 0 until 6) {
                            val rad = ((spinAngle + i * 28f) * PI / 180.0)
                            val dx = center.x + (cos(rad) * radius).toFloat()
                            val dy = center.y + (sin(rad) * radius).toFloat()
                            drawCircle(
                                color = dotColor.copy(alpha = 0.35f + i * 0.11f),
                                radius = 3.6f,
                                center = Offset(dx, dy)
                            )
                        }
                    }
                }
            }

            if (vm.edition.usesFloatingTaskbar) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = ElectricCyan.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "Floating Dock Ready",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Bottom hypervisor status & skip button
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LinearProgressIndicator(
                    progress = { progress },
                    color = if (vm.edition.isWinflow) IndiviaEmerald else ElectricCyan,
                    trackColor = Color.White.copy(alpha = 0.12f),
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
                Text(
                    text = logs.lastOrNull() ?: "Initializing virtual display...",
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF94A3B8),
                    maxLines = 1
                )
            }

            TextButton(
                onClick = onSkip,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("skip_boot_button")
            ) {
                Text("Fast-Forward →", color = ElectricCyan, fontWeight = FontWeight.Bold)
            }
        }
    }
}
