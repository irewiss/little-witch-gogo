package com.littlewitch.gogo

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.mutableIntStateOf
import org.json.JSONArray
import org.json.JSONObject
import kotlin.random.Random

/**
 * CRITTER RESCUE (Raphael, 2026-12-24: "make another mini game that fits the vibe... put it in the game... in the other
 * locations after Kamon"). In every town after Kamon, scared critters shake on the magic circle. The player draws circles
 * of Gogo's ley light around them to calm them; calm critters jump into her magic chest and live in the Pen.
 * No timer, no losing, a free hint (his rules). Three rounds a town; each town teaches one or two new twists (13 in all).
 *
 * The game itself is a web page (assets/rescue) in [RescueActivity], like the ash scene. This object is the game's side of
 * it: which critters live in which town, what a round and a finished town give, and what the map can ask about a town.
 *
 * For the map and the town quests (another thread adds the call site):
 * - [start] opens a town's rescue (Kamon has none).
 * - [state] LOCKED (no rescue in this town), OPEN (not finished), DONE (all three rounds done; it can be replayed).
 * - [rounds] rounds finished (0..3), [rescued] critters calmed there in all visits, [townsDone] towns finished.
 * - [changes] ticks each time a rescue saves something: a Compose screen that shows rescue progress reads it to refresh.
 *
 * Save keys (prefs gogo_v3), all "rescue_*": round_<town>, done_<town>, tier_<town>, seed_<town>, res_<town>,
 * saved_<town>, plays_<town>, pay_<town>, seen (the twists Gogo has explained), rounds_all.
 */
object Rescue {
    enum class State { LOCKED, OPEN, DONE }

    const val ROUNDS = 3
    /** A town's first full rescue: XP, one of each starter snack and 3 of the town's materials. */
    const val FINISH_XP = 150L
    private const val FINISH_MATS = 3
    /** Playing a finished town again: hearts and a small gift, once a day per town. */
    private const val DAILY_MATS = 2

    /** Ticks (on the main thread) whenever a rescue saves something. */
    val changes = mutableIntStateOf(0)

    // ---- Towns. Regions from the map painting (agreed with the map thread, 2026-12-24).
    private val MEADOWS = setOf(4, 5, 6)
    private val COAST = setOf(7, 11, 22, 23, 24)
    private val SNOW = setOf(12, 13, 15, 16, 17, 18)

    /** forest, meadows, coast or snow: picks the twists a later town leans on and the little things floating in the air. */
    fun region(town: Int) = when (town) {
        in MEADOWS -> "meadows"
        in COAST -> "coast"
        in SNOW -> "snow"
        else -> "forest"
    }

    /** Every town on the map has a rescue except Kamon (home). */
    fun has(town: Int) = town in 1..24 && town != World.HOME.id

    /** Opens the town's rescue. Nothing happens for Kamon or an unknown town. */
    fun start(ctx: Context, town: Int) {
        if (!has(town)) return
        val i = Intent(ctx, RescueActivity::class.java).putExtra(RescueActivity.EXTRA_TOWN, town)
        if (ctx !is Activity) i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(i)
    }

    fun state(save: Save, town: Int): State = when {
        !has(town) -> State.LOCKED
        done(save, town) -> State.DONE
        else -> State.OPEN
    }

    fun done(save: Save, town: Int) = save.p.getBoolean("rescue_done_$town", false)
    fun rounds(save: Save, town: Int) = if (done(save, town)) ROUNDS else save.p.getInt("rescue_round_$town", 0).coerceIn(0, ROUNDS)
    fun rescued(save: Save, town: Int) = save.p.getInt("rescue_saved_$town", 0)
    fun townsDone(save: Save) = (1..24).count { done(save, it) }

    /** Developer menu: every rescue as if never played (critters stay in the Pen). */
    fun reset(save: Save) {
        val e = save.p.edit()
        save.p.all.keys.filter { it.startsWith("rescue_") }.forEach { e.remove(it) }
        e.apply()
        bump()
    }

    // ---- Who lives where. The first three towns keep the critters the game already gives them (Content.kt).
    private val FIXED = mapOf(
        8 to listOf("moss_puff", "acorn_imp", "lantern_newt", "mint_hopper"),
        11 to listOf("shell_snail", "foam_pup", "kite_ray", "pebble_crab"),
        14 to listOf("cloud_lamb", "bell_beetle", "star_mouse", "button_owl"),
    )
    private val POOLS = mapOf(
        "forest" to listOf("moss_puff", "acorn_imp", "twig_sprite", "lantern_newt", "mint_hopper", "button_owl", "dust_bunny", "ink_blob"),
        "meadows" to listOf("pink_bunny", "black_bunny", "sun_chick", "cookie_hog", "shiba_pup", "avocado", "lime_blob", "teacup_mole"),
        "coast" to listOf("shell_snail", "foam_pup", "kite_ray", "pebble_crab", "puddle_frog"),
        "snow" to listOf("cloud_lamb", "bell_beetle", "star_mouse", "candle_moth", "button_owl", "teacup_mole"),
    )

