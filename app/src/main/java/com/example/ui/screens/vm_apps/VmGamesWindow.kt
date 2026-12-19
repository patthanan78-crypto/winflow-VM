package com.example.ui.screens.vm_apps

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Brightness4
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.VmProfile
import com.example.ui.components.DriverBadgePill
import com.example.ui.theme.AmberBoost
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.IndiviaEmerald
import com.example.ui.theme.SubtleBorder
import kotlinx.coroutines.delay
import kotlin.math.floor

enum class VmGameMode(val title: String) {
    BLOCKCRAFT("BlockCraft Voxel Sandbox"),
    OBBY_BLOX("Obby Blox Parkour")
}

private enum class VoxelBlock(
    val label: String,
    val topColor: Color,
    val sideColor: Color
) {
    AIR("Break", Color.Transparent, Color.Transparent),
    GRASS("Grass", Color(0xFF4ADE80), Color(0xFF78350F)),
    STONE("Stone", Color(0xFF94A3B8), Color(0xFF475569)),
    WOOD("Wood", Color(0xFFD97706), Color(0xFF92400E)),
    DIAMOND("Diamond", Color(0xFF38BDF8), Color(0xFF0284C7)),
    GLASS("Glass", Color(0x99BAE6FD), Color(0x667DD3FC)),
    LAVA("Glow", Color(0xFFFB923C), Color(0xFFEA580C))
}

@Composable
fun VmGamesArcadeWindow(
    vm: VmProfile,
    initialMode: VmGameMode,
    onOpenServerWebsite: () -> Unit = {},
    onOpenRobligStudio: () -> Unit = {},
    autoOpenMcMultiplayer: Boolean = false,
    onConsumeAutoOpenMc: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var mode by remember(initialMode) { mutableStateOf(initialMode) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF070C16))
    ) {
        // Arcade Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ElevatedSurface)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                VmGameMode.entries.forEach { game ->
                    val selected = mode == game
                    Surface(
                        onClick = { mode = game },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) IndiviaEmerald.copy(alpha = 0.22f) else Color.Transparent,
                        border = BorderStroke(1.dp, if (selected) IndiviaEmerald else SubtleBorder),
                        modifier = Modifier.testTag("game_mode_${game.name.lowercase()}")
                    ) {
                        Text(
                            text = if (game == VmGameMode.BLOCKCRAFT) "BlockCraft 3D" else "Obby Blox 3D Online",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) IndiviaEmerald else Color(0xFFCBD5E1),
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            DriverBadgePill(
                text = "${vm.framePacing.targetFps}Hz • ${vm.gpuDriver.shortBadge}",
                accentColor = ElectricCyan
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (mode) {
                VmGameMode.BLOCKCRAFT -> VmBlockCraft3DScreen(
                    vm = vm,
                    onOpenServerWebsite = onOpenServerWebsite,
                    autoOpenMultiplayer = autoOpenMcMultiplayer,
                    onConsumeAutoOpen = onConsumeAutoOpenMc
                )
                VmGameMode.OBBY_BLOX -> VmObbyBlox3DScreen(
                    vm = vm,
                    onOpenRobligStudio = onOpenRobligStudio
                )
            }
        }
    }
}

