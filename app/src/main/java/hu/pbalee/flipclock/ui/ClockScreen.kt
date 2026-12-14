package hu.pbalee.flipclock.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import hu.pbalee.flipclock.data.ClockSettings
import hu.pbalee.flipclock.data.hourInRange
import hu.pbalee.flipclock.data.NameDays
import hu.pbalee.flipclock.weather.WeatherStore
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import kotlin.random.Random

/**
 * A teljes óraképernyő: háttér, lapozós számok, dátum, éjszakai halványítás,
 * óránkénti csippanás és szilveszteri tűzijáték.
 *
 * @param isPreview a beállítások kis előnézete: nincs hang, nincs automatikus tűzijáték.
 * @param showControls koppintásra megjelenő beállítás-gomb (képernyőkímélőben nincs).
 * @param fireworksRequest minden növelése elindít egy tűzijátékot (kipróbáláshoz).
 */
@Composable
fun ClockScreen(
    settings: ClockSettings,
    modifier: Modifier = Modifier,
    isPreview: Boolean = false,
    showControls: Boolean = true,
    fireworksRequest: Int = 0,
    onOpenSettings: () -> Unit = {},
) {
    val now by rememberCurrentTime()
    val current by rememberUpdatedState(settings)
    val fontFamily = rememberClockFontFamily(settings)
    val context = LocalContext.current
    val weatherState by WeatherStore.flow(context).collectAsState()
    val weather = weatherState?.takeIf {
        settings.weatherEnabled && settings.weatherOnScreen && settings.weatherCity != null && it.isFresh
    }
    val today = now.toLocalDate()
    val nameDay = remember(today, settings.screenNameDay) {
        if (settings.screenNameDay) NameDays.forDate(today) else null
    }
    val info = InfoData(weather, settings.weatherCity, nameDay, settings.showDate, Color(settings.textColor))

    var fireworksActive by remember { mutableStateOf(false) }
    var fireworksYear by remember { mutableIntStateOf(-1) }
    var controlsVisible by remember { mutableStateOf(false) }

    // Kézi indítás (beállításokból).
    LaunchedEffect(fireworksRequest) {
        if (fireworksRequest > 0) fireworksActive = true
    }

    // Szilveszter éjfél: január 1., 0:00.
    LaunchedEffect(now.year, now.dayOfYear, now.hour, now.minute) {
        if (!isPreview && current.fireworksEnabled &&
            now.dayOfYear == 1 && now.hour == 0 && now.minute == 0 && fireworksYear != now.year
        ) {
            fireworksYear = now.year
            fireworksActive = true
        }
    }

    // Kerek órai csippanás – csak a perc első pár másodpercében, hogy
    // megnyitáskor (pl. 15:00:40-kor) ne szóljon.
    LaunchedEffect(now.hour, now.minute) {
        val s = current
        if (!isPreview && s.chimeEnabled && now.minute == 0 && now.second <= 2 &&
            hourInRange(now.hour, s.chimeFrom, s.chimeTo)
        ) {
            Chime.play(s.chimeDouble)
        }
    }

    // Beégés elleni finom elmozdítás, percenként.
    var shiftTarget by remember { mutableStateOf(Offset.Zero) }
    LaunchedEffect(now.minute, settings.burnInShift, isPreview) {
        shiftTarget = if (settings.burnInShift && !isPreview) {
            Offset(Random.nextInt(-12, 13).toFloat(), Random.nextInt(-12, 13).toFloat())
        } else {
            Offset.Zero
        }
    }
    val shiftX by animateDpAsState(shiftTarget.x.dp, tween(3000), label = "shiftX")
    val shiftY by animateDpAsState(shiftTarget.y.dp, tween(3000), label = "shiftY")

    LaunchedEffect(controlsVisible) {
        if (controlsVisible) {
            delay(4000)
            controlsVisible = false
        }
    }

    val tapModifier = if (showControls && !isPreview) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
        ) { controlsVisible = !controlsVisible }
    } else {
        Modifier
    }

    Box(modifier.fillMaxSize().background(Color.Black).then(tapModifier)) {
        ClockBackground(settings, Modifier.fillMaxSize())

        ClockFace(
            now = now,
            settings = settings,
            fontFamily = fontFamily,
            info = info,
            modifier = Modifier
                .fillMaxSize()
                .padding(if (isPreview) 8.dp else 20.dp)
                .offset(shiftX, shiftY),
        )

        val dimmed = settings.nightDimEnabled && !fireworksActive &&
            hourInRange(now.hour, settings.nightFrom, settings.nightTo, endInclusive = false)
        if (dimmed) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = settings.nightDimLevel.coerceIn(0f, 0.9f)))
            )
        }

        if (fireworksActive) {
            Fireworks(
                modifier = Modifier.fillMaxSize(),
                durationMillis = if (isPreview) 15_000L else 60_000L,
                onFinished = { fireworksActive = false },
            )
            Text(
                text = "Boldog új évet!",
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 24.dp),
                style = TextStyle(
                    color = Color(0xFFFFE082),
                    fontSize = if (isPreview) 18.sp else 34.sp,
                    fontWeight = FontWeight.Bold,
                    shadow = Shadow(Color.Black, Offset(0f, 3f), 8f),
                ),
            )
        }

        if (showControls && !isPreview) {
            AnimatedVisibility(
                visible = controlsVisible,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp),
            ) {
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.background(Color.Black.copy(alpha = 0.4f), shape = CircleShape),
                ) {
                    Icon(Icons.Filled.Settings, contentDescription = "Beállítások", tint = Color.White)
                }
            }
        }
    }
}

