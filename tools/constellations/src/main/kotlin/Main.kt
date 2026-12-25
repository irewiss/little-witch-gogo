package gen

import com.littlewitch.gogo.SkyBook
import com.littlewitch.gogo.SkyKind
import com.littlewitch.gogo.SkyPlan
import com.littlewitch.gogo.SkySolver
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.Future

/** The prologue's and Kamon story's circles (2026-12-22; the shield and the seal 2026-12-24), old level index = story stage. [behind] = the star this one hides
 * right behind (same chart place, farther away): the Pointers teach turning the sky with one (2026-12-24). */
class OldS(val name: String, val x: Float, val y: Float, val z: Float, val cap: Int, val col: Int, val need: Int, val src: Boolean = false,
           val behind: Int = -1, /** Only in the game's Atelier circle ([ATELIER_MAIN]), not in the story's puzzle. */ val gameOnly: Boolean = false)
class OldLv(val title: String, val about: String, val stars: List<OldS>, val lines: List<Pair<Int, Int>>)

val OLD = listOf(
    OldLv("The Pointers", "Dubhe and Merak point to the North Star.", listOf(
        OldS("Dubhe", -0.963f, -0.500f, 0.80f, 1, 0, 1, true), OldS("Merak", 0.963f, 0.500f, -0.80f, 1, 0, 1),
        OldS("Phecda", 0.963f, 0.500f, 0.55f, 0, 0, 1, behind = 1)), listOf(0 to 1)),
    OldLv("The Summer Triangle", "Three bright stars of summer nights.", listOf(
        OldS("Vega", -0.417f, -0.500f, -0.34f, 2, 0, 1, true), OldS("Deneb", -0.893f, 0.500f, 0.80f, 0, 0, 1),
        OldS("Altair", 0.893f, 0.428f, -0.80f, 0, 0, 1),
        // The game's Atelier circle (2026-12-25): Albireo hides right behind Vega, so the sky has to be turned once.
        OldS("Albireo", -0.417f, -0.500f, 0.70f, 0, 0, 1, gameOnly = true)), listOf(0 to 1, 1 to 2, 2 to 0)),
    OldLv("Cassiopeia", "The Queen on her throne.", listOf(
        OldS("Caph", 1.000f, -0.108f, -0.80f, 0, 0, 1), OldS("Schedar", 0.509f, 0.463f, 0.09f, 2, 0, 1, true),
        OldS("Navi", 0.059f, -0.091f, 0.80f, 1, 0, 1), OldS("Ruchbah", -0.474f, 0.052f, -0.40f, 1, 0, 1),
        OldS("Segin", -1.000f, -0.463f, 0.50f, 0, 0, 1)), listOf(0 to 1, 1 to 2, 2 to 3, 3 to 4)),
    OldLv("Ursa Minor", "The Little Bear. Its brightest star is the North Star.", listOf(
        OldS("Polaris", -0.978f, -0.500f, 0.61f, 1, 0, 1, true), OldS("Yildun", -0.679f, -0.160f, -0.25f, 1, 0, 1),
        OldS("Epsilon", -0.256f, 0.152f, 0.23f, 1, 0, 1), OldS("Zeta", 0.301f, 0.196f, 0.40f, 2, 0, 1),
        OldS("Eta", 0.372f, 0.500f, -0.80f, 1, 0, 1), OldS("Pherkad", 0.978f, 0.344f, 0.80f, 0, 0, 1),
        OldS("Kochab", 0.816f, 0.022f, -0.52f, 1, 0, 1), OldS("19 UMi", 0.372f, 0.500f, 0.50f, 0, 0, 1, behind = 4)),
        listOf(0 to 1, 1 to 2, 2 to 3, 3 to 4, 4 to 5, 5 to 6, 6 to 3)),
    // The giant shield in the fight (2026-12-24): the player guides her light along it. Every star can send one link, so
    // any order works and it can't go wrong in the middle of the fight.
    OldLv("The Shield", "Scutum, five faint stars beside the Eagle.", listOf(
        OldS("Beta", 0.911f, -0.493f, 0.22f, 1, 0, 1), OldS("R Scuti", 0.578f, -0.500f, 0.32f, 1, 0, 1),
        OldS("HIP 92814", -0.911f, -0.496f, 0.50f, 1, 0, 1), OldS("Gamma", -0.558f, 0.500f, -0.34f, 1, 0, 1),
        OldS("Alpha", 0.335f, 0.072f, -0.80f, 2, 0, 1, true)), listOf(4 to 0, 1 to 2, 3 to 2, 0 to 1, 3 to 4)),
    // Gogo's seal on the hiding place of Amasu's notes (2026-12-24): a quiet puzzle before the dragon. Zeta must be lit
    // before the stars without dots.
    OldLv("The Telescope", "Telescopium. Gogo's seal on Amasu's notes.", listOf(
        OldS("Alpha", 1.000f, -0.102f, -0.30f, 2, 0, 1, true), OldS("Epsilon", 0.762f, 0.421f, -0.08f, 0, 0, 1),
        OldS("Zeta", -0.236f, 0.107f, -0.80f, 2, 0, 1), OldS("Lambda", -1.000f, 0.024f, 0.27f, 0, 0, 1),
        OldS("Delta", 0.080f, -0.421f, 0.40f, 0, 0, 1)), listOf(0 to 1, 0 to 2)),
)

