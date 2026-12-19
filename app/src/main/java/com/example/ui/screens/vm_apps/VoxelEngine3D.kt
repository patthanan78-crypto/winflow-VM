package com.example.ui.screens.vm_apps

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

data class Vec3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(o: Vec3) = Vec3(x + o.x, y + o.y, z + o.z)
    operator fun minus(o: Vec3) = Vec3(x - o.x, y - o.y, z - o.z)
    operator fun times(s: Float) = Vec3(x * s, y * s, z * s)
}

data class Camera3D(
    val pos: Vec3,
    val yaw: Float,   // radians, 0 = looking +Z
    val pitch: Float, // radians, + = looking up
    val fovScale: Float = 1.05f
)

data class Face3D(
    val p0: Vec3,
    val p1: Vec3,
    val p2: Vec3,
    val p3: Vec3,
    val color: Color,
    val depth: Float,
    val outline: Color? = null,
    val isHighlighted: Boolean = false
)

data class Avatar3D(
    val pos: Vec3, // feet center position
    val yaw: Float,
    val color: Color,
    val label: String
)

enum class VoxelType(
    val label: String,
    val topColor: Color,
    val sideColor: Color,
    val transparent: Boolean = false,
    val solid: Boolean = true
) {
    AIR("Air", Color.Transparent, Color.Transparent, transparent = true, solid = false),
    GRASS("Grass", Color(0xFF4ADE80), Color(0xFF78350F)),
    DIRT("Dirt", Color(0xFF92400E), Color(0xFF78350F)),
    STONE("Stone", Color(0xFF94A3B8), Color(0xFF64748B)),
    WOOD("Oak Log", Color(0xFFB45309), Color(0xFF7C2D12)),
    PLANKS("Planks", Color(0xFFD97706), Color(0xFFB45309)),
    LEAVES("Leaves", Color(0xFF22C55E), Color(0xFF15803D), transparent = true),
    DIAMOND("Diamond", Color(0xFF38BDF8), Color(0xFF0284C7)),
    GLOW("Glowstone", Color(0xFFFDE047), Color(0xFFF59E0B)),
    BRICK("Brick", Color(0xFFDC2626), Color(0xFF991B1B)),
    SAND("Sand", Color(0xFFFDE68A), Color(0xFFD4A373)),
    GLASS("Glass", Color(0x88BAE6FD), Color(0x667DD3FC), transparent = true),
    WATER("Water", Color(0x990EA5E9), Color(0x880284C7), transparent = true, solid = false),
    TNT("TNT", Color(0xFFEF4444), Color(0xFFDC2626))
}

data class Particle3D(
    val pos: Vec3,
    val vel: Vec3,
    val color: Color,
    val life: Float
)

data class RaycastHit(
    val x: Int,
    val y: Int,
    val z: Int,
    val normalX: Int,
    val normalY: Int,
    val normalZ: Int
)

fun shadeColor(base: Color, factor: Float, fogColor: Color, fogFactor: Float): Color {
    val lit = Color(
        red = (base.red * factor).coerceIn(0f, 1f),
        green = (base.green * factor).coerceIn(0f, 1f),
        blue = (base.blue * factor).coerceIn(0f, 1f),
        alpha = base.alpha
    )
    return lerp(lit, fogColor, fogFactor.coerceIn(0f, 0.72f))
}

fun cameraForward(yaw: Float, pitch: Float): Vec3 {
    val cosP = cos(pitch)
    return Vec3(
        x = sin(yaw) * cosP,
        y = sin(pitch),
        z = cos(yaw) * cosP
    )
}

fun worldToCamera(p: Vec3, cam: Camera3D): Vec3 {
    val dx = p.x - cam.pos.x
    val dy = p.y - cam.pos.y
    val dz = p.z - cam.pos.z
    val cosY = cos(-cam.yaw)
    val sinY = sin(-cam.yaw)
    val rx = dx * cosY - dz * sinY
    val rz = dx * sinY + dz * cosY
    val cosP = cos(cam.pitch)
    val sinP = sin(cam.pitch)
    val ry = dy * cosP - rz * sinP
    val fz = dy * sinP + rz * cosP
    return Vec3(rx, ry, fz)
}

