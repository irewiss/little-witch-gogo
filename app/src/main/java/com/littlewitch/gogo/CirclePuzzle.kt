package com.littlewitch.gogo

import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/**
 * Magic circle puzzles (Raphael, 2026-12-20 bare-bones, full pass 2026-12-22): every circle is a real constellation.
 * Star layouts come from real sky positions (J2000, gnomonic projection, rotated to fit a landscape screen and loosened
 * a little where stars sat too close to tap apart). Depth comes from each star's real distance from Earth: the order
 * is real, spread half by log distance and half by rank so it reads on screen. Near stars are bigger and their lines
 * thicker; a slow camera sway shows the depth. At rest the constellation looks exactly like the sky chart.
 *
 * Signal rules (inspired by how Transmission by LOJU plays): source stars start lit. Drag from a lit star to a dark
 * star to link them; a link lights the star it reaches. Dots under a star = links it can send (spent dots go hollow).
 * New rules arrive one per circle, in game order:
 *  1 link · 2 dots · 3 stars without dots · 4 practice · 5 colours (a link joins the same colour; white joins any)
 *  6 white stars pass light between colours · 7 double-ringed stars need two links · 8 two source stars · 9-15 mixes.
 * Every level was checked by a solver (all solutions enumerated); one solution is in each level's comment.
 * Background: small dim blue stars streaming past with trails (only they trail; puzzle stars never do).
 */
private const val W = 0   // white: links to any colour
private const val G = 1   // gold
private const val B = 2   // blue

private class S(val name: String, val x: Float, val y: Float, val z: Float, val cap: Int, val col: Int, val need: Int, val src: Boolean = false)
private class Lv(val title: String, val about: String, val stars: List<S>, val lines: List<Pair<Int, Int>>)

