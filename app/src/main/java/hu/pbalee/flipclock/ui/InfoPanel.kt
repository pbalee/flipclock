package hu.pbalee.flipclock.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import hu.pbalee.flipclock.weather.WeatherNow
import hu.pbalee.flipclock.weather.describe
import java.time.LocalDateTime
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import androidx.compose.ui.graphics.Canvas as GraphicsCanvas

/** A kártyák alatti információs sáv tartalma. */
class InfoData(
    val weather: WeatherNow?,
    val city: String?,
    val nameDay: String?,
    val showDate: Boolean,
    val textColor: Color = Color.White,
) {
    val isEmpty get() = weather == null && nameDay == null
}

private val HU_DAYS_CAP = listOf("Hétfő", "Kedd", "Szerda", "Csütörtök", "Péntek", "Szombat", "Vasárnap")
private val HU_MONTHS = listOf(
    "január", "február", "március", "április", "május", "június",
    "július", "augusztus", "szeptember", "október", "november", "december",
)

private val panelShadow = Shadow(Color.Black.copy(alpha = 0.7f), Offset(0f, 2f), 6f)

/**
 * HTC-stílusú sáv. Felső sor: település + leírás | ikon | hőmérséklet + max/min.
 * Alsó sor: dátum és névnap. Minden szöveg a rendelkezésre álló helyhez méreteződik.
 */
@Composable
fun InfoPanel(
    now: LocalDateTime,
    info: InfoData,
    width: Dp,
    height: Dp,
    use24h: Boolean,
) {
    val w = info.weather
    CompositionLocalProvider(LocalPanelTextColor provides info.textColor) {
        InfoPanelContent(now, info, width, height, use24h)
    }
}

private val LocalPanelTextColor = compositionLocalOf { Color.White }

@Composable
private fun InfoPanelContent(
    now: LocalDateTime,
    info: InfoData,
    width: Dp,
    height: Dp,
    use24h: Boolean,
) {
    val w = info.weather
    val bottomParts = buildList {
        if (info.showDate) {
            val ampm = if (use24h) "" else if (now.hour < 12) " (de.)" else " (du.)"
            add("${HU_DAYS_CAP[now.dayOfWeek.value - 1]}, ${HU_MONTHS[now.monthValue - 1]} ${now.dayOfMonth}.$ampm")
        }
        if (!info.nameDay.isNullOrEmpty()) add("Névnap: ${info.nameDay}")
    }
    val bottom = bottomParts.joinToString("   ·   ")

    Column(
        Modifier
            .width(width)
            .height(height)
            .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(height * 0.14f))
            .padding(horizontal = height * 0.1f, vertical = height * 0.06f),
        verticalArrangement = Arrangement.Center,
    ) {
        if (w != null) {
            Row(
                Modifier.fillMaxWidth().weight(if (bottom.isEmpty()) 1f else 0.7f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Bal: település, leírás
                BoxWithConstraints(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.CenterStart) {
                    val cw = maxWidth
                    val ch = maxHeight
                    Column {
                        FitText(info.city ?: "", cw, ch * 0.46f, FontWeight.Bold)
                        FitText(capitalize(describe(w.code)), cw, ch * 0.32f)
                    }
                }
                WeatherIcon(w.code, w.isDay, Modifier.fillMaxHeight().aspectRatio(1f).padding(height * 0.03f))
                // Jobb: hőmérséklet, max/min
                BoxWithConstraints(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.CenterEnd) {
                    val cw = maxWidth
                    val ch = maxHeight
                    val hasRange = !w.max.isNaN() && !w.min.isNaN()
                    // A hőmérséklet kapja a szélesség ~45%-át, a max/min a többit.
                    val tempW = if (hasRange) cw * 0.45f else cw
                    val gap = ch * 0.08f
                    val rangeW = cw - tempW - gap
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FitText("${w.temperature.roundToInt()}°", tempW, ch * 0.8f, FontWeight.Bold, TextAlign.End)
                        if (hasRange) {
                            Spacer(Modifier.width(gap))
                            Column {
                                FitText("max ${w.max.roundToInt()}°", rangeW, ch * 0.3f)
                                FitText("min ${w.min.roundToInt()}°", rangeW, ch * 0.3f)
                            }
                        }
                    }
                }
            }
        }
        if (bottom.isNotEmpty()) {
            BoxWithConstraints(
                Modifier.fillMaxWidth().weight(if (w == null) 1f else 0.3f),
                contentAlignment = Alignment.Center,
            ) {
                FitText(bottom, maxWidth, maxHeight * (if (w == null) 0.5f else 0.85f), align = TextAlign.Center)
            }
        }
    }
}