private const val NEAR_PLANE = 0.22f

private fun clipPolygonNear(pts: List<Vec3>): List<Vec3> {
    if (pts.isEmpty()) return emptyList()
    val out = ArrayList<Vec3>(pts.size + 1)
    for (i in pts.indices) {
        val a = pts[i]
        val b = pts[(i + 1) % pts.size]
        val aIn = a.z >= NEAR_PLANE
        val bIn = b.z >= NEAR_PLANE
        if (aIn && bIn) {
            out.add(b)
        } else if (aIn && !bIn) {
            val t = (NEAR_PLANE - a.z) / (b.z - a.z)
            out.add(Vec3(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t, NEAR_PLANE))
        } else if (!aIn && bIn) {
            val t = (NEAR_PLANE - a.z) / (b.z - a.z)
            out.add(Vec3(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t, NEAR_PLANE))
            out.add(b)
        }
    }
    return out
}

fun projectCameraPoint(p: Vec3, width: Float, height: Float, fovScale: Float): Offset {
    val scale = (minOf(width, height) * fovScale) / p.z.coerceAtLeast(NEAR_PLANE)
    return Offset(
        x = width * 0.5f + p.x * scale,
        y = height * 0.5f - p.y * scale
    )
}

fun projectWorldPoint(world: Vec3, cam: Camera3D, width: Float, height: Float): Offset? {
    val c = worldToCamera(world, cam)
    if (c.z < NEAR_PLANE) return null
    return projectCameraPoint(c, width, height, cam.fovScale)
}

fun DrawScope.renderFaces3D(faces: List<Face3D>, cam: Camera3D) {
    val w = size.width
    val h = size.height
    val path = Path()
    for (face in faces) {
        val c0 = worldToCamera(face.p0, cam)
        val c1 = worldToCamera(face.p1, cam)
        val c2 = worldToCamera(face.p2, cam)
        val c3 = worldToCamera(face.p3, cam)
        if (c0.z < NEAR_PLANE && c1.z < NEAR_PLANE && c2.z < NEAR_PLANE && c3.z < NEAR_PLANE) continue
        val clipped = clipPolygonNear(listOf(c0, c1, c2, c3))
        if (clipped.size < 3) continue
        path.reset()
        val first = projectCameraPoint(clipped[0], w, h, cam.fovScale)
        path.moveTo(first.x, first.y)
        for (i in 1 until clipped.size) {
            val pt = projectCameraPoint(clipped[i], w, h, cam.fovScale)
            path.lineTo(pt.x, pt.y)
        }
        path.close()
        drawPath(path = path, color = face.color)
        if (face.isHighlighted) {
            drawPath(path = path, color = Color.White, style = Stroke(width = 3f))
        } else if (face.outline != null) {
            drawPath(path = path, color = face.outline, style = Stroke(width = 1f))
        }
    }
}

