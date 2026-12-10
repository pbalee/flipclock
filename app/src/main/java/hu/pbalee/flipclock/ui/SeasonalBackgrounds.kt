package hu.pbalee.flipclock.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/** Évszakos jelenet: háttér-színátmenet + mozgó elemek színei. */
class Palette(val sky: List<Color>, val items: List<Color>)

enum class Scene { PETALS, RAIN, FIREFLIES, SUNSET, METEORS, LEAVES, SNOWFALL, WINTER_LIGHTS }

val PALETTE_PETALS = Palette(
    listOf(Color(0xFF9ED8DB), Color(0xFFC9E4CA), Color(0xFFF6D6E8)),
    listOf(Color(0xFFFFC1D9), Color(0xFFFFFFFF), Color(0xFFF8A5C2), Color(0xFFFFE3EE)),
)
val PALETTE_SPRING_RAIN = Palette(
    listOf(Color(0xFF37474F), Color(0xFF4E6E58), Color(0xFF7A9E7E)),
    listOf(Color(0xFFCFE8FF)),
)
val PALETTE_AUTUMN_RAIN = Palette(
    listOf(Color(0xFF263238), Color(0xFF455A64), Color(0xFF6D6A5F)),
    listOf(Color(0xFFB0BEC5)),
)
val PALETTE_FIREFLIES = Palette(
    listOf(Color(0xFF020B10), Color(0xFF0B2A24), Color(0xFF16402F)),
    listOf(Color(0xFFE6FF7A), Color(0xFFFFF59D), Color(0xFFB2FF59)),
)
val PALETTE_SUNSET = Palette(
    listOf(Color(0xFF2E1A47), Color(0xFF8E3B6B), Color(0xFFF2734B), Color(0xFFFFC66B)),
    listOf(Color(0xFF3A2150)),
)
val PALETTE_METEORS = Palette(
    listOf(Color(0xFF01020A), Color(0xFF0A0F2E), Color(0xFF1B1F4A)),
    listOf(Color.White),
)
val PALETTE_EARLY_AUTUMN = Palette(
    listOf(Color(0xFF6B8E6B), Color(0xFFC9B458), Color(0xFFE8C37A)),
    listOf(Color(0xFFE5C100), Color(0xFFB5C342), Color(0xFFE09B2D), Color(0xFF9C7A3C)),
)
val PALETTE_AUTUMN = Palette(
    listOf(Color(0xFF3E2723), Color(0xFF8D4A1F), Color(0xFFD9822B)),
    listOf(Color(0xFFE65100), Color(0xFFC62828), Color(0xFFFFB300), Color(0xFF8D6E63)),
)
val PALETTE_JANUARY = Palette(
    listOf(Color(0xFF0D1B2A), Color(0xFF1B263B), Color(0xFF415A77)),
    listOf(Color.White, Color(0xFFE3F2FD)),
)
val PALETTE_FEBRUARY = Palette(
    listOf(Color(0xFF1A1033), Color(0xFF3B2A5E), Color(0xFF6A5A8E)),
    listOf(Color.White, Color(0xFFEDE7F6)),
)
val PALETTE_WINTER_LIGHTS = Palette(
    listOf(Color(0xFF050A1A), Color(0xFF0C1A33), Color(0xFF1A2D4F)),
    listOf(Color(0xFFFF5252), Color(0xFFFFD740), Color(0xFF69F0AE), Color(0xFFFFFFFF)),
)

/** A hónaphoz illő jelenet és színek. */
fun sceneForMonth(month: Int): Pair<Scene, Palette> = when (month) {
    1 -> Scene.SNOWFALL to PALETTE_JANUARY
    2 -> Scene.SNOWFALL to PALETTE_FEBRUARY
    3 -> Scene.RAIN to PALETTE_SPRING_RAIN
    4 -> Scene.PETALS to PALETTE_PETALS
    5 -> Scene.PETALS to PALETTE_PETALS
    6 -> Scene.FIREFLIES to PALETTE_FIREFLIES
    7 -> Scene.SUNSET to PALETTE_SUNSET
    8 -> Scene.METEORS to PALETTE_METEORS
    9 -> Scene.LEAVES to PALETTE_EARLY_AUTUMN
    10 -> Scene.LEAVES to PALETTE_AUTUMN
    11 -> Scene.RAIN to PALETTE_AUTUMN_RAIN
    else -> Scene.WINTER_LIGHTS to PALETTE_WINTER_LIGHTS
}

@Composable
fun MonthlyBackground(time: State<Float>, modifier: Modifier) {
    val month = LocalDate.now().monthValue
    val (scene, palette) = remember(month) { sceneForMonth(month) }
    SceneBackground(scene, palette, time, modifier)
}