    /** Four kinds per town, chosen the first time and kept. Kinds the Pen is still missing come first. */
    fun residents(save: Save, town: Int): List<String> {
        save.p.getString("rescue_res_$town", null)?.split(',')?.filter { Critters.byId(it) != null }?.takeIf { it.size >= 2 }?.let { return it }
        val list = FIXED[town] ?: run {
            val pool = POOLS.getValue(region(town)).filter { Critters.byId(it) != null }.shuffled(Random(town * 7919 + 13))
            val (missing, owned) = pool.partition { !save.hasCritter(it) }
            (missing + owned).take(4)
        }
        save.p.edit().putString("rescue_res_$town", list.joinToString(",")).apply()
        return list
    }

    /** Scenes that suit a rescue better than the town's first one (Fukuyamouh's first is the cramped Caravan). */
    private val PREFER = mapOf(11 to "seaside")

    /** The town's painting: its first Scene when it has one, else a stand-in by region until the town gets its own. */
    fun backdrop(town: Int): Place = World.loc(town)?.let { l -> l.scenes.firstOrNull { it.place.id == PREFER[town] } ?: l.scenes.firstOrNull() }?.place
        ?: when (region(town)) {
            "meadows" -> Places.UNNAMED_TEMPLE
            "coast" -> Places.SEASIDE
            "snow" -> Places.SKY
            else -> listOf(Places.GROVE, Places.RED_RUINS, Places.TEMPLE, Places.GRAND_LIBRARY)[town % 4]
        }

    /** What the critters bring and what hides in the bushes. */
    fun materials(town: Int): List<String> = World.loc(town)?.materials ?: when (region(town)) {
        "meadows" -> listOf("leaf", "moonmint", "star_anise", "acorn", "feather")
        "coast" -> listOf("shell", "sea_glass", "feather", "pebble")
        "snow" -> listOf("cloud_wool", "pebble", "star_anise", "shard")
        else -> listOf("twig", "moss", "acorn", "leaf", "feather")
    }

    // ---- One visit (one page load): what it gave so far, for the end card.
    class Visit(val town: Int) {
        var replay = false
        /** A finished town pays hearts and its small gift once a day. */
        var pays = true
        var giftPaid = false
        var xp = 0L
        val critters = LinkedHashSet<String>()
        val rounds = HashSet<Int>()
    }

    /** The settings the page plays with (see assets/rescue/js/main.js). Also starts a new [Visit]. */
    @SuppressLint("DiscouragedApi")
    fun config(ctx: Context, visit: Visit): String {
        val save = Save(ctx)
        val p = save.p
        val town = visit.town
        val e = p.edit()
        // The twists follow the order towns are first played in: each town gets its own place on the curve.
        if (!p.contains("rescue_tier_$town")) e.putInt("rescue_tier_$town", (1..24).count { p.contains("rescue_tier_$it") })
        if (!p.contains("rescue_seed_$town")) e.putInt("rescue_seed_$town", Random.nextInt(1, 1_000_000))
        e.apply()
        visit.replay = done(save, town)
        var seed = p.getInt("rescue_seed_$town", 1)
        if (visit.replay) {
            val plays = p.getInt("rescue_plays_$town", 0) + 1
            seed += plays * 7919
            val today = dayKey()
            visit.pays = p.getString("rescue_pay_$town", null) != today
            p.edit().putInt("rescue_plays_$town", plays).putString("rescue_pay_$town", today).apply()
        }
        val res = ctx.resources
        fun entry(id: Int) = try { res.getResourceEntryName(id) } catch (_: Exception) { "" }
        val critters = JSONArray()
        for (id in residents(save, town)) {
            val c = Critters.byId(id) ?: continue
            val say = (1..8).mapNotNull { CritterVoice.say(id) }.distinct()
            critters.put(JSONObject().put("id", id).put("name", c.name).put("frames", JSONArray(frames(ctx, id))).put("say", JSONArray(say)))
        }
        val place = backdrop(town)
        val placeJson = JSONObject()
            .put("tiles", JSONArray(place.tiles))
            .put("w", place.width).put("h", place.height)
            .put("cx", place.circle.x.toDouble()).put("cy", place.circle.y.toDouble())
            .put("rx", place.circleRx.toDouble()).put("ry", place.circleRy.toDouble())
            .put("night", place.paintedAtNight)
            .put("amb", if (place.ambience != 0) entry(place.ambience) else "")
        val mats = JSONArray()
        for (id in materials(town)) Materials.byId(id)?.let { mats.put(JSONObject().put("id", it.id).put("name", it.name).put("icon", entry(it.icon))) }
        val owned = JSONArray(Critters.all.filter { save.hasCritter(it.id) }.map { it.id })
        return JSONObject()
            .put("town", town)
            .put("name", Atlas.name(town))
            .put("region", region(town))
            .put("tier", p.getInt("rescue_tier_$town", 0))
            .put("round", if (visit.replay) 0 else rounds(save, town).coerceAtMost(ROUNDS - 1))
            .put("replay", visit.replay)
            .put("firstEver", p.getInt("rescue_rounds_all", 0) == 0)
            .put("seed", seed)
            .put("residents", critters)
            .put("owned", owned)
            .put("seen", JSONArray((p.getStringSet("rescue_seen", null) ?: emptySet()).toList()))
            .put("place", placeJson)
            .put("materials", mats)
            .put("speed", Prologue.speed(ctx))
            .put("music", Prologue.music(ctx).toDouble())
            .put("sound", Prologue.sound(ctx).toDouble())
            .put("player", save.playerName)
            .toString()
    }

