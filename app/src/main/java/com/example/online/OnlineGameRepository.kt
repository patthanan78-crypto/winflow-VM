package com.example.online

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private const val JOIN_CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

fun generateJoinCode(): String =
    (1..6).map { JOIN_CODE_CHARS.random() }.joinToString("")

class OnlineGameRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before using online features.")

    private fun <T> Flow<T>.logStreamErrors(path: String, op: OperationType, uid: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    // ------------------------------------------------------------------
    // BlockCraft Multiplayer Servers
    // ------------------------------------------------------------------
    fun observePublicServers(): Flow<List<McServer>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("mc_servers")
                .whereEqualTo("publicServer", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(McServer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .logStreamErrors("mc_servers", OperationType.LIST, uid)
        )
    }

    suspend fun createServer(
        name: String,
        mode: String,
        seed: Long,
        maxPlayers: Long,
        motd: String,
        ownerName: String,
        requestedJoinCode: String? = null
    ): Result<McServer> {
        val cleanName = name.trim().take(40).ifBlank { "BlockCraft World" }
        val validName = if (cleanName.length < 2) "$cleanName World" else cleanName
        val validMode = if (mode.uppercase() == "SURVIVAL") "SURVIVAL" else "CREATIVE"
        val validMax = maxPlayers.coerceIn(2L, 20L)
        val validMotd = motd.trim().take(120)
        val validOwner = ownerName.trim().take(40).ifBlank { "Player" }
        val validCode = requestedJoinCode
            ?.uppercase()
            ?.filter { it in 'A'..'Z' || it in '0'..'9' }
            ?.take(8)
            ?.takeIf { it.length >= 4 }
            ?: generateJoinCode()

        var path = "mc_servers"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("mc_servers").document()
            path = docRef.path
            val payload = mapOf(
                "joinCode" to validCode,
                "ownerId" to uid,
                "ownerName" to validOwner,
                "name" to validName,
                "mode" to validMode,
                "seed" to seed,
                "maxPlayers" to validMax,
                "publicServer" to true,
                "motd" to validMotd,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(
                McServer(
                    id = docRef.id,
                    joinCode = validCode,
                    ownerId = uid,
                    ownerName = validOwner,
                    name = validName,
                    mode = validMode,
                    seed = seed,
                    maxPlayers = validMax,
                    publicServer = true,
                    motd = validMotd
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun findServerByJoinCode(code: String): Result<McServer?> {
        val cleanCode = code.trim().uppercase().filter { it in 'A'..'Z' || it in '0'..'9' }
        if (cleanCode.length < 4) return Result.success(null)
        return try {
            requireUserId()
            val snap = db.collection("mc_servers")
                .whereEqualTo("publicServer", true)
                .whereEqualTo("joinCode", cleanCode)
                .get()
                .await()
            val server = snap.toObjects(
                McServer::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ).firstOrNull()
            Result.success(server)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "mc_servers")
            Result.failure(e)
        }
    }

    suspend fun deleteServer(serverId: String): Result<Unit> {
        val path = "mc_servers/$serverId"
        return try {
            requireUserId()
            require(serverId.isNotBlank())
            db.collection("mc_servers").document(serverId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeServerBlocks(serverId: String): Flow<List<McBlockDelta>> = flow {
        val uid = requireUserId()
        val path = "mc_servers/$serverId/blocks"
        emitAll(
            db.collection("mc_servers").document(serverId).collection("blocks")
                .whereEqualTo("publicServer", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(McBlockDelta::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logStreamErrors(path, OperationType.LIST, uid)
        )
    }

    suspend fun setServerBlock(
        serverId: String,
        x: Int,
        y: Int,
        z: Int,
        blockId: String
    ): Result<Unit> {
        if (x !in -16..32 || y !in 0..24 || z !in -16..32) {
            return Result.failure(IllegalArgumentException("Block coordinates out of bounds"))
        }
        val key = "${x}_${y}_${z}"
        val path = "mc_servers/$serverId/blocks/$key"
        return try {
            val uid = requireUserId()
            val ref = db.collection("mc_servers").document(serverId).collection("blocks").document(key)
            val payload = mapOf(
                "x" to x.toLong(),
                "y" to y.toLong(),
                "z" to z.toLong(),
                "blockId" to blockId.take(24),
                "publicServer" to true,
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeServerPlayers(serverId: String): Flow<List<McOnlinePlayer>> = flow {
        val uid = requireUserId()
        val path = "mc_servers/$serverId/players"
        emitAll(
            db.collection("mc_servers").document(serverId).collection("players")
                .whereEqualTo("publicServer", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(McOnlinePlayer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logStreamErrors(path, OperationType.LIST, uid)
        )
    }

    suspend fun updateMcPlayer(
        serverId: String,
        displayName: String,
        x: Float,
        y: Float,
        z: Float,
        yaw: Float,
        colorHex: Long
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "mc_servers/$serverId/players/$uid"
        return try {
            val ref = db.collection("mc_servers").document(serverId).collection("players").document(uid)
            ref.set(
                mapOf(
                    "userId" to uid,
                    "displayName" to displayName.trim().take(32).ifBlank { "Player" },
                    "x" to x.toDouble().coerceIn(-63.0, 63.0),
                    "y" to y.toDouble().coerceIn(-15.0, 63.0),
                    "z" to z.toDouble().coerceIn(-63.0, 63.0),
                    "yaw" to yaw.toDouble(),
                    "colorHex" to colorHex,
                    "publicServer" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun removeMcPlayer(serverId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.success(Unit)
        val path = "mc_servers/$serverId/players/$uid"
        return try {
            db.collection("mc_servers").document(serverId).collection("players").document(uid).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeServerMessages(serverId: String): Flow<List<OnlineChatMessage>> = flow {
        val uid = requireUserId()
        val path = "mc_servers/$serverId/messages"
        emitAll(
            db.collection("mc_servers").document(serverId).collection("messages")
                .whereEqualTo("publicServer", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(OnlineChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .logStreamErrors(path, OperationType.LIST, uid)
        )
    }

    suspend fun sendServerMessage(serverId: String, senderName: String, text: String): Result<Unit> {
        val clean = text.trim().take(160)
        if (clean.isEmpty()) return Result.success(Unit)
        val path = "mc_servers/$serverId/messages"
        return try {
            val uid = requireUserId()
            db.collection("mc_servers").document(serverId).collection("messages").document()
                .set(
                    mapOf(
                        "senderId" to uid,
                        "senderName" to senderName.trim().take(32).ifBlank { "Player" },
                        "text" to clean,
                        "publicServer" to true,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // ------------------------------------------------------------------
    // Roblig Studio & Obby Blox Online
    // ------------------------------------------------------------------
    fun observePublishedRobligGames(): Flow<List<RobligGame>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("roblig_games")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(RobligGame::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .logStreamErrors("roblig_games", OperationType.LIST, uid)
        )
    }

    fun observeMyRobligGames(): Flow<List<RobligGame>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("roblig_games")
                .whereEqualTo("creatorId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(RobligGame::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .logStreamErrors("roblig_games", OperationType.LIST, uid)
        )
    }

    suspend fun publishRobligGame(
        existingGameId: String?,
        title: String,
        description: String,
        skyTheme: RobligSkyTheme,
        parts: List<RobligPart>,
        creatorName: String
    ): Result<RobligGame> {
        val cleanTitle = title.trim().take(40).ifBlank { "My Obby" }
        val validTitle = if (cleanTitle.length < 2) "$cleanTitle Game" else cleanTitle
        val validDesc = description.trim().take(180)
        val validCreator = creatorName.trim().take(40).ifBlank { "Builder" }
        val serializedParts = parts.take(60).map { it.toFirestoreMap() }
        var path = "roblig_games"
        return try {
            val uid = requireUserId()
            val docRef = if (!existingGameId.isNullOrBlank() && !existingGameId.startsWith("builtin_")) {
                db.collection("roblig_games").document(existingGameId)
            } else {
                db.collection("roblig_games").document()
            }
            path = docRef.path
            if (!existingGameId.isNullOrBlank() && !existingGameId.startsWith("builtin_")) {
                docRef.update(
                    mapOf(
                        "title" to validTitle,
                        "description" to validDesc,
                        "skyTheme" to skyTheme.name,
                        "published" to true,
                        "parts" to serializedParts,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "creatorId" to uid,
                        "creatorName" to validCreator,
                        "title" to validTitle,
                        "description" to validDesc,
                        "skyTheme" to skyTheme.name,
                        "published" to true,
                        "parts" to serializedParts,
                        "playCount" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(
                RobligGame(
                    id = docRef.id,
                    creatorId = uid,
                    creatorName = validCreator,
                    title = validTitle,
                    description = validDesc,
                    skyTheme = skyTheme.name,
                    published = true,
                    parts = serializedParts
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteRobligGame(gameId: String): Result<Unit> {
        val path = "roblig_games/$gameId"
        return try {
            requireUserId()
            db.collection("roblig_games").document(gameId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun incrementRobligPlayCount(gameId: String): Result<Unit> {
        if (gameId.startsWith("builtin_")) return Result.success(Unit)
        val path = "roblig_games/$gameId"
        return try {
            requireUserId()
            db.collection("roblig_games").document(gameId)
                .update(
                    mapOf(
                        "playCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeRobligPlayers(gameId: String): Flow<List<RobligOnlinePlayer>> = flow {
        val uid = requireUserId()
        val path = "roblig_games/$gameId/players"
        emitAll(
            db.collection("roblig_games").document(gameId).collection("players")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(RobligOnlinePlayer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logStreamErrors(path, OperationType.LIST, uid)
        )
    }

    suspend fun updateRobligPlayer(
        gameId: String,
        displayName: String,
        x: Float,
        y: Float,
        z: Float,
        yaw: Float,
        colorHex: Long,
        score: Long
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "roblig_games/$gameId/players/$uid"
        return try {
            db.collection("roblig_games").document(gameId).collection("players").document(uid)
                .set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to displayName.trim().take(32).ifBlank { "BloxPlayer" },
                        "x" to x.toDouble().coerceIn(-127.0, 127.0),
                        "y" to y.toDouble().coerceIn(-63.0, 127.0),
                        "z" to z.toDouble().coerceIn(-127.0, 127.0),
                        "yaw" to yaw.toDouble(),
                        "colorHex" to colorHex,
                        "score" to score.coerceIn(0L, 1_000_000L),
                        "active" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun removeRobligPlayer(gameId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.success(Unit)
        val path = "roblig_games/$gameId/players/$uid"
        return try {
            db.collection("roblig_games").document(gameId).collection("players").document(uid).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeRobligMessages(gameId: String): Flow<List<OnlineChatMessage>> = flow {
        val uid = requireUserId()
        val path = "roblig_games/$gameId/messages"
        emitAll(
            db.collection("roblig_games").document(gameId).collection("messages")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(OnlineChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .logStreamErrors(path, OperationType.LIST, uid)
        )
    }

    suspend fun sendRobligMessage(gameId: String, senderName: String, text: String): Result<Unit> {
        val clean = text.trim().take(160)
        if (clean.isEmpty()) return Result.success(Unit)
        val path = "roblig_games/$gameId/messages"
        return try {
            val uid = requireUserId()
            db.collection("roblig_games").document(gameId).collection("messages").document()
                .set(
                    mapOf(
                        "senderId" to uid,
                        "senderName" to senderName.trim().take(32).ifBlank { "BloxPlayer" },
                        "text" to clean,
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}
