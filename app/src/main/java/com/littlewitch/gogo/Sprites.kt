package com.littlewitch.gogo

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

/** Default frame duration (Raphael, 2026-12-03); an animation can set its own. */
const val FRAME_MS = 180L

/**
 * One animation from "Gogo Animation Cleaned". Frames are 512 x 512.
 * [floorY] is the lowest opaque row in the frames, used to stand every animation on the same spot.
 */
enum class Anim(
    val folder: String,
    val frames: Int,
    val floorY: Int,
    val frameMs: Long = FRAME_MS,
    /** Drawn as-is in both directions: the crystal eye must never swap sides, so these are never mirrored. */
    val directional: Boolean = false,
) {
    IDLE("idle", 7, 481),
    READING("reading", 7, 452),
    THINKING("thinking", 12, 464),
    SLEEPING("sleeping", 7, 458),
    STRETCHING("stretching", 7, 461),
    WALK_LEFT("walk_left", 8, 483, frameMs = 110, directional = true),
    WALK_RIGHT("walk_right", 8, 483, frameMs = 110, directional = true),
    TELEPORTING("teleporting", 7, 467),
    BREWING("brewing", 7, 458),
    EATING("eating", 7, 480, frameMs = 260),
    /** Finds a chest outdoors: notices, crouches, lifts it, hugs it. Frame 7 is a jump. */
    TREASURE("treasure", 8, 483, frameMs = 240),
    /** Pouic the otter, trotting after Gogo outdoors (Raphael's sheets, 2026-12-04). Drawn on Gogo's floor line. */
    POUIC_WALK_LEFT("pouic_walk_left", 7, 480, frameMs = 110, directional = true),
    POUIC_WALK_RIGHT("pouic_walk_right", 7, 480, frameMs = 110, directional = true),
}

/** Gogo is drawn 20% smaller than the art (Raphael, 2026-12-03). */
const val GOGO_SIZE = 0.8f


const val FRAME_SIZE = 512

object SpriteBank {
    private val cache = HashMap<Anim, List<ImageBitmap>>()

    @Synchronized
    fun frames(context: Context, anim: Anim): List<ImageBitmap> =
        cache.getOrPut(anim) {
            (1..anim.frames).map { i ->
                val path = "gogo/${anim.folder}/%02d.webp".format(i)
                context.assets.open(path).use { BitmapFactory.decodeStream(it).asImageBitmap() }
            }
        }

    fun loadAll(context: Context) {
        Anim.entries.forEach { frames(context, it) }
    }
}

fun loadAssetBitmap(context: Context, path: String): ImageBitmap =
    context.assets.open(path).use { BitmapFactory.decodeStream(it).asImageBitmap() }
