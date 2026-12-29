package com.rafikhairullah.ngotak.data

import androidx.compose.ui.graphics.Color

enum class AlgType { OLL, PLL }

data class AlgArrow(
    val from: Int,
    val to: Int,
    val biDirectional: Boolean
)

data class CubeSides(
    val top: List<Color>,
    val bottom: List<Color>,
    val left: List<Color>,
    val right: List<Color>
)

data class AlgCase(
    val id: String,
    val type: AlgType,
    val group: String,
    val name: String,
    val alg: String,
    val prob: String,
    val note: String,
    val top: List<Color>,
    val sides: CubeSides,
    val arrows: List<AlgArrow> = emptyList()
)

data class CustomAlgMeta(
    val customName: String = "",
    val note: String = ""
)

object CubeColors {
    val Yellow = Color(0xFFFFD60A)
    val MaskTop = Color(0xFF34373E)
    val MaskSide = Color(0xFF484C56)
    val Blue = Color(0xFF2563EB)
    val Green = Color(0xFF15803D)
    val GreenBright = Color(0xFF16A34A)
    val Red = Color(0xFFDC2626)
    val Orange = Color(0xFFF97316)
    val White = Color(0xFFFFFFFF)
}

object CubeData {
    private val Y = CubeColors.Yellow
    private val G = CubeColors.MaskTop
    private val S = CubeColors.MaskSide
    private val B = CubeColors.Blue
    private val GR = CubeColors.GreenBright
    private val R = CubeColors.Red
    private val O = CubeColors.Orange
    private val AllY = listOf(Y, Y, Y, Y, Y, Y, Y, Y, Y)

    // Verified J Perm 2-Look OLL cases (orientations & probabilities corrected)
    val ollCases = listOf(
        AlgCase(
            id = "oll-i", type = AlgType.OLL, group = "1: Edges", name = "I-Shape",
            alg = "F R U R' U' F'", prob = "2/8",
            note = "Pegang garis kuning horizontal.",
            top = listOf(G, G, G, Y, Y, Y, G, G, G),
            sides = CubeSides(listOf(S, Y, S), listOf(S, Y, S), listOf(S, S, S), listOf(S, S, S))
        ),
        AlgCase(
            id = "oll-l", type = AlgType.OLL, group = "1: Edges", name = "L-Shape",
            alg = "f R U R' U' f'", prob = "4/8",
            note = "Bentuk L di depan-kanan (f = 2 layer depan).",
            top = listOf(G, G, G, G, Y, Y, G, Y, G),
            sides = CubeSides(listOf(S, Y, S), listOf(S, S, S), listOf(S, Y, S), listOf(S, S, S))
        ),
        AlgCase(
            id = "oll-dot", type = AlgType.OLL, group = "1: Edges", name = "Dot Shape",
            alg = "F R U R' U' F' f R U R' U' f'", prob = "1/8",
            note = "Gabungan I-Shape + L-Shape.",
            top = listOf(G, G, G, G, Y, G, G, G, G),
            sides = CubeSides(listOf(S, Y, S), listOf(S, Y, S), listOf(S, Y, S), listOf(S, Y, S))
        ),
        AlgCase(
            id = "oll-h", type = AlgType.OLL, group = "2: Corners", name = "H",
            alg = "R U R' U R U' R' U R U2 R'", prob = "2/27",
            note = "Headlights kuning di kiri dan kanan.",
            top = listOf(G, Y, G, Y, Y, Y, G, Y, G),
            sides = CubeSides(listOf(S, S, S), listOf(S, S, S), listOf(Y, S, Y), listOf(Y, S, Y))
        ),
        AlgCase(
            id = "oll-pi", type = AlgType.OLL, group = "2: Corners", name = "Pi",
            alg = "R U2 (R2 U' R2 U' R2) U2 R", prob = "4/27",
            note = "Headlights di kiri, dua kuning ke luar di kanan.",
            top = listOf(G, Y, G, Y, Y, Y, G, Y, G),
            sides = CubeSides(listOf(S, S, Y), listOf(S, S, Y), listOf(Y, S, Y), listOf(S, S, S))
        ),
        AlgCase(
            id = "oll-u", type = AlgType.OLL, group = "2: Corners", name = "U",
            alg = "R2 D R' U2 R D' R' U2 R'", prob = "4/27",
            note = "Headlights kuning menghadap ke depan.",
            top = listOf(Y, Y, Y, Y, Y, Y, G, Y, G),
            sides = CubeSides(listOf(S, S, S), listOf(Y, S, Y), listOf(S, S, S), listOf(S, S, S))
        ),
        AlgCase(
            id = "oll-t", type = AlgType.OLL, group = "2: Corners", name = "T",
            alg = "r U R' U' r' F R F'", prob = "4/27",
            note = "Dua corner jadi di kanan, kuning berseberangan.",
            top = listOf(G, Y, Y, Y, Y, Y, G, Y, Y),
            sides = CubeSides(listOf(Y, S, S), listOf(Y, S, S), listOf(S, S, S), listOf(S, S, S))
        ),
        AlgCase(
            id = "oll-l-corner", type = AlgType.OLL, group = "2: Corners", name = "L",
            alg = "F R' F' r U R U' r'", prob = "4/27",
            note = "Dua corner kuning diagonal.",
            top = listOf(Y, Y, G, Y, Y, Y, G, Y, Y),
            sides = CubeSides(listOf(S, S, S), listOf(Y, S, S), listOf(S, S, S), listOf(Y, S, S))
        ),
        AlgCase(
            id = "oll-antisune", type = AlgType.OLL, group = "2: Corners", name = "Antisune",
            alg = "R U2 R' U' R U' R'", prob = "4/27",
            note = "Corner jadi di belakang-kanan.",
            top = listOf(G, Y, Y, Y, Y, Y, G, Y, G),
            sides = CubeSides(listOf(S, S, S), listOf(Y, S, S), listOf(Y, S, S), listOf(S, S, Y))
        ),
        AlgCase(
            id = "oll-sune", type = AlgType.OLL, group = "2: Corners", name = "Sune",
            alg = "R U R' U R U2 R'", prob = "4/27",
            note = "Corner jadi di depan-kiri, kuning kanan depan menghadapmu.",
            top = listOf(G, Y, G, Y, Y, Y, Y, Y, G),
            sides = CubeSides(listOf(Y, S, S), listOf(S, S, Y), listOf(S, S, S), listOf(Y, S, S))
        )
    )