fun addBoxFaces(
    out: MutableList<Face3D>,
    minX: Float, minY: Float, minZ: Float,
    maxX: Float, maxY: Float, maxZ: Float,
    topColor: Color,
    sideColor: Color,
    cam: Camera3D,
    fogColor: Color,
    maxFogDist: Float = 36f,
    outlineColor: Color? = Color.Black.copy(alpha = 0.14f),
    highlighted: Boolean = false
) {
    val cx = (minX + maxX) * 0.5f
    val cy = (minY + maxY) * 0.5f
    val cz = (minZ + maxZ) * 0.5f
    val distSq = (cx - cam.pos.x) * (cx - cam.pos.x) +
        (cy - cam.pos.y) * (cy - cam.pos.y) +
        (cz - cam.pos.z) * (cz - cam.pos.z)
    val fog = (distSq / (maxFogDist * maxFogDist)).coerceIn(0f, 1f)

    // Back-face cull each of the 6 faces against camera position
    if (cam.pos.y >= maxY) {
        out.add(
            Face3D(
                Vec3(minX, maxY, minZ), Vec3(maxX, maxY, minZ),
                Vec3(maxX, maxY, maxZ), Vec3(minX, maxY, maxZ),
                shadeColor(topColor, 1.0f, fogColor, fog), distSq, outlineColor, highlighted
            )
        )
    }
    if (cam.pos.y <= minY) {
        out.add(
            Face3D(
                Vec3(minX, minY, maxZ), Vec3(maxX, minY, maxZ),
                Vec3(maxX, minY, minZ), Vec3(minX, minY, minZ),
                shadeColor(sideColor, 0.58f, fogColor, fog), distSq, outlineColor, highlighted
            )
        )
    }
    if (cam.pos.z <= minZ) {
        out.add(
            Face3D(
                Vec3(minX, minY, minZ), Vec3(maxX, minY, minZ),
                Vec3(maxX, maxY, minZ), Vec3(minX, maxY, minZ),
                shadeColor(sideColor, 0.85f, fogColor, fog), distSq, outlineColor, highlighted
            )
        )
    }
    if (cam.pos.z >= maxZ) {
        out.add(
            Face3D(
                Vec3(maxX, minY, maxZ), Vec3(minX, minY, maxZ),
                Vec3(minX, maxY, maxZ), Vec3(maxX, maxY, maxZ),
                shadeColor(sideColor, 0.78f, fogColor, fog), distSq, outlineColor, highlighted
            )
        )
    }
    if (cam.pos.x <= minX) {
        out.add(
            Face3D(
                Vec3(minX, minY, maxZ), Vec3(minX, minY, minZ),
                Vec3(minX, maxY, minZ), Vec3(minX, maxY, maxZ),
                shadeColor(sideColor, 0.72f, fogColor, fog), distSq, outlineColor, highlighted
            )
        )
    }
    if (cam.pos.x >= maxX) {
        out.add(
            Face3D(
                Vec3(maxX, minY, minZ), Vec3(maxX, minY, maxZ),
                Vec3(maxX, maxY, maxZ), Vec3(maxX, maxY, minZ),
                shadeColor(sideColor, 0.92f, fogColor, fog), distSq, outlineColor, highlighted
            )
        )
    }
}

fun addAvatarFaces(out: MutableList<Face3D>, avatar: Avatar3D, cam: Camera3D, fogColor: Color) {
    val px = avatar.pos.x
    val py = avatar.pos.y
    val pz = avatar.pos.z
    // Legs
    addBoxFaces(out, px - 0.24f, py, pz - 0.14f, px - 0.02f, py + 0.65f, pz + 0.14f, Color(0xFF1E3A8A), Color(0xFF1D4ED8), cam, fogColor, outlineColor = null)
    addBoxFaces(out, px + 0.02f, py, pz - 0.14f, px + 0.24f, py + 0.65f, pz + 0.14f, Color(0xFF1E3A8A), Color(0xFF1D4ED8), cam, fogColor, outlineColor = null)
    // Torso
    addBoxFaces(out, px - 0.28f, py + 0.65f, pz - 0.18f, px + 0.28f, py + 1.32f, pz + 0.18f, avatar.color, avatar.color, cam, fogColor)
    // Arms
    addBoxFaces(out, px - 0.44f, py + 0.70f, pz - 0.14f, px - 0.28f, py + 1.30f, pz + 0.14f, Color(0xFFFDE68A), Color(0xFFF59E0B), cam, fogColor, outlineColor = null)
    addBoxFaces(out, px + 0.28f, py + 0.70f, pz - 0.14f, px + 0.44f, py + 1.30f, pz + 0.14f, Color(0xFFFDE68A), Color(0xFFF59E0B), cam, fogColor, outlineColor = null)
    // Head
    addBoxFaces(out, px - 0.24f, py + 1.32f, pz - 0.24f, px + 0.24f, py + 1.80f, pz + 0.24f, Color(0xFFFEF08A), Color(0xFFFDE047), cam, fogColor)
}