@Composable
fun SceneBackground(scene: Scene, palette: Palette, time: State<Float>, modifier: Modifier) {
    val items = remember(scene) {
        val rnd = Random(scene.ordinal * 31 + 5)
        List(sceneCount(scene)) { SceneItem(rnd) }
    }
    val sky = remember(palette) { Brush.verticalGradient(palette.sky) }
    Canvas(modifier) {
        val t = time.value
        drawRect(sky)
        when (scene) {
            Scene.PETALS -> falling(items, palette.items, t, Shape.PETAL, 0.02f, 0.05f, 40f)
            Scene.LEAVES -> falling(items, palette.items, t, Shape.LEAF, 0.025f, 0.06f, 55f)
            Scene.SNOWFALL -> falling(items, palette.items, t, Shape.FLAKE, 0.02f, 0.06f, 20f)
            Scene.RAIN -> rain(items, palette.items.first(), t)
            Scene.FIREFLIES -> fireflies(items, palette.items, t)
            Scene.SUNSET -> sunset(items, palette, t)
            Scene.METEORS -> meteors(items, t)
            Scene.WINTER_LIGHTS -> winterLights(items, palette.items, t)
        }
    }
}

private fun sceneCount(scene: Scene) = when (scene) {
    Scene.PETALS -> 45
    Scene.LEAVES -> 35
    Scene.SNOWFALL -> 130
    Scene.RAIN -> 110
    Scene.FIREFLIES -> 40
    Scene.SUNSET -> 6
    Scene.METEORS -> 170
    Scene.WINTER_LIGHTS -> 70
}

private class SceneItem(rnd: Random) {
    val x = rnd.nextFloat()
    val y = rnd.nextFloat()
    val size = rnd.nextFloat()
    val speed = rnd.nextFloat()
    val phase = rnd.nextFloat() * 2f * PI.toFloat()
    val pick = rnd.nextInt(1000)
}

private enum class Shape { PETAL, LEAF, FLAKE }

private fun DrawScope.falling(
    items: List<SceneItem>,
    colors: List<Color>,
    t: Float,
    shape: Shape,
    minFall: Float,
    maxFall: Float,
    swayDp: Float,
) {
    for (p in items) {
        val fall = minFall + p.speed * (maxFall - minFall)
        val y = (p.y + t * fall) % 1.1f - 0.05f
        val sway = sin(t * (0.3f + p.speed * 0.7f) + p.phase) * swayDp * density
        val center = Offset(p.x * size.width + sway, y * size.height)
        val color = colors[p.pick % colors.size]
        when (shape) {
            Shape.FLAKE -> drawCircle(
                color.copy(alpha = 0.5f + p.size * 0.45f),
                (1.2f + p.size * 2.8f) * density,
                center,
            )
            Shape.PETAL -> {
                val w = (6f + p.size * 6f) * density
                rotate(t * (30f + p.speed * 60f) + p.phase * 57f, center) {
                    drawOval(color.copy(alpha = 0.85f), Offset(center.x - w / 2, center.y - w / 4), Size(w, w / 2))
                }
            }
            Shape.LEAF -> {
                val w = (9f + p.size * 9f) * density
                rotate(t * (40f + p.speed * 80f) + p.phase * 57f, center) {
                    val leaf = Path().apply {
                        moveTo(center.x - w / 2, center.y)
                        quadraticTo(center.x, center.y - w * 0.45f, center.x + w / 2, center.y)
                        quadraticTo(center.x, center.y + w * 0.45f, center.x - w / 2, center.y)
                        close()
                    }
                    drawPath(leaf, color.copy(alpha = 0.9f))
                    drawLine(
                        Color.Black.copy(alpha = 0.25f),
                        Offset(center.x - w / 2, center.y),
                        Offset(center.x + w / 2, center.y),
                        density,
                    )
                }
            }
        }
    }
}

private fun DrawScope.rain(items: List<SceneItem>, color: Color, t: Float) {
    val len = size.height * 0.045f
    val slant = size.width * 0.012f
    for (p in items) {
        val fall = 0.55f + p.speed * 0.5f
        val y = ((p.y + t * fall) % 1.1f - 0.05f) * size.height
        val x = p.x * size.width
        drawLine(
            color.copy(alpha = 0.18f + p.size * 0.3f),
            Offset(x, y),
            Offset(x - slant, y + len * (0.6f + p.size * 0.6f)),
            (0.8f + p.size * 1.2f) * density,
            StrokeCap.Round,
        )
    }
}

