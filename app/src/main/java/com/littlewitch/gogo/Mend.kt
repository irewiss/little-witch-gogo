package com.littlewitch.gogo

import android.content.Context
import androidx.compose.ui.graphics.ImageBitmap

/**
 * The Mending Circle (Raphael, 2026-12-09; design doc "Gogo: the scene-unlock loop").
 * Every Scene except the Atelier and the Hidden Scenes starts under ash. Turquoise crystals set into the Scene's
 * Magic Circle clear it in three stages, outward from the circle. A fully mended Scene gives finds one rarity better.
 * The Tea Garden keeps its own paintings and its story: its last stage also needs the three cuttings and the two people.
 */
object Mend {
    const val STAGES = 3
    private val COSTS = listOf(3, 6, 9)
    /** The Tea Garden's stages add up to Chapter 1's ten turquoise crystals; the first costs 1, for the tutorial. */
    private val TEA_COSTS = listOf(1, 4, 5)
    private val TEA_GIVEN = listOf(0, 1, 5, 10)

    private fun prefs(ctx: Context) = ctx.getSharedPreferences("gogo_mend", Context.MODE_PRIVATE)

    /** Saves from before the ash keep their Scenes clean (the Tea Garden still follows the story). */
    fun migrate(ctx: Context) {
        val p = prefs(ctx)
        if (!p.contains("oldSave")) p.edit().putBoolean("oldSave", Chapter.started(ctx)).apply()
    }

    fun reset(ctx: Context) = prefs(ctx).edit().clear().putBoolean("oldSave", false).apply()

    /** Scenes that never had ash: Gogo's home, the Trail, and the Hidden Scenes. */
    fun mendable(p: Place): Boolean {
        if (p == Places.ATELIER || p == Places.TRAIL) return false
        val loc = Atlas.locationOf(p) ?: return false
        return p != loc.hidden
    }

    fun stage(ctx: Context, p: Place): Int {
        if (!mendable(p)) return STAGES
        if (p == Places.TEA_GARDEN) {
            if (Chapter.complete(ctx)) return STAGES
            val g = Chapter.turquoiseGiven(ctx)
            // Ten crystals given: the circle's part is done; the story (cuttings, memories, beat 13) does the rest.
            return TEA_GIVEN.indexOfLast { g >= it }.coerceIn(0, STAGES)
        }
        if (prefs(ctx).getBoolean("oldSave", false)) return STAGES
        return prefs(ctx).getInt(p.id, 0).coerceIn(0, STAGES)
    }

    fun full(ctx: Context, p: Place) = stage(ctx, p) >= STAGES

    /** Turquoise for the next stage, or null when the Scene is mended. */
    fun cost(ctx: Context, p: Place): Int? {
        val s = stage(ctx, p)
        if (s >= STAGES) return null
        return if (p == Places.TEA_GARDEN) TEA_COSTS[s] else COSTS[s]
    }

    /** What stops the next stage, in plain words, or null when Gogo can do it now. */
    fun blocker(ctx: Context, p: Place): String? {
        val c = cost(ctx, p) ?: return "This place is mended."
        if (p == Places.TEA_GARDEN) {
            if (!Chapter.done(ctx, "2")) return "Gogo hasn't told you about the garden yet."
            if (stage(ctx, p) == STAGES - 1 && !(Chapter.cuttings(ctx) == 3 && Chapter.peopleRemembered(ctx) == 2))
                return "The last stage also needs the three tea cuttings and the two people Gogo remembers."
        }
        val have = GogoLog.turquoiseCrystals(ctx)
        if (have < c) return "Needs $c turquoise crystals. You have $have."
        return null
    }

    /** Sets the next stage's crystals into the circle. Returns the new stage, or null when it can't. */
    @Synchronized
    fun mend(ctx: Context, p: Place): Int? {
        if (blocker(ctx, p) != null) return null
        val c = cost(ctx, p) ?: return null
        if (!GogoLog.spendTurquoise(ctx, c)) return null
        val now = System.currentTimeMillis()
        val next: Int
        if (p == Places.TEA_GARDEN) {
            next = stage(ctx, p) + 1
            Chapter.setTurquoiseGiven(ctx, TEA_GIVEN[next])
        } else {
            next = stage(ctx, p) + 1
            prefs(ctx).edit().putInt(p.id, next).apply()
        }
        GogoLog.log(ctx, LogEntry(now, Kind.CHEST, "$c turquoise crystals",
            if (next >= STAGES) "Gogo set $c turquoise crystals into the Magic Circle of ${p.name}. The last of the ash is gone. The place is mended."
            else "Gogo set $c turquoise crystals into the Magic Circle of ${p.name}. The ash pulled back from the circle (stage $next of $STAGES)."))
        // Loot caps follow the mended state.
        if (Atlas.lastScene(ctx) == p) Atlas.setScene(ctx, p)
        return next
    }

    /**
     * How far the clearing reaches from the circle, in multiples of the circle's x radius, for [stage].
     * Stage 0: nothing cleared. Stage 3: no ash at all (null).
     */
    fun clearReach(stage: Int): Float? = when (stage) {
        0 -> 0f
        1 -> 1.5f
        2 -> 3.2f
        else -> null
    }

    /** Raphael's ash painting for [p] when it exists (assets/places/ash/<id>.webp); null means the placeholder. */
    fun loadAshArt(ctx: Context, p: Place): ImageBitmap? =
        runCatching { loadAssetBitmap(ctx, "places/ash/${p.id}.webp") }.getOrNull()

    /** Gogo's line after a stage. In Kamouhnarimon the ash came from the Kettle when it erupted (Raphael, 2026-12-09: Book 1). */
    fun line(p: Place, stage: Int): String = when {
        Atlas.locationOf(p)?.id == Atlas.HOME_ID && stage == 1 ->
            "This ash came down when the Kettle erupted. I never found the time to clear it. Now we're clearing it together."
        stage >= STAGES -> listOf(
            "Look at it. This is what ${p.name} looked like before. I'd almost forgotten.",
            "There. ${p.name} is mended. It feels like the place can breathe again.",
        ).random()
        else -> listOf(
            "The ash is pulling back. There's still a lot of it, but we've started.",
            "See the ground around the circle? That's the real colour. More turquoise, and it keeps going.",
        ).random()
    }
}
