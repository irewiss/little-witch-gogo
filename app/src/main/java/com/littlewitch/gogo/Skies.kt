package com.littlewitch.gogo

import android.content.Context

/** The constellation puzzles of assets/stars/skies.txt (made by tools/constellations), read once. */
object Skies {
    @Volatile private var cached: SkyBook? = null

    fun book(ctx: Context): SkyBook = cached ?: synchronized(this) {
        cached ?: SkyBook.parse(ctx.applicationContext.assets.open("stars/skies.txt").bufferedReader().use { it.readText() }).also { cached = it }
    }

    /** The story's circles (0 the Pointers, 1 the Summer Triangle, 2 Cassiopeia (unused), 3 the Little Bear, 4 the Shield,
     * 5 the Telescope). The Atelier's circle in the game is the Summer Triangle too ([SkyPlan.ATELIER]). */
    fun story(ctx: Context, level: Int): Sky? = book(ctx).byId("story.$level")

    /**
     * How far the player has come: the main circles woken so far. Each new circle's puzzle is picked for this stage, so
     * the rules arrive one at a time (SkyPlan.TEACH) whatever order the towns are played in. Old saves count the same.
     */
    fun stage(save: Save): Int = World.allScenes.count { save.circleDone(it.place.id) }

    /** The constellation drawn on a place's circle (SkyPlan: its town's list, in the town's scene order). */
    fun codeOf(placeId: String): String? {
        val loc = World.locations.firstOrNull { l -> l.scenes.any { it.place.id == placeId } } ?: return null
        return SkyPlan.town(loc.id)?.mains?.getOrNull(loc.scenes.indexOfFirst { it.place.id == placeId })
    }

    /** The puzzle on a place's circle, at the player's stage; null for a place with no constellation. */
    fun forPlace(ctx: Context, placeId: String, save: Save): Sky? =
        codeOf(placeId)?.let { book(ctx).pickFor(it, SkyKind.MAIN, stage(save), seen(save)) }

    /** A town's story or hard sky, at the player's stage. */
    fun forQuest(ctx: Context, code: String, kind: SkyKind, save: Save): Sky? = book(ctx).pickFor(code, kind, stage(save), seen(save))

    /**
     * The puzzle rules this player has had (their lesson, or a solved puzzle that used them). Saves from before
     * 2026-12-24 15:00 UTC start with the lessons the old curve had given them at their stage ([SkyPlan.OLD_TEACH]), so
     * the rules that moved get their lesson when they first show up.
     */
    fun seen(save: Save): Set<Mech> {
        val stored = save.p.getStringSet(SEEN, null)
        if (stored != null) return stored.mapNotNull { Mech.of(it) }.toSet()
        val st = stage(save)
        val old = setOf(Mech.LINK, Mech.DOTS) + SkyPlan.OLD_TEACH.filter { it.value < st }.keys
        save.p.edit().putStringSet(SEEN, old.map { it.code }.toSet()).apply()
        return old
    }

    /** A puzzle was solved: its rules are known from now on. */
    fun markSeen(ctx: Context, sky: Sky) {
        val save = Save(ctx)
        val now = seen(save) + sky.mechs + listOfNotNull(sky.teach)
        save.p.edit().putStringSet(SEEN, now.map { it.code }.toSet()).apply()
    }

    private const val SEEN = "sky_seen"

    /** The rules a player knows once Kamon is restored (the developer menu's jumps skip its puzzles). */
    fun know(save: Save) = save.p.edit().putStringSet(SEEN, (seen(save) + SkyPlan.known(4)).map { it.code }.toSet()).apply()

    /** The magic chest's lock: the Northern Crown. */
    fun chest(ctx: Context): Sky? = book(ctx).pick(SkyPlan.CHEST, SkyKind.CHEST, 1)
}