/** Box: x in [-1, 1], y in [-0.5, 0.5] (screen y down), z in [-0.8, 0.8] (negative = nearer the camera). */
private val LEVELS = listOf(
    // 0. pointers: The Pointers. One solution: Dubhe>Merak
    Lv("The Pointers", "These two stars point to the North Star.", listOf(
        S("Dubhe", -0.963f, -0.500f, 0.80f, 1, 0, 1, src = true),
        S("Merak", 0.963f, 0.500f, -0.80f, 0, 0, 1),
    ), listOf(0 to 1)),
    // 1. triangle: The Summer Triangle. One solution: Vega>Deneb, Vega>Altair
    Lv("The Summer Triangle", "Three bright stars of summer nights.", listOf(
        S("Vega", -0.417f, -0.500f, -0.34f, 2, 0, 1, src = true),
        S("Deneb", -0.893f, 0.500f, 0.80f, 0, 0, 1),
        S("Altair", 0.893f, 0.428f, -0.80f, 0, 0, 1),
    ), listOf(0 to 1, 1 to 2, 2 to 0)),
    // 2. cas: Cassiopeia. One solution: Schedar>Navi, Schedar>Segin, Navi>Ruchbah, Ruchbah>Caph
    Lv("Cassiopeia", "The Queen on her throne.", listOf(
        S("Caph", 1.000f, -0.108f, -0.80f, 0, 0, 1),
        S("Schedar", 0.509f, 0.463f, 0.09f, 2, 0, 1, src = true),
        S("Navi", 0.059f, -0.091f, 0.80f, 1, 0, 1),
        S("Ruchbah", -0.474f, 0.052f, -0.40f, 1, 0, 1),
        S("Segin", -1.000f, -0.463f, 0.50f, 0, 0, 1),
    ), listOf(0 to 1, 1 to 2, 2 to 3, 3 to 4)),
    // 3. umi: Ursa Minor. One solution: Polaris>Yildun, Yildun>Epsilon, Epsilon>Zeta, Zeta>Eta, Zeta>Kochab, Kochab>Pherkad
    Lv("Ursa Minor", "The Little Bear. Its brightest star is the North Star.", listOf(
        S("Polaris", -0.978f, -0.500f, 0.61f, 1, 0, 1, src = true),
        S("Yildun", -0.679f, -0.160f, -0.25f, 1, 0, 1),
        S("Epsilon", -0.256f, 0.152f, 0.23f, 1, 0, 1),
        S("Zeta", 0.301f, 0.196f, 0.40f, 2, 0, 1),
        S("Eta", 0.372f, 0.500f, -0.80f, 0, 0, 1),
        S("Pherkad", 0.978f, 0.344f, 0.80f, 0, 0, 1),
        S("Kochab", 0.816f, 0.022f, -0.52f, 1, 0, 1),
    ), listOf(0 to 1, 1 to 2, 2 to 3, 3 to 4, 4 to 5, 5 to 6, 6 to 3)),
    // 4. lyra: Lyra. One solution: Vega>Epsilon, Vega>Sheliak, Zeta>Delta, Zeta>Sulafat, Sheliak>Zeta
    Lv("Lyra", "The Lyre, a little harp in the sky.", listOf(
        S("Vega", 1.000f, -0.052f, -0.80f, 2, 0, 1, src = true),
        S("Epsilon", 0.888f, -0.490f, -0.07f, 0, 2, 1),
        S("Zeta", 0.485f, -0.112f, -0.24f, 2, 1, 1),
        S("Delta", -0.016f, -0.347f, 0.63f, 0, 1, 1),
        S("Sulafat", -1.000f, 0.257f, 0.38f, 0, 1, 1),
        S("Sheliak", -0.523f, 0.490f, 0.80f, 1, 1, 1),
    ), listOf(0 to 1, 0 to 2, 1 to 2, 2 to 3, 3 to 4, 4 to 5, 5 to 2)),
    // 5. cyg: Cygnus. One solution: Deneb>Sadr, Sadr>Gienah, Sadr>Delta, Sadr>Eta, Eta>Albireo
    Lv("Cygnus", "The Swan, flying along the Milky Way.", listOf(
        S("Deneb", -0.668f, -0.282f, 0.80f, 1, 1, 1, src = true),
        S("Sadr", -0.335f, -0.017f, 0.56f, 3, 1, 1),
        S("Gienah", -0.531f, 0.492f, -0.80f, 0, 1, 1),
        S("Delta", -0.015f, -0.500f, -0.30f, 0, 0, 1),
        S("Eta", 0.117f, 0.196f, -0.49f, 1, 0, 1),
        S("Albireo", 0.668f, 0.500f, 0.08f, 0, 2, 1),
    ), listOf(0 to 1, 1 to 4, 4 to 5, 1 to 2, 1 to 3)),
    // 6. ori: Orion. One solution: Betelgeuse>Bellatrix, Bellatrix>Alnitak, Meissa>Betelgeuse, Meissa>Mintaka, Alnitak>Alnilam, Alnitak>Rigel, Mintaka>Alnilam, Mintaka>Saiph
    Lv("Orion", "The Hunter, with three stars on his belt.", listOf(
        S("Betelgeuse", -0.827f, 0.323f, -0.38f, 1, 0, 1),
        S("Bellatrix", -0.576f, -0.438f, -0.80f, 1, 0, 1),
        S("Meissa", -1.000f, -0.245f, 0.23f, 2, 0, 1, src = true),
        S("Alnitak", 0.237f, 0.171f, 0.51f, 2, 0, 1),
        S("Alnilam", 0.170f, -0.017f, 0.80f, 0, 0, 2),
        S("Mintaka", 0.058f, -0.182f, 0.37f, 2, 0, 1),
        S("Saiph", 1.000f, 0.447f, -0.20f, 0, 0, 1),
        S("Rigel", 0.998f, -0.447f, 0.02f, 0, 0, 1),
    ), listOf(2 to 0, 2 to 1, 0 to 3, 1 to 5, 5 to 4, 4 to 3, 3 to 6, 5 to 7)),
    // 7. gem: Gemini. One solution: Castor>Tejat, Pollux>Mekbuda, Mebsuta>Propus, Tejat>Mebsuta, Wasat>Alhena, Mekbuda>Wasat
    Lv("Gemini", "The Twins, Castor and Pollux.", listOf(
        S("Castor", -0.993f, -0.208f, -0.59f, 1, 2, 1, src = true),
        S("Pollux", -1.000f, 0.247f, -0.80f, 1, 1, 1, src = true),
        S("Mebsuta", 0.309f, -0.259f, 0.61f, 1, 2, 1),
        S("Tejat", 0.844f, -0.340f, 0.09f, 1, 2, 1),
        S("Propus", 1.000f, -0.465f, 0.31f, 0, 2, 1),
        S("Wasat", -0.191f, 0.465f, -0.44f, 1, 1, 1),
        S("Mekbuda", 0.194f, 0.376f, 0.80f, 1, 1, 1),
        S("Alhena", 0.945f, 0.353f, -0.20f, 0, 0, 1),
    ), listOf(0 to 1, 0 to 2, 2 to 3, 3 to 4, 1 to 5, 5 to 6, 6 to 7)),
    // 8. uma: The Big Dipper. One solution: Dubhe>Merak, Dubhe>Megrez, Merak>Phecda, Phecda>Alioth, Megrez>Alioth, Megrez>Mizar, Alioth>Alkaid
    Lv("The Big Dipper", "Seven stars of the Great Bear.", listOf(
        S("Dubhe", 0.852f, -0.480f, 0.80f, 2, 0, 1, src = true),
        S("Merak", 1.000f, -0.069f, -0.80f, 1, 1, 1),
        S("Phecda", 0.452f, 0.263f, -0.16f, 1, 0, 1),
        S("Megrez", 0.189f, 0.015f, -0.62f, 2, 2, 1),
        S("Alioth", -0.239f, 0.083f, -0.44f, 1, 2, 2),
        S("Mizar", -0.590f, 0.109f, -0.31f, 0, 2, 1),
        S("Alkaid", -1.000f, 0.480f, 0.36f, 0, 2, 1),
    ), listOf(0 to 1, 1 to 2, 2 to 3, 3 to 0, 3 to 4, 4 to 5, 5 to 6)),
    // 9. leo: Leo. One solution: Regulus>Eta, Regulus>Chertan, Eta>Algieba, Eta>Adhafera, Algieba>Adhafera, Adhafera>Rasalas, Adhafera>Epsilon, Chertan>Zosma, Chertan>Denebola, Denebola>Zosma
    Lv("Leo", "The Lion. Its heart is the star Regulus.", listOf(
        S("Regulus", 0.736f, 0.500f, -0.42f, 2, 0, 1, src = true),
        S("Eta", 0.713f, 0.169f, 0.80f, 2, 1, 1),
        S("Algieba", 0.484f, -0.017f, -0.11f, 1, 1, 1),
        S("Adhafera", 0.509f, -0.267f, 0.36f, 2, 1, 2),
        S("Rasalas", 0.857f, -0.500f, -0.22f, 0, 0, 1),
        S("Epsilon", 0.996f, -0.357f, 0.23f, 0, 1, 1),
        S("Zosma", -0.391f, -0.007f, -0.59f, 0, 2, 2),
        S("Chertan", -0.384f, 0.346f, 0.04f, 2, 2, 1),
        S("Denebola", -0.996f, 0.420f, -0.80f, 1, 0, 1),
    ), listOf(0 to 1, 1 to 2, 2 to 3, 3 to 4, 4 to 5, 2 to 6, 6 to 8, 8 to 7, 7 to 0, 6 to 7)),
    // 10. aql: Aquila. One solution: Altair>Tarazed, Altair>Alshain, Alshain>Tarazed, Alshain>Delta, Alshain>Theta, Delta>Zeta, Delta>Lambda
    Lv("Aquila", "The Eagle. Altair is its bright eye.", listOf(
        S("Altair", -0.178f, -0.228f, -0.80f, 2, 1, 1, src = true),
        S("Tarazed", -0.053f, -0.384f, 0.80f, 0, 1, 2),
        S("Alshain", -0.240f, -0.038f, -0.43f, 3, 0, 1),
        S("Delta", 0.173f, 0.073f, -0.27f, 2, 2, 1),
        S("Zeta", 0.431f, -0.500f, -0.02f, 0, 2, 1),
        S("Theta", -0.433f, 0.281f, 0.55f, 0, 1, 1),
        S("Lambda", 0.433f, 0.500f, 0.22f, 0, 0, 1),
    ), listOf(1 to 0, 0 to 2, 0 to 3, 3 to 4, 3 to 6, 2 to 5)),
    // 11. cru: Crux. One solution: Acrux>Gacrux, Acrux>Ginan, Mimosa>Imai, Imai>Gacrux, Ginan>Mimosa
    Lv("Crux", "The Southern Cross. Sailors steered by it.", listOf(
        S("Acrux", -0.751f, 0.500f, 0.56f, 2, 0, 1, src = true),
        S("Mimosa", -0.137f, -0.500f, 0.28f, 1, 0, 1),
        S("Gacrux", 0.751f, -0.217f, -0.80f, 0, 2, 2),
        S("Imai", 0.512f, 0.486f, 0.80f, 1, 2, 1),
        S("Ginan", 0.011f, 0.418f, -0.04f, 1, 1, 1),
    ), listOf(0 to 2, 1 to 3)),
    // 12. peg: Pegasus. One solution: Markab>Scheat, Markab>Homam, Scheat>Matar, Alpheratz>Algenib, Alpheratz>Matar, Homam>Biham, Biham>Enif
    Lv("Pegasus", "The Winged Horse and its great square.", listOf(
        S("Markab", -0.078f, 0.258f, -0.43f, 2, 1, 1, src = true),
        S("Scheat", -0.220f, -0.337f, -0.16f, 1, 0, 1),
        S("Algenib", -0.868f, 0.431f, 0.46f, 0, 2, 1),
        S("Alpheratz", -0.919f, -0.260f, -0.66f, 2, 2, 1, src = true),
        S("Homam", 0.219f, 0.393f, -0.03f, 1, 1, 1),
        S("Biham", 0.667f, 0.500f, -0.80f, 1, 1, 1),
        S("Enif", 0.919f, 0.228f, 0.80f, 0, 1, 1),
        S("Matar", -0.023f, -0.500f, 0.11f, 0, 2, 2),
    ), listOf(0 to 1, 1 to 3, 3 to 2, 2 to 0, 0 to 4, 4 to 5, 5 to 6, 1 to 7)),
    // 13. and: Andromeda. One solution: Alpheratz>Delta, Delta>Pi, Delta>Mirach, Mirach>Nu, Mu>Mirach, Almach>Mu
    Lv("Andromeda", "The Princess. A whole galaxy hides near her.", listOf(
        S("Alpheratz", 1.000f, 0.499f, -0.80f, 1, 2, 1, src = true),
        S("Delta", 0.423f, 0.437f, -0.63f, 2, 2, 1),
        S("Pi", 0.436f, 0.198f, 0.62f, 0, 2, 1),
        S("Mirach", -0.130f, 0.090f, -0.11f, 1, 0, 2),
        S("Mu", 0.133f, -0.164f, -0.45f, 1, 1, 1),
        S("Nu", 0.159f, -0.380f, 0.80f, 0, 1, 1),
        S("Almach", -1.000f, -0.499f, 0.26f, 1, 1, 1, src = true),
    ), listOf(0 to 1, 1 to 2, 1 to 3, 3 to 6, 3 to 4, 4 to 5)),
    // 14. sco: Scorpius. One solution: Dschubba>Graffias, Antares>Dschubba, Antares>Tau, Tau>Sargas, Epsilon>Zeta, Epsilon>Eta, Sargas>Epsilon, Kappa>Eta, Shaula>Epsilon, Shaula>Kappa
    Lv("Scorpius", "The Scorpion, with red Antares at its heart.", listOf(
        S("Graffias", 1.000f, -0.468f, 0.23f, 0, 2, 1),
        S("Dschubba", 0.947f, -0.252f, 0.31f, 1, 0, 1),
        S("Antares", 0.418f, -0.298f, 0.70f, 2, 1, 1, src = true),
        S("Tau", 0.227f, -0.232f, 0.46f, 1, 1, 1),
        S("Epsilon", -0.151f, 0.012f, -0.80f, 2, 0, 2),
        S("Zeta", -0.483f, 0.468f, -0.37f, 0, 1, 1),
        S("Eta", -0.711f, 0.417f, -0.67f, 0, 2, 2),
        S("Sargas", -1.000f, 0.268f, 0.03f, 1, 1, 1),
        S("Kappa", -0.961f, -0.014f, 0.56f, 1, 2, 1),
        S("Shaula", -0.778f, -0.096f, 0.80f, 2, 2, 1, src = true),
    ), listOf(0 to 1, 1 to 2, 2 to 3, 3 to 4, 4 to 5, 5 to 6, 6 to 7, 7 to 8, 8 to 9)),
)

