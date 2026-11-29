package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AmberBoost
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.IndiviaEmerald
import com.example.ui.theme.SubtleBorder
import kotlin.math.roundToInt

data class TelemetrySample(
    val timestampLabel: String,
    val cpuPercent: Float,
    val ramPercent: Float,
    val gpuPercent: Float
)

enum class WorkloadPreset(
    val label: String,
    val cpuBase: Float,
    val ramBase: Float,
    val gpuBase: Float
) {
    IDLE_DESKTOP("Idle Desktop", cpuBase = 14f, ramBase = 34f, gpuBase = 9f),
    DX12_GAMING("DX12 Gaming", cpuBase = 62f, ramBase = 66f, gpuBase = 86f),
    RENDER_4K("4K Render", cpuBase = 84f, ramBase = 78f, gpuBase = 74f),
    STRESS_BENCH("Max Stress", cpuBase = 93f, ramBase = 85f, gpuBase = 96f)
}

@Composable
fun RealtimeMultiSeriesChart(
    samples: List<TelemetrySample>,
    showCpu: Boolean,
    showRam: Boolean,
    showGpu: Boolean,
    modifier: Modifier = Modifier
) {
    var scrubbedIndex by remember { mutableStateOf<Int?>(null) }
    val activeSample = scrubbedIndex?.let { idx ->
        samples.getOrNull(idx.coerceIn(0, (samples.size - 1).coerceAtLeast(0)))
    } ?: samples.lastOrNull()

    Column(modifier = modifier.fillMaxWidth()) {
        // Tooltip / Live Readout Strip
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = ElevatedSurface,
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (scrubbedIndex != null) {
                        "Sample ${activeSample?.timestampLabel ?: ""}"
                    } else {
                        "Live (${activeSample?.timestampLabel ?: "--"})"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (showCpu) {
                        SeriesReadoutPill(
                            label = "CPU",
                            value = "${activeSample?.cpuPercent?.roundToInt() ?: 0}%",
                            color = ElectricCyan
                        )
                    }
                    if (showRam) {
                        SeriesReadoutPill(
                            label = "RAM",
                            value = "${activeSample?.ramPercent?.roundToInt() ?: 0}%",
                            color = AmberBoost
                        )
                    }
                    if (showGpu) {
                        SeriesReadoutPill(
                            label = "GPU",
                            value = "${activeSample?.gpuPercent?.roundToInt() ?: 0}%",
                            color = IndiviaEmerald
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
        ) {
            // Y-Axis Labels
            Column(
                modifier = Modifier
                    .height(210.dp)
                    .padding(end = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                listOf("100%", "75%", "50%", "25%", "0%").forEach { tick ->
                    Text(
                        text = tick,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Interactive Canvas Area Chart
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .pointerInput(samples.size) {
                        detectTapGestures(
                            onPress = { offset ->
                                if (samples.size > 1) {
                                    val fraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                                    scrubbedIndex = (fraction * (samples.size - 1)).roundToInt()
                                }
                                tryAwaitRelease()
                                scrubbedIndex = null
                            }
                        )
                    }
                    .pointerInput(samples.size) {
                        detectHorizontalDragGestures(
                            onDragEnd = { scrubbedIndex = null },
                            onDragCancel = { scrubbedIndex = null },
                            onHorizontalDrag = { change, _ ->
                                if (samples.size > 1) {
                                    val fraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                                    scrubbedIndex = (fraction * (samples.size - 1)).roundToInt()
                                }
                            }
                        )
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                    for (step in 0..4) {
                        val y = size.height * (step / 4f)
                        drawLine(
                            color = SubtleBorder.copy(alpha = 0.6f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = if (step == 4) null else dashEffect
                        )
                    }

                    if (samples.size >= 2) {
                        if (showRam) {
                            drawSmoothSeries(
                                values = samples.map { it.ramPercent },
                                color = AmberBoost
                            )
                        }
                        if (showCpu) {
                            drawSmoothSeries(
                                values = samples.map { it.cpuPercent },
                                color = ElectricCyan
                            )
                        }
                        if (showGpu) {
                            drawSmoothSeries(
                                values = samples.map { it.gpuPercent },
                                color = IndiviaEmerald
                            )
                        }

                        val idx = (scrubbedIndex ?: (samples.size - 1)).coerceIn(0, samples.size - 1)
                        val x = (idx.toFloat() / (samples.size - 1).coerceAtLeast(1)) * size.width

                        if (scrubbedIndex != null) {
                            drawLine(
                                color = Color.White.copy(alpha = 0.45f),
                                start = Offset(x, 0f),
                                end = Offset(x, size.height),
                                strokeWidth = 1.2.dp.toPx()
                            )
                        }

                        val highlight = samples[idx]
                        if (showRam) {
                            drawMarkerDot(x, highlight.ramPercent, AmberBoost)
                        }
                        if (showCpu) {
                            drawMarkerDot(x, highlight.cpuPercent, ElectricCyan)
                        }
                        if (showGpu) {
                            drawMarkerDot(x, highlight.gpuPercent, IndiviaEmerald)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // X-Axis Time Range
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 36.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = samples.firstOrNull()?.timestampLabel ?: "-30s",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = samples.getOrNull(samples.size / 2)?.timestampLabel ?: "-15s",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Now",
                style = MaterialTheme.typography.labelSmall,
                color = ElectricCyan
            )
        }
    }
}

@Composable
fun MiniSparklineChart(
    values: List<Float>,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        if (values.size >= 2) {
            drawSmoothSeries(values = values, color = color)
        }
    }
}

private fun DrawScope.drawSmoothSeries(
    values: List<Float>,
    color: Color
) {
    if (values.size < 2) return
    val count = values.size
    val points = values.mapIndexed { index, v ->
        val x = (index.toFloat() / (count - 1).coerceAtLeast(1)) * size.width
        val clamped = v.coerceIn(0f, 100f)
        val y = size.height - (clamped / 100f) * size.height
        Offset(x, y)
    }

    val linePath = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 0 until points.size - 1) {
            val p0 = points[i]
            val p1 = points[i + 1]
            val midX = (p0.x + p1.x) / 2f
            cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
        }
    }

    val areaPath = Path().apply {
        addPath(linePath)
        lineTo(points.last().x, size.height)
        lineTo(points.first().x, size.height)
        close()
    }

    drawPath(
        path = areaPath,
        brush = Brush.verticalGradient(
            colors = listOf(color.copy(alpha = 0.28f), color.copy(alpha = 0.02f))
        )
    )
    drawPath(
        path = linePath,
        color = color,
        style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawMarkerDot(x: Float, percent: Float, color: Color) {
    val y = size.height - (percent.coerceIn(0f, 100f) / 100f) * size.height
    drawCircle(
        color = color.copy(alpha = 0.3f),
        radius = 7.dp.toPx(),
        center = Offset(x, y)
    )
    drawCircle(
        color = color,
        radius = 3.8.dp.toPx(),
        center = Offset(x, y)
    )
}

@Composable
private fun SeriesReadoutPill(
    label: String,
    value: String,
    color: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            shape = CircleShape,
            color = color,
            modifier = Modifier.size(8.dp)
        ) {}
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "$label ",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}