@Composable
private fun BlockCraftSandbox() {
    val cols = 16
    val rows = 9

    fun createInitialGrid(): List<VoxelBlock> {
        return List(cols * rows) { idx ->
            val r = idx / cols
            val c = idx % cols
            when {
                r >= 7 -> VoxelBlock.STONE
                r == 6 -> VoxelBlock.GRASS
                r == 5 && c in 4..6 -> VoxelBlock.WOOD
                r == 4 && c == 5 -> VoxelBlock.DIAMOND
                else -> VoxelBlock.AIR
            }
        }
    }

    val grid = remember { mutableStateListOf<VoxelBlock>().apply { addAll(createInitialGrid()) } }
    var selectedBlock by remember { mutableStateOf(VoxelBlock.GRASS) }
    var nightMode by remember { mutableStateOf(false) }
    var playerCol by remember { mutableFloatStateOf(2f) }
    var playerRow by remember { mutableFloatStateOf(5f) }
    var velocityY by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(32L)
            velocityY += 0.14f
            val nextRow = playerRow + velocityY
            val checkRow = floor(nextRow + 0.99f).toInt().coerceIn(0, rows - 1)
            val cInt = floor(playerCol + 0.5f).toInt().coerceIn(0, cols - 1)
            val blockBelow = grid[checkRow * cols + cInt]
            if (velocityY > 0f && blockBelow != VoxelBlock.AIR) {
                playerRow = (checkRow - 1).toFloat().coerceAtLeast(0f)
                velocityY = 0f
            } else {
                playerRow = nextRow.coerceIn(0f, (rows - 1).toFloat())
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Hotbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0D1524))
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(VoxelBlock.entries) { block ->
                    val active = selectedBlock == block
                    Surface(
                        onClick = { selectedBlock = block },
                        shape = RoundedCornerShape(8.dp),
                        color = if (active) ElectricCyan.copy(alpha = 0.25f) else ElevatedSurface,
                        border = BorderStroke(1.dp, if (active) ElectricCyan else SubtleBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (block != VoxelBlock.AIR) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .background(block.topColor, RoundedCornerShape(3.dp))
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                            }
                            Text(
                                text = block.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            IconButton(
                onClick = { nightMode = !nightMode },
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Brightness4,
                    contentDescription = "Toggle day or night",
                    tint = if (nightMode) ElectricCyan else AmberBoost,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(
                onClick = {
                    grid.clear()
                    grid.addAll(createInitialGrid())
                    playerCol = 2f
                    playerRow = 5f
                },
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Reset world",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // World Canvas + Touch Controls
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(selectedBlock) {
                        detectTapGestures { offset ->
                            val cellW = size.width / cols.toFloat()
                            val cellH = size.height / rows.toFloat()
                            val c = (offset.x / cellW).toInt().coerceIn(0, cols - 1)
                            val r = (offset.y / cellH).toInt().coerceIn(0, rows - 1)
                            val idx = r * cols + c
                            grid[idx] = if (grid[idx] != VoxelBlock.AIR && selectedBlock == VoxelBlock.AIR) {
                                VoxelBlock.AIR
                            } else if (grid[idx] != VoxelBlock.AIR && grid[idx] == selectedBlock) {
                                VoxelBlock.AIR
                            } else {
                                selectedBlock
                            }
                        }
                    }
            ) {
                val skyColors = if (nightMode) {
                    listOf(Color(0xFF070B19), Color(0xFF16213E))
                } else {
                    listOf(Color(0xFF0EA5E9), Color(0xFF7DD3FC))
                }
                drawRect(brush = Brush.verticalGradient(skyColors))

                val cellW = size.width / cols
                val cellH = size.height / rows

                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        val block = grid[r * cols + c]
                        val x = c * cellW
                        val y = r * cellH
                        if (block != VoxelBlock.AIR) {
                            drawRect(
                                color = block.sideColor,
                                topLeft = Offset(x, y),
                                size = Size(cellW + 0.5f, cellH + 0.5f)
                            )
                            drawRect(
                                color = block.topColor,
                                topLeft = Offset(x, y),
                                size = Size(cellW + 0.5f, cellH * 0.28f)
                            )
                        }
                        drawRect(
                            color = Color.White.copy(alpha = 0.06f),
                            topLeft = Offset(x, y),
                            size = Size(cellW, cellH),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1f)
                        )
                    }
                }

                // Draw Blocky Avatar
                val px = playerCol * cellW
                val py = playerRow * cellH
                drawRect(
                    color = Color(0xFF22D3EE),
                    topLeft = Offset(px + cellW * 0.2f, py + cellH * 0.1f),
                    size = Size(cellW * 0.6f, cellH * 0.88f)
                )
                drawRect(
                    color = Color(0xFFFDE68A),
                    topLeft = Offset(px + cellW * 0.25f, py + cellH * 0.08f),
                    size = Size(cellW * 0.5f, cellH * 0.35f)
                )
            }

            // On-screen Movement Controls
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = { playerCol = (playerCol - 0.8f).coerceAtLeast(0f) },
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Black.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Move left", tint = Color.White)
                    }
                }
                Surface(
                    onClick = { playerCol = (playerCol + 0.8f).coerceAtMost((cols - 1).toFloat()) },
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Black.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Move right", tint = Color.White)
                    }
                }
            }

            Button(
                onClick = { if (velocityY == 0f) velocityY = -1.15f },
                colors = ButtonDefaults.buttonColors(containerColor = IndiviaEmerald, contentColor = Color(0xFF031A11)),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .height(44.dp)
            ) {
                Icon(Icons.Rounded.ArrowUpward, contentDescription = "Jump", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Jump", fontWeight = FontWeight.Bold)
            }
        }
    }
}