    // Verified J Perm 2-Look PLL cases with full 4-color side stickers & arrows
    val pllCases = listOf(
        AlgCase(
            id = "pll-headlights", type = AlgType.PLL, group = "1: Corners", name = "Headlights",
            alg = "R U R' U' R' F R2 U' R' U' R U R' F'", prob = "4/6",
            note = "Headlights Oranye di kiri, tukar 2 corner kanan.",
            top = AllY,
            sides = CubeSides(listOf(B, S, R), listOf(GR, S, R), listOf(O, S, O), listOf(GR, S, B)),
            arrows = listOf(AlgArrow(2, 8, true))
        ),
        AlgCase(
            id = "pll-diagonal", type = AlgType.PLL, group = "1: Corners", name = "Diagonal",
            alg = "F R U' R' U' R U R' F' R U R' U' R' F R F'", prob = "1/6",
            note = "Tidak ada headlights di ke-4 sisi.",
            top = AllY,
            sides = CubeSides(listOf(GR, S, B), listOf(GR, S, B), listOf(R, S, O), listOf(R, S, O)),
            arrows = listOf(AlgArrow(0, 8, true))
        ),
        AlgCase(
            id = "pll-h", type = AlgType.PLL, group = "2: Edges", name = "PLL (H)",
            alg = "M2 U M2 U2 M2 U M2", prob = "1/12",
            note = "Tukar edge berseberangan depan-belakang & kiri-kanan.",
            top = AllY,
            sides = CubeSides(listOf(B, GR, B), listOf(GR, B, GR), listOf(O, R, O), listOf(R, O, R)),
            arrows = listOf(AlgArrow(1, 7, true), AlgArrow(3, 5, true))
        ),
        AlgCase(
            id = "pll-z", type = AlgType.PLL, group = "2: Edges", name = "PLL (Z)",
            alg = "M' U (M2 U M2 U) M' U2 M2 U'", prob = "2/12",
            note = "Tukar edge belakang↔kanan & depan↔kiri (sudah termasuk U' AUF).",
            top = AllY,
            sides = CubeSides(listOf(B, R, B), listOf(GR, O, GR), listOf(O, GR, O), listOf(R, B, R)),
            arrows = listOf(AlgArrow(1, 5, true), AlgArrow(3, 7, true))
        ),
        AlgCase(
            id = "pll-ua", type = AlgType.PLL, group = "2: Edges", name = "PLL (Ua)",
            alg = "R U' (R U R U) R U' R' U' R2", prob = "4/12",
            note = "Bar Biru di belakang. Siklus 3 edge berlawanan jarum jam.",
            top = AllY,
            sides = CubeSides(listOf(B, B, B), listOf(GR, R, GR), listOf(O, GR, O), listOf(R, O, R)),
            arrows = listOf(AlgArrow(5, 3, false), AlgArrow(7, 5, false), AlgArrow(3, 7, false))
        ),
        AlgCase(
            id = "pll-ub", type = AlgType.PLL, group = "2: Edges", name = "PLL (Ub)",
            alg = "R2 U (R U R' U') R' U' R' U R'", prob = "4/12",
            note = "Bar Biru di belakang. Siklus 3 edge searah jarum jam.",
            top = AllY,
            sides = CubeSides(listOf(B, B, B), listOf(GR, O, GR), listOf(O, R, O), listOf(R, GR, R)),
            arrows = listOf(AlgArrow(3, 5, false), AlgArrow(5, 7, false), AlgArrow(7, 3, false))
        )
    )

