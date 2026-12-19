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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.VideogameAsset
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.VmProfile
import com.example.online.BuiltInRobligExperiences
import com.example.online.OnlineAuthGate
import com.example.online.OnlineChatMessage
import com.example.online.OnlineGameRepository
import com.example.online.OnlineGameViewModel
import com.example.online.OnlineUiState
import com.example.online.RobligGame
import com.example.online.RobligOnlinePlayer
import com.example.online.RobligPart
import com.example.online.RobligPartType
import com.example.ui.components.DriverBadgePill
import com.example.ui.theme.AmberBoost
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.IndiviaEmerald
import com.example.ui.theme.SubtleBorder
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private val AvatarColors = listOf(
    0xFFFBBF24L,
    0xFF22D3EEL,
    0xFF4ADE80L,
    0xFFF472B6L,
    0xFF818CF8L,
    0xFFFB923CL
)

@Composable
fun VmObbyBlox3DScreen(
    vm: VmProfile,
    onOpenRobligStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedGame by remember { mutableStateOf<RobligGame?>(null) }
    var onlineMode by remember { mutableStateOf(false) }
    var avatarColorHex by remember { mutableStateOf(AvatarColors.first()) }

    val game = selectedGame
    if (game == null) {
        ObbyBloxHub(
            vm = vm,
            avatarColorHex = avatarColorHex,
            onPickAvatarColor = { avatarColorHex = it },
            onPlayOffline = { g ->
                onlineMode = false
                selectedGame = g
            },
            onPlayOnline = { g ->
                onlineMode = true
                selectedGame = g
            },
            onOpenRobligStudio = onOpenRobligStudio,
            modifier = modifier
        )
    } else if (!onlineMode) {
        Roblig3DRunner(
            game = game,
            avatarColorHex = avatarColorHex,
            onlineRepository = null,
            currentUserId = null,
            displayName = "BloxPlayer",
            onExit = { selectedGame = null },
            modifier = modifier
        )
    } else {
        OnlineAuthGate(
            featureTitle = "Obby Blox Online",
            featureDescription = "Sign in with Google to play 3D Obby Blox & Roblig Studio community games live with friends.",
            onBack = { selectedGame = null }
        ) { user ->
            val onlineVm: OnlineGameViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                        val name = user.displayName?.takeIf { it.isNotBlank() }
                            ?: user.email?.substringBefore("@")
                            ?: "BloxPlayer"
                        OnlineGameViewModel(OnlineGameRepository(db), user.uid, name)
                    }
                }
            )
            Roblig3DRunner(
                game = game,
                avatarColorHex = avatarColorHex,
                onlineRepository = onlineVm.repository,
                currentUserId = onlineVm.currentUserId,
                displayName = onlineVm.displayName,
                onExit = { selectedGame = null },
                modifier = modifier
            )
        }
    }
}