/** Másodpercenként, a másodperc határára igazítva frissülő idő. */
@Composable
fun rememberCurrentTime(): State<LocalDateTime> = produceState(LocalDateTime.now()) {
    while (true) {
        val n = LocalDateTime.now()
        value = n
        delay(1000L - n.nano / 1_000_000 + 5L)
    }
}

private val HU_MONTHS = listOf(
    "január", "február", "március", "április", "május", "június",
    "július", "augusztus", "szeptember", "október", "november", "december",
)
private val HU_DAYS = listOf("hétfő", "kedd", "szerda", "csütörtök", "péntek", "szombat", "vasárnap")

private fun hungarianDate(now: LocalDateTime, use24h: Boolean): String {
    val base = "${now.year}. ${HU_MONTHS[now.monthValue - 1]} ${now.dayOfMonth}., " +
        HU_DAYS[now.dayOfWeek.value - 1]
    return if (use24h) base else base + if (now.hour < 12) " · de." else " · du."
}

@Composable
private fun ClockFace(
    now: LocalDateTime,
    settings: ClockSettings,
    fontFamily: FontFamily,
    info: InfoData,
    modifier: Modifier = Modifier,
) {
    val panel = !info.isEmpty
    val cardColor = Color(settings.cardColor).copy(alpha = settings.cardAlpha.coerceIn(0.1f, 1f))
    val digitColor = Color(settings.digitColor)
    val textColor = Color(settings.textColor)
    val weight = if (settings.boldFont) FontWeight.Bold else FontWeight.Normal

    val hourValue = if (settings.use24h) now.hour else (now.hour % 12).let { if (it == 0) 12 else it }
    val hh = if (settings.use24h) "%02d".format(hourValue) else hourValue.toString()
    val mm = "%02d".format(now.minute)
    val ss = "%02d".format(now.second)
    val date = hungarianDate(now, settings.use24h)

    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val landscape = maxWidth > maxHeight
        val boxWidth = maxWidth
        val boxHeight = maxHeight
        val sec = settings.showSeconds
        val secScale = 0.45f

        val style = CardStyle(fontFamily, weight, cardColor, digitColor)

        if (landscape) {
            val ratio = 0.82f
            val gap = maxWidth * 0.03f
            val units = if (sec) 2f + secScale else 2f
            var cardW = (maxWidth * 0.94f - gap * (if (sec) 2 else 1)) / units
            var cardH = cardW * ratio
            val maxH = maxHeight * (if (panel) 0.6f else if (settings.showDate) 0.72f else 0.9f)
            if (cardH > maxH) {
                cardH = maxH
                cardW = cardH / ratio
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(gap),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    ClockCard(hh, cardW, cardH, style)
                    ClockCard(mm, cardW, cardH, style)
                    if (sec) ClockCard(ss, cardW * secScale, cardH * secScale, style)
                }
                if (panel) {
                    Spacer(Modifier.height(cardH * 0.07f))
                    val rowW = cardW * units + gap * (if (sec) 2 else 1)
                    InfoPanel(now, info, rowW, minOf(cardH * 0.45f, boxHeight * 0.3f), settings.use24h)
                } else if (settings.showDate) {
                    Spacer(Modifier.height(cardH * 0.08f))
                    DateLine(date, minOf(cardH * 0.14f, boxWidth / 18f), textColor)
                }
            }
        } else {
            val ratio = 0.72f
            val gap = maxHeight * 0.025f
            val rows = if (sec) 2f + secScale else 2f
            var cardW = maxWidth * 0.84f
            var cardH = cardW * ratio
            val avail = maxHeight * (if (panel) 0.7f else if (settings.showDate) 0.8f else 0.92f) - gap * (if (sec) 2 else 1)
            if (cardH * rows > avail) {
                cardH = avail / rows
                cardW = cardH / ratio
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(gap),
            ) {
                ClockCard(hh, cardW, cardH, style)
                ClockCard(mm, cardW, cardH, style)
                if (sec) ClockCard(ss, cardW * secScale, cardH * secScale, style)
                if (panel) {
                    InfoPanel(now, info, boxWidth * 0.98f, minOf(cardH * 0.6f, boxWidth * 0.36f), settings.use24h)
                } else if (settings.showDate) {
                    DateLine(date, minOf(cardH * 0.16f, boxWidth / 16f), textColor)
                }
            }
        }
    }
}

private class CardStyle(
    val fontFamily: FontFamily,
    val fontWeight: FontWeight,
    val cardColor: Color,
    val digitColor: Color,
)

@Composable
private fun ClockCard(text: String, width: Dp, height: Dp, style: CardStyle) = FlipCard(
    value = text,
    width = width,
    height = height,
    fontFamily = style.fontFamily,
    fontWeight = style.fontWeight,
    cardColor = style.cardColor,
    digitColor = style.digitColor,
)

@Composable
private fun DateLine(text: String, height: Dp, color: Color) {
    val fontSize = with(LocalDensity.current) { height.toSp() }
    Text(
        text = text,
        maxLines = 1,
        style = TextStyle(
            color = color,
            fontSize = fontSize,
            textAlign = TextAlign.Center,
            shadow = Shadow(Color.Black.copy(alpha = 0.7f), Offset(0f, 2f), 6f),
        ),
    )
}