/** The one new rule each circle teaches, shown above the stars (the last line is always the call to action). */
private fun introFor(lv: Int): List<String> = when (lv) {
    0 -> listOf("Drag from the **bright** star to the **dark** star.")
    1 -> listOf("Each **dot** under a star is **one link** it can send.")
    2 -> listOf("Stars **without dots** can't send links.", "Light the stars **with dots** first.")
    4 -> listOf("A link joins stars of the **same colour**.", "**White** stars link to **any** colour.")
    5 -> listOf("**Gold** can't link to **blue**.", "Pass the light through a **white** star.")
    6 -> listOf("Stars with a **double ring** need **two links** to light up.")
    7 -> listOf("**Two** stars already shine. Use both of them.")
    else -> emptyList()
} + "→ Light every star!"

/** Which level a place's circle uses, in the order the player meets them (0 and 1 are the prologue's). */
private fun levelFor(placeId: String): Int = when (placeId) {
    "atelier" -> 2; "cave" -> 3; "observatory" -> 4; "tea_garden" -> 5
    "grove" -> 6; "red_ruins" -> 7; "temple" -> 8; "grand_library" -> 9
    "caravan" -> 10; "seaside" -> 11; "sky" -> 12; "galaxy" -> 13; "unnamed_temple" -> 14
    else -> 3
}

