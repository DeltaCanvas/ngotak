package com.rafikhairullah.ngotak.ui.components

import androidx.compose.ui.graphics.Color
import com.rafikhairullah.ngotak.data.CubeColors
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class Vec3f(val x: Float, val y: Float, val z: Float)

enum class TurnAxis { X, Y, Z }

data class MoveSpec(
    val axis: TurnAxis,
    val angleRad: Float,
    val qSteps: Int,
    val filter: (Int, Int, Int) -> Boolean
)

data class CubieFace(
    var nx: Int,
    var ny: Int,
    var nz: Int,
    val baseColor: Color?,
    var verts: List<Vec3f>
)

data class Cubie(
    var gx: Int,
    var gy: Int,
    var gz: Int,
    val faces: List<CubieFace>
)

object Cube3DEngine {
    private data class FaceDef(
        val nx: Int, val ny: Int, val nz: Int,
        val color: Color,
        val match: (Int, Int, Int) -> Boolean,
        val verts: List<Vec3f>
    )

    private val faceDefs = listOf(
        FaceDef(1, 0, 0, CubeColors.Red, { x, _, _ -> x == 1 }, listOf(Vec3f(.5f,-.5f,.5f), Vec3f(.5f,-.5f,-.5f), Vec3f(.5f,.5f,-.5f), Vec3f(.5f,.5f,.5f))),
        FaceDef(-1, 0, 0, CubeColors.Orange, { x, _, _ -> x == -1 }, listOf(Vec3f(-.5f,-.5f,-.5f), Vec3f(-.5f,-.5f,.5f), Vec3f(-.5f,.5f,.5f), Vec3f(-.5f,.5f,-.5f))),
        FaceDef(0, 1, 0, CubeColors.Yellow, { _, y, _ -> y == 1 }, listOf(Vec3f(-.5f,.5f,.5f), Vec3f(.5f,.5f,.5f), Vec3f(.5f,.5f,-.5f), Vec3f(-.5f,.5f,-.5f))),
        FaceDef(0, -1, 0, CubeColors.White, { _, y, _ -> y == -1 }, listOf(Vec3f(-.5f,-.5f,-.5f), Vec3f(.5f,-.5f,-.5f), Vec3f(.5f,-.5f,.5f), Vec3f(-.5f,-.5f,.5f))),
        FaceDef(0, 0, 1, CubeColors.GreenBright, { _, _, z -> z == 1 }, listOf(Vec3f(-.5f,-.5f,.5f), Vec3f(.5f,-.5f,.5f), Vec3f(.5f,.5f,.5f), Vec3f(-.5f,.5f,.5f))),
        FaceDef(0, 0, -1, CubeColors.Blue, { _, _, z -> z == -1 }, listOf(Vec3f(.5f,-.5f,-.5f), Vec3f(-.5f,-.5f,-.5f), Vec3f(-.5f,.5f,-.5f), Vec3f(.5f,.5f,-.5f)))
    )

    private val lightDir: Vec3f = run {
        val len = sqrt(0.42f * 0.42f + 0.78f * 0.78f + 0.46f * 0.46f)
        Vec3f(0.42f / len, 0.78f / len, 0.46f / len)
    }

    fun lightDot(nx: Float, ny: Float, nz: Float): Float =
        (nx * lightDir.x + ny * lightDir.y + nz * lightDir.z).coerceAtLeast(0f)

    fun shadeColor(color: Color, factor: Float): Color = Color(
        red = (color.red * factor).coerceIn(0f, 1f),
        green = (color.green * factor).coerceIn(0f, 1f),
        blue = (color.blue * factor).coerceIn(0f, 1f),
        alpha = color.alpha
    )

    fun invertToken(token: String): String {
        val base = token.first()
        return when (token.drop(1)) {
            "'" -> base.toString()
            "2" -> "${base}2"
            else -> "$base'"
        }
    }

