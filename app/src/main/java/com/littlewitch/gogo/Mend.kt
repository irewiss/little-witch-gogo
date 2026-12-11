package com.littlewitch.gogo

import android.content.Context
import androidx.compose.ui.graphics.ImageBitmap

/**
 * The Mending Circle (Raphael, 2026-12-09; design doc "Gogo: the scene-unlock loop").
 * Every Scene except the Atelier and the Hidden Scenes starts under ash. Turquoise crystals set into the Scene's
 * Magic Circle clear it in three stages, outward from the circle. A fully mended Scene gives finds one rarity better.
 * The Tea Garden keeps its own paintings and its story: its last stage also needs the three Tea Seeds and the two people.
 */
object Mend {
    const val STAGES = 3
    private val COSTS = listOf(3, 6, 9)
    /** The Tea Garden's stages add up to Chapter 1's ten turquoise crystals; the first costs 1, for the tutorial. */
    private val TEA_COSTS = listOf(1, 4, 5)
    private val TEA_GIVEN = listOf(0, 1, 5, 10)

    private fun prefs(ctx: Context) = ctx.getSharedPreferences("gogo_mend", Context.MODE_PRIVATE)

    /**
     * What happened to a Scene (Raphael, 2026-12-09): outdoor Scenes are under ash, indoor Scenes are a mess
     * (dust, rubble, broken things), and the grove is a living place that has wilted. Same circle, same stages:
     * only the art, the words and Gogo's animation change.
     */
    enum class Damage(val action: String, val done: String, val noun: String, val anim: Anim, val tint: Long) {
        ASH("Sweep away the ash", "swept clean", "ash", Anim.PURIFY, 0xFF5E5852),
        MESS("Tidy and repair", "repaired", "mess", Anim.SWEEP, 0xFF6B5E50),
        LIVING("Heal the grove", "healed", "wilting", Anim.CIRCLE_SPELL, 0xFF6E5A2E),
    }

    fun damage(p: Place): Damage = when {
        p == Places.GROVE -> Damage.LIVING
        Places.isOutdoor(p) -> Damage.ASH
        else -> Damage.MESS
    }