    val allCases: List<AlgCase> = ollCases + pllCases

    fun parseMoves(alg: String): List<String> =
        alg.replace("(", "").replace(")", "").trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
}

// ============================================================================
// Standard Western (BOY) Color Scheme — exact 3D right-handed vector math
// ============================================================================
data class Vec3(val x: Int, val y: Int, val z: Int) {
    fun dot(o: Vec3) = x * o.x + y * o.y + z * o.z
    fun cross(o: Vec3) = Vec3(y * o.z - z * o.y, z * o.x - x * o.z, x * o.y - y * o.x)
    operator fun unaryMinus() = Vec3(-x, -y, -z)
}

data class CubeFaceColor(
    val id: String,
    val name: String,
    val bg: Color,
    val fg: Color,
    val border: Color,
    val vec: Vec3
)

enum class CrossMode(val label: String) { WHITE("Putih"), DUAL("Putih/Kuning"), NEUTRAL("Neutral") }
enum class CrossDirMode(val label: String) { LR("Kiri / Kanan"), LRB("Kiri / Kanan / Blkg") }
enum class CrossDirection(val prompt: String) { LEFT("← Kiri?"), RIGHT("Kanan →?"), BACK("↑ Belakang?") }

data class CrossQuestion(
    val down: CubeFaceColor,
    val front: CubeFaceColor,
    val direction: CrossDirection,
    val answer: CubeFaceColor,
    val options: List<CubeFaceColor>
)

object BoyScheme {
    val white = CubeFaceColor("white", "Putih", Color(0xFFFFFFFF), Color(0xFF111827), Color(0xFFD1D5DB), Vec3(0, -1, 0))
    val yellow = CubeFaceColor("yellow", "Kuning", Color(0xFFFFD60A), Color(0xFF111827), Color(0xFFE5BE00), Vec3(0, 1, 0))
    val green = CubeFaceColor("green", "Hijau", Color(0xFF15803D), Color(0xFFFFFFFF), Color(0xFF166534), Vec3(0, 0, 1))
    val blue = CubeFaceColor("blue", "Biru", Color(0xFF2563EB), Color(0xFFFFFFFF), Color(0xFF1D4ED8), Vec3(0, 0, -1))
    val red = CubeFaceColor("red", "Merah", Color(0xFFDC2626), Color(0xFFFFFFFF), Color(0xFFB91C1C), Vec3(1, 0, 0))
    val orange = CubeFaceColor("orange", "Oranye", Color(0xFFF97316), Color(0xFF111827), Color(0xFFEA580C), Vec3(-1, 0, 0))

    val all = listOf(white, yellow, green, blue, red, orange)

    private fun byVec(v: Vec3): CubeFaceColor = all.first { it.vec == v }

    fun generateQuestion(mode: CrossMode, dirMode: CrossDirMode): CrossQuestion {
        val downPool = when (mode) {
            CrossMode.WHITE -> listOf(white)
            CrossMode.DUAL -> listOf(white, yellow)
            CrossMode.NEUTRAL -> all
        }
        val down = downPool.random()
        val fronts = all.filter { it.vec.dot(down.vec) == 0 }
        val front = fronts.random()
        val dirs = when (dirMode) {
            CrossDirMode.LR -> listOf(CrossDirection.LEFT, CrossDirection.RIGHT)
            CrossDirMode.LRB -> listOf(CrossDirection.LEFT, CrossDirection.RIGHT, CrossDirection.BACK)
        }
        val dir = dirs.random()
        val rightVec = (-down.vec).cross(front.vec)
        val answer = when (dir) {
            CrossDirection.RIGHT -> byVec(rightVec)
            CrossDirection.LEFT -> byVec(-rightVec)
            CrossDirection.BACK -> byVec(-front.vec)
        }
        return CrossQuestion(down = down, front = front, direction = dir, answer = answer, options = fronts)
    }
}
