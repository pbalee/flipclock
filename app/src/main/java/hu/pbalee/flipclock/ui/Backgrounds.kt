package hu.pbalee.flipclock.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import android.view.LayoutInflater
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import hu.pbalee.flipclock.R
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import hu.pbalee.flipclock.data.AnimatedBackground
import hu.pbalee.flipclock.data.BackgroundType
import hu.pbalee.flipclock.data.ClockSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun ClockBackground(settings: ClockSettings, modifier: Modifier = Modifier) {
    when (settings.background) {
        BackgroundType.SOLID -> Box(modifier.background(Color(settings.solidColor)))
        BackgroundType.GRADIENT -> Box(
            modifier.background(
                Brush.verticalGradient(listOf(Color(settings.gradientTop), Color(settings.gradientBottom)))
            )
        )
        BackgroundType.PHOTO -> PhotoBackground(settings.photoUri, settings.photoDim, modifier)
        BackgroundType.VIDEO -> VideoBackground(settings.videoUri, settings.photoDim, modifier)
        BackgroundType.ANIMATED -> AnimatedBackgroundView(settings.animation, modifier)
    }
}

// ---------------------------------------------------------------- Fénykép

@Composable
private fun PhotoBackground(uri: String?, dim: Float, modifier: Modifier) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, uri) {
        value = uri?.let { u ->
            withContext(Dispatchers.IO) { loadScaledBitmap(context, Uri.parse(u), 1920) }
        }
    }
    Box(modifier.background(Color.Black)) {
        bitmap?.let {
            Image(
                bitmap = it,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = dim.coerceIn(0f, 0.9f))))
    }
}

private fun loadScaledBitmap(context: Context, uri: Uri, maxDim: Int): ImageBitmap? =
    decodeScaledBitmap(context, uri, maxDim)?.asImageBitmap()

/** Kép betöltése legfeljebb [maxDim] képpontra kicsinyítve (szoftveres bitkép, EXIF-forgatással). */
fun decodeScaledBitmap(context: Context, uri: Uri, maxDim: Int): Bitmap? = try {
    val bitmap: Bitmap? = if (Build.VERSION.SDK_INT >= 28) {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        // Az ImageDecoder az EXIF szerinti elforgatást is kezeli.
        ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val longest = max(info.size.width, info.size.height)
            if (longest > maxDim) {
                val scale = maxDim.toFloat() / longest
                decoder.setTargetSize(
                    (info.size.width * scale).toInt().coerceAtLeast(1),
                    (info.size.height * scale).toInt().coerceAtLeast(1),
                )
            }
        }
    } else {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= maxDim || bounds.outHeight / (sample * 2) >= maxDim) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
    }
    bitmap
} catch (e: Exception) {
    null
}

// ---------------------------------------------------------------- Videó

@Suppress("DEPRECATION")
@Composable
private fun VideoBackground(uri: String?, dim: Float, modifier: Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    Box(modifier.background(Color.Black)) {
        if (uri != null) {
            val player = remember(uri) {
                ExoPlayer.Builder(context).build().apply {
                    setMediaItem(MediaItem.fromUri(Uri.parse(uri)))
                    repeatMode = Player.REPEAT_MODE_ONE
                    volume = 0f
                    playWhenReady = true
                    prepare()
                }
            }
            DisposableEffect(player, lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_START -> player.play()
                        Lifecycle.Event.ON_STOP -> player.pause()
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                    player.release()
                }
            }
            AndroidView(
                factory = { ctx ->
                    (LayoutInflater.from(ctx).inflate(R.layout.video_player, null) as PlayerView).apply {
                        this.player = player
                    }
                },
                update = { it.player = player },
                modifier = Modifier.fillMaxSize(),
            )
        }
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = dim.coerceIn(0f, 0.9f))))
    }
}

// ---------------------------------------------------------------- Animált

/** Másodpercben mért idő, kb. 30 fps-sel frissítve (kíméli az akkut és a CPU-t). */
@Composable
private fun rememberAnimationTime(): State<Float> = produceState(0f) {
    val start = System.nanoTime()
    while (true) {
        withFrameNanos { }
        value = (System.nanoTime() - start) / 1_000_000_000f
        delay(33)
    }
}

@Composable
private fun AnimatedBackgroundView(type: AnimatedBackground, modifier: Modifier) {
    val time = rememberAnimationTime()
    when (type) {
        AnimatedBackground.STARS -> StarsBackground(time, modifier)
        AnimatedBackground.SNOW -> SnowBackground(time, modifier)
        AnimatedBackground.AURORA -> AuroraBackground(time, modifier)
        AnimatedBackground.BUBBLES -> BubblesBackground(time, modifier)
        AnimatedBackground.MONTHLY -> MonthlyBackground(time, modifier)
        AnimatedBackground.PETALS -> SceneBackground(Scene.PETALS, PALETTE_PETALS, time, modifier)
        AnimatedBackground.RAIN -> SceneBackground(Scene.RAIN, PALETTE_SPRING_RAIN, time, modifier)
        AnimatedBackground.FIREFLIES -> SceneBackground(Scene.FIREFLIES, PALETTE_FIREFLIES, time, modifier)
        AnimatedBackground.SUNSET -> SceneBackground(Scene.SUNSET, PALETTE_SUNSET, time, modifier)
        AnimatedBackground.METEORS -> SceneBackground(Scene.METEORS, PALETTE_METEORS, time, modifier)
        AnimatedBackground.LEAVES -> SceneBackground(Scene.LEAVES, PALETTE_AUTUMN, time, modifier)
        AnimatedBackground.WINTER_LIGHTS -> SceneBackground(Scene.WINTER_LIGHTS, PALETTE_WINTER_LIGHTS, time, modifier)
    }
}

