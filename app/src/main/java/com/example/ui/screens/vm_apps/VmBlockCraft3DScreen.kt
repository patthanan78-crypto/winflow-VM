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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Brightness4
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SentimentDissatisfied
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.VmProfile
import com.example.online.McBlockDelta
import com.example.online.McOnlinePlayer
import com.example.online.McServer
import com.example.online.OnlineAuthGate
import com.example.online.OnlineChatMessage
import com.example.online.OnlineGameRepository
import com.example.online.OnlineGameViewModel
import com.example.online.OnlineUiState
import com.example.online.generateJoinCode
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private const val WORLD_X = 16
private const val WORLD_Y = 12
private const val WORLD_Z = 16

private enum class BlockCraftScreen {
    MENU,
    SINGLE_PLAYER,
    MULTIPLAYER_LOBBY,
    MULTIPLAYER_GAME,
    REALMS
}

private val HotbarBlocks = listOf(
    VoxelType.GRASS,
    VoxelType.DIRT,
    VoxelType.STONE,
    VoxelType.WOOD,
    VoxelType.PLANKS,
    VoxelType.DIAMOND,
    VoxelType.GLOW,
    VoxelType.BRICK,
    VoxelType.GLASS,
    VoxelType.WATER,
    VoxelType.TNT,
    VoxelType.SAND
)

@Composable
fun VmBlockCraft3DScreen(
    vm: VmProfile,
    onOpenServerWebsite: () -> Unit,
    autoOpenMultiplayer: Boolean = false,
    onConsumeAutoOpen: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var screen by remember { mutableStateOf(BlockCraftScreen.MENU) }
    var activeServer by remember { mutableStateOf<McServer?>(null) }

    LaunchedEffect(autoOpenMultiplayer) {
        if (autoOpenMultiplayer) {
            screen = BlockCraftScreen.MULTIPLAYER_LOBBY
            onConsumeAutoOpen()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF070C16))
    ) {
        when (screen) {
            BlockCraftScreen.MENU -> BlockCraftMainMenu(
                vm = vm,
                onSinglePlayer = { screen = BlockCraftScreen.SINGLE_PLAYER },
                onMultiplayer = { screen = BlockCraftScreen.MULTIPLAYER_LOBBY },
                onRealms = { screen = BlockCraftScreen.REALMS }
            )

            BlockCraftScreen.SINGLE_PLAYER -> BlockCraft3DWorld(
                vm = vm,
                title = "Single Player 3D",
                seed = 1337L,
                initialSurvival = false,
                server = null,
                onlineRepository = null,
                currentUserId = null,
                displayName = "Player",
                onExit = { screen = BlockCraftScreen.MENU }
            )

            BlockCraftScreen.MULTIPLAYER_LOBBY -> OnlineAuthGate(
                featureTitle = "BlockCraft Multiplayer",
                featureDescription = "Sign in with Google to host free 3D servers, join friends by code, and sync blocks & avatars live.",
                onBack = { screen = BlockCraftScreen.MENU }
            ) { user ->
                val onlineVm: OnlineGameViewModel = viewModel(
                    key = user.uid,
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY])
                            val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                            val name = user.displayName?.takeIf { it.isNotBlank() }
                                ?: user.email?.substringBefore("@")
                                ?: "Player"
                            OnlineGameViewModel(OnlineGameRepository(db), user.uid, name)
                        }
                    }
                )
                BlockCraftMultiplayerLobby(
                    onlineVm = onlineVm,
                    onOpenServerWebsite = onOpenServerWebsite,
                    onJoinServer = { srv ->
                        activeServer = srv
                        screen = BlockCraftScreen.MULTIPLAYER_GAME
                    },
                    onBack = { screen = BlockCraftScreen.MENU }
                )
            }

            BlockCraftScreen.MULTIPLAYER_GAME -> {
                val srv = activeServer
                if (srv == null) {
                    screen = BlockCraftScreen.MULTIPLAYER_LOBBY
                } else {
                    OnlineAuthGate(
                        featureTitle = "Reconnect to ${srv.name}",
                        featureDescription = "Sign in with Google to continue playing online.",
                        onBack = { screen = BlockCraftScreen.MULTIPLAYER_LOBBY }
                    ) { user ->
                        val onlineVm: OnlineGameViewModel = viewModel(
                            key = user.uid,
                            factory = viewModelFactory {
                                initializer {
                                    val app = checkNotNull(this[APPLICATION_KEY])
                                    val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                                    val name = user.displayName?.takeIf { it.isNotBlank() }
                                        ?: user.email?.substringBefore("@")
                                        ?: "Player"
                                    OnlineGameViewModel(OnlineGameRepository(db), user.uid, name)
                                }
                            }
                        )
                        BlockCraft3DWorld(
                            vm = vm,
                            title = "${srv.name} [${srv.joinCode}]",
                            seed = srv.seed,
                            initialSurvival = srv.mode == "SURVIVAL",
                            server = srv,
                            onlineRepository = onlineVm.repository,
                            currentUserId = onlineVm.currentUserId,
                            displayName = onlineVm.displayName,
                            onExit = { screen = BlockCraftScreen.MULTIPLAYER_LOBBY }
                        )
                    }
                }
            }

            BlockCraftScreen.REALMS -> BlockCraftRealmsScreen(
                onBack = { screen = BlockCraftScreen.MENU },
                onGoSinglePlayer = { screen = BlockCraftScreen.SINGLE_PLAYER },
                onGoMultiplayer = { screen = BlockCraftScreen.MULTIPLAYER_LOBBY }
            )
        }
    }
}