    /** The frames of a critter's art folder: idle_01, idle_02... then silly_01... (the page shows all but idle_01 when it is happy). */
    private fun frames(ctx: Context, id: String): List<String> =
        (try { ctx.assets.list("critters/$id")?.toList() } catch (_: Exception) { null }).orEmpty()
            .filter { (it.startsWith("idle_") || it.startsWith("silly_")) && it.endsWith(".webp") }.map { it.removeSuffix(".webp") }
            .sortedWith(compareBy({ !it.startsWith("idle_") }, { it }))
            .ifEmpty { listOf("idle_01") }

    /** Gogo has explained this twist: she won't explain it again. */
    fun seen(ctx: Context, twist: String) {
        val p = Save(ctx).p
        val set = (p.getStringSet("rescue_seen", null) ?: emptySet()).toMutableSet()
        if (set.add(twist.take(24))) p.edit().putStringSet("rescue_seen", set).apply()
    }

    /**
     * A round is over: the calm critters go into the Pen. A new kind joins it (+[Xp.NEW_CRITTER]); a kind already there
     * gets a heart, and enough hearts bring a gift, as when it is fed in the Pen (Game.feed). Bush finds go in the bag.
     * In: {round, rescued: [ids], found: {material: n}}. Out: {items: [{kind: new|heart|gift|safe, ...}], found, xp}.
     */
    @SuppressLint("DiscouragedApi")
    fun round(ctx: Context, visit: Visit, json: String): String {
        val save = Save(ctx)
        val town = visit.town
        val o = try { JSONObject(json) } catch (_: Exception) { JSONObject() }
        val i = o.optInt("round", 0)
        // Each round pays once: the page can't send it twice, and a round saved before (an older visit) gives nothing more.
        val fresh = visit.rounds.add(i) && (visit.replay || i >= save.p.getInt("rescue_round_$town", 0))
        val pays = fresh && visit.pays
        val ids = o.optJSONArray("rescued") ?: JSONArray()
        val items = JSONArray()
        val joined = mutableListOf<String>()
        var xp = 0L
        for (k in 0 until ids.length()) {
            val id = ids.optString(k)
            val c = Critters.byId(id) ?: continue
            visit.critters += id
            when {
                fresh && !save.hasCritter(id) -> {
                    save.addCritter(id)
                    save.xp = save.xp + Xp.NEW_CRITTER
                    xp += Xp.NEW_CRITTER
                    joined += c.name
                    items.put(JSONObject().put("kind", "new").put("id", id).put("name", c.name))
                }
                pays -> {
                    val gifts = save.critterGifts(id)
                    val need = Rush.heartsFor(gifts)
                    val h = save.critterHearts(id) + 1
                    if (h < need) {
                        save.setCritterHearts(id, h, gifts)
                        items.put(JSONObject().put("kind", "heart").put("id", id).put("name", c.name).put("hearts", h).put("need", need))
                    } else {
                        save.setCritterHearts(id, 0, gifts + 1)
                        items.put(JSONObject().put("kind", "heart").put("id", id).put("name", c.name).put("hearts", need).put("need", need))
                        items.put(JSONObject().put("kind", "gift").put("id", id).put("text", gift(save, town, c.name)))
                    }
                }
                else -> items.put(JSONObject().put("kind", "safe").put("id", id).put("name", c.name))
            }
        }
        val found = JSONArray()
        val finds = o.optJSONObject("found")
        if (fresh && finds != null) for (id in finds.keys()) {
            val m = Materials.byId(id) ?: continue
            val n = finds.optInt(id, 0).coerceIn(0, 5)
            if (n <= 0) continue
            save.add(id, n)
            found.put(JSONObject().put("name", m.name).put("n", n))
        }
        if (fresh) {
            val e = save.p.edit()
                .putInt("rescue_saved_$town", rescued(save, town) + ids.length())
                .putInt("rescue_rounds_all", save.p.getInt("rescue_rounds_all", 0) + 1)
            if (!visit.replay) e.putInt("rescue_round_$town", (i + 1).coerceAtMost(ROUNDS))
            e.apply()
            if (joined.isNotEmpty()) save.addLog("Critter rescue in ${Atlas.name(town)}", "${list(joined)} joined the Pen.")
        }
        visit.xp += xp
        bump()
        return JSONObject().put("items", items).put("found", found).put("xp", xp).toString()
    }