/**
 * Egysoros szöveg, amelynek mérete a magasságból és a szélességből adódik
 * (becsült karakterszélességgel), így nem lóg ki.
 */
@Composable
private fun FitText(
    text: String,
    maxWidth: Dp,
    maxHeight: Dp,
    weight: FontWeight = FontWeight.Normal,
    align: TextAlign = TextAlign.Start,
) {
    val color = LocalPanelTextColor.current
    val charFactor = if (weight == FontWeight.Bold) 0.62f else 0.56f
    val byWidth = maxWidth / (text.length.coerceAtLeast(1) * charFactor)
    val px = minOf(maxHeight * 0.82f, byWidth)
    val size = with(LocalDensity.current) { px.toSp() }
    Text(
        text = text,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        style = TextStyle(
            color = color,
            fontSize = size,
            lineHeight = size * 1.15f,
            fontWeight = weight,
            textAlign = align,
            shadow = panelShadow,
        ),
    )
}

private fun capitalize(s: String) = s.replaceFirstChar { it.uppercase() }

// ---------------------------------------------------------------- Ikon

private enum class Sky { CLEAR, PARTLY, CLOUDY, FOG, DRIZZLE, RAIN, SNOW, THUNDER }

private fun skyOf(code: Int): Sky = when (code) {
    0 -> Sky.CLEAR
    1, 2 -> Sky.PARTLY
    3 -> Sky.CLOUDY
    45, 48 -> Sky.FOG
    51, 53, 55, 56, 57 -> Sky.DRIZZLE
    61, 63, 65, 66, 67, 80, 81, 82 -> Sky.RAIN
    71, 73, 75, 77, 85, 86 -> Sky.SNOW
    95, 96, 99 -> Sky.THUNDER
    else -> Sky.CLOUDY
}

/** Rajzolt időjárás-ikon (nincs szükség képfájlokra). */
@Composable
fun WeatherIcon(code: Int, isDay: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier) { drawWeatherIcon(code, isDay) }
}

/** Ugyanez az ikon bitképként – a widgethez. */
fun renderWeatherIcon(code: Int, isDay: Boolean, sizePx: Int): Bitmap {
    val image = ImageBitmap(sizePx, sizePx)
    CanvasDrawScope().draw(
        Density(1f),
        LayoutDirection.Ltr,
        GraphicsCanvas(image),
        Size(sizePx.toFloat(), sizePx.toFloat()),
    ) {
        drawWeatherIcon(code, isDay)
    }
    return image.asAndroidBitmap()
}

