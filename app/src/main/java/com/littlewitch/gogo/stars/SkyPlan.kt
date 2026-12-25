package com.littlewitch.gogo

/**
 * Which constellation belongs where (2026-12-24). Pure Kotlin, shared with the level generator: it reads this plan to know
 * how early each puzzle can be met, so every town's puzzles exist for every point of the difficulty curve.
 *
 * The curve counts MAIN puzzles solved (one per magic circle). Kamon's four circles come first, in order. After that the
 * player picks the next town among the ones the ley lines reach, so a town's circle can be met early or late: its puzzle
 * is made for each stage from the earliest possible one to the last.
 *
 * All 88 constellations are used once: town circles (main), town stories (side), one hard optional sky per town (hard),
 * the magic chest's lock (Corona Borealis), and Cassiopeia, a sky for Tonight's sky and the Star Atlas ([BONUS]).
 *
 * The Atelier's circle is the Summer Triangle (Lg1), as in the prologue (2026-12-25, C6 of the transitions review: each
 * circle has its own constellation). It used to be Cassiopeia. Its puzzle is made by hand in the generator's Main.kt.
 */
object SkyPlan {
    enum class Region { ASH, FOREST, BLOSSOM, COAST, SNOW }

    class Town(val id: Int, val region: Region, val mains: List<String>, val hard: String, val sides: List<String>)

    /** Town ids are the atlas's (Atlas.NAMES). Mains: one per magic circle, in the order of the town's scenes. */
    val TOWNS: List<Town> = listOf(
        Town(9, Region.ASH, listOf(ATELIER, "UMi", "Lyr", "Cyg"), "Dra", listOf("Sge", "Vul")),
        Town(8, Region.FOREST, listOf("Ori", "Gem", "BDr", "Leo"), "Hya", listOf("LMi", "CVn")),
        Town(11, Region.COAST, listOf("Aql", "Cru", "Peg", "And"), "Eri", listOf("Equ", "Tri")),
        Town(14, Region.FOREST, listOf("Sco"), "Sgr", listOf("Lib", "Ara")),
        Town(10, Region.FOREST, listOf("Lup"), "Cen", listOf("Nor", "Cir")),
        Town(21, Region.FOREST, listOf("Crv"), "Oph", listOf("Crt", "Sex")),
        Town(20, Region.FOREST, listOf("Lep"), "Ser", listOf("Col", "Cae")),
        Town(13, Region.SNOW, listOf("Aur"), "CMa", listOf("CMi")),
        Town(22, Region.COAST, listOf("Del"), "Psc", listOf("PsA", "Scl")),
        Town(12, Region.SNOW, listOf("Cep"), "Lyn", listOf("Men")),
        Town(19, Region.FOREST, listOf("Mon"), "Cap", listOf("Com")),
        Town(3, Region.FOREST, listOf("Boo"), "Aqr", listOf("Ant", "Mic")),
        Town(18, Region.SNOW, listOf("Tau"), "Ari", listOf("Pic")),
        Town(24, Region.COAST, listOf("Vel"), "Pup", listOf("Pyx", "Vol")),
        Town(16, Region.SNOW, listOf("Per"), "Lac", listOf("Sct")),
        Town(23, Region.COAST, listOf("Cet"), "Hyi", listOf("For")),
        Town(2, Region.FOREST, listOf("Her"), "CrA", listOf("Hor")),
        Town(4, Region.BLOSSOM, listOf("Gru"), "Tuc", listOf("Mus")),
        Town(5, Region.BLOSSOM, listOf("Phe"), "Ind", listOf("Ret")),
        Town(6, Region.BLOSSOM, listOf("Pav"), "Aps", listOf("Tel")),
        Town(7, Region.COAST, listOf("Car"), "Dor", emptyList()),
        Town(1, Region.FOREST, listOf("Vir"), "Cnc", listOf("Cha")),
        Town(15, Region.SNOW, listOf("Cam"), "Oct", emptyList()),
        Town(17, Region.SNOW, listOf("UMa"), "TrA", emptyList()),
    )

    /** The Atelier's circle: the Summer Triangle, the prologue's own constellation (a story code, not one of the 88). */
    const val ATELIER = "Lg1"

    /** Constellations with no circle or quest of their own: drawn as Tonight's sky, a star from the road, in the Atlas. */
    val BONUS: List<String> = listOf("Cas")

    /** The chest's lock. */
    const val CHEST = "CrB"
    const val HOME = 9

    /** Ley line roads between towns (the atlas draws these). */
    val ROADS: List<Pair<Int, Int>> = listOf(
        9 to 8, 9 to 11, 9 to 14, 8 to 10, 10 to 11, 14 to 13, 13 to 12, 14 to 20, 11 to 21, 21 to 22, 20 to 22,
        20 to 19, 19 to 18, 10 to 3, 3 to 4, 4 to 5, 4 to 6, 5 to 7, 3 to 2, 2 to 1, 18 to 16, 16 to 15, 16 to 17,
        22 to 24, 24 to 23,
    )

