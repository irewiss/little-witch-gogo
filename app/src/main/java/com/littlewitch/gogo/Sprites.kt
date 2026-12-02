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
}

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
