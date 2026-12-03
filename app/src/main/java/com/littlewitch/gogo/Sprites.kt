package com.littlewitch.gogo

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

/** Frame duration for every animation, from the art folder's README. */
const val FRAME_MS = 180L

/**
 * One animation from "Gogo Animation Cleaned". Frames are 512 x 512.
 * [floorY] is the lowest opaque row in the frames, used to stand every animation on the same spot.
 */
enum class Anim(val folder: String, val frames: Int, val floorY: Int) {
    IDLE("idle", 7, 481),
    READING("reading", 7, 452),
    THINKING("thinking", 12, 464),
    SLEEPING("sleeping", 7, 458),
    STRETCHING("stretching", 7, 461),
    WALKING("walking", 7, 486),
    TELEPORTING("teleporting", 7, 467),
    BREWING("brewing", 7, 458),
    EATING("eating", 7, 480),
    /** Gogo greeting Pouic; Pouic's own frames play beside her. */
    GREETING("greeting", 7, 478),
    POUIC("pouic", 7, 478),
}

/** Gogo is drawn 20% smaller than the art (Raphael, 2026-12-03). */
const val GOGO_SIZE = 0.8f

/** Pouic stands this many frame pixels to Gogo's right. */
const val POUIC_DX = 256f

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