private fun DrawScope.fireflies(items: List<SceneItem>, colors: List<Color>, t: Float) {
    for (p in items) {
        val x = (p.x + 0.06f * sin(t * (0.08f + p.speed * 0.12f) + p.phase)) * size.width
        val y = (0.25f + p.y * 0.75f + 0.05f * sin(t * (0.07f + p.size * 0.1f) + p.phase * 1.7f)) * size.height
        val blink = max(0f, sin(t * (0.6f + p.speed) + p.phase)).pow(3)
        if (blink < 0.02f) continue
        val c = colors[p.pick % colors.size]
        val r = (10f + p.size * 10f) * density
        drawCircle(
            Brush.radialGradient(listOf(c.copy(alpha = 0.55f * blink), Color.Transparent), Offset(x, y), r),
            r,
            Offset(x, y),
        )
        drawCircle(c.copy(alpha = blink), 1.8f * density, Offset(x, y))
    }
}

private fun DrawScope.sunset(items: List<SceneItem>, palette: Palette, t: Float) {
    val sun = Offset(size.width * 0.5f, size.height * 0.78f)
    val pulse = 1f + 0.04f * sin(t * 0.4f)
    val r = size.minDimension * 0.22f * pulse
    drawCircle(
        Brush.radialGradient(listOf(Color(0xAAFFE0A0), Color.Transparent), sun, r * 2.6f),
        r * 2.6f,
        sun,
    )
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF3C0), Color(0xFFFF9E4F)), sun, r), r, sun)
    // Lassan úszó felhősávok
    val cloud = palette.items.first()
    for (p in items) {
        val w = size.width * (0.35f + p.size * 0.4f)
        val h = size.height * (0.025f + p.size * 0.03f)
        val x = ((p.x + t * (0.004f + p.speed * 0.006f)) % 1.4f - 0.2f) * size.width
        val y = size.height * (0.35f + p.y * 0.5f)
        drawRoundRect(
            color = cloud.copy(alpha = 0.55f),
            topLeft = Offset(x - w / 2, y),
            size = Size(w, h),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(h / 2),
        )
    }
}

private fun DrawScope.meteors(items: List<SceneItem>, t: Float) {
    for (s in items) {
        val tw = (sin(t * (0.5f + s.speed * 2f) + s.phase) + 1f) / 2f
        drawCircle(
            Color.White.copy(alpha = 0.2f + 0.7f * tw),
            (0.6f + s.size * 1.4f) * density,
            Offset(s.x * size.width, s.y * size.height),
        )
    }
    // Néhány hullócsillag eltérő ütemben
    for (k in 0 until 3) {
        val period = 5f + k * 2.3f
        val p = ((t + k * 1.7f) % period) / period
        if (p > 0.18f) continue
        val seed = ((t + k * 1.7f) / period).toInt() * 7 + k
        val rnd = Random(seed)
        val start = Offset(size.width * (0.2f + rnd.nextFloat() * 0.7f), size.height * rnd.nextFloat() * 0.4f)
        val dir = Offset(-size.width * 0.35f, size.height * 0.22f)
        val head = start + dir * (p / 0.18f)
        val tail = head - dir * 0.25f
        val fade = 1f - p / 0.18f
        drawLine(
            Brush.linearGradient(listOf(Color.Transparent, Color.White.copy(alpha = fade)), tail, head),
            tail,
            head,
            2f * density,
            StrokeCap.Round,
        )
    }
}

private fun DrawScope.winterLights(items: List<SceneItem>, colors: List<Color>, t: Float) {
    items.forEachIndexed { i, p ->
        if (i % 2 == 0) {
            // Bokeh fények
            val c = colors[p.pick % colors.size]
            val x = (p.x + 0.03f * sin(t * 0.1f + p.phase)) * size.width
            val y = ((p.y - t * (0.004f + p.speed * 0.008f)) % 1f + 1f) % 1f * size.height
            val r = (18f + p.size * 34f) * density
            val glow = 0.18f + 0.14f * sin(t * (0.5f + p.speed) + p.phase)
            drawCircle(
                Brush.radialGradient(listOf(c.copy(alpha = glow), Color.Transparent), Offset(x, y), r),
                r,
                Offset(x, y),
            )
        } else {
            // Finom hó
            val y = (p.y + t * (0.02f + p.speed * 0.03f)) % 1.05f
            val sway = sin(t * 0.5f + p.phase) * 12f * density
            drawCircle(
                Color.White.copy(alpha = 0.5f + p.size * 0.4f),
                (1f + p.size * 2f) * density,
                Offset(p.x * size.width + sway, y * size.height),
            )
        }
    }
}