@Composable
private fun ObbyBloxHub(
    vm: VmProfile,
    avatarColorHex: Long,
    onPickAvatarColor: (Long) -> Unit,
    onPlayOffline: (RobligGame) -> Unit,
    onPlayOnline: (RobligGame) -> Unit,
    onOpenRobligStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCommunity by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF070C17))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.VideogameAsset, contentDescription = null, tint = AmberBoost, modifier = Modifier.size(24.dp))
                Column {
                    Text("Obby Blox 3D Online", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                    Text("3D experiences & Roblig Studio community worlds", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                DriverBadgePill(text = "${vm.framePacing.targetFps}Hz", accentColor = ElectricCyan)
                Button(
                    onClick = onOpenRobligStudio,
                    colors = ButtonDefaults.buttonColors(containerColor = AmberBoost, contentColor = Color(0xFF1E1300)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("obby_open_roblig_studio")
                ) {
                    Icon(Icons.Rounded.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Roblig Studio", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Avatar color + tab switcher
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    onClick = { showCommunity = false },
                    shape = RoundedCornerShape(10.dp),
                    color = if (!showCommunity) ElectricCyan.copy(alpha = 0.22f) else ElevatedSurface,
                    border = BorderStroke(1.dp, if (!showCommunity) ElectricCyan else SubtleBorder)
                ) {
                    Text("Featured 3D Games", color = if (!showCommunity) ElectricCyan else Color(0xFFCBD5E1), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                }
                Surface(
                    onClick = { showCommunity = true },
                    shape = RoundedCornerShape(10.dp),
                    color = if (showCommunity) IndiviaEmerald.copy(alpha = 0.22f) else ElevatedSurface,
                    border = BorderStroke(1.dp, if (showCommunity) IndiviaEmerald else SubtleBorder)
                ) {
                    Text("Online / Community (Roblig)", color = if (showCommunity) IndiviaEmerald else Color(0xFFCBD5E1), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Avatar:", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                AvatarColors.forEach { hex ->
                    Surface(
                        onClick = { onPickAvatarColor(hex) },
                        shape = CircleShape,
                        color = Color(hex),
                        border = BorderStroke(if (hex == avatarColorHex) 2.dp else 0.dp, Color.White),
                        modifier = Modifier.size(22.dp)
                    ) {}
                }
            }
        }

        if (!showCommunity) {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(BuiltInRobligExperiences.all, key = { it.id }) { g ->
                    RobligGameCard(
                        game = g,
                        onPlayOffline = { onPlayOffline(g) },
                        onPlayOnline = { onPlayOnline(g) }
                    )
                }
            }
        } else {
            Box(modifier = Modifier.weight(1f)) {
                OnlineAuthGate(
                    featureTitle = "Community Roblig Games",
                    featureDescription = "Sign in with Google to browse games created by players in Roblig Studio and join live online servers."
                ) { user ->
                    val onlineVm: OnlineGameViewModel = viewModel(
                        key = user.uid,
                        factory = viewModelFactory {
                            initializer {
                                val app = checkNotNull(this[APPLICATION_KEY])
                                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                                val name = user.displayName?.takeIf { it.isNotBlank() }
                                    ?: user.email?.substringBefore("@")
                                    ?: "BloxPlayer"
                                OnlineGameViewModel(OnlineGameRepository(db), user.uid, name)
                            }
                        }
                    )
                    val gamesState by onlineVm.publishedRobligGames.collectAsStateWithLifecycle()
                    when (val state = gamesState) {
                        OnlineUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = ElectricCyan)
                        }
                        is OnlineUiState.Error -> Text("Error: ${state.message}", color = CrimsonAlert)
                        is OnlineUiState.Success -> {
                            if (state.data.isEmpty()) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "No community games published yet. Open Roblig Studio to publish the first 3D game!",
                                        color = Color(0xFF94A3B8)
                                    )
                                }
                            } else {
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(state.data, key = { it.id }) { g ->
                                        RobligGameCard(
                                            game = g,
                                            onPlayOffline = { onPlayOffline(g) },
                                            onPlayOnline = { onPlayOnline(g) }
                                        )
                                    }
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
private fun RobligGameCard(
    game: RobligGame,
    onPlayOffline: () -> Unit,
    onPlayOnline: () -> Unit
) {
    val sky = game.parsedSkyTheme()
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ElevatedSurface,
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Brush.verticalGradient(listOf(Color(sky.topHex), Color(sky.bottomHex))), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.VideogameAsset, contentDescription = null, tint = Color.White)
                }
                Column {
                    Text(game.title, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "By ${game.creatorName} • ${game.parts.size} parts • ${game.playCount} plays",
                        color = Color(0xFF94A3B8),
                        style = MaterialTheme.typography.labelSmall
                    )
                    if (game.description.isNotBlank()) {
                        Text(
                            text = game.description,
                            color = Color(0xFFCBD5E1),
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    onClick = onPlayOffline,
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF1E293B),
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Text("Solo", color = Color.White, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp))
                }
                Button(
                    onClick = onPlayOnline,
                    colors = ButtonDefaults.buttonColors(containerColor = IndiviaEmerald, contentColor = Color(0xFF031A11)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Play Online", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun Roblig3DRunner(
    game: RobligGame,
    avatarColorHex: Long,
    onlineRepository: OnlineGameRepository?,
    currentUserId: String?,
    displayName: String,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val parts = remember(game.id, game.parts) { game.parsedParts() }
    val skyTheme = game.parsedSkyTheme()
    val startPart = parts.firstOrNull { it.type == RobligPartType.PLATFORM }

    var spawnX by remember(game.id) { mutableFloatStateOf(startPart?.x ?: 0f) }
    var spawnY by remember(game.id) { mutableFloatStateOf((startPart?.y ?: 0f) + 1.2f) }
    var spawnZ by remember(game.id) { mutableFloatStateOf(startPart?.z ?: 0f) }

    var px by remember(game.id) { mutableFloatStateOf(spawnX) }
    var py by remember(game.id) { mutableFloatStateOf(spawnY) }
    var pz by remember(game.id) { mutableFloatStateOf(spawnZ) }
    var velY by remember { mutableFloatStateOf(0f) }
    var camYaw by remember { mutableFloatStateOf(0f) }
    var score by remember { mutableIntStateOf(0) }
    var cleared by remember { mutableStateOf(false) }
    val collectedCoins = remember(game.id) { mutableStateListOf<Int>() }

    var remotePlayers by remember { mutableStateOf<List<RobligOnlinePlayer>>(emptyList()) }
    var chatMessages by remember { mutableStateOf<List<OnlineChatMessage>>(emptyList()) }
    var showChat by remember { mutableStateOf(false) }
    var chatDraft by remember { mutableStateOf("") }

    // Online presence + playCount + chat
    if (onlineRepository != null && currentUserId != null) {
        LaunchedEffect(game.id) {
            onlineRepository.incrementRobligPlayCount(game.id)
        }
        LaunchedEffect(game.id) {
            onlineRepository.observeRobligPlayers(game.id).collect { list ->
                remotePlayers = list.filter { it.userId != currentUserId }
            }
        }
        LaunchedEffect(game.id) {
            onlineRepository.observeRobligMessages(game.id).collect { msgs ->
                chatMessages = msgs
            }
        }
        LaunchedEffect(game.id) {
            while (true) {
                onlineRepository.updateRobligPlayer(
                    gameId = game.id,
                    displayName = displayName,
                    x = px,
                    y = py,
                    z = pz,
                    yaw = camYaw,
                    colorHex = avatarColorHex,
                    score = score.toLong()
                )
                delay(700L)
            }
        }
        DisposableEffect(game.id) {
            onDispose {
                scope.launch { onlineRepository.removeRobligPlayer(game.id) }
            }
        }
    }

    // 3D Physics tick
    LaunchedEffect(game.id, cleared) {
        while (!cleared) {
            delay(26L)
            velY -= 0.026f
            val nextY = py + velY
            var grounded = false
            parts.forEachIndexed { idx, part ->
                val dx = abs(px - part.x)
                val dz = abs(pz - part.z)
                val halfW = part.w * 0.5f + 0.3f
                val halfD = part.d * 0.5f + 0.3f
                val topY = part.y + part.h * 0.5f
                if (dx <= halfW && dz <= halfD) {
                    when (part.type) {
                        RobligPartType.COIN -> {
                            if (idx !in collectedCoins && abs(py - part.y) < 1.8f) {
                                collectedCoins.add(idx)
                                score += 50
                            }
                        }
                        RobligPartType.LAVA -> {
                            if (abs(py - topY) < 0.8f) {
                                px = spawnX; py = spawnY; pz = spawnZ; velY = 0f
                            }
                        }
                        RobligPartType.CHECKPOINT -> {
                            if (abs(py - topY) < 1.1f) {
                                spawnX = part.x; spawnY = topY + 0.8f; spawnZ = part.z
                            }
                        }
                        RobligPartType.JUMP_PAD -> {
                            if (velY <= 0f && py >= topY - 0.5f && nextY <= topY + 0.1f) {
                                py = topY; velY = 0.52f; grounded = true
                            }
                        }
                        RobligPartType.GOAL -> {
                            if (velY <= 0f && py >= topY - 0.5f && nextY <= topY + 0.1f) {
                                py = topY; velY = 0f; grounded = true
                                score += 200
                                cleared = true
                            }
                        }
                        else -> {
                            if (velY <= 0f && py >= topY - 0.5f && nextY <= topY + 0.1f) {
                                py = topY; velY = 0f; grounded = true
                            }
                        }
                    }
                }
            }
            if (!grounded) {
                py = nextY
            }
            if (py < -8f) {
                px = spawnX; py = spawnY; pz = spawnZ; velY = 0f
            }
        }
    }

    fun move(forward: Float, strafe: Float) {
        val step = 0.7f
        px += (sin(camYaw) * forward + cos(camYaw) * strafe) * step
        pz += (cos(camYaw) * forward - sin(camYaw) * strafe) * step
    }

    // Third-person chase camera behind player
    val cam = Camera3D(
        pos = Vec3(
            x = px - sin(camYaw) * 7.5f,
            y = py + 4.4f,
            z = pz - cos(camYaw) * 7.5f
        ),
        yaw = camYaw,
        pitch = -0.34f
    )
    val fogColor = Color(skyTheme.bottomHex)

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, drag ->
                        change.consume()
                        camYaw += drag.x * 0.008f
                    }
                }
        ) {
            drawRect(Brush.verticalGradient(listOf(Color(skyTheme.topHex), fogColor)))

            val faces = ArrayList<Face3D>(500)
            parts.forEachIndexed { idx, part ->
                if (part.type == RobligPartType.COIN && idx in collectedCoins) return@forEachIndexed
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
                    maxFogDist = 52f
                )
            }

            // Local avatar
            addAvatarFaces(faces, Avatar3D(Vec3(px, py, pz), camYaw, Color(avatarColorHex), displayName), cam, fogColor)

            // Online players
            remotePlayers.forEach { rp ->
                addAvatarFaces(
                    faces,
                    Avatar3D(Vec3(rp.x.toFloat(), rp.y.toFloat(), rp.z.toFloat()), rp.yaw.toFloat(), Color(rp.colorHex), rp.displayName),
                    cam,
                    fogColor
                )
            }

            drawVoxelGridFast(this, cam, faces)
        }

        // Top HUD
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(onClick = onExit, shape = RoundedCornerShape(10.dp), color = Color.Black.copy(alpha = 0.6f)) {
                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("${game.title}  •  Score: $score", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (onlineRepository != null) {
                    DriverBadgePill(text = "${remotePlayers.size + 1} Online", accentColor = IndiviaEmerald)
                    Surface(
                        onClick = { showChat = !showChat },
                        shape = RoundedCornerShape(8.dp),
                        color = if (showChat) ElectricCyan.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.6f)
                    ) {
                        Icon(Icons.Rounded.Chat, contentDescription = "Chat", tint = Color.White, modifier = Modifier.padding(6.dp).size(18.dp))
                    }
                } else {
                    DriverBadgePill(text = "Playtest / Solo", accentColor = AmberBoost)
                }
            }
        }

        if (showChat && onlineRepository != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF070C17).copy(alpha = 0.88f),
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 48.dp, end = 8.dp)
                    .width(240.dp)
            ) {
                Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LazyColumn(modifier = Modifier.height(100.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        items(chatMessages.takeLast(12), key = { it.id }) { m ->
                            Text("${m.senderName}: ${m.text}", color = Color.White, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = chatDraft,
                            onValueChange = { chatDraft = it.take(160) },
                            placeholder = { Text("Chat...", color = Color(0xFF64748B)) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.labelSmall.copy(color = Color.White),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = {
                            val msg = chatDraft
                            chatDraft = ""
                            scope.launch { onlineRepository.sendRobligMessage(game.id, displayName, msg) }
                        }) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = ElectricCyan)
                        }
                    }
                }
            }
        }

        if (cleared) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF07111F).copy(alpha = 0.94f),
                border = BorderStroke(1.dp, IndiviaEmerald),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Column(modifier = Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("You Beat ${game.title}!", color = IndiviaEmerald, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Score: $score", color = Color.White)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            px = startPart?.x ?: 0f
                            py = (startPart?.y ?: 0f) + 1.2f
                            pz = startPart?.z ?: 0f
                            spawnX = px; spawnY = py; spawnZ = pz
                            velY = 0f
                            collectedCoins.clear()
                            cleared = false
                        }) { Text("Replay") }
                        Surface(onClick = onExit, shape = RoundedCornerShape(10.dp), color = ElevatedSurface, border = BorderStroke(1.dp, SubtleBorder)) {
                            Text("Exit", color = Color.White, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
                        }
                    }
                }
            }
        }

        // Movement controls
        Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(onClick = { move(1f, 0f) }, shape = CircleShape, color = Color.Black.copy(alpha = 0.58f), modifier = Modifier.size(42.dp)) {
                Box(contentAlignment = Alignment.Center) { Text("W", color = Color.White, fontWeight = FontWeight.Bold) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(onClick = { move(0f, -1f) }, shape = CircleShape, color = Color.Black.copy(alpha = 0.58f), modifier = Modifier.size(42.dp)) {
                    Box(contentAlignment = Alignment.Center) { Text("A", color = Color.White, fontWeight = FontWeight.Bold) }
                }
                Surface(onClick = { move(-1f, 0f) }, shape = CircleShape, color = Color.Black.copy(alpha = 0.58f), modifier = Modifier.size(42.dp)) {
                    Box(contentAlignment = Alignment.Center) { Text("S", color = Color.White, fontWeight = FontWeight.Bold) }
                }
                Surface(onClick = { move(0f, 1f) }, shape = CircleShape, color = Color.Black.copy(alpha = 0.58f), modifier = Modifier.size(42.dp)) {
                    Box(contentAlignment = Alignment.Center) { Text("D", color = Color.White, fontWeight = FontWeight.Bold) }
                }
            }
        }

        Button(
            onClick = { if (velY == 0f) velY = 0.36f },
            colors = ButtonDefaults.buttonColors(containerColor = IndiviaEmerald, contentColor = Color(0xFF031A11)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp).height(48.dp)
        ) {
            Icon(Icons.Rounded.ArrowUpward, contentDescription = "Jump")
            Spacer(modifier = Modifier.width(4.dp))
            Text("Jump", fontWeight = FontWeight.Bold)
        }
    }
}