@Composable
private fun BlockCraftMainMenu(
    vm: VmProfile,
    onSinglePlayer: () -> Unit,
    onMultiplayer: () -> Unit,
    onRealms: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0C4A6E), Color(0xFF082F49), Color(0xFF06131E))
                )
            )
            .padding(18.dp)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DriverBadgePill(
                text = "3D VOXEL ENGINE • ${vm.framePacing.targetFps}Hz",
                accentColor = IndiviaEmerald
            )
            Text(
                text = "BlockCraft 3D",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "Hills, trees, water, TNT blasts, day/night sky & real online servers",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFBAE6FD),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Option 1: Single Player
            Surface(
                onClick = onSinglePlayer,
                shape = RoundedCornerShape(14.dp),
                color = IndiviaEmerald,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("mc_menu_singleplayer")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = Color(0xFF031A11))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "1. Single Player",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF031A11),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Option 2: Multiplayer (with free server website)
            Surface(
                onClick = onMultiplayer,
                shape = RoundedCornerShape(14.dp),
                color = ElectricCyan,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("mc_menu_multiplayer")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.Groups, contentDescription = null, tint = Color(0xFF03141E))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "2. Multiplayer (Free Server Hosting)",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF03141E),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Option 3: Minecraft Realms — tagged "I'm useless."
            Surface(
                onClick = onRealms,
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1E293B),
                border = BorderStroke(1.dp, AmberBoost.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .testTag("mc_menu_realms")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Cloud, contentDescription = null, tint = AmberBoost)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "3. Minecraft Realms",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CrimsonAlert.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, CrimsonAlert)
                    ) {
                        Text(
                            text = "I'm useless.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFCA5A5),
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BlockCraftRealmsScreen(
    onBack: () -> Unit,
    onGoSinglePlayer: () -> Unit,
    onGoMultiplayer: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B1120))
            .padding(18.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ElevatedSurface,
            border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.6f)),
            modifier = Modifier.widthIn(max = 460.dp)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CrimsonAlert.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, CrimsonAlert)
                ) {
                    Text(
                        text = "I'm useless.",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFFFCA5A5),
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.SentimentDissatisfied,
                    contentDescription = null,
                    tint = AmberBoost,
                    modifier = Modifier.size(44.dp)
                )
                Text(
                    text = "Minecraft Realms",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "This Realms tab literally does nothing! Try Single Player or Free Multiplayer servers instead.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFCBD5E1),
                    textAlign = TextAlign.Center
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onGoSinglePlayer,
                        colors = ButtonDefaults.buttonColors(containerColor = IndiviaEmerald, contentColor = Color(0xFF031A11))
                    ) {
                        Text("Single Player", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onGoMultiplayer,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color(0xFF03141E))
                    ) {
                        Text("Multiplayer", fontWeight = FontWeight.Bold)
                    }
                }
                TextButton(onClick = onBack) {
                    Text("Back to Menu", color = Color(0xFF94A3B8))
                }
            }
        }
    }
}