/** The prologue's final circle (the Atelier, in the dream's last beat). */
@Composable
fun CirclePuzzle(onSolved: () -> Unit) = StarPuzzle(1, null, onSolved)

/** A place's magic circle. [onClose] leaves without solving. [signal] forces a level (0-based), else by place. */
@Composable
fun CirclePuzzle(placeId: String, onClose: () -> Unit, signal: Int? = null, sinkTo: SinkTarget? = null, onSolved: () -> Unit) =
    StarPuzzle((signal ?: levelFor(placeId)).coerceIn(0, LEVELS.lastIndex), onClose, onSolved, sinkTo)

/** Where the finished constellation lands on a painted floor circle: given the screen size in px, its centre and half-width. */
typealias SinkTarget = (Float, Float) -> Pair<Offset, Float>

// ------------------------------------------------------------------------------------------------ Rules

private class Board(val lv: Lv, val links: List<Pair<Int, Int>>) {
    val n = lv.stars.size
    fun incoming(i: Int) = links.count { it.second == i }
    fun lit(i: Int) = lv.stars[i].src || incoming(i) >= lv.stars[i].need
    fun used(i: Int) = links.count { it.first == i }
    fun colourOk(a: Int, b: Int): Boolean { val p = lv.stars[a].col; val q = lv.stars[b].col; return p == W || q == W || p == q }
    fun linked(a: Int, b: Int) = links.any { (p, q) -> (p == a && q == b) || (p == b && q == a) }
    fun legal(a: Int, b: Int) = a != b && lit(a) && used(a) < lv.stars[a].cap && !lit(b) && !linked(a, b) && colourOk(a, b)
    fun moves(): List<Pair<Int, Int>> {
        val out = ArrayList<Pair<Int, Int>>()
        for (a in 0 until n) if (lit(a) && used(a) < lv.stars[a].cap) for (b in 0 until n) if (legal(a, b)) out += a to b
        return out
    }
    fun solved() = (0 until n).all { lit(it) }
    /** Why a link from [a] to [b] isn't allowed, in the player's words. */
    fun reason(a: Int, b: Int): String = when {
        a < 0 || !lit(a) -> "Start from a **lit** star."
        lv.stars[a].cap == 0 -> "This star has **no dots**, so it can't send links."
        used(a) >= lv.stars[a].cap -> "This star has **no links** left to send."
        lit(b) -> "That star is **already lit**."
        linked(a, b) -> "These two stars are **already linked**."
        !colourOk(a, b) -> "**Gold** and **blue** can't link. Pass through a **white** star."
        else -> ""
    }
}

/** Remove a link, then every link sent by a star that went dark because of it. */
private fun withoutLink(lv: Lv, links: List<Pair<Int, Int>>, drop: Pair<Int, Int>): List<Pair<Int, Int>> {
    var cur = links - drop
    while (true) {
        val b = Board(lv, cur)
        val next = cur.filter { b.lit(it.first) }
        if (next.size == cur.size) return cur
        cur = next
    }
}

/** The next link of a solution from here, or null if this board can no longer be solved (then: undo). */
private fun hintFrom(lv: Lv, links: List<Pair<Int, Int>>): Pair<Int, Int>? {
    val seen = HashSet<Set<Pair<Int, Int>>>()
    fun go(cur: List<Pair<Int, Int>>): Pair<Int, Int>? {
        if (!seen.add(cur.toSet()) || seen.size > 200_000) return null
        val b = Board(lv, cur)
        for (m in b.moves()) {
            val nxt = cur + m
            if (Board(lv, nxt).solved() || go(nxt) != null) return m
        }
        return null
    }
    return go(links)
}

private val CREAM = Color(0xFFFFF4DC)
private val GOLD = Color(0xFFFFC65C)
private val BLUE = Color(0xFF7DB6FF)
private val TURQ = Color(0xFF7FF5E0)
private fun colourOf(c: Int) = when (c) { G -> GOLD; B -> BLUE; else -> CREAM }
/** Pentatonic steps, so the chime climbs as stars light up. */
private val SCALE = intArrayOf(0, 2, 4, 7, 9, 12, 14, 16, 19, 21)

// ------------------------------------------------------------------------------------------------ Screen

