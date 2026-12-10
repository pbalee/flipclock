package hu.pbalee.flipclock.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

private val FIREWORK_COLORS = listOf(
    Color(0xFFFF5252), Color(0xFFFFD740), Color(0xFF69F0AE), Color(0xFF40C4FF),
    Color(0xFFE040FB), Color(0xFFFFFFFF), Color(0xFFFF6E40), Color(0xFFB2FF59),
)

private class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val color: Color,
    var life: Float,
    val maxLife: Float,
    val rocket: Boolean,
    val radius: Float,
    val gravityScale: Float,
)

/**
 * Egyszerű részecske-tűzijáték. [durationMillis] ideig indít rakétákat,
 * aztán megvárja, hogy minden szikra kihunyjon, és meghívja az [onFinished]-et.
 */
@Composable
fun Fireworks(
    modifier: Modifier = Modifier,
    durationMillis: Long = 60_000L,
    onFinished: () -> Unit,
) {
    val particles = remember { ArrayList<Particle>() }
    var tick by remember { mutableLongStateOf(0L) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    val finished by rememberUpdatedState(onFinished)
    val dotPx = with(LocalDensity.current) { 2.2.dp.toPx() }

    LaunchedEffect(Unit) {
        val rnd = Random(System.nanoTime())
        val start = withFrameNanos { it }
        var last = start
        var untilNextLaunch = 0f
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - last) / 1_000_000_000f).coerceIn(0f, 0.05f)
            last = now
            val elapsedMs = (now - start) / 1_000_000L
            val w = canvasSize.width.toFloat()
            val h = canvasSize.height.toFloat()
            if (w > 0f && h > 0f) {
                if (elapsedMs < durationMillis) {
                    untilNextLaunch -= dt
                    if (untilNextLaunch <= 0f) {
                        launchRocket(particles, w, h, dotPx, rnd)
                        untilNextLaunch = 0.25f + rnd.nextFloat() * 0.8f
                    }
                }
                step(particles, dt, h, dotPx, rnd)
            }
            tick = now
            if (elapsedMs >= durationMillis && particles.isEmpty()) break
        }
        finished()
    }

    Canvas(modifier.onSizeChanged { canvasSize = it }) {
        if (tick < 0L) return@Canvas // a tick olvasása minden képkockán újrarajzolást kér
        for (p in particles) {
            val alpha = if (p.rocket) 1f else (p.life / p.maxLife).coerceIn(0f, 1f)
            val center = Offset(p.x, p.y)
            drawCircle(p.color.copy(alpha = alpha * 0.25f), p.radius * 2.6f, center)
            drawCircle(p.color.copy(alpha = alpha), p.radius, center)
        }
    }
}

private fun gravity(h: Float) = h * 0.55f

private fun launchRocket(list: MutableList<Particle>, w: Float, h: Float, dot: Float, rnd: Random) {
    val targetHeight = h * (0.45f + rnd.nextFloat() * 0.35f)
    val vy = -sqrt(2f * gravity(h) * targetHeight)
    list += Particle(
        x = w * (0.12f + rnd.nextFloat() * 0.76f),
        y = h + dot,
        vx = (rnd.nextFloat() - 0.5f) * w * 0.08f,
        vy = vy,
        color = Color(0xFFFFF3C4),
        life = 4f,
        maxLife = 4f,
        rocket = true,
        radius = dot * 1.1f,
        gravityScale = 1f,
    )
}

private fun step(list: MutableList<Particle>, dt: Float, h: Float, dot: Float, rnd: Random) {
    val g = gravity(h)
    val drag = 0.985f.pow(dt * 60f)
    val spawned = ArrayList<Particle>()

    for (p in list) {
        p.vy += g * p.gravityScale * dt
        if (!p.rocket) {
            p.vx *= drag
            p.vy *= drag
        }
        p.x += p.vx * dt
        p.y += p.vy * dt
        p.life -= dt

        if (p.rocket) {
            // Szikracsóva a rakéta mögött.
            spawned += Particle(
                p.x, p.y, (rnd.nextFloat() - 0.5f) * dot * 10f, dot * 8f,
                Color(0xFFFFB74D), 0.35f, 0.35f, false, dot * 0.6f, 0.2f,
            )
            if (p.vy >= -h * 0.03f || p.life <= 0f) {
                explode(spawned, p.x, p.y, h, dot, rnd)
                p.life = -1f
            }
        }
    }
    list.removeAll { it.life <= 0f || it.y > h + 100f }
    list.addAll(spawned)
}

private fun explode(out: MutableList<Particle>, x: Float, y: Float, h: Float, dot: Float, rnd: Random) {
    val main = FIREWORK_COLORS[rnd.nextInt(FIREWORK_COLORS.size)]
    val second = if (rnd.nextFloat() < 0.35f) FIREWORK_COLORS[rnd.nextInt(FIREWORK_COLORS.size)] else main
    val count = 70 + rnd.nextInt(50)
    val power = h * (0.18f + rnd.nextFloat() * 0.14f)
    repeat(count) { i ->
        val angle = (i.toFloat() / count) * 2f * PI.toFloat() + rnd.nextFloat() * 0.1f
        val speed = power * (0.75f + rnd.nextFloat() * 0.25f)
        val life = 1.3f + rnd.nextFloat() * 0.9f
        out += Particle(
            x = x,
            y = y,
            vx = cos(angle) * speed,
            vy = sin(angle) * speed,
            color = if (i % 2 == 0) main else second,
            life = life,
            maxLife = life,
            rocket = false,
            radius = dot * (0.8f + rnd.nextFloat() * 0.5f),
            gravityScale = 0.25f,
        )
    }
}