fun oldLines(): String = buildString {
    OLD.forEachIndexed { k, lv ->
        val code = "Lg$k"
        append("C $code|${lv.title}|${lv.about}\n")
        lv.stars.forEach { s -> append("S $code|${s.name}||${f3(s.x)}|${f3(s.y)}|${f2(s.z)}|2.00\n") }
        append("L $code|" + lv.lines.joinToString(" ") { "${it.first}.${it.second}" } + "\n")
        val stars = lv.stars.withIndex().filter { !it.value.gameOnly }.joinToString(" ") { (i, s) ->
            "$i.${when (s.col) { 1 -> "g"; 2 -> "b"; else -> "w" }}.${s.cap}.${s.need}.${if (s.src) 1 else 0}"
        }
        val hides = lv.stars.withIndex().filter { it.value.behind >= 0 && !it.value.gameOnly }.map { (i, s) -> "hb=$i.${s.behind}" }
        val mechs = buildList {
            add("link"); add("dots")
            if (lv.stars.any { it.cap == 0 && !it.gameOnly }) add("dead")
            if (hides.isNotEmpty()) add("behind")
            if (lv.stars.any { it.col != 0 }) add("col")
            if (lv.stars.any { it.need > 1 }) add("dbl")
            if (lv.stars.count { it.src } > 1) add("src2")
        }.joinToString(",")
        // The first circle of the game teaches turning the sky (CirclePuzzle shows its lesson step by step).
        val teach = if (k == 0) "behind" else "-"
        append("P story.$k|$code|story|$k|$teach|$mechs|$stars|${hides.joinToString(" ")}|\n")
    }
    append(ATELIER_MAIN).append('\n')
}

/**
 * The game's Atelier circle (SkyPlan.ATELIER, stage 0), made by hand (2026-12-25): the Summer Triangle again, as in the
 * prologue, with no new rule. This time Vega lights Deneb and Altair, and Altair lights Albireo, hidden behind Vega.
 * Stars: i.colour.cap.need.source (indices of the Lg1 stars).
 */
const val ATELIER_MAIN = "P Lg1.main.0|Lg1|main|0|-|link,dots,dead,behind|0.w.2.1.1 1.w.0.1.0 2.w.1.1.0 3.w.0.1.0|hb=3.0|0>1 0>2 2>3"

