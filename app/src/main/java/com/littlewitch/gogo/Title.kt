package com.littlewitch.gogo

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.net.Uri
import android.view.Surface
import android.view.TextureView
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import android.graphics.BitmapFactory

/**
 * Opening screen: the title video (res/raw/title, when present) or the Atelier painting,
 * the game's name and a big START button. The game loads underneath meanwhile.
 */
@Composable
fun TitleScreen(onStart: () -> Unit) {
    val ctx = LocalContext.current
    val videoId = remember { ctx.resources.getIdentifier("title", "raw", ctx.packageName) }
    Box(Modifier.fillMaxSize().background(Color(0xFF1A1024))) {
        if (videoId != 0) {
            LoopingVideo(Uri.parse("android.resource://${ctx.packageName}/$videoId"), Modifier.fillMaxSize())
        } else {
            val bg = remember { ctx.assets.open("places/library.webp").use { BitmapFactory.decodeStream(it).asImageBitmap() } }
            Image(bg, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
        // Darken the bottom so the button reads on any frame.
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
            0f to Color.Transparent, 0.55f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.55f))))

        Column(Modifier.align(Alignment.TopCenter).padding(top = 26.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Little Witch Gogo", color = Color(0xFFFBE3A0), fontFamily = Cormorant, fontWeight = FontWeight.Bold,
                fontSize = 52.sp, style = TextStyle(shadow = Shadow(Color(0xFF2A1408), Offset(0f, 4f), 10f)))
        }

        StartButton(onStart, Modifier.align(Alignment.BottomCenter).padding(bottom = 28.dp))
    }
}

@Composable
fun StartButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val pulse by rememberInfiniteTransition(label = "start").animateFloat(
        1f, 1.04f, infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse"
    )
    Box(
        modifier.width(300.dp).aspectRatio(640f / 170f).scale(if (pressed) 0.95f else pulse)
            .clickable(interactionSource = src, indication = null) { Sound.play(Sound.Sfx.CLICK); onClick() },
        contentAlignment = Alignment.Center
    ) {
        Image(painterResource(R.drawable.ui_start), null, Modifier.fillMaxSize())
        Text("START", color = Color(0xFFFBE3A0), fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 32.sp,
            style = TextStyle(letterSpacing = 6.sp, shadow = Shadow(Color(0xFF2A1408), Offset(0f, 3f), 2f)))
    }
}

/** Muted, looping, centre-cropped video on a TextureView. */
@Composable
private fun LoopingVideo(uri: Uri, modifier: Modifier) {
    val ctx = LocalContext.current
    val player = remember { MediaPlayer() }
    DisposableEffect(Unit) { onDispose { try { player.release() } catch (_: Exception) {} } }
    AndroidView(modifier = modifier, factory = { c ->
        TextureView(c).apply {
            surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                fun crop(vw: Int, vh: Int) {
                    if (vw <= 0 || vh <= 0 || width == 0 || height == 0) return
                    val s = maxOf(width / vw.toFloat(), height / vh.toFloat())
                    val m = Matrix()
                    m.setScale(vw * s / width, vh * s / height, width / 2f, height / 2f)
                    setTransform(m)
                }
                override fun onSurfaceTextureAvailable(st: SurfaceTexture, w: Int, h: Int) {
                    try {
                        player.setDataSource(ctx, uri)
                        player.setSurface(Surface(st))
                        player.isLooping = true
                        player.setVolume(0f, 0f)
                        player.setOnVideoSizeChangedListener { _, vw, vh -> crop(vw, vh) }
                        player.setOnPreparedListener { it.start(); crop(it.videoWidth, it.videoHeight) }
                        player.prepareAsync()
                    } catch (_: Exception) {}
                }
                override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, w: Int, h: Int) = crop(player.videoWidth, player.videoHeight)
                override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean = true
                override fun onSurfaceTextureUpdated(st: SurfaceTexture) {}
            }
        }
    })
}
