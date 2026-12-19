package com.example.ui.screens.vm_apps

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.online.OnlineAuthGate
import com.example.online.OnlineGameRepository
import com.example.online.OnlineGameViewModel
import com.example.online.RobligGame
import com.example.online.RobligPart
import com.example.online.RobligPartType
import com.example.online.RobligSkyTheme
import com.example.ui.theme.AmberBoost
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.IndiviaEmerald
import com.example.ui.theme.SubtleBorder
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

private val StudioColors = listOf(
    0xFF38BDF8L,
    0xFF4ADE80L,
    0xFFEF4444L,
    0xFFFACC15L,
    0xFFA855F7L,
    0xFFFB923CL,
    0xFFE2E8F0L
)

@Composable
fun VmRobligStudioScreen(
    onOpenObbyBlox: () -> Unit,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf("My First Obby") }
    var description by remember { mutableStateOf("Created inside WinPulse VM with Roblig Studio!") }
    var skyTheme by remember { mutableStateOf(RobligSkyTheme.CYBER) }
    var editingGameId by remember { mutableStateOf<String?>(null) }
    var playtesting by remember { mutableStateOf(false) }
    var showPublishAuth by remember { mutableStateOf(false) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    val parts = remember {
        mutableStateListOf(
            RobligPart(RobligPartType.PLATFORM, 0f, 0f, 0f, 5f, 0.8f, 5f, 0xFF38BDF8),
            RobligPart(RobligPartType.PLATFORM, 0f, 1.0f, 5f, 3.2f, 0.6f, 3.2f, 0xFF818CF8),
            RobligPart(RobligPartType.JUMP_PAD, 0f, 1.6f, 9.5f, 2.8f, 0.5f, 2.8f, 0xFF4ADE80),
            RobligPart(RobligPartType.GOAL, 0f, 4.2f, 15f, 4.5f, 0.8f, 4.5f, 0xFF10B981)
        )
    }
    var selectedIndex by remember { mutableIntStateOf(0) }
    var orbitYaw by remember { mutableFloatStateOf(0.6f) }
    var orbitPitch by remember { mutableFloatStateOf(-0.42f) }
    var orbitDist by remember { mutableFloatStateOf(20f) }

    val previewGame = RobligGame(
        id = editingGameId ?: "studio_preview",
        title = title,
        description = description,
        skyTheme = skyTheme.name,
        parts = parts.map { it.toFirestoreMap() }
    )

    if (playtesting) {
        Roblig3DRunner(
            game = previewGame,
            avatarColorHex = 0xFFFBBF24,
            onlineRepository = null,
            currentUserId = null,
            displayName = "Creator",
            onExit = { playtesting = false },
            modifier = modifier
        )
        return
    }

    if (showPublishAuth) {
        OnlineAuthGate(
            featureTitle = "Publish with Roblig Studio",
            featureDescription = "Sign in with Google to publish '$title' to Obby Blox Online so anyone can play it together!",
            onBack = { showPublishAuth = false }
        ) { user ->
            val scope = rememberCoroutineScope()
            val onlineVm: OnlineGameViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                        val name = user.displayName?.takeIf { it.isNotBlank() }
                            ?: user.email?.substringBefore("@")
                            ?: "Builder"
                        OnlineGameViewModel(OnlineGameRepository(db), user.uid, name)
                    }
                }
            )
            var publishing by remember { mutableStateOf(false) }
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(Color(0xFF070C17)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ElevatedSurface,
                    border = BorderStroke(1.dp, IndiviaEmerald)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Rounded.CloudUpload, contentDescription = null, tint = IndiviaEmerald, modifier = Modifier.size(36.dp))
                        Text("Ready to Publish '$title'", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("${parts.size} 3D parts • Sky: ${skyTheme.label}", color = Color(0xFF94A3B8))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(
                                onClick = { showPublishAuth = false },
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFF1E293B)
                            ) {
                                Text("Cancel", color = Color.White, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
                            }
                            Button(
                                enabled = !publishing,
                                onClick = {
                                    publishing = true
                                    scope.launch {
                                        val res = onlineVm.repository.publishRobligGame(
                                            existingGameId = editingGameId,
                                            title = title,
                                            description = description,
                                            skyTheme = skyTheme,
                                            parts = parts.toList(),
                                            creatorName = onlineVm.displayName
                                        )
                                        publishing = false
                                        res.onSuccess { published ->
                                            editingGameId = published.id
                                            statusBanner = "Published '${published.title}' to Obby Blox Online!"
                                            showPublishAuth = false
                                        }.onFailure { err ->
                                            statusBanner = "Publish failed: ${err.message}"
                                            showPublishAuth = false
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = IndiviaEmerald, contentColor = Color(0xFF031A11))
                            ) {
                                Text(if (publishing) "Publishing..." else "Publish Now", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF070C16))
    ) {
        // Top Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ElevatedSurface)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Build, contentDescription = null, tint = AmberBoost, modifier = Modifier.size(20.dp))
                Text("Roblig Studio 3D", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (statusBanner != null) {
                    Text(statusBanner.orEmpty(), color = IndiviaEmerald, style = MaterialTheme.typography.labelSmall)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                    onClick = { playtesting = true },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color(0xFF03141E)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("roblig_playtest_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("Playtest", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { showPublishAuth = true },
                    colors = ButtonDefaults.buttonColors(containerColor = IndiviaEmerald, contentColor = Color(0xFF031A11)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("roblig_publish_button")
                ) {
                    Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Publish", fontWeight = FontWeight.Bold)
                }
                Surface(
                    onClick = onOpenObbyBlox,
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF1E293B),
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Text("Open Obby Blox", color = AmberBoost, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp))
                }
            }
        }

        // Split Body: Left 3D Viewport + Right Properties Inspector
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            // 3D Orbiting Editor Viewport
            Box(
                modifier = Modifier
                    .weight(1.35f)
                    .fillMaxHeight()
                    .pointerInput(Unit) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            orbitYaw += drag.x * 0.009f
                            orbitPitch = (orbitPitch - drag.y * 0.006f).coerceIn(-1.1f, -0.05f)
                        }
                    }
            ) {
                val target = Vec3(0f, 1.5f, 7f)
                val camPos = Vec3(
                    x = target.x - sin(orbitYaw) * cos(-orbitPitch) * orbitDist,
                    y = target.y + sin(-orbitPitch) * orbitDist,
                    z = target.z - cos(orbitYaw) * cos(-orbitPitch) * orbitDist
                )
                val cam = Camera3D(camPos, orbitYaw, orbitPitch)
                val fogColor = Color(skyTheme.bottomHex)

                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(Brush.verticalGradient(listOf(Color(skyTheme.topHex), fogColor)))
                    val faces = ArrayList<Face3D>(300)
                    parts.forEachIndexed { idx, part ->
                        val c = Color(part.colorHex)
                        addBoxFaces(
                            out = faces,
                            minX = part.x - part.w * 0.5f,
                            minY = part.y - part.h * 0.5f,
                            minZ = part.z - part.d * 0.5f,
                            maxX = part.x + part.w * 0.5f,
                            maxY = part.y + part.h * 0.5f,
                            maxZ = part.z + part.d * 0.5f,
                            topColor = c,
                            sideColor = c,
                            cam = cam,
                            fogColor = fogColor,
                            highlighted = idx == selectedIndex
                        )
                    }
                    drawVoxelGridFast(this, cam, faces)
                }

                // Part Spawner Palette along bottom of viewport
                LazyRow(
                    contentPadding = PaddingValues(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.55f))
                ) {
                    items(RobligPartType.entries) { pType ->
                        Surface(
                            onClick = {
                                if (parts.size < 60) {
                                    val anchor = parts.getOrNull(selectedIndex)
                                    parts.add(
                                        RobligPart(
                                            type = pType,
                                            x = anchor?.x ?: 0f,
                                            y = (anchor?.y ?: 0f) + if (pType == RobligPartType.COIN) 1.4f else 0.6f,
                                            z = (anchor?.z ?: 0f) + if (pType == RobligPartType.COIN) 0f else 4f,
                                            w = if (pType == RobligPartType.COIN) 0.9f else 3f,
                                            h = if (pType == RobligPartType.WALL) 2.4f else if (pType == RobligPartType.COIN) 0.9f else 0.6f,
                                            d = if (pType == RobligPartType.WALL) 0.8f else if (pType == RobligPartType.COIN) 0.9f else 3f,
                                            colorHex = pType.defaultColorHex
                                        )
                                    )
                                    selectedIndex = parts.lastIndex
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = ElevatedSurface,
                            border = BorderStroke(1.dp, Color(pType.defaultColorHex))
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = Color(pType.defaultColorHex), modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(pType.label, color = Color.White, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            // Right Inspector Panel
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(Color(0xFF0B1221))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text("Game Info", color = ElectricCyan, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it.take(40) },
                        label = { Text("Title") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        items(RobligSkyTheme.entries) { theme ->
                            Surface(
                                onClick = { skyTheme = theme },
                                shape = RoundedCornerShape(8.dp),
                                color = if (skyTheme == theme) ElectricCyan.copy(alpha = 0.25f) else ElevatedSurface,
                                border = BorderStroke(1.dp, if (skyTheme == theme) ElectricCyan else SubtleBorder)
                            ) {
                                Text(theme.label, color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                            }
                        }
                    }
                }

                val selectedPart = parts.getOrNull(selectedIndex)
                if (selectedPart != null) {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Part #${selectedIndex + 1} (${selectedPart.type.label})", color = AmberBoost, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            if (parts.size > 1) {
                                IconButton(onClick = {
                                    parts.removeAt(selectedIndex)
                                    selectedIndex = selectedIndex.coerceAtMost(parts.lastIndex).coerceAtLeast(0)
                                }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete part", tint = CrimsonAlert, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        StepperRow("X", selectedPart.x) { parts[selectedIndex] = selectedPart.copy(x = selectedPart.x + it) }
                        StepperRow("Y", selectedPart.y) { parts[selectedIndex] = selectedPart.copy(y = selectedPart.y + it) }
                        StepperRow("Z", selectedPart.z) { parts[selectedIndex] = selectedPart.copy(z = selectedPart.z + it) }
                        StepperRow("W", selectedPart.w) { parts[selectedIndex] = selectedPart.copy(w = (selectedPart.w + it).coerceIn(0.5f, 12f)) }
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.padding(top = 4.dp)) {
                            StudioColors.forEach { hex ->
                                Surface(
                                    onClick = { parts[selectedIndex] = selectedPart.copy(colorHex = hex) },
                                    shape = CircleShape,
                                    color = Color(hex),
                                    border = BorderStroke(if (hex == selectedPart.colorHex) 2.dp else 0.dp, Color.White),
                                    modifier = Modifier.size(22.dp)
                                ) {}
                            }
                        }
                    }
                }

                item {
                    Text("Explorer (${parts.size}/60)", color = Color(0xFF94A3B8), style = MaterialTheme.typography.labelMedium)
                }
                itemsIndexed(parts) { idx, part ->
                    Surface(
                        onClick = { selectedIndex = idx },
                        shape = RoundedCornerShape(8.dp),
                        color = if (idx == selectedIndex) ElectricCyan.copy(alpha = 0.2f) else ElevatedSurface,
                        border = BorderStroke(1.dp, if (idx == selectedIndex) ElectricCyan else SubtleBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${idx + 1}. ${part.type.label}", color = Color.White, style = MaterialTheme.typography.labelSmall)
                            Text("(${part.x.toInt()}, ${part.y.toInt()}, ${part.z.toInt()})", color = Color(0xFF94A3B8), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepperRow(label: String, value: Float, onDelta: (Float) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("$label: ${"%.1f".format(value)}", color = Color.White, style = MaterialTheme.typography.labelSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Surface(onClick = { onDelta(-1f) }, shape = RoundedCornerShape(6.dp), color = ElevatedSurface, border = BorderStroke(1.dp, SubtleBorder)) {
                Text("-1", color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
            }
            Surface(onClick = { onDelta(1f) }, shape = RoundedCornerShape(6.dp), color = ElevatedSurface, border = BorderStroke(1.dp, SubtleBorder)) {
                Text("+1", color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
            }
        }
    }
}