@Composable
private fun StarPuzzle(level: Int, onClose: (() -> Unit)?, onSolved: () -> Unit, sinkTo: SinkTarget? = null) {
    val lv = LEVELS[level]
    val n = lv.stars.size
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    var links by remember { mutableStateOf(listOf<Pair<Int, Int>>()) }
    val board = Board(lv, links)
    var cur by remember { mutableIntStateOf(-1) }           // star the finger is drawing from
    var finger by remember { mutableStateOf<Offset?>(null) }
    var press by remember { mutableIntStateOf(-1) }         // dark star the finger last touched without linking
    var solved by remember { mutableStateOf(false) }
    var solvedAt by remember { mutableLongStateOf(0L) }
    var hurry by remember { mutableStateOf(false) }
    var now by remember { mutableLongStateOf(0L) }
    var lastAct by remember { mutableLongStateOf(0L) }
    var toast by remember { mutableStateOf<Pair<String, Long>?>(null) }
    var hint by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var hintUndo by remember { mutableStateOf(false) }      // the board can't be solved any more: point at Undo
    var hintBusy by remember { mutableStateOf(false) }
    var stuckShown by remember { mutableStateOf(false) }
    var dragging by remember { mutableStateOf(false) }
    val appear = remember { Animatable(0f) }
    val pullBack = remember { Animatable(0f) }
    val flash = remember { Animatable(0f) }
    val nameIn = remember { Animatable(0f) }
    val sink = remember { Animatable(0f) }   // 0..1: the finished constellation sinks onto the painted floor circle ([sinkTo])
    val litAt = remember { LongArray(n) { -100_000L } }     // when each star lit (bloom)
    val denyAt = remember { LongArray(n) { -100_000L } }    // when each star refused a link (shake)
    val proj = remember { Array(n) { Offset.Zero } }
    val depth = remember { FloatArray(n) { 1f } }           // perspective scale per star: >1 near the camera, <1 far
    val bg = remember {
        val r = Random(7)
        List(320) { floatArrayOf((r.nextFloat() * 2 - 1) * 3f, (r.nextFloat() * 2 - 1) * 2f, 0.3f + r.nextFloat() * 6f, r.nextFloat()) }
    }
    var camZ by remember { mutableStateOf(0f) }
    var camT by remember { mutableStateOf(0f) }             // camera sway clock: slows while the finger is down
    val litCount = (0 until n).count { board.lit(it) }
    val progress = litCount / n.toFloat()

    LaunchedEffect(Unit) { appear.animateTo(1f, tween(700, easing = FastOutSlowInEasing)) }
    LaunchedEffect(Unit) {
        var last = 0L
        while (true) withFrameMillis {
            if (last == 0L) { last = it; lastAct = it }
            val dt = (it - last) / 1000f; last = it; now = it
            camT += dt * (if (dragging) 0.25f else 1f)
            camZ += dt * (0.35f + 0.3f * progress - 9f * pullBack.value)   // the starfield speeds up as stars light
        }
    }

    fun say(text: String) { toast = text to now }

    fun askHint() {
        if (hintBusy || solved) return
        hintBusy = true
        val snapshot = links
        scope.launch {
            val h = withContext(Dispatchers.Default) { hintFrom(lv, snapshot) }
            hintBusy = false
            if (links != snapshot) return@launch
            hint = h; hintUndo = h == null
            if (h == null) say("This way can't light every star. Tap **Undo**.")
            else say("Drag from the **pulsing** star to the one it points at.")
        }
    }

    // Stuck: nothing left to link but dark stars remain.
    LaunchedEffect(links) {
        hint = null; hintUndo = false; stuckShown = false
        if (!solved && board.moves().isEmpty() && !board.solved()) {
            delay(500)
            stuckShown = true; hintUndo = true
            say("No links left to send. Tap **Undo**.")
        }
    }
    // Idle for a while: show the next link.
    LaunchedEffect(lastAct, links) {
        delay(18_000)
        if (!solved && hint == null && !hintUndo) askHint()
    }

    if (onClose != null) BackHandler { if (!solved) onClose() }

    fun payoff() {
        solved = true; cur = -1; finger = null; solvedAt = now; hint = null; hintUndo = false; toast = null
        scope.launch {
            delay(350 + 900)   // links flash gold in a wave, then the constellation's real lines draw in
            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            Sfx.play(R.raw.sfx_wake, 0.75f)
            launch { flash.snapTo(1f); flash.animateTo(0f, tween(1400)) }
            nameIn.animateTo(1f, tween(600))
            var waited = 0
            while (waited < 1800 && !hurry) { delay(50); waited += 50 }
            launch { nameIn.animateTo(0f, tween(500)) }
            if (sinkTo != null) {
                // Everything shrinks, flattens and slides down onto the floor circle, fading out at the end.
                sink.animateTo(1f, tween(1500, easing = FastOutSlowInEasing))
                view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
            } else {
                pullBack.animateTo(1f, tween(500)); pullBack.animateTo(0f, tween(1000))
                delay(250)
            }
            onSolved()
        }
    }

    fun link(a: Int, b: Int) {
        val now0 = Board(lv, links)   // not `board`: the gesture handler keeps the first composition's copy
        val before = BooleanArray(n) { now0.lit(it) }
        links = links + (a to b)
        val after = Board(lv, links)
        val newly = (0 until n).filter { !before[it] && after.lit(it) }
        newly.forEach { litAt[it] = now }
        val k = (0 until n).count { after.lit(it) } - 1
        // A rising chime for each star lit; a soft tick for half of a double-ringed star.
        if (newly.isNotEmpty()) Sfx.play(R.raw.sfx_make, 0.45f, 2f.pow((SCALE[k.coerceIn(0, SCALE.lastIndex)] - 7) / 12f))
        else Sfx.play(R.raw.sfx_tap, 0.5f)
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        if (after.solved() && !solved) payoff()
    }

    fun undo() {
        if (links.isEmpty() || solved) return
        links = withoutLink(lv, links, links.last())
        Sfx.play(R.raw.sfx_click, 0.5f); lastAct = now
    }

    fun nearest(p: Offset, extra: Float): Int {
        var best = -1; var bd = Float.MAX_VALUE
        proj.forEachIndexed { i, s ->
            val r = 7f * view.resources.displayMetrics.density * depth[i].toDouble().pow(1.6).toFloat()
            val d = hypot(p.x - s.x, p.y - s.y)
            if (d < extra + r * 1.5f && d < bd) { bd = d; best = i }
        }
        return best
    }

    Box(Modifier.fillMaxSize().background(Color(0xFF040814).copy(alpha = 0.92f * appear.value * (1f - sink.value)))
        .pointerInput(Unit) {
            detectTapGestures { p ->
                if (solved) { hurry = true; return@detectTapGestures }
                // A tap on a star says what to do with it.
                val s = nearest(p, 36.dp.toPx())
                if (s < 0) return@detectTapGestures
                val b = Board(lv, links)
                if (b.lit(s)) say(if (b.used(s) < lv.stars[s].cap) "**Drag** from this star to a dark star." else "This star has **no links** left to send.")
                else { say("Start from a **lit** star and drag to this one."); denyAt[s] = now }
            }
        }
        .pointerInput(Unit) {
            val snap = 36.dp.toPx()
            detectDragGestures(
                onDragStart = { p ->
                    if (!solved) {
                        dragging = true; finger = p; lastAct = now
                        val s = nearest(p, snap)
                        cur = if (s >= 0 && Board(lv, links).lit(s)) s else -1
                        press = if (s >= 0 && cur < 0) s else -1
                    }
                },
                onDragEnd = {
                    // Let go on a star that refused: say why, and shake it.
                    val b = Board(lv, links)
                    if (press >= 0 && !solved) {
                        val why = b.reason(cur, press)
                        if (why.isNotEmpty()) { say(why); denyAt[press] = now; Sfx.play(R.raw.sfx_tap, 0.35f, 0.7f) }
                    }
                    cur = -1; finger = null; press = -1; dragging = false
                },
                onDragCancel = { cur = -1; finger = null; press = -1; dragging = false },
            ) { ch, _ ->
                val p = ch.position; finger = p; lastAct = now
                if (solved) return@detectDragGestures
                val b = Board(lv, links)
                val s = nearest(p, snap)
                if (s < 0 || s == cur) { if (s < 0) press = -1; return@detectDragGestures }
                when {
                    cur >= 0 && b.legal(cur, s) -> { link(cur, s); press = -1; cur = s }
                    b.lit(s) -> { cur = s; press = -1 }   // any lit star the finger reaches becomes the new start
                    else -> press = s
                }
            }
        }) {
        Canvas(Modifier.fillMaxSize().graphicsLayer {
            val e = sink.value
            if (e > 0f && sinkTo != null) {
                val (to, rx) = sinkTo(size.width, size.height)
                val sx = 1f + (rx * 2f * 0.9f / size.width - 1f) * e
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0.53f)
                translationX = (to.x - size.width / 2f) * e
                translationY = (to.y - size.height * 0.53f) * e
                scaleX = sx
                scaleY = 1f + (rx * 2f * 0.9f / size.width * 0.3f - 1f) * e
                alpha = 1f - ((e - 0.6f) / 0.4f).coerceIn(0f, 1f)
            }
        }) {
            val a = appear.value
            val c = Offset(size.width / 2f, size.height * 0.53f)
            val halfH = min(c.y - 96.dp.toPx(), size.height - c.y - 64.dp.toPx())
            val k = min(size.width * 0.42f, halfH * 2f)
            val f = min(size.width, size.height) * 0.62f
            val t = now / 1000f
            val since = if (solved) now - solvedAt else 0L
            // Nebula wash: brightens as stars light.
            val neb = 0.45f + 0.35f * progress
            drawCircle(Brush.radialGradient(listOf(Color(0xFF123A4A).copy(alpha = neb * a), Color.Transparent), c + Offset(-size.width * 0.2f, 0f), size.width * 0.5f), size.width * 0.5f, c + Offset(-size.width * 0.2f, 0f))
            drawCircle(Brush.radialGradient(listOf(Color(0xFF2A1545).copy(alpha = neb * a), Color.Transparent), c + Offset(size.width * 0.25f, -size.height * 0.2f), size.width * 0.45f), size.width * 0.45f, c + Offset(size.width * 0.25f, -size.height * 0.2f))

            // Background stars: wrap in depth around the camera; trail = where the star was a moment ago.
            val speed = 0.35f + 0.3f * progress - 9f * pullBack.value
            val bgf = f * 0.9f
            bg.forEach { s ->
                val span = 6f
                val z = ((s[2] - camZ) % span + span) % span + 0.25f
                val z2 = z + speed * (0.12f + 0.18f * pullBack.value)
                val p = Offset(c.x + s[0] / z * bgf, c.y + s[1] / z * bgf)
                val q = Offset(c.x + s[0] / z2.coerceAtLeast(0.2f) * bgf, c.y + s[1] / z2.coerceAtLeast(0.2f) * bgf)
                val near = (1f - z / 6.3f).coerceIn(0f, 1f)
                val col = Color(0xFF9CC8FF).copy(alpha = a * (0.15f + 0.55f * near) * (0.7f + 0.3f * sin(t * 2f + s[3] * 9f)))
                drawLine(col, q, p, (0.6f + 1.4f * near).dp.toPx(), StrokeCap.Round)
            }

            // Puzzle camera. World positions are set so that at rest (no sway) each star sits exactly where the sky
            // chart puts it; the sway then turns the constellation and shows its depth.
            val dist0 = 2.2f
            val yaw = 0.30f * sin(camT * 0.35f); val pitch = 0.14f * sin(camT * 0.27f + 1f)
            val dist = dist0 + 0.10f * sin(camT * 0.2f)  // (no zoom-out on completion: the finished shape keeps its real size)
            lv.stars.forEachIndexed { i, s ->
                val m = (s.z + dist0) / dist0
                val wx = s.x * m; val wy = s.y * m
                val x1 = wx * cos(yaw) + s.z * sin(yaw); val z1 = -wx * sin(yaw) + s.z * cos(yaw)
                val y2 = wy * cos(pitch) - z1 * sin(pitch); val z2 = wy * sin(pitch) + z1 * cos(pitch)
                val d = z2 + dist
                depth[i] = dist0 / d
                var p = Offset(c.x + x1 / d * k * dist0, c.y + y2 / d * k * dist0)
                val sk = (now - denyAt[i]) / 400f
                if (sk in 0f..1f) p += Offset(sin(sk * 40f) * 6.dp.toPx() * (1f - sk), 0f)
                proj[i] = p
            }
            fun rad(i: Int) = 7.dp.toPx() * depth[i].pow(1.6f)

            // A line whose width follows perspective (thick at its near end) and whose colour runs from one star's to the other's.
            fun taper(i: Int, j: Int, w: Float, c0: Color, c1: Color, alpha: Float, upTo: Float = 1f) {
                val p0 = proj[i]; val p1 = proj[j]; val s0 = depth[i]; val s1 = depth[j]
                val segs = 10
                for (q in 0 until segs) {
                    val u0 = q / segs.toFloat(); if (u0 >= upTo) break
                    val u1 = min((q + 1) / segs.toFloat(), upTo); val um = (u0 + u1) / 2f
                    val sc = s0 + (s1 - s0) * um
                    drawLine(lerp(c0, c1, um).copy(alpha = alpha), p0 + (p1 - p0) * u0, p0 + (p1 - p0) * u1, w * sc * sc, StrokeCap.Round)
                }
            }

            // The hint: a pulsing ghost line with a bright bead running from the star to start from to its target.
            hint?.let { (i, j) ->
                val pulse = 0.5f + 0.5f * sin(t * 5f)
                taper(i, j, 2.5.dp.toPx(), TURQ, TURQ, (0.25f + 0.35f * pulse) * a)
                val u = (t * 0.8f) % 1f
                val bp = proj[i] + (proj[j] - proj[i]) * u
                drawCircle(Brush.radialGradient(listOf(TURQ.copy(alpha = 0.8f * a), Color.Transparent), bp, 14.dp.toPx()), 14.dp.toPx(), bp)
                listOf(i, j).forEach { s -> drawCircle(TURQ.copy(alpha = (0.4f + 0.5f * pulse) * a), rad(s) * (3.0f + 0.6f * pulse), proj[s], style = Stroke(2.5.dp.toPx())) }
            }

            // Links: glow, bright core, and beads of light flowing from sender to receiver.
            links.forEachIndexed { li, (p, q) ->
                val c0 = colourOf(lv.stars[p].col); val c1 = colourOf(lv.stars[q].col)
                // On the payoff, a gold wave runs through the links in the order they were made.
                val wave = if (solved) (1f - kotlin.math.abs(since / 350f - li * 0.6f / links.size.coerceAtLeast(1)) * 1.5f).coerceIn(0f, 1f) else 0f
                val fade = if (solved) (1f - ((since - 900) / 700f).coerceIn(0f, 1f) * 0.6f) else 1f
                taper(p, q, 10.dp.toPx(), lerp(c0, GOLD, wave), lerp(c1, GOLD, wave), (0.30f + 0.4f * wave) * a * fade)
                taper(p, q, 2.6.dp.toPx(), Color.White, Color.White, 0.9f * a * fade)
                for (j in 0 until 3) {
                    val u = ((t * 0.7f + j / 3f) % 1f)
                    val sc = depth[p] + (depth[q] - depth[p]) * u
                    drawCircle(lerp(c0, c1, u).copy(alpha = a * fade), 2.6.dp.toPx() * sc, proj[p] + (proj[q] - proj[p]) * u)
                }
            }

            // Payoff: the constellation's real lines draw in, star to star.
            if (solved && since > 350) {
                val up = ((since - 350) / 900f).coerceIn(0f, 1f)
                lv.lines.forEachIndexed { li, (p, q) ->
                    val start = li / lv.lines.size.toFloat() * 0.5f
                    val u = ((up - start) / 0.5f).coerceIn(0f, 1f)
                    if (u > 0f) {
                        taper(p, q, 8.dp.toPx(), GOLD, GOLD, 0.35f * a, u)
                        taper(p, q, 2.2.dp.toPx(), Color(0xFFFFF0C8), Color(0xFFFFF0C8), a, u)
                    }
                }
            }

            // Rubber band from the active star to the finger; it snaps onto a star the link can reach.
            val fp = finger
            if (cur >= 0 && fp != null && !solved) {
                val tgt = (0 until n).firstOrNull { it != cur && board.legal(cur, it) && hypot(proj[it].x - fp.x, proj[it].y - fp.y) < 36.dp.toPx() + rad(it) * 1.5f }
                drawLine(colourOf(lv.stars[cur].col).copy(alpha = 0.75f * a), proj[cur], if (tgt != null) proj[tgt] else fp, 2.5.dp.toPx(), StrokeCap.Round)
            }

            // Stars.
            lv.stars.forEachIndexed { i, s ->
                val p = proj[i]; val r = rad(i)
                val on = board.lit(i)
                val col = colourOf(s.col)
                val pulse = 0.5f + 0.5f * sin(t * 2.2f + i)
                val bloom = ((now - litAt[i]) / 600f).let { if (it in 0f..1f) 1f - it else 0f }
                // Where the finger can link to right now: a soft breathing ring.
                if (cur >= 0 && !solved && board.legal(cur, i))
                    drawCircle(col.copy(alpha = (0.25f + 0.35f * pulse) * a), r * 3.4f, p, style = Stroke(1.6.dp.toPx()))
                val halo = r * (4.2f + 3f * bloom)
                drawCircle(Brush.radialGradient(listOf(col.copy(alpha = (if (on) 0.55f + 0.4f * bloom else 0.16f) * a), Color.Transparent), p, halo), halo, p)
                // Source stars send out a slow ping, so the player sees where the light starts.
                if (s.src && !solved) {
                    val ping = (t * 0.6f + i * 0.37f) % 1f
                    drawCircle(col.copy(alpha = (1f - ping) * 0.55f * a), r * (2.4f + 3.5f * ping), p, style = Stroke(2.dp.toPx() * (1f - ping) + 0.5f))
                }
                // Dark stars keep a ring of their colour, so colours read before they light.
                drawCircle(col.copy(alpha = (if (on) 0.40f else 0.70f) * a), r * 2.3f, p, style = Stroke((if (on) 1f else 1.4f).dp.toPx()))
                if (s.need > 1) drawCircle(col.copy(alpha = (if (on) 0.40f else 0.70f) * a), r * 2.3f + 4.dp.toPx(), p, style = Stroke((if (on) 1f else 1.4f).dp.toPx()))
                val core = if (on) Color.White else lerp(Color(0xFF1A2238), col, 0.45f)
                drawCircle(core.copy(alpha = a), r * (1f + 0.08f * pulse + 0.5f * bloom), p)
                if (bloom > 0f) drawCircle(col.copy(alpha = bloom * a), r * (2.3f + 5f * (1f - bloom)), p, style = Stroke(3.dp.toPx() * bloom + 0.5f))
                if (i == cur && !solved) drawCircle(TURQ.copy(alpha = 0.85f * a), r * 2.9f, p, style = Stroke(2.dp.toPx()))
                if (!solved) {
                    // Dots under the star: links it can still send (full) and links it already sent (hollow).
                    val dotR = 3.dp.toPx(); val gap = 9.dp.toPx()
                    val y = p.y + r * 2.3f + 9.dp.toPx() + (if (s.need > 1) 4.dp.toPx() else 0f)
                    val used = board.used(i)
                    for (q in 0 until s.cap) {
                        val dp = Offset(p.x + (q - (s.cap - 1) / 2f) * gap, y)
                        if (q < s.cap - used) drawCircle(col.copy(alpha = a), dotR, dp)
                        else drawCircle(col.copy(alpha = 0.55f * a), dotR, dp, style = Stroke(1.2.dp.toPx()))
                    }
                    // Double-ringed stars: small marks above for the links they still need.
                    if (s.need > 1 && !on) {
                        val got = board.incoming(i)
                        val yy = p.y - r * 2.3f - 12.dp.toPx()
                        for (q in 0 until s.need) {
                            val dp = Offset(p.x + (q - (s.need - 1) / 2f) * gap, yy)
                            if (q < got) drawCircle(col.copy(alpha = a), dotR, dp)
                            else drawCircle(col.copy(alpha = 0.7f * a), dotR, dp, style = Stroke(1.2.dp.toPx()))
                        }
                    }
                }
            }
            if (flash.value > 0f) drawRect(GOLD.copy(alpha = 0.22f * flash.value))
        }

        // Top: the rule for this circle, or the constellation's name once it is whole.
        if (!solved) Column(Modifier.align(Alignment.TopCenter).padding(top = 14.dp, start = 72.dp, end = 72.dp)
            .background(KitInk, RoundedCornerShape(10.dp)).padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            introFor(level).forEach { line ->
                Text(rich(line), fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 21.sp, textAlign = TextAlign.Center)
            }
        }
        if (solved) Column(Modifier.align(Alignment.TopCenter).padding(top = 22.dp).graphicsLayer {
            alpha = nameIn.value; translationY = (1f - nameIn.value) * 12.dp.toPx()
        }, horizontalAlignment = Alignment.CenterHorizontally) {
            Text(lv.title, style = TextStyle(color = Kit.Gold, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 36.sp, shadow = Kit.Shade))
            Text(lv.about, style = TextStyle(color = Parch.Ink, fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, shadow = Kit.Shade))
        }
        // Lit stars counter: pops a little each time one lights.
        if (!solved) {
            val pop = litAt.maxOrNull()?.let { ((now - it) / 350f).let { k -> if (k in 0f..1f) 1f + 0.25f * (1f - k) else 1f } } ?: 1f
            Text("★ $litCount / $n", Modifier.align(Alignment.TopEnd).padding(top = 18.dp, end = 16.dp)
                .graphicsLayer { scaleX = pop; scaleY = pop }
                .background(KitInk, RoundedCornerShape(10.dp)).padding(horizontal = 12.dp, vertical = 6.dp),
                color = Kit.Gold, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
        // Toast: why a link was refused, hints, the stuck note.
        toast?.let { (msg, t0) ->
            val age = now - t0
            if (age < 3200 && !solved) {
                val al = (if (age < 200) age / 200f else if (age > 2700) (3200 - age) / 500f else 1f).coerceIn(0f, 1f)
                Text(rich(msg), Modifier.align(Alignment.BottomCenter).padding(bottom = 74.dp, start = 24.dp, end = 24.dp)
                    .graphicsLayer { alpha = al; translationY = (1f - al) * 10.dp.toPx() }
                    .background(KitInk, RoundedCornerShape(10.dp)).padding(horizontal = 14.dp, vertical = 8.dp),
                    fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, textAlign = TextAlign.Center)
            }
        }
        // Bottom: Hint, Undo, Reset (Undo glows when the board can't be solved any more).
        if (!solved) Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KitButton("Hint", height = 44.dp, fontSize = 18) { lastAct = now; askHint() }
            if (links.isNotEmpty()) KitButton("↶ Undo", height = 44.dp, fontSize = 18, glow = hintUndo) { undo() }
            if (links.isNotEmpty()) KitButton("↺ Reset", height = 44.dp, fontSize = 18) {
                links = emptyList(); Sfx.play(R.raw.sfx_click, 0.5f); lastAct = now
            }
        }
        if (onClose != null && !solved) Box(Modifier.align(Alignment.TopStart).padding(12.dp).size(48.dp).clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.45f)).clickable { onClose() }, contentAlignment = Alignment.Center) {
            Text("✕", color = Color(0xFFF3E6C8), fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}
