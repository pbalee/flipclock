package hu.pbalee.flipclock.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.drawscope.clipRect
import kotlin.math.cos
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp

/**
 * Egy lapozós kártya (pl. "15"). Értékváltáskor a felső fél lecsapódik,
 * majd az új alsó fél a helyére fordul – mint a régi flip órákon.
 */
@Composable
fun FlipCard(
    value: String,
    width: Dp,
    height: Dp,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    cardColor: Color,
    digitColor: Color,
    modifier: Modifier = Modifier,
) {
    var shown by remember { mutableStateOf(value) }
    var previous by remember { mutableStateOf(value) }
    val progress = remember { Animatable(1f) }

    LaunchedEffect(value) {
        if (value != shown) {
            previous = shown
            shown = value
            progress.snapTo(0f)
            progress.animateTo(1f, tween(durationMillis = 650, easing = FastOutSlowInEasing))
            previous = value
        }
    }

    val density = LocalDensity.current
    val fontSize = with(density) { minOf(height * 0.8f, width * 0.72f).toSp() }
    val radius = width * 0.06f
    val hinge = maxOf(1.dp, height * 0.012f)
    val halfHeight = (height - hinge) / 2
    val p = progress.value

    val half = HalfSpec(width, halfHeight, height, radius, fontSize, fontFamily, fontWeight, cardColor, digitColor)

    Box(modifier.size(width, height)) {
        // Álló részek: felül már az új érték, alul még a régi.
        // Az álló feleknek csak azt a részét rajzoljuk ki, amit a lapozó fül épp nem takar,
        // így áttetsző kártyáknál sem látszik át a régi/új szám a fül alatt.
        val topVisible = if (p < 0.5f) 1f - cos(Math.toRadians(180.0 * p)).toFloat() else 1f
        val bottomVisible = if (p >= 0.5f && p < 1f) 1f - cos(Math.toRadians(180.0 * (1f - p))).toFloat() else 1f
        CardHalf(shown, top = true, spec = half, visible = topVisible)
        CardHalf(if (p < 1f) previous else shown, top = false, spec = half, visible = bottomVisible)

        if (p < 0.5f) {
            // A régi felső fél lefelé csapódik (0° → -90°).
            CardHalf(previous, top = true, spec = half, angle = -180f * p, shade = p)
        } else if (p < 1f) {
            // Az új alsó fél a helyére fordul (90° → 0°).
            CardHalf(shown, top = false, spec = half, angle = 180f * (1f - p), shade = 1f - p)
        }
    }
}

private class HalfSpec(
    val width: Dp,
    val halfHeight: Dp,
    val fullHeight: Dp,
    val radius: Dp,
    val fontSize: TextUnit,
    val fontFamily: FontFamily,
    val fontWeight: FontWeight,
    val cardColor: Color,
    val digitColor: Color,
)

@Composable
private fun BoxScope.CardHalf(
    text: String,
    top: Boolean,
    spec: HalfSpec,
    angle: Float = 0f,
    shade: Float = 0f,
    visible: Float = 1f,
) {
    if (visible <= 0.001f) return
    val shape = if (top) {
        RoundedCornerShape(topStart = spec.radius, topEnd = spec.radius)
    } else {
        RoundedCornerShape(bottomStart = spec.radius, bottomEnd = spec.radius)
    }
    val brush = if (top) {
        Brush.verticalGradient(listOf(lerp(spec.cardColor, Color.White, 0.07f), spec.cardColor))
    } else {
        Brush.verticalGradient(listOf(spec.cardColor, lerp(spec.cardColor, Color.Black, 0.12f)))
    }

    Box(
        Modifier
            .align(if (top) Alignment.TopCenter else Alignment.BottomCenter)
            .size(spec.width, spec.halfHeight)
            .graphicsLayer {
                rotationX = angle
                transformOrigin = if (top) TransformOrigin(0.5f, 1f) else TransformOrigin(0.5f, 0f)
                cameraDistance = 12f * density
            }
            .clip(shape)
            .drawWithContent {
                // Csak a csuklóponttól távolabbi, [visible] arányú sáv látszik.
                val h = size.height
                if (top) {
                    clipRect(top = 0f, bottom = h * visible) { this@drawWithContent.drawContent() }
                } else {
                    clipRect(top = h * (1f - visible), bottom = h) { this@drawWithContent.drawContent() }
                }
            }
            .background(brush)
            .drawWithContent {
                drawContent()
                if (shade > 0f) drawRect(Color.Black.copy(alpha = (shade * 0.5f).coerceIn(0f, 0.5f)))
            }
    ) {
        // A teljes magasságú számjegyet rajzoljuk, és a fél-kártya levágja.
        Box(
            Modifier
                .fillMaxWidth()
                .wrapContentHeight(
                    align = if (top) Alignment.Top else Alignment.Bottom,
                    unbounded = true,
                )
                .height(spec.fullHeight),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                color = spec.digitColor,
                maxLines = 1,
                softWrap = false,
                style = TextStyle(
                    fontSize = spec.fontSize,
                    lineHeight = spec.fontSize,
                    fontFamily = spec.fontFamily,
                    fontWeight = spec.fontWeight,
                    textAlign = TextAlign.Center,
                    lineHeightStyle = LineHeightStyle(
                        alignment = LineHeightStyle.Alignment.Center,
                        trim = LineHeightStyle.Trim.Both,
                    ),
                ),
            )
        }
    }
}