    /** A critter's gift: a Pen toy while some are missing, else 3 of the town's materials. */
    private fun gift(save: Save, town: Int, name: String): String {
        val toy = PenToys.all.filter { !save.hasToy(it.id) }.randomOrNull()
        if (toy != null) {
            save.addToy(toy.id)
            return "**$name** brought you a **${toy.name}** for the Pen!"
        }
        val b = roll(materials(town), 3)
        b.forEach { (k, v) -> save.add(k, v) }
        return "**$name** brought you ${b.entries.joinToString(", ") { (k, v) -> "**${Materials.byId(k)?.name ?: k}** ×$v" }}!"
    }

    /**
     * The end of the town's three rounds. The first time: [FINISH_XP], a Moonmint tea, an Acorn cookie and 3 of the town's
     * materials. A finished town played again: 2 materials, once a day. Out: {xp, critters, snacks, mats}.
     */
    @SuppressLint("DiscouragedApi")
    fun finish(ctx: Context, visit: Visit): String {
        val save = Save(ctx)
        val town = visit.town
        fun entry(id: Int) = try { ctx.resources.getResourceEntryName(id) } catch (_: Exception) { "" }
        val snacks = JSONArray()
        val mats = JSONArray()
        var xp = 0L
        fun give(n: Int) = roll(materials(town), n).forEach { (k, v) ->
            save.add(k, v)
            val m = Materials.byId(k)
            mats.put(JSONObject().put("id", k).put("name", m?.name ?: k).put("n", v).put("icon", m?.let { entry(it.icon) } ?: ""))
        }
        if (!visit.replay && !done(save, town) && save.p.getInt("rescue_round_$town", 0) >= ROUNDS) {
            // I13 (review 2026-12-24): back in the game, Gogo's lines for this town (quests.txt q<town>r_done) play once.
            save.p.edit().putBoolean("rescue_done_$town", true).putInt("rescueThanks", town).apply()
            save.bump("quests")  // a rescue is a town quest too (the To-Go List's "Finish a town quest")
            save.xp = save.xp + FINISH_XP
            xp += FINISH_XP
            for (id in listOf("moonmint_tea", "acorn_cookie")) {
                save.addSnack(id)
                val r = Recipes.byId(id)
                snacks.put(JSONObject().put("id", id).put("name", r?.name ?: id).put("n", 1).put("icon", r?.let { entry(it.icon) } ?: ""))
            }
            give(FINISH_MATS)
            save.addLog("${Atlas.name(town)}'s critters are safe", "+$FINISH_XP XP, a Moonmint tea, an Acorn cookie and $FINISH_MATS materials.")
        } else if (visit.replay && visit.pays && !visit.giftPaid) {
            visit.giftPaid = true
            give(DAILY_MATS)
        }
        visit.xp += xp
        bump()
        return JSONObject()
            .put("xp", visit.xp)
            .put("critters", JSONArray(visit.critters.toList()))
            .put("snacks", snacks)
            .put("mats", mats)
            .toString()
    }

    private fun roll(pool: List<String>, n: Int): Map<String, Int> {
        val out = LinkedHashMap<String, Int>()
        if (pool.isEmpty()) return out
        repeat(n) { val m = pool[Random.nextInt(pool.size)]; out[m] = (out[m] ?: 0) + 1 }
        return out
    }

    private fun list(names: List<String>): String = when (names.size) {
        0 -> ""
        1 -> names[0]
        else -> names.dropLast(1).joinToString(", ") + " and " + names.last()
    }

    private val main = Handler(Looper.getMainLooper())
    private fun bump() = main.post { changes.intValue++ }
}
