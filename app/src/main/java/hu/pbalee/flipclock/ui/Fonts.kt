package hu.pbalee.flipclock.ui

import android.content.Context
import android.graphics.Typeface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import hu.pbalee.flipclock.data.ClockFont
import hu.pbalee.flipclock.data.ClockSettings
import java.io.File

const val CUSTOM_FONT_FILE = "custom_font"

fun customFontFile(context: Context) = File(context.filesDir, CUSTOM_FONT_FILE)

@Composable
fun rememberClockFontFamily(settings: ClockSettings): FontFamily {
    val context = LocalContext.current
    return remember(settings.font, settings.customFontStamp) {
        fontFamilyFor(context, settings.font)
    }
}

fun fontFamilyFor(context: Context, font: ClockFont): FontFamily {
    if (font == ClockFont.CUSTOM) {
        val file = customFontFile(context)
        return if (file.exists()) {
            try {
                FontFamily(Typeface.createFromFile(file))
            } catch (e: RuntimeException) {
                FontFamily.SansSerif
            }
        } else {
            FontFamily.SansSerif
        }
    }
    return FontFamily(Typeface.create(font.systemName, Typeface.NORMAL))
}
