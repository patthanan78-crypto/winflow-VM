package com.example.online

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface OnlineUiState<out T> {
    data object Loading : OnlineUiState<Nothing>
    data class Success<T>(val data: T) : OnlineUiState<T>
    data class Error(val message: String) : OnlineUiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class McServer(
    @DocumentId val id: String = "",
    val joinCode: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val name: String = "",
    val mode: String = "CREATIVE",
    val seed: Long = 1337L,
    val maxPlayers: Long = 10L,
    val publicServer: Boolean = true,
    val motd: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class McBlockDelta(
    @DocumentId val id: String = "",
    val x: Long = 0L,
    val y: Long = 0L,
    val z: Long = 0L,
    val blockId: String = "AIR",
    val publicServer: Boolean = true,
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class McOnlinePlayer(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Player",
    val x: Double = 0.0,
    val y: Double = 0.0,
    val z: Double = 0.0,
    val yaw: Double = 0.0,
    val colorHex: Long = 0xFF22D3EE,
    val publicServer: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OnlineChatMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "Player",
    val text: String = "",
    val publicServer: Boolean = true,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
)

enum class RobligPartType(val label: String, val defaultColorHex: Long) {
    PLATFORM("Platform", 0xFF38BDF8),
    JUMP_PAD("Jump Pad", 0xFF4ADE80),
    LAVA("Lava Brick", 0xFFEF4444),
    CHECKPOINT("Checkpoint", 0xFFFACC15),
    GOAL("Goal Pad", 0xFF10B981),
    COIN("Gold Coin", 0xFFFBBF24),
    WALL("Wall Block", 0xFF94A3B8)
}

enum class RobligSkyTheme(val label: String, val topHex: Long, val bottomHex: Long) {
    DAY("Sunny Day", 0xFF0EA5E9, 0xFFBAE6FD),
    CYBER("Cyber Night", 0xFF070B19, 0xFF1E1B4B),
    SUNSET("Sunset", 0xFF7C2D12, 0xFFFB923C),
    VOID("Deep Void", 0xFF020617, 0xFF0F172A)
}

data class RobligPart(
    val type: RobligPartType = RobligPartType.PLATFORM,
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f,
    val w: Float = 3f,
    val h: Float = 0.6f,
    val d: Float = 3f,
    val colorHex: Long = type.defaultColorHex
) {
    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "type" to type.name,
        "x" to x.toDouble(),
        "y" to y.toDouble(),
        "z" to z.toDouble(),
        "w" to w.toDouble(),
        "h" to h.toDouble(),
        "d" to d.toDouble(),
        "colorHex" to colorHex
    )

    companion object {
        fun fromMap(map: Map<*, *>): RobligPart {
            val rawType = map["type"] as? String ?: RobligPartType.PLATFORM.name
            val resolvedType = RobligPartType.entries.firstOrNull { it.name == rawType }
                ?: RobligPartType.PLATFORM
            return RobligPart(
                type = resolvedType,
                x = (map["x"] as? Number)?.toFloat() ?: 0f,
                y = (map["y"] as? Number)?.toFloat() ?: 0f,
                z = (map["z"] as? Number)?.toFloat() ?: 0f,
                w = (map["w"] as? Number)?.toFloat() ?: 3f,
                h = (map["h"] as? Number)?.toFloat() ?: 0.6f,
                d = (map["d"] as? Number)?.toFloat() ?: 3f,
                colorHex = (map["colorHex"] as? Number)?.toLong() ?: resolvedType.defaultColorHex
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class RobligGame(
    @DocumentId val id: String = "",
    val creatorId: String = "",
    val creatorName: String = "Builder",
    val title: String = "Untitled Obby",
    val description: String = "",
    val skyTheme: String = RobligSkyTheme.CYBER.name,
    val published: Boolean = true,
    val parts: List<Map<String, Any>> = emptyList(),
    val playCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedParts(): List<RobligPart> = parts.map { RobligPart.fromMap(it) }
    fun parsedSkyTheme(): RobligSkyTheme =
        RobligSkyTheme.entries.firstOrNull { it.name == skyTheme } ?: RobligSkyTheme.CYBER
}

@Keep
@IgnoreExtraProperties
data class RobligOnlinePlayer(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "BloxPlayer",
    val x: Double = 0.0,
    val y: Double = 0.0,
    val z: Double = 0.0,
    val yaw: Double = 0.0,
    val colorHex: Long = 0xFFFBBF24,
    val score: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

object BuiltInRobligExperiences {
    val neonTower = RobligGame(
        id = "builtin_neon_tower",
        creatorId = "system",
        creatorName = "Roblig Official",
        title = "Neon Tower Obby",
        description = "Climb the glowing 3D cyber platforms with jump pads and spinning coins!",
        skyTheme = RobligSkyTheme.CYBER.name,
        published = true,
        parts = listOf(
            RobligPart(RobligPartType.PLATFORM, 0f, 0f, 0f, 5f, 0.8f, 5f, 0xFF334155),
            RobligPart(RobligPartType.PLATFORM, 0f, 0.8f, 5f, 3.2f, 0.6f, 3.2f, 0xFF38BDF8),
            RobligPart(RobligPartType.COIN, 0f, 2.2f, 5f, 0.9f, 0.9f, 0.9f, 0xFFFBBF24),
            RobligPart(RobligPartType.JUMP_PAD, 0f, 1.5f, 9.5f, 2.8f, 0.5f, 2.8f, 0xFF4ADE80),
            RobligPart(RobligPartType.PLATFORM, 0f, 4.2f, 14.5f, 4f, 0.6f, 4f, 0xFF818CF8),
            RobligPart(RobligPartType.CHECKPOINT, 0f, 4.6f, 14.5f, 2.0f, 0.3f, 2.0f, 0xFFFACC15),
            RobligPart(RobligPartType.LAVA, 0f, 4.6f, 19f, 5f, 0.4f, 2f, 0xFFEF4444),
            RobligPart(RobligPartType.PLATFORM, 4f, 5.2f, 22f, 3f, 0.6f, 3f, 0xFF22D3EE),
            RobligPart(RobligPartType.COIN, 4f, 6.6f, 22f, 0.9f, 0.9f, 0.9f, 0xFFFBBF24),
            RobligPart(RobligPartType.GOAL, 0f, 6.0f, 27f, 4.5f, 0.8f, 4.5f, 0xFF10B981)
        ).map { it.toFirestoreMap() }
    )

    val lavaArena = RobligGame(
        id = "builtin_lava_arena",
        creatorId = "system",
        creatorName = "Roblig Official",
        title = "Lava Jump Arena",
        description = "Dodge hot bricks and race friends across sunset stepping stones.",
        skyTheme = RobligSkyTheme.SUNSET.name,
        published = true,
        parts = listOf(
            RobligPart(RobligPartType.PLATFORM, 0f, 0f, 0f, 6f, 0.8f, 6f, 0xFF475569),
            RobligPart(RobligPartType.PLATFORM, -3f, 0.5f, 6f, 2.6f, 0.6f, 2.6f, 0xFFF97316),
            RobligPart(RobligPartType.LAVA, 0f, 0.2f, 6f, 2.6f, 0.5f, 2.6f, 0xFFEF4444),
            RobligPart(RobligPartType.PLATFORM, 3f, 0.8f, 9f, 2.8f, 0.6f, 2.8f, 0xFFFB923C),
            RobligPart(RobligPartType.COIN, 3f, 2.2f, 9f, 0.9f, 0.9f, 0.9f, 0xFFFBBF24),
            RobligPart(RobligPartType.JUMP_PAD, 0f, 1.0f, 13f, 2.8f, 0.5f, 2.8f, 0xFF4ADE80),
            RobligPart(RobligPartType.GOAL, 0f, 3.8f, 19f, 5f, 0.8f, 5f, 0xFF10B981)
        ).map { it.toFirestoreMap() }
    )

    val skyRun = RobligGame(
        id = "builtin_sky_run",
        creatorId = "system",
        creatorName = "Roblig Official",
        title = "Sky Island Speedrun",
        description = "Bright daytime parkour high above the clouds.",
        skyTheme = RobligSkyTheme.DAY.name,
        published = true,
        parts = listOf(
            RobligPart(RobligPartType.PLATFORM, 0f, 0f, 0f, 5f, 0.8f, 5f, 0xFF4ADE80),
            RobligPart(RobligPartType.PLATFORM, 2.5f, 1.2f, 5.5f, 3f, 0.6f, 3f, 0xFF38BDF8),
            RobligPart(RobligPartType.WALL, 2.5f, 2.8f, 6.2f, 1.5f, 2.4f, 0.6f, 0xFFE2E8F0),
            RobligPart(RobligPartType.PLATFORM, -2.5f, 2.2f, 10.5f, 3.2f, 0.6f, 3.2f, 0xFF38BDF8),
            RobligPart(RobligPartType.COIN, -2.5f, 3.5f, 10.5f, 0.9f, 0.9f, 0.9f, 0xFFFBBF24),
            RobligPart(RobligPartType.JUMP_PAD, 0f, 2.5f, 15.0f, 2.8f, 0.5f, 2.8f, 0xFF4ADE80),
            RobligPart(RobligPartType.GOAL, 0f, 5.5f, 21.0f, 4.5f, 0.8f, 4.5f, 0xFF10B981)
        ).map { it.toFirestoreMap() }
    )

    val all: List<RobligGame> = listOf(neonTower, lavaArena, skyRun)
}