fun DrawScope.drawWeatherIcon(code: Int, isDay: Boolean) {
    val s = size.minDimension
    when (val sky = skyOf(code)) {
        Sky.CLEAR -> celestial(isDay, Offset(s * 0.5f, s * 0.5f), s * 0.28f)
        Sky.PARTLY -> {
            celestial(isDay, Offset(s * 0.38f, s * 0.36f), s * 0.22f)
            cloud(Offset(s * 0.58f, s * 0.62f), s * 0.6f, Color.White)
        }
        Sky.CLOUDY -> {
            cloud(Offset(s * 0.38f, s * 0.42f), s * 0.5f, Color(0xFFB0BEC5))
            cloud(Offset(s * 0.56f, s * 0.6f), s * 0.62f, Color(0xFFECEFF1))
        }
        Sky.FOG -> {
            cloud(Offset(s * 0.5f, s * 0.42f), s * 0.6f, Color(0xFFCFD8DC))
            for (i in 0..2) {
                val y = s * (0.68f + i * 0.1f)
                drawLine(Color(0xFFCFD8DC), Offset(s * 0.18f, y), Offset(s * 0.82f, y), s * 0.045f, StrokeCap.Round)
            }
        }
        Sky.DRIZZLE, Sky.RAIN -> {
            cloud(Offset(s * 0.5f, s * 0.42f), s * 0.66f, Color(0xFFCFD8DC))
            val n = if (sky == Sky.RAIN) 4 else 3
            for (i in 0 until n) {
                val x = s * (0.3f + i * 0.4f / (n - 1))
                drawLine(
                    Color(0xFF64B5F6), Offset(x, s * 0.66f), Offset(x - s * 0.06f, s * 0.86f),
                    s * (if (sky == Sky.RAIN) 0.05f else 0.035f), StrokeCap.Round,
                )
            }
        }
        Sky.SNOW -> {
            cloud(Offset(s * 0.5f, s * 0.42f), s * 0.66f, Color(0xFFECEFF1))
            for (i in 0..3) {
                val x = s * (0.28f + i * 0.15f)
                val y = s * (if (i % 2 == 0) 0.72f else 0.84f)
                drawCircle(Color.White, s * 0.04f, Offset(x, y))
            }
        }
        Sky.THUNDER -> {
            cloud(Offset(s * 0.5f, s * 0.4f), s * 0.66f, Color(0xFF90A4AE))
            val bolt = Path().apply {
                moveTo(s * 0.52f, s * 0.6f)
                lineTo(s * 0.4f, s * 0.78f)
                lineTo(s * 0.5f, s * 0.78f)
                lineTo(s * 0.44f, s * 0.95f)
                lineTo(s * 0.62f, s * 0.72f)
                lineTo(s * 0.52f, s * 0.72f)
                lineTo(s * 0.58f, s * 0.6f)
                close()
            }
            drawPath(bolt, Color(0xFFFFD54F))
        }
    }
}

private fun DrawScope.celestial(day: Boolean, c: Offset, r: Float) {
    if (day) {
        for (i in 0 until 8) {
            val a = i * PI.toFloat() / 4f
            drawLine(
                Color(0xFFFFCA28),
                Offset(c.x + cos(a) * r * 1.3f, c.y + sin(a) * r * 1.3f),
                Offset(c.x + cos(a) * r * 1.65f, c.y + sin(a) * r * 1.65f),
                r * 0.16f,
                StrokeCap.Round,
            )
        }
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF176), Color(0xFFFFB300)), c, r), r, c)
    } else {
        drawCircle(Brush.radialGradient(listOf(Color(0xFFF5F5F5), Color(0xFFBDBDBD)), c, r), r, c)
        drawCircle(Color(0x33000000), r * 0.18f, Offset(c.x - r * 0.3f, c.y - r * 0.2f))
        drawCircle(Color(0x26000000), r * 0.12f, Offset(c.x + r * 0.35f, c.y + r * 0.1f))
        drawCircle(Color(0x22000000), r * 0.1f, Offset(c.x - r * 0.05f, c.y + r * 0.45f))
    }
}

/** Felhő néhány körből és egy lekerekített talpból; [w] a felhő szélessége. */
private fun DrawScope.cloud(c: Offset, w: Float, color: Color) {
    val h = w * 0.32f
    drawRoundRect(
        color = color,
        topLeft = Offset(c.x - w / 2f, c.y),
        size = Size(w, h),
        cornerRadius = CornerRadius(h / 2f),
    )
    drawCircle(color, w * 0.2f, Offset(c.x - w * 0.2f, c.y + h * 0.15f))
    drawCircle(color, w * 0.27f, Offset(c.x + w * 0.08f, c.y - h * 0.05f))
    drawCircle(color, w * 0.16f, Offset(c.x + w * 0.32f, c.y + h * 0.3f))
}