    fun town(id: Int): Town? = TOWNS.firstOrNull { it.id == id }
    fun neighbours(id: Int): List<Int> = ROADS.mapNotNull { (a, b) -> if (a == id) b else if (b == id) a else null }

    /** Every main puzzle in the game. */
    val TOTAL_MAIN: Int = TOWNS.sumOf { it.mains.size }
    val LAST_STAGE: Int get() = TOTAL_MAIN - 1

    /** The fewest main puzzles a player can have solved on arriving in each town (Kamon = 0): a town opens once a
     * neighbour has all its circles awake. */
    val arrival: Map<Int, Int> by lazy {
        val d = HashMap<Int, Int>().apply { TOWNS.forEach { put(it.id, Int.MAX_VALUE) }; put(HOME, 0) }
        val todo = HashSet(TOWNS.map { it.id })
        while (todo.isNotEmpty()) {
            val u = todo.minByOrNull { d[it]!! }!!
            todo.remove(u)
            val du = d[u]!!
            if (du == Int.MAX_VALUE) break
            val done = du + town(u)!!.mains.size
            for (v in neighbours(u)) if (v in todo && done < d[v]!!) d[v] = done
        }
        d
    }

    /** Where a constellation is used: (town, kind, index in its list). */
    fun roleOf(code: String): Triple<Int, SkyKind, Int>? {
        if (code == CHEST) return Triple(HOME, SkyKind.CHEST, 0)
        BONUS.indexOf(code).let { if (it >= 0) return Triple(HOME, SkyKind.SIDE, 2 + it) }
        for (t in TOWNS) {
            t.mains.indexOf(code).let { if (it >= 0) return Triple(t.id, SkyKind.MAIN, it) }
            if (t.hard == code) return Triple(t.id, SkyKind.CHALLENGE, 0)
            t.sides.indexOf(code).let { if (it >= 0) return Triple(t.id, SkyKind.SIDE, it) }
        }
        return null
    }

    /** The stages a constellation's puzzles are made for. Kamon's circles have one fixed stage each. */
    fun stagesOf(code: String): IntRange? {
        val (town, kind, k) = roleOf(code) ?: return null
        val a = arrival[town] ?: return null
        return when (kind) {
            SkyKind.MAIN -> if (town == HOME) (a + k)..(a + k) else (a + k)..LAST_STAGE
            SkyKind.CHEST -> 1..1
            SkyKind.SIDE -> if (town == HOME) (1 + k)..LAST_STAGE else (a + 1)..LAST_STAGE
            SkyKind.CHALLENGE -> (if (town == HOME) 4 else a + 1)..LAST_STAGE
            SkyKind.STORY -> 0..0
        }
    }

    /**
     * The rule each main stage teaches (Raphael, 2026-12-24: the coolest rules come first). The prologue's circles teach
     * the basics ([BASICS]): linking, dots, and turning the sky to find a star hidden behind another. The Atelier's
     * circle (the Summer Triangle again, 2026-12-25) brings no new rule; the cave, the Observatory and the tea garden
     * bring the red crystal, the planet and the alignment. The first new town brings the colours, the next circle the
     * burst star (it was Kamon's fourth lesson until 2026-12-25); the quieter rules come later, one every other circle.
     */
    val TEACH: Map<Mech, Int> = linkedMapOf(
        Mech.CRYSTAL to 1, Mech.PLANET to 2, Mech.ALIGN to 3, Mech.COLOUR to 4, Mech.BURST to 5, Mech.TWIN to 6,
        Mech.COMET to 8, Mech.NEBULA to 10, Mech.EMERALD to 12, Mech.BLINK to 14, Mech.WHITE to 16, Mech.DOUBLE to 18,
        Mech.SOURCES to 20, Mech.GIFT to 22, Mech.ORDER to 24,
    )

    /** What the prologue teaches before any main circle. */
    val BASICS: Set<Mech> = setOf(Mech.LINK, Mech.DOTS, Mech.DEAD, Mech.BEHIND)

    /** The curve of builds 630 to 649 (2026-12-24 morning), only to know which lessons an older save has already had. */
    val OLD_TEACH: Map<Mech, Int> = mapOf(
        Mech.DEAD to 0, Mech.COLOUR to 1, Mech.WHITE to 2, Mech.DOUBLE to 3, Mech.SOURCES to 4, Mech.TWIN to 5,
        Mech.CRYSTAL to 7, Mech.BURST to 9, Mech.EMERALD to 11, Mech.GIFT to 13, Mech.BLINK to 15, Mech.PLANET to 17,
        Mech.ORDER to 19, Mech.NEBULA to 21, Mech.COMET to 23, Mech.ALIGN to 25,
    )

    /** The mechanics a player has met after solving [solved] main puzzles. */
    fun known(solved: Int): Set<Mech> = BASICS + TEACH.filter { it.value < solved }.keys
}