    fun buildSolvedCubies(): List<Cubie> {
        val list = ArrayList<Cubie>(26)
        for (x in -1..1) {
            for (y in -1..1) {
                for (z in -1..1) {
                    if (x == 0 && y == 0 && z == 0) continue
                    val faces = faceDefs.map { fd ->
                        CubieFace(
                            nx = fd.nx,
                            ny = fd.ny,
                            nz = fd.nz,
                            baseColor = if (fd.match(x, y, z)) fd.color else null,
                            verts = fd.verts.map { Vec3f(it.x * 0.96f, it.y * 0.96f, it.z * 0.96f) }
                        )
                    }
                    list.add(Cubie(x, y, z, faces))
                }
            }
        }
        return list
    }

    fun moveSpec(token: String): MoveSpec {
        val base = token.first()
        val mult = when (token.drop(1)) {
            "'" -> -1
            "2" -> 2
            else -> 1
        }
        val halfPi = (Math.PI / 2.0).toFloat()
        return when (base) {
            'R' -> MoveSpec(TurnAxis.X, -halfPi * mult, mult) { x, _, _ -> x == 1 }
            'L' -> MoveSpec(TurnAxis.X, halfPi * mult, mult) { x, _, _ -> x == -1 }
            'M' -> MoveSpec(TurnAxis.X, halfPi * mult, mult) { x, _, _ -> x == 0 }
            'r' -> MoveSpec(TurnAxis.X, -halfPi * mult, mult) { x, _, _ -> x >= 0 }
            'U' -> MoveSpec(TurnAxis.Y, -halfPi * mult, mult) { _, y, _ -> y == 1 }
            'D' -> MoveSpec(TurnAxis.Y, halfPi * mult, mult) { _, y, _ -> y == -1 }
            'F' -> MoveSpec(TurnAxis.Z, -halfPi * mult, mult) { _, _, z -> z == 1 }
            'B' -> MoveSpec(TurnAxis.Z, halfPi * mult, mult) { _, _, z -> z == -1 }
            'f' -> MoveSpec(TurnAxis.Z, -halfPi * mult, mult) { _, _, z -> z >= 0 }
            else -> error("Unknown move: $token")
        }
    }

    fun rotVec(v: Vec3f, axis: TurnAxis, theta: Float): Vec3f {
        val c = cos(theta)
        val s = sin(theta)
        return when (axis) {
            TurnAxis.X -> Vec3f(v.x, v.y * c - v.z * s, v.y * s + v.z * c)
            TurnAxis.Y -> Vec3f(v.x * c + v.z * s, v.y, -v.x * s + v.z * c)
            TurnAxis.Z -> Vec3f(v.x * c - v.y * s, v.x * s + v.y * c, v.z)
        }
    }

    fun applyInstantMove(cubies: List<Cubie>, token: String) {
        val sp = moveSpec(token)
        cubies.forEach { cb ->
            if (!sp.filter(cb.gx, cb.gy, cb.gz)) return@forEach
            val np = rotVec(Vec3f(cb.gx.toFloat(), cb.gy.toFloat(), cb.gz.toFloat()), sp.axis, sp.angleRad)
            cb.gx = np.x.roundToInt()
            cb.gy = np.y.roundToInt()
            cb.gz = np.z.roundToInt()
            cb.faces.forEach { f ->
                val nn = rotVec(Vec3f(f.nx.toFloat(), f.ny.toFloat(), f.nz.toFloat()), sp.axis, sp.angleRad)
                f.nx = nn.x.roundToInt()
                f.ny = nn.y.roundToInt()
                f.nz = nn.z.roundToInt()
                f.verts = f.verts.map { rotVec(it, sp.axis, sp.angleRad) }
            }
        }
    }

    fun buildCaseState(moves: List<String>, stepIndex: Int): List<Cubie> {
        val cubies = buildSolvedCubies()
        val inv = moves.asReversed().map(::invertToken)
        inv.forEach { applyInstantMove(cubies, it) }
        val limit = stepIndex.coerceIn(0, moves.size)
        for (i in 0 until limit) {
            applyInstantMove(cubies, moves[i])
        }
        return cubies
    }

    fun easeInOutCubic(t: Float): Float =
        if (t < 0.5f) 4f * t * t * t else 1f - ((-2f * t + 2f) * (-2f * t + 2f) * (-2f * t + 2f)) / 2f
}
