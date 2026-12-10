package hu.pbalee.flipclock.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import hu.pbalee.flipclock.weather.WeatherNow
import hu.pbalee.flipclock.weather.describe
import java.time.LocalDateTime
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/** A kártyák alatti információs sáv tartalma. */
class InfoData(
    val weather: WeatherNow?,
    val city: String?,
    val nameDay: String?,
    val showDate: Boolean,
) {
    val isEmpty get() = weather == null && nameDay == null
}

private val HU_DAYS_CAP = listOf("Hétfő", "Kedd", "Szerda", "Csütörtök", "Péntek", "Szombat", "Vasárnap")
private val HU_MONTHS_SHORT = listOf(
    "jan.", "febr.", "márc.", "ápr.", "máj.", "jún.", "júl.", "aug.", "szept.", "okt.", "nov.", "dec.",
)

private val panelShadow = Shadow(Color.Black.copy(alpha = 0.7f), Offset(0f, 2f), 6f)

/**
 * HTC-stílusú sáv: bal oldalon település, időjárás és névnap, középen ikon,
 * jobb oldalon dátum, hőmérséklet és napi max/min.
 */
@Composable
fun InfoPanel(
    now: LocalDateTime,
    info: InfoData,
    width: Dp,
    height: Dp,
    use24h: Boolean,
) {
    val density = LocalDensity.current
    fun sp(dp: Dp): TextUnit = with(density) { dp.toSp() }

    val big = sp(height * 0.30f)
    val small = sp(height * 0.20f)
    val temp = sp(height * 0.48f)
    val tiny = sp(height * 0.16f)
    val w = info.weather

    Row(
        Modifier
            .width(width)
            .height(height)
            .background(Color.Black.copy(alpha = 0.28f), RoundedCornerShape(height * 0.18f))
            .padding(horizontal = height * 0.18f, vertical = height * 0.08f),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Bal oldal
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
            if (w != null && info.city != null) {
                PanelText(info.city, big, FontWeight.Bold)
                PanelText(capitalize(describe(w.code)), small)
            }
            if (info.nameDay != null && info.nameDay.isNotEmpty()) {
                PanelText(
                    if (w != null) "Névnap: ${info.nameDay}" else info.nameDay,
                    if (w != null) small else big,
                    if (w != null) FontWeight.Normal else FontWeight.Bold,
                )
                if (w == null) PanelText("névnapja", small)
            }
        }

        // Ikon
        if (w != null) {
            WeatherIcon(w.code, w.isDay, Modifier.size(height * 0.95f))
            Spacer(Modifier.width(height * 0.1f))
        }

        // Jobb oldal
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.Center) {
            if (info.showDate) {
                val ampm = if (use24h) "" else if (now.hour < 12) " · de." else " · du."
                PanelText(
                    "${HU_DAYS_CAP[now.dayOfWeek.value - 1]}, ${HU_MONTHS_SHORT[now.monthValue - 1]} ${now.dayOfMonth}.$ampm",
                    small,
                    align = TextAlign.End,
                )
            }
            if (w != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PanelText("${w.temperature.roundToInt()}°", temp, FontWeight.Bold)
                    if (!w.max.isNaN() && !w.min.isNaN()) {
                        Spacer(Modifier.width(height * 0.12f))
                        Column {
                            PanelText("max ${w.max.roundToInt()}°", tiny)
                            PanelText("min ${w.min.roundToInt()}°", tiny)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PanelText(
    text: String,
    size: TextUnit,
    weight: FontWeight = FontWeight.Normal,
    align: TextAlign = TextAlign.Start,
) {
    Text(
        text = text,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        style = TextStyle(
            color = Color.White,
            fontSize = size,
            lineHeight = size * 1.1f,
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

/** Egyszerű, rajzolt időjárás-ikon (nincs szükség képfájlokra). */
@Composable
fun WeatherIcon(code: Int, isDay: Boolean, modifier: Modifier = Modifier) {
    val sky = skyOf(code)
    run {
        Canvas(modifier) {
            val s = size.minDimension
            when (sky) {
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
    val shade = color.copy(alpha = 1f)
    drawRoundRect(
        color = shade,
        topLeft = Offset(c.x - w / 2f, c.y),
        size = Size(w, h),
        cornerRadius = CornerRadius(h / 2f),
    )
    drawCircle(shade, w * 0.2f, Offset(c.x - w * 0.2f, c.y + h * 0.15f))
    drawCircle(shade, w * 0.27f, Offset(c.x + w * 0.08f, c.y - h * 0.05f))
    drawCircle(shade, w * 0.16f, Offset(c.x + w * 0.32f, c.y + h * 0.3f))
}