private class Dot(
    val x: Float,
    val y: Float,
    val size: Float,
    val speed: Float,
    val phase: Float,
)

private fun randomDots(count: Int, seed: Int): List<Dot> {
    val rnd = Random(seed)
    return List(count) {
        Dot(
            x = rnd.nextFloat(),
            y = rnd.nextFloat(),
            size = rnd.nextFloat(),
            speed = rnd.nextFloat(),
            phase = rnd.nextFloat() * 2f * PI.toFloat(),
        )
    }
}

@Composable
private fun StarsBackground(time: State<Float>, modifier: Modifier) {
    val stars = remember { randomDots(180, 42) }
    val sky = remember {
        Brush.verticalGradient(listOf(Color(0xFF02030A), Color(0xFF0B1033), Color(0xFF1B1446)))
    }
    Canvas(modifier) {
        val t = time.value
        drawRect(sky)
        for (s in stars) {
            val twinkle = (sin(t * (0.5f + s.speed * 2f) + s.phase) + 1f) / 2f
            drawCircle(
                color = Color.White.copy(alpha = 0.2f + 0.8f * twinkle),
                radius = (0.6f + s.size * 1.6f) * density,
                center = Offset(s.x * size.width, s.y * size.height),
            )
        }
    }
}

@Composable
private fun SnowBackground(time: State<Float>, modifier: Modifier) {
    val flakes = remember { randomDots(140, 7) }
    val sky = remember {
        Brush.verticalGradient(listOf(Color(0xFF0D1B2A), Color(0xFF1B263B), Color(0xFF415A77)))
    }
    Canvas(modifier) {
        val t = time.value
        drawRect(sky)
        for (f in flakes) {
            val fall = 0.025f + f.speed * 0.06f
            val y = (f.y + t * fall) % 1.05f - 0.025f
            val sway = sin(t * (0.4f + f.speed) + f.phase) * 18f * density
            drawCircle(
                color = Color.White.copy(alpha = 0.45f + f.size * 0.5f),
                radius = (1.2f + f.size * 2.8f) * density,
                center = Offset(f.x * size.width + sway, y * size.height),
            )
        }
    }
}

@Composable
private fun AuroraBackground(time: State<Float>, modifier: Modifier) {
    val blobs = remember { randomDots(5, 3) }
    Canvas(modifier) {
        val t = time.value
        val baseHue = (t * 4f) % 360f
        drawRect(
            Brush.verticalGradient(
                listOf(
                    Color.hsv(baseHue, 0.6f, 0.12f),
                    Color.hsv((baseHue + 60f) % 360f, 0.7f, 0.30f),
                    Color.hsv((baseHue + 140f) % 360f, 0.6f, 0.18f),
                )
            )
        )
        blobs.forEachIndexed { i, b ->
            val cx = (b.x + 0.25f * sin(t * 0.05f * (1f + b.speed) + b.phase)) * size.width
            val cy = (b.y + 0.2f * sin(t * 0.04f * (1f + b.size) + b.phase * 2f)) * size.height
            val r = (0.35f + b.size * 0.35f) * maxOf(size.width, size.height)
            val c = Color.hsv((baseHue + i * 50f) % 360f, 0.8f, 0.8f)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(c.copy(alpha = 0.35f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = r,
                ),
                radius = r,
                center = Offset(cx, cy),
            )
        }
    }
}

@Composable
private fun BubblesBackground(time: State<Float>, modifier: Modifier) {
    val bubbles = remember { randomDots(28, 11) }
    val base = remember {
        Brush.verticalGradient(listOf(Color(0xFF12002B), Color(0xFF2A0845), Color(0xFF3D1A5B)))
    }
    Canvas(modifier) {
        val t = time.value
        drawRect(base)
        bubbles.forEachIndexed { i, b ->
            val rise = 0.015f + b.speed * 0.03f
            val y = 1.15f - ((b.y + t * rise) % 1.3f)
            val x = b.x + 0.04f * sin(t * 0.3f + b.phase)
            val r = (12f + b.size * 48f) * density
            val c = Color.hsv((200f + i * 23f) % 360f, 0.55f, 0.9f)
            val center = Offset(x * size.width, y * size.height)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(c.copy(alpha = 0.35f), c.copy(alpha = 0.05f)),
                    center = center,
                    radius = r,
                ),
                radius = r,
                center = center,
            )
        }
    }
}