fun buildVoxelWorldFaces(
    sizeX: Int,
    sizeY: Int,
    sizeZ: Int,
    getBlock: (Int, Int, Int) -> VoxelType,
    cam: Camera3D,
    fogColor: Color,
    targetHit: RaycastHit?,
    maxRenderDist: Float = 18f
): List<Face3D> {
    val faces = ArrayList<Face3D>(1200)
    val maxDistSq = maxRenderDist * maxRenderDist

    for (x in 0 until sizeX) {
        val dx = x + 0.5f - cam.pos.x
        if (abs(dx) > maxRenderDist) continue
        for (z in 0 until sizeZ) {
            val dz = z + 0.5f - cam.pos.z
            if (dx * dx + dz * dz > maxDistSq) continue
            for (y in 0 until sizeY) {
                val block = getBlock(x, y, z)
                if (block == VoxelType.AIR) continue

                val isHit = targetHit != null && targetHit.x == x && targetHit.y == y && targetHit.z == z
                val dy = y + 0.5f - cam.pos.y
                val distSq = dx * dx + dy * dy + dz * dz
                val fog = (distSq / maxDistSq).coerceIn(0f, 1f)
                val outline = if (isHit) Color.White else Color.Black.copy(alpha = if (block.transparent) 0.08f else 0.16f)

                val minX = x.toFloat()
                val maxX = x + 1f
                val minY = y.toFloat()
                val maxY = y + 1f
                val minZ = z.toFloat()
                val maxZ = z + 1f

                fun airAt(nx: Int, ny: Int, nz: Int): Boolean {
                    if (nx < 0 || nx >= sizeX || ny < 0 || ny >= sizeY || nz < 0 || nz >= sizeZ) return true
                    val nb = getBlock(nx, ny, nz)
                    return nb == VoxelType.AIR || (nb.transparent && nb != block)
                }

                // Exposed-face culling + camera back-face culling
                if (cam.pos.y >= maxY && airAt(x, y + 1, z)) {
                    faces.add(
                        Face3D(
                            Vec3(minX, maxY, minZ), Vec3(maxX, maxY, minZ),
                            Vec3(maxX, maxY, maxZ), Vec3(minX, maxY, maxZ),
                            shadeColor(block.topColor, 1.0f, fogColor, fog), distSq, outline, isHit
                        )
                    )
                }
                if (cam.pos.y <= minY && airAt(x, y - 1, z)) {
                    faces.add(
                        Face3D(
                            Vec3(minX, minY, maxZ), Vec3(maxX, minY, maxZ),
                            Vec3(maxX, minY, minZ), Vec3(minX, minY, minZ),
                            shadeColor(block.sideColor, 0.55f, fogColor, fog), distSq, outline, isHit
                        )
                    )
                }
                if (cam.pos.z <= minZ && airAt(x, y, z - 1)) {
                    faces.add(
                        Face3D(
                            Vec3(minX, minY, minZ), Vec3(maxX, minY, minZ),
                            Vec3(maxX, maxY, minZ), Vec3(minX, maxY, minZ),
                            shadeColor(block.sideColor, 0.86f, fogColor, fog), distSq, outline, isHit
                        )
                    )
                }
                if (cam.pos.z >= maxZ && airAt(x, y, z + 1)) {
                    faces.add(
                        Face3D(
                            Vec3(maxX, minY, maxZ), Vec3(minX, minY, maxZ),
                            Vec3(minX, maxY, maxZ), Vec3(maxX, maxY, maxZ),
                            shadeColor(block.sideColor, 0.78f, fogColor, fog), distSq, outline, isHit
                        )
                    )
                }
                if (cam.pos.x <= minX && airAt(x - 1, y, z)) {
                    faces.add(
                        Face3D(
                            Vec3(minX, minY, maxZ), Vec3(minX, minY, minZ),
                            Vec3(minX, maxY, minZ), Vec3(minX, maxY, maxZ),
                            shadeColor(block.sideColor, 0.70f, fogColor, fog), distSq, outline, isHit
                        )
                    )
                }
                if (cam.pos.x >= maxX && airAt(x + 1, y, z)) {
                    faces.add(
                        Face3D(
                            Vec3(maxX, minY, minZ), Vec3(maxX, minY, maxZ),
                            Vec3(maxX, maxY, maxZ), Vec3(maxX, maxY, minZ),
                            shadeColor(block.sideColor, 0.92f, fogColor, fog), distSq, outline, isHit
                        )
                    )
                }
            }
        }
    }
    return faces
}