@Composable
private fun BlockCraftMultiplayerLobby(
    onlineVm: OnlineGameViewModel,
    onOpenServerWebsite: () -> Unit,
    onJoinServer: (McServer) -> Unit,
    onBack: () -> Unit
) {
    val serversState by onlineVm.publicServers.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var joinCodeInput by remember { mutableStateOf("") }
    var serverName by remember { mutableStateOf("My Free SMP") }
    var selectedMode by remember { mutableStateOf("CREATIVE") }
    var statusText by remember { mutableStateOf<String?>(null) }
    var showCreateForm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070D19))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text(
                    text = "BlockCraft 3D Multiplayer",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onOpenServerWebsite,
                    colors = ButtonDefaults.buttonColors(containerColor = AmberBoost, contentColor = Color(0xFF1F1300)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("mc_open_server_website_button")
                ) {
                    Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Free Server Website", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { showCreateForm = !showCreateForm },
                    colors = ButtonDefaults.buttonColors(containerColor = IndiviaEmerald, contentColor = Color(0xFF031A11)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("mc_create_server_toggle")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Server", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Join by code row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = joinCodeInput,
                onValueChange = { joinCodeInput = it.uppercase().take(8) },
                placeholder = { Text("Enter 6-char Join Code...", color = Color(0xFF64748B)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricCyan,
                    unfocusedBorderColor = SubtleBorder,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    scope.launch {
                        statusText = "Looking up server..."
                        val result = onlineVm.repository.findServerByJoinCode(joinCodeInput)
                        result.onSuccess { found ->
                            if (found != null) {
                                statusText = null
                                onJoinServer(found)
                            } else {
                                statusText = "No server found for code '$joinCodeInput'."
                            }
                        }.onFailure { err ->
                            statusText = err.message ?: "Lookup failed."
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color(0xFF03141E)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(50.dp)
            ) {
                Text("Join Code", fontWeight = FontWeight.Bold)
            }
        }

        if (showCreateForm) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ElevatedSurface,
                border = BorderStroke(1.dp, IndiviaEmerald.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = serverName,
                        onValueChange = { serverName = it.take(40) },
                        label = { Text("Server Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = IndiviaEmerald,
                            unfocusedBorderColor = SubtleBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        onClick = {
                            selectedMode = if (selectedMode == "CREATIVE") "SURVIVAL" else "CREATIVE"
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF162440),
                        border = BorderStroke(1.dp, ElectricCyan),
                        modifier = Modifier.height(50.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                            Text(selectedMode, color = ElectricCyan, fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = {
                            scope.launch {
                                val res = onlineVm.repository.createServer(
                                    name = serverName,
                                    mode = selectedMode,
                                    seed = Random.nextLong(100, 9999),
                                    maxPlayers = 12L,
                                    motd = "Free server hosted on BlockCraft VM!",
                                    ownerName = onlineVm.displayName,
                                    requestedJoinCode = generateJoinCode()
                                )
                                res.onSuccess { created ->
                                    showCreateForm = false
                                    statusText = null
                                    onJoinServer(created)
                                }.onFailure { err ->
                                    statusText = err.message ?: "Failed to create server."
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = IndiviaEmerald, contentColor = Color(0xFF031A11)),
                        modifier = Modifier.height(50.dp)
                    ) {
                        Text("Launch", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (statusText != null) {
            Text(statusText.orEmpty(), color = AmberBoost, style = MaterialTheme.typography.labelMedium)
        }

        // Public servers list
        when (val state = serversState) {
            OnlineUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ElectricCyan)
            }
            is OnlineUiState.Error -> Text(
                text = "Online error: ${state.message}",
                color = CrimsonAlert,
                style = MaterialTheme.typography.bodyMedium
            )
            is OnlineUiState.Success -> {
                val list = state.data
                if (list.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "No public servers yet. Click 'New Server' or 'Free Server Website' to host one!",
                            color = Color(0xFF94A3B8),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(list, key = { it.id }) { srv ->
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
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(Icons.Rounded.Public, contentDescription = null, tint = IndiviaEmerald, modifier = Modifier.size(18.dp))
                                            Text(srv.name, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                            DriverBadgePill(text = srv.joinCode, accentColor = ElectricCyan)
                                        }
                                        Text(
                                            text = "${srv.mode} • Host: ${srv.ownerName} • Max ${srv.maxPlayers} • Seed ${srv.seed}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF94A3B8)
                                        )
                                        if (srv.motd.isNotBlank()) {
                                            Text(srv.motd, style = MaterialTheme.typography.labelSmall, color = Color(0xFFCBD5E1))
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (srv.ownerId == onlineVm.currentUserId) {
                                            IconButton(onClick = {
                                                scope.launch { onlineVm.repository.deleteServer(srv.id) }
                                            }) {
                                                Icon(Icons.Rounded.Delete, contentDescription = "Delete server", tint = CrimsonAlert)
                                            }
                                        }
                                        Button(
                                            onClick = { onJoinServer(srv) },
                                            colors = ButtonDefaults.buttonColors(containerColor = IndiviaEmerald, contentColor = Color(0xFF031A11))
                                        ) {
                                            Text("Join", fontWeight = FontWeight.Bold)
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
}

@Composable
private fun BlockCraft3DWorld(
    vm: VmProfile,
    title: String,
    seed: Long,
    initialSurvival: Boolean,
    server: McServer?,
    onlineRepository: OnlineGameRepository?,
    currentUserId: String?,
    displayName: String,
    onExit: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val world = remember(seed) {
        val arr = generateBlockCraftTerrain(WORLD_X, WORLD_Y, WORLD_Z, seed)
        mutableStateListOf<VoxelType>().apply { addAll(arr) }
    }
    fun idx(x: Int, y: Int, z: Int) = (y * WORLD_Z + z) * WORLD_X + x
    fun getBlock(x: Int, y: Int, z: Int): VoxelType =
        if (x in 0 until WORLD_X && y in 0 until WORLD_Y && z in 0 until WORLD_Z) world[idx(x, y, z)] else VoxelType.AIR
    fun setBlockLocal(x: Int, y: Int, z: Int, type: VoxelType) {
        if (x in 0 until WORLD_X && y in 0 until WORLD_Y && z in 0 until WORLD_Z) {
            world[idx(x, y, z)] = type
        }
    }

    var playerX by remember(seed) { mutableFloatStateOf(WORLD_X * 0.5f) }
    var playerZ by remember(seed) { mutableFloatStateOf(2.5f) }
    var playerY by remember(seed) { mutableFloatStateOf(6.2f) }
    var velY by remember { mutableFloatStateOf(0f) }
    var yaw by remember { mutableFloatStateOf(0.0f) }
    var pitch by remember { mutableFloatStateOf(-0.22f) }
    var flyMode by remember { mutableStateOf(!initialSurvival) }
    var survivalMode by remember { mutableStateOf(initialSurvival) }
    var hearts by remember { mutableIntStateOf(10) }
    var nightMode by remember { mutableStateOf(false) }
    var selectedBlock by remember { mutableStateOf(VoxelType.GRASS) }
    var showChat by remember { mutableStateOf(false) }
    var chatDraft by remember { mutableStateOf("") }
    var worldVersion by remember { mutableIntStateOf(0) }
    val particles = remember { mutableStateListOf<Particle3D>() }

    // Multiplayer states
    var remotePlayers by remember { mutableStateOf<List<McOnlinePlayer>>(emptyList()) }
    var chatMessages by remember { mutableStateOf<List<OnlineChatMessage>>(emptyList()) }

    if (server != null && onlineRepository != null && currentUserId != null) {
        LaunchedEffect(server.id) {
            onlineRepository.observeServerBlocks(server.id).collect { deltas ->
                deltas.forEach { d ->
                    val resolved = VoxelType.entries.firstOrNull { it.name == d.blockId } ?: VoxelType.AIR
                    setBlockLocal(d.x.toInt(), d.y.toInt(), d.z.toInt(), resolved)
                }
                worldVersion++
            }
        }
        LaunchedEffect(server.id) {
            onlineRepository.observeServerPlayers(server.id).collect { players ->
                remotePlayers = players.filter { it.userId != currentUserId }
            }
        }
        LaunchedEffect(server.id) {
            onlineRepository.observeServerMessages(server.id).collect { msgs ->
                chatMessages = msgs
            }
        }
        LaunchedEffect(server.id) {
            while (true) {
                onlineRepository.updateMcPlayer(
                    serverId = server.id,
                    displayName = displayName,
                    x = playerX,
                    y = playerY - 1.5f,
                    z = playerZ,
                    yaw = yaw,
                    colorHex = 0xFF22D3EE
                )
                delay(700L)
            }
        }
        DisposableEffect(server.id) {
            onDispose {
                scope.launch { onlineRepository.removeMcPlayer(server.id) }
            }
        }
    }

    // Physics & particle tick loop
    LaunchedEffect(flyMode, worldVersion) {
        while (true) {
            delay(32L)
            if (!flyMode) {
                velY -= 0.045f
                val groundY = maxTerrainHeight(WORLD_X, WORLD_Z, WORLD_Y, ::getBlock, playerX, playerZ)
                val nextY = playerY + velY
                val footY = nextY - 1.5f
                if (footY <= groundY) {
                    if (survivalMode && velY < -0.52f) {
                        hearts = (hearts - 1).coerceAtLeast(1)
                    }
                    playerY = groundY + 1.5f
                    velY = 0f
                } else {
                    playerY = nextY.coerceAtMost(WORLD_Y + 4f)
                }
            }
            if (particles.isNotEmpty()) {
                for (i in particles.indices.reversed()) {
                    val p = particles[i]
                    val nl = p.life - 0.06f
                    if (nl <= 0f) {
                        particles.removeAt(i)
                    } else {
                        particles[i] = p.copy(
                            pos = p.pos + p.vel,
                            vel = p.vel + Vec3(0f, -0.02f, 0f),
                            life = nl
                        )
                    }
                }
            }
        }
    }

    fun movePlayer(forward: Float, strafe: Float) {
        val step = 0.55f
        val sinY = sin(yaw)
        val cosY = cos(yaw)
        val nx = playerX + (sinY * forward + cosY * strafe) * step
        val nz = playerZ + (cosY * forward - sinY * strafe) * step
        playerX = nx.coerceIn(0.6f, WORLD_X - 0.6f)
        playerZ = nz.coerceIn(0.6f, WORLD_Z - 0.6f)
    }

    fun syncBlock(x: Int, y: Int, z: Int, type: VoxelType) {
        setBlockLocal(x, y, z, type)
        worldVersion++
        if (server != null && onlineRepository != null) {
            scope.launch {
                onlineRepository.setServerBlock(server.id, x, y, z, type.name)
            }
        }
    }

    fun triggerTnt(cx: Int, cy: Int, cz: Int) {
        for (dx in -1..1) {
            for (dy in -1..1) {
                for (dz in -1..1) {
                    val bx = cx + dx
                    val by = cy + dy
                    val bz = cz + dz
                    if (by > 0 && getBlock(bx, by, bz) != VoxelType.AIR) {
                        syncBlock(bx, by, bz, VoxelType.AIR)
                    }
                }
            }
        }
        repeat(18) {
            particles.add(
                Particle3D(
                    pos = Vec3(cx + 0.5f, cy + 0.5f, cz + 0.5f),
                    vel = Vec3(
                        Random.nextFloat() * 0.4f - 0.2f,
                        Random.nextFloat() * 0.35f,
                        Random.nextFloat() * 0.4f - 0.2f
                    ),
                    color = if (it % 2 == 0) Color(0xFFFB923C) else Color(0xFFEF4444),
                    life = 1.0f
                )
            )
        }
    }

    val cam = Camera3D(Vec3(playerX, playerY, playerZ), yaw, pitch)
    val targetHit = pickTargetVoxel(cam, WORLD_X, WORLD_Y, WORLD_Z, ::getBlock)
    val fogColor = if (nightMode) Color(0xFF0F172A) else Color(0xFF7DD3FC)

    Box(modifier = Modifier.fillMaxSize()) {
        // 3D Viewport Canvas (drag anywhere to look around!)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        yaw += dragAmount.x * 0.0065f
                        pitch = (pitch - dragAmount.y * 0.0055f).coerceIn((-PI / 2.2).toFloat(), (PI / 2.2).toFloat())
                    }
                }
        ) {
            // Sky gradient
            val sky = if (nightMode) {
                listOf(Color(0xFF020617), Color(0xFF172554), fogColor)
            } else {
                listOf(Color(0xFF0284C7), Color(0xFF38BDF8), fogColor)
            }
            drawRect(Brush.verticalGradient(sky))

            // Sun / Moon orb
            drawCircle(
                color = if (nightMode) Color(0xFFE2E8F0) else Color(0xFFFEF08A),
                radius = if (nightMode) 24f else 34f,
                center = Offset(size.width * 0.82f, size.height * 0.16f)
            )

            val allFaces = buildVoxelWorldFaces(
                sizeX = WORLD_X,
                sizeY = WORLD_Y,
                sizeZ = WORLD_Z,
                getBlock = ::getBlock,
                cam = cam,
                fogColor = fogColor,
                targetHit = targetHit
            ).toMutableList()

            // Remote multiplayer player avatars
            remotePlayers.forEach { rp ->
                addAvatarFaces(
                    allFaces,
                    Avatar3D(
                        pos = Vec3(rp.x.toFloat(), rp.y.toFloat(), rp.z.toFloat()),
                        yaw = rp.yaw.toFloat(),
                        color = Color(rp.colorHex),
                        label = rp.displayName
                    ),
                    cam,
                    fogColor
                )
            }

            // Particle cubes
            particles.forEach { p ->
                val s = 0.14f
                addBoxFaces(
                    allFaces,
                    p.pos.x - s, p.pos.y - s, p.pos.z - s,
                    p.pos.x + s, p.pos.y + s, p.pos.z + s,
                    p.color, p.color, cam, fogColor, outlineColor = null
                )
            }

            drawVoxelGridFast(this, cam, allFaces)

            // Center crosshair
            val cx = size.width * 0.5f
            val cy = size.height * 0.5f
            drawLine(Color.White.copy(alpha = 0.85f), Offset(cx - 10f, cy), Offset(cx + 10f, cy), strokeWidth = 2.5f)
            drawLine(Color.White.copy(alpha = 0.85f), Offset(cx, cy - 10f), Offset(cx, cy + 10f), strokeWidth = 2.5f)
        }

        // Top HUD bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    onClick = onExit,
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.58f)
                ) {
                    Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Menu", tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(title, color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
                if (survivalMode) {
                    Surface(shape = RoundedCornerShape(8.dp), color = Color.Black.copy(alpha = 0.55f)) {
                        Text(
                            text = "HP ${hearts}/10",
                            color = CrimsonAlert,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
                if (server != null) {
                    Surface(shape = RoundedCornerShape(8.dp), color = Color.Black.copy(alpha = 0.55f)) {
                        Text(
                            text = "${remotePlayers.size + 1} online",
                            color = IndiviaEmerald,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                DriverBadgePill(text = "${vm.framePacing.targetFps}Hz", accentColor = ElectricCyan)
                Surface(
                    onClick = { flyMode = !flyMode },
                    shape = RoundedCornerShape(8.dp),
                    color = if (flyMode) ElectricCyan.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.55f)
                ) {
                    Icon(Icons.Rounded.Flight, contentDescription = "Toggle fly", tint = Color.White, modifier = Modifier.padding(6.dp).size(18.dp))
                }
                Surface(
                    onClick = { nightMode = !nightMode },
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.55f)
                ) {
                    Icon(Icons.Rounded.Brightness4, contentDescription = "Day or night", tint = if (nightMode) ElectricCyan else AmberBoost, modifier = Modifier.padding(6.dp).size(18.dp))
                }
                if (server == null) {
                    Surface(
                        onClick = {
                            world.clear()
                            world.addAll(generateBlockCraftTerrain(WORLD_X, WORLD_Y, WORLD_Z, Random.nextLong(1, 9999)))
                            worldVersion++
                        },
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black.copy(alpha = 0.55f)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "New world", tint = Color.White, modifier = Modifier.padding(6.dp).size(18.dp))
                    }
                } else {
                    Surface(
                        onClick = { showChat = !showChat },
                        shape = RoundedCornerShape(8.dp),
                        color = if (showChat) ElectricCyan.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.55f)
                    ) {
                        Icon(Icons.Rounded.Chat, contentDescription = "Chat", tint = Color.White, modifier = Modifier.padding(6.dp).size(18.dp))
                    }
                }
            }
        }

        // Optional server chat drawer
        if (showChat && server != null && onlineRepository != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF070C17).copy(alpha = 0.88f),
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 50.dp, end = 8.dp)
                    .width(240.dp)
            ) {
                Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LazyColumn(modifier = Modifier.height(100.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        items(chatMessages.takeLast(12), key = { it.id }) { m ->
                            Text(
                                text = "${m.senderName}: ${m.text}",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = chatDraft,
                            onValueChange = { chatDraft = it.take(160) },
                            placeholder = { Text("Say hi...", color = Color(0xFF64748B)) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.labelSmall.copy(color = Color.White),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = {
                            val msg = chatDraft
                            chatDraft = ""
                            scope.launch { onlineRepository.sendServerMessage(server.id, displayName, msg) }
                        }) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = ElectricCyan)
                        }
                    }
                }
            }
        }

        // Left Movement D-pad
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 10.dp, bottom = 58.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                onClick = { movePlayer(1f, 0f) },
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.55f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) { Text("W", color = Color.White, fontWeight = FontWeight.Bold) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(
                    onClick = { movePlayer(0f, -1f) },
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.55f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) { Text("A", color = Color.White, fontWeight = FontWeight.Bold) }
                }
                Surface(
                    onClick = { movePlayer(-1f, 0f) },
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.55f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) { Text("S", color = Color.White, fontWeight = FontWeight.Bold) }
                }
                Surface(
                    onClick = { movePlayer(0f, 1f) },
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.55f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) { Text("D", color = Color.White, fontWeight = FontWeight.Bold) }
                }
            }
        }

        // Right Action Buttons (Jump / Break / Place / TNT)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 10.dp, bottom = 58.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.End
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    onClick = {
                        targetHit?.let { hit ->
                            val existing = getBlock(hit.x, hit.y, hit.z)
                            if (existing == VoxelType.TNT) {
                                triggerTnt(hit.x, hit.y, hit.z)
                            } else {
                                syncBlock(hit.x, hit.y, hit.z, VoxelType.AIR)
                                particles.add(
                                    Particle3D(
                                        Vec3(hit.x + 0.5f, hit.y + 0.5f, hit.z + 0.5f),
                                        Vec3(0f, 0.14f, 0f),
                                        existing.topColor,
                                        0.7f
                                    )
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = CrimsonAlert.copy(alpha = 0.85f)
                ) {
                    Text("Break", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp))
                }
                Surface(
                    onClick = {
                        targetHit?.let { hit ->
                            val nx = hit.x + hit.normalX
                            val ny = hit.y + hit.normalY
                            val nz = hit.z + hit.normalZ
                            if (nx in 0 until WORLD_X && ny in 0 until WORLD_Y && nz in 0 until WORLD_Z) {
                                syncBlock(nx, ny, nz, selectedBlock)
                            }
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = ElectricCyan
                ) {
                    Text("Place", color = Color(0xFF03141E), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (flyMode) {
                    Surface(
                        onClick = { playerY = (playerY - 0.8f).coerceAtLeast(2.2f) },
                        shape = RoundedCornerShape(10.dp),
                        color = Color.Black.copy(alpha = 0.6f)
                    ) {
                        Text("Down", color = Color.White, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp))
                    }
                }
                Surface(
                    onClick = {
                        if (flyMode) {
                            playerY = (playerY + 0.8f).coerceAtMost(WORLD_Y + 4f)
                        } else if (velY == 0f) {
                            velY = 0.36f
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = IndiviaEmerald
                ) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.ArrowUpward, contentDescription = "Jump", tint = Color(0xFF031A11), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(if (flyMode) "Up" else "Jump", color = Color(0xFF031A11), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // Bottom Hotbar
        LazyRow(
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.65f))
        ) {
            items(HotbarBlocks) { block ->
                val active = block == selectedBlock
                Surface(
                    onClick = { selectedBlock = block },
                    shape = RoundedCornerShape(8.dp),
                    color = if (active) ElectricCyan.copy(alpha = 0.3f) else ElevatedSurface,
                    border = BorderStroke(if (active) 2.dp else 1.dp, if (active) Color.White else SubtleBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(12.dp).background(block.topColor, RoundedCornerShape(3.dp)))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(block.label, color = Color.White, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