    /** Saves from before the ash keep their Scenes clean (the Tea Garden still follows the story). */
    fun migrate(ctx: Context) {
        val p = prefs(ctx)
        if (!p.contains("oldSave")) p.edit().putBoolean("oldSave", Tutorial.oldSave(ctx)).apply()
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

    /** Sets a Scene's stage directly (the tutorial: purifying the Scene's own red crystal cleans it). */
    fun setStage(ctx: Context, p: Place, stage: Int) {
        if (!mendable(p)) return
        val st = stage.coerceIn(0, STAGES)
        if (p == Places.TEA_GARDEN) Chapter.setTurquoiseGiven(ctx, maxOf(Chapter.turquoiseGiven(ctx), TEA_GIVEN[st]))
        else prefs(ctx).edit().putInt(p.id, maxOf(st, prefs(ctx).getInt(p.id, 0))).apply()
        if (Atlas.lastScene(ctx) == p) Atlas.setScene(ctx, p)
    }

    /** Turquoise for the next stage, or null when the Scene is mended. */
    fun cost(ctx: Context, p: Place): Int? {
        val s = stage(ctx, p)
        if (s >= STAGES) return null
        return if (p == Places.TEA_GARDEN) TEA_COSTS[s] else COSTS[s]
    }

    /** What stops the next stage, in plain words, or null when Gogo can do it now. */
    fun blocker(ctx: Context, p: Place): String? {
        val c = cost(ctx, p) ?: return "This place is already restored."
        storyBlocker(ctx, p)?.let { return it }
        val have = GogoLog.turquoiseCrystals(ctx)
        if (have < c) return "Needs $c turquoise crystals. You have $have."
        return null
    }

    /** What the story still needs before the next stage, apart from turquoise (only the Tea Garden has any). */
    fun storyBlocker(ctx: Context, p: Place): String? {
        if (p != Places.TEA_GARDEN || cost(ctx, p) == null) return null
        if (!Chapter.done(ctx, "2")) return "Gogo hasn't told you about the garden yet."
        if (stage(ctx, p) == STAGES - 1 && !(Chapter.cuttings(ctx) == 3 && Chapter.peopleRemembered(ctx) == 2))
            return "The last stage also needs the three Tea Seeds and the two people Gogo remembers."
        return null
    }

    /** Turquoise a Scene needs from stage 0 to fully restored (the Tea Garden: its last two stages, after the tutorial's). */
    fun fullCost(p: Place): Int = if (p == Places.TEA_GARDEN) TEA_COSTS.drop(1).sum() else COSTS.sum()

    /** Sets the next stage's crystals into the circle. Returns the new stage, or null when it can't. */
    @Synchronized
    fun mend(ctx: Context, p: Place): Int? {
        if (blocker(ctx, p) != null) return null
        val c = cost(ctx, p) ?: return null
        if (GogoLog.turquoiseCrystals(ctx) < c) return null
        val now = GameClock.now()
        val next: Int
        // The stage is saved before the crystals are spent: a crash in between favours the player.
        if (p == Places.TEA_GARDEN) {
            next = stage(ctx, p) + 1
            Chapter.setTurquoiseGiven(ctx, TEA_GIVEN[next])
        } else {
            next = stage(ctx, p) + 1
            prefs(ctx).edit().putInt(p.id, next).apply()
        }
        GogoLog.spendTurquoise(ctx, c)
        val what = when (damage(p)) {
            Damage.ASH -> if (next >= STAGES) "The last of the ash is gone." else "The ash pulled back from the circle"
            Damage.MESS -> if (next >= STAGES) "The last of the rubble and dust is gone, and the broken things are whole again." else "The rubble and dust around the circle are cleared, and what was broken there is mended"
            Damage.LIVING -> if (next >= STAGES) "Every branch is green again." else "Green came back to the roots and branches around the circle"
        }
        GogoLog.log(ctx, LogEntry(now, Kind.CHEST, "$c turquoise crystals",
            if (next >= STAGES) "Gogo set $c turquoise crystals into the Magic Circle of ${p.inText}. $what ${p.name} is ${damage(p).done}."
            else "Gogo set $c turquoise crystals into the Magic Circle of ${p.inText}. $what (stage $next of $STAGES)."))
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
    fun line(p: Place, stage: Int): String {
        val home = Atlas.locationOf(p)?.id == Atlas.HOME_ID
        if (stage >= STAGES) return when (damage(p)) {
            Damage.LIVING -> "Listen. The leaves are moving again. This grove is alive, and it's going to stay that way."
            else -> listOf(
                "Look at it. This is what ${p.inText} looked like before. I'd almost forgotten.",
                "There. ${p.name} is ${damage(p).done}. It feels like the place can breathe again.",
            ).random()
        }
        return when (damage(p)) {
            Damage.ASH -> if (home && stage == 1)
                "This ash came down when the Kettle erupted. I never found the time to clear it. Now we're clearing it together."
            else listOf(
                "The ash is pulling back. There's still a lot of it, but we've started.",
                "See the ground around the circle? That's the real colour. More turquoise, and it keeps going.",
            ).random()
            Damage.MESS -> if (home && stage == 1)
                "Nobody has tidied in here since everyone was taken. I kept meaning to. It felt wrong to do it alone."
            else listOf(
                "One corner done. The turquoise mends what's broken; I do the sweeping.",
                "Less dust, fewer broken pieces. It's starting to look like somebody lives here.",
            ).random()
            Damage.LIVING -> listOf(
                "The roots near the circle are drinking again. I can feel it in the ground.",
                "Green leaves, right around the circle. The rest of the grove is watching.",
            ).random()
        }
    }
}