fun pickTargetVoxel(
    cam: Camera3D,
    sizeX: Int,
    sizeY: Int,
    sizeZ: Int,
    getBlock: (Int, Int, Int) -> VoxelType,
    maxDist: Float = 7.5f
): RaycastHit? {
    val dir = cameraForward(cam.yaw, cam.pitch)
    var prevX = -1
    var prevY = -1
    var prevZ = -1
    var t = 0.25f
    while (t <= maxDist) {
        val px = cam.pos.x + dir.x * t
        val py = cam.pos.y + dir.y * t
        val pz = cam.pos.z + dir.z * t
        val bx = kotlin.math.floor(px).toInt()
        val by = kotlin.math.floor(py).toInt()
        val bz = kotlin.math.floor(pz).toInt()
        if (bx in 0 until sizeX && by in 0 until sizeY && bz in 0 until sizeZ) {
            val b = getBlock(bx, by, bz)
            if (b != VoxelType.AIR && b != VoxelType.WATER) {
                val nx = if (prevX >= 0) (prevX - bx).coerceIn(-1, 1) else 0
                val ny = if (prevY >= 0) (prevY - by).coerceIn(-1, 1) else 1
                val nz = if (prevZ >= 0) (prevZ - bz).coerceIn(-1, 1) else 0
                return RaycastHit(bx, by, bz, nx, ny, nz)
            }
        }
        prevX = bx
        prevY = by
        prevZ = bz
        t += 0.14f
    }
    return null
}

fun generateBlockCraftTerrain(sizeX: Int, sizeY: Int, sizeZ: Int, seed: Long): Array<VoxelType> {
    val world = Array(sizeX * sizeY * sizeZ) { VoxelType.AIR }
    fun idx(x: Int, y: Int, z: Int) = (y * sizeZ + z) * sizeX + x
    fun hash(x: Int, z: Int): Int {
        var h = (x * 374761393 + z * 668265263 + (seed.toInt() * 1442695041))
        h = (h xor (h ushr 13)) * 1274126177
        return abs(h xor (h ushr 16))
    }

    for (x in 0 until sizeX) {
        for (z in 0 until sizeZ) {
            val hill = ((sin((x + seed) * 0.42) + cos((z - seed) * 0.38)) * 1.15).toInt()
            val height = (3 + hill).coerceIn(2, 5)
            for (y in 0..height) {
                world[idx(x, y, z)] = when {
                    y == height && height <= 2 -> VoxelType.SAND
                    y == height -> VoxelType.GRASS
                    y == height - 1 -> VoxelType.DIRT
                    y == 1 && (hash(x * 3 + y, z * 5) % 11 == 0) -> VoxelType.DIAMOND
                    else -> VoxelType.STONE
                }
            }
            // Fill small pond
            if (height < 3) {
                for (y in height + 1..2) {
                    world[idx(x, y, z)] = VoxelType.WATER
                }
            }
            // Scatter oak trees on grass
            if (height >= 3 && x in 2 until sizeX - 2 && z in 2 until sizeZ - 2 && (hash(x, z) % 23 == 0)) {
                val trunkTop = (height + 3).coerceAtMost(sizeY - 2)
                for (ty in height + 1..trunkTop) {
                    world[idx(x, ty, z)] = VoxelType.WOOD
                }
                for (lx in -1..1) {
                    for (lz in -1..1) {
                        for (ly in trunkTop - 1..trunkTop + 1) {
                            val tx = x + lx
                            val tz = z + lz
                            if (tx in 0 until sizeX && tz in 0 until sizeZ && ly in 0 until sizeY) {
                                if (world[idx(tx, ly, tz)] == VoxelType.AIR) {
                                    world[idx(tx, ly, tz)] = VoxelType.LEAVES
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    return world
}

fun drawVoxelGridFast(
    scope: DrawScope,
    cam: Camera3D,
    faces: List<Face3D>
) {
    val sorted = faces.sortedByDescending { it.depth }
    scope.renderFaces3D(sorted, cam)
}

fun maxTerrainHeight(sizeX: Int, sizeZ: Int, sizeY: Int, getBlock: (Int, Int, Int) -> VoxelType, x: Float, z: Float): Float {
    val bx = x.toInt().coerceIn(0, sizeX - 1)
    val bz = z.toInt().coerceIn(0, sizeZ - 1)
    for (y in sizeY - 1 downTo 0) {
        if (getBlock(bx, y, bz).solid) return y + 1f
    }
    return max(1f, 0f)
}