fun main(args: Array<String>) {
    val out = File(args.getOrNull(0) ?: "../../app/src/main/assets/stars/skies.txt")
    val only = args.getOrNull(1)?.split(',')?.toSet()
    // Story codes (Lg*) are made by hand above, not from the star charts.
    val codes = (SkyPlan.TOWNS.flatMap { it.mains + it.hard + it.sides } + SkyPlan.CHEST + SkyPlan.BONUS).filter { !it.startsWith("Lg") }.toSet()
    // MAXSTAGE=n: only the puzzles of stages 0 to n (to remake the start of the curve without touching the rest).
    val maxStage = System.getenv("MAXSTAGE")?.toIntOrNull() ?: Int.MAX_VALUE
    val lays = loadLays(System.getenv("LAYOUT") ?: "data/layout.json", codes)
    val missing = codes - lays.keys
    if (missing.isNotEmpty()) println("MISSING layouts: $missing")
    val jobs = ArrayList<Triple<String, SkyKind, Int>>()
    for (code in codes.sorted()) {
        if (only != null && code !in only) continue
        val (_, kind, _) = SkyPlan.roleOf(code) ?: continue
        val range = SkyPlan.stagesOf(code) ?: continue
        for (s in range) {
            if (s > maxStage) continue
            // Optional skies (stories, hard ones) change every other stage; main circles have one for every stage.
            if (kind != SkyKind.MAIN && kind != SkyKind.CHEST && s != range.first && (s - range.first) % 2 == 1 && s != range.last) continue
            jobs += Triple(code, kind, s)
        }
    }
    println("${jobs.size} puzzles to make, ${SkyPlan.TOTAL_MAIN} main circles, arrival ${SkyPlan.arrival.toSortedMap()}")
    val pool = Executors.newFixedThreadPool(4)
    val t0 = System.currentTimeMillis()
    val futures: List<Pair<Triple<String, SkyKind, Int>, Future<Pair<String?, String>>>> = jobs.map { j ->
        j to pool.submit<Pair<String?, String>> {
            val log = StringBuilder()
            val line = try { makePuzzle(lays[j.first]!!, j.second, j.third, log) } catch (e: Throwable) { log.append("ERR $j $e\n"); null }
            line to log.toString()
        }
    }
    val lines = ArrayList<String>()
    var done = 0
    for ((_, f) in futures) {
        val (line, log) = f.get()
        print(log)
        if (line != null) lines += line
        done++
        if (done % 50 == 0) println("... $done/${jobs.size} in ${(System.currentTimeMillis() - t0) / 1000}s")
    }
    pool.shutdown()
    val text = buildString {
        append("# Little Witch Gogo: magic circle constellations. Made by tools/constellations (do not edit by hand).\n")
        append("# Star positions: Stellarium modern sky culture figures + HYG v4.1 field stars. ${lines.size} puzzles.\n")
        append(oldLines())
        lays.values.sortedBy { it.code }.forEach { append(it.conText) }
        lines.forEach { append(it).append('\n') }
    }
    out.parentFile.mkdirs()
    out.writeText(text)
    // Round trip: every puzzle parses and its stored solution works.
    val book = SkyBook.parse(text)
    var bad = 0
    for (e in book.entries()) {
        val sky = book.build(e)
        if (sky == null) { println("PARSE FAIL ${e.id}"); bad++; continue }
        if (e.kind == SkyKind.STORY) {
            if (SkySolver.solve(sky, 100_000) == null) { println("STORY UNSOLVABLE ${e.id}"); bad++ }
            if (!hiddenOk(sky)) { println("HIDDEN FAIL ${e.id}"); bad++ }
            continue
        }
        val b = com.littlewitch.gogo.SkyBoard.of(sky, sky.solution)
        if (!b.solved() || b.links.size != sky.solution.size) { println("SOLUTION FAIL ${e.id}"); bad++ }
        if (!hiddenOk(sky)) { println("HIDDEN FAIL ${e.id}"); bad++ }
    }
    println("wrote ${out.path}: ${book.size} puzzles, ${text.length / 1024} KB, $bad bad, ${(System.currentTimeMillis() - t0) / 1000}s")
}

/** As the game reads it: each hidden star sits exactly on its front star at rest, farther away, and shows clear of every
 * star after a small turn of the sky. */
fun hiddenOk(sky: com.littlewitch.gogo.Sky): Boolean {
    val a = FloatArray(3); val b = FloatArray(3)
    for (h in 0 until sky.n) {
        val f = sky.behind[h]
        if (f < 0) continue
        val sh = sky.stars[h]; val sf = sky.stars[f]
        if (kotlin.math.abs(sh.x - sf.x) > 1e-4f || kotlin.math.abs(sh.y - sf.y) > 1e-4f || sh.z - sf.z < 0.9f) return false
        val clear = listOf(0.30f to 0f, -0.30f to 0f, 0f to 0.24f, 0f to -0.24f).any { (yw, pt) ->
            com.littlewitch.gogo.SkyCam.project(sh.x, sh.y, sh.z, yw, pt, a)
            (0 until sky.n).all { j ->
                if (j == h) return@all true
                val s = sky.stars[j]
                com.littlewitch.gogo.SkyCam.project(s.x, s.y, s.z, yw, pt, b)
                kotlin.math.hypot(a[0] - b[0], a[1] - b[1]) >= if (j == f) 0.14f else 0.10f
            }
        }
        if (!clear) return false
    }
    return true
}