private data class ObbyPlatform(val x: Float, val y: Float, val w: Float, val isGoal: Boolean = false)

@Composable
private fun ObbyBloxParkour() {
    val platforms = remember {
        listOf(
            ObbyPlatform(0.03f, 0.80f, 0.20f),
            ObbyPlatform(0.28f, 0.68f, 0.16f),
            ObbyPlatform(0.49f, 0.56f, 0.16f),
            ObbyPlatform(0.70f, 0.44f, 0.16f),
            ObbyPlatform(0.84f, 0.30f, 0.14f, isGoal = true)
        )
    }

    var playerX by remember { mutableFloatStateOf(0.10f) }
    var playerY by remember { mutableFloatStateOf(0.72f) }
    var velY by remember { mutableFloatStateOf(0f) }
    var score by remember { mutableIntStateOf(0) }
    var stageCleared by remember { mutableStateOf(false) }

    LaunchedEffect(stageCleared) {
        while (!stageCleared) {
            delay(24L)
            velY += 0.0045f
            val nextY = playerY + velY
            var landed = false
            platforms.forEach { plat ->
                if (velY >= 0f &&
                    playerX in (plat.x - 0.03f)..(plat.x + plat.w) &&
                    playerY <= plat.y - 0.05f &&
                    nextY >= plat.y - 0.08f
                ) {
                    playerY = plat.y - 0.08f
                    velY = 0f
                    landed = true
                    if (plat.isGoal) {
                        score += 100
                        stageCleared = true
                    }
                }
            }
            if (!landed) {
                playerY = nextY
            }
            if (playerY > 0.94f) {
                // Respawn at start
                playerX = 0.10f
                playerY = 0.72f
                velY = 0f
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFF0B1120), Color(0xFF1E1B4B))
                )
            )

            // Lava floor
            drawRect(
                color = CrimsonAlert.copy(alpha = 0.78f),
                topLeft = Offset(0f, size.height * 0.91f),
                size = Size(size.width, size.height * 0.09f)
            )

            // Platforms
            platforms.forEach { plat ->
                drawRoundRect(
                    color = if (plat.isGoal) IndiviaEmerald else ElectricCyan,
                    topLeft = Offset(plat.x * size.width, plat.y * size.height),
                    size = Size(plat.w * size.width, size.height * 0.045f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f)
                )
            }

            // Blox Runner Character
            val px = playerX * size.width
            val py = playerY * size.height
            drawRoundRect(
                color = AmberBoost,
                topLeft = Offset(px, py),
                size = Size(size.width * 0.045f, size.height * 0.08f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f)
            )
        }

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color.Black.copy(alpha = 0.55f),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
        ) {
            Text(
                text = "Obby Score: $score  •  Reach the Green Goal Pad!",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }

        if (stageCleared) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF0A1628).copy(alpha = 0.94f),
                border = BorderStroke(1.dp, IndiviaEmerald),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Obby Course Cleared!",
                        style = MaterialTheme.typography.titleLarge,
                        color = IndiviaEmerald,
                        fontWeight = FontWeight.Bold
                    )
                    Button(
                        onClick = {
                            playerX = 0.10f
                            playerY = 0.72f
                            velY = 0f
                            stageCleared = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color(0xFF04131D))
                    ) {
                        Text("Play Again", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                onClick = { playerX = (playerX - 0.055f).coerceAtLeast(0.01f) },
                shape = RoundedCornerShape(10.dp),
                color = Color.Black.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Move left", tint = Color.White)
                }
            }
            Surface(
                onClick = { playerX = (playerX + 0.055f).coerceAtMost(0.94f) },
                shape = RoundedCornerShape(10.dp),
                color = Color.Black.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Move right", tint = Color.White)
                }
            }
        }

        Button(
            onClick = { if (velY == 0f) velY = -0.052f },
            colors = ButtonDefaults.buttonColors(containerColor = IndiviaEmerald, contentColor = Color(0xFF031A11)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp)
                .height(44.dp)
        ) {
            Icon(Icons.Rounded.ArrowUpward, contentDescription = "Jump", modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Jump", fontWeight = FontWeight.Bold)
        }
    }
}
