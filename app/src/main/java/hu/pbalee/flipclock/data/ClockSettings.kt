package hu.pbalee.flipclock.data

import android.content.pm.ActivityInfo

enum class ClockFont(val label: String, val systemName: String?) {
    CONDENSED("Keskeny", "sans-serif-condensed"),
    SANS("Modern", "sans-serif"),
    LIGHT("Vékony", "sans-serif-light"),
    MEDIUM("Közepes", "sans-serif-medium"),
    SERIF("Talpas", "serif"),
    MONO("Írógép", "monospace"),
    CURSIVE("Kézírás", "cursive"),
    CUSTOM("Saját (TTF/OTF)", null),
}

enum class BackgroundType(val label: String) {
    SOLID("Egyszínű"),
    GRADIENT("Színátmenet"),
    PHOTO("Fénykép"),
    VIDEO("Videó"),
    ANIMATED("Animált"),
}

enum class AnimatedBackground(val label: String) {
    MONTHLY("Hónap szerint (automatikus)"),
    STARS("Csillagos ég"),
    SNOW("Hóesés"),
    AURORA("Sarki fény"),
    BUBBLES("Buborékok"),
    PETALS("Tavaszi virágszirmok"),
    RAIN("Eső"),
    FIREFLIES("Nyári éj, szentjánosbogarak"),
    SUNSET("Naplemente"),
    METEORS("Hullócsillagok"),
    LEAVES("Őszi levelek"),
    WINTER_LIGHTS("Téli fények"),
}

enum class OrientationMode(val label: String, val activityInfo: Int) {
    AUTO("Automatikus", ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR),
    PORTRAIT("Álló", ActivityInfo.SCREEN_ORIENTATION_PORTRAIT),
    PORTRAIT_REVERSE("Álló (fordított)", ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT),
    LANDSCAPE("Fekvő", ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE),
    LANDSCAPE_REVERSE("Fekvő (fordított)", ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE),
}

data class ClockSettings(
    // Óra
    val font: ClockFont = ClockFont.CONDENSED,
    val boldFont: Boolean = true,
    val use24h: Boolean = true,
    val showSeconds: Boolean = false,
    val showDate: Boolean = true,
    val cardColor: Int = 0xFF1C1C1E.toInt(),
    val digitColor: Int = 0xFFF2F2F7.toInt(),
    val cardAlpha: Float = 1f,
    val textColor: Int = 0xFFFFFFFF.toInt(),
    val customFontStamp: Long = 0L,

    // Háttér
    val background: BackgroundType = BackgroundType.GRADIENT,
    val solidColor: Int = 0xFF000000.toInt(),
    val gradientTop: Int = 0xFF0F2027.toInt(),
    val gradientBottom: Int = 0xFF2C5364.toInt(),
    val photoUri: String? = null,
    val photoDim: Float = 0.35f,
    val videoUri: String? = null,
    val animation: AnimatedBackground = AnimatedBackground.STARS,

    // Kijelző
    val orientation: OrientationMode = OrientationMode.AUTO,
    val burnInShift: Boolean = true,
    val nightDimEnabled: Boolean = false,
    val nightFrom: Int = 23,
    val nightTo: Int = 6,
    val nightDimLevel: Float = 0.6f,

    // Hangjelzés
    val chimeEnabled: Boolean = true,
    val chimeDouble: Boolean = true,
    val chimeFrom: Int = 8,
    val chimeTo: Int = 21,

    // Szilveszter
    val fireworksEnabled: Boolean = true,

    // Widget
    val widgetCardColor: Int = 0xFF1C1C1E.toInt(),
    val widgetDigitColor: Int = 0xFFF2F2F7.toInt(),
    val widgetLabelColor: Int = 0xFFBDBDBD.toInt(),
    val widgetCardAlpha: Float = 1f,
    val widgetCardPhoto: Boolean = false,
    val widgetPhotoUri: String? = null,
    val widgetNameDay: Boolean = true,
    val screenNameDay: Boolean = true,
    val weatherEnabled: Boolean = false,
    val weatherOnScreen: Boolean = true,
    val weatherOnWidget: Boolean = true,
    val weatherCity: String? = null,
    val weatherLat: Float = 0f,
    val weatherLon: Float = 0f,
)

/**
 * Igaz, ha [hour] a [from]..[to] tartományba esik. Kezeli az éjfélen átnyúló
 * tartományt is (pl. 22 → 6). [endInclusive] = false esetén a [to] óra már nincs benne.
 */
fun hourInRange(hour: Int, from: Int, to: Int, endInclusive: Boolean = true): Boolean {
    val end = if (endInclusive) to else (to + 23) % 24
    if (!endInclusive && from == to) return false
    return if (from <= end) hour in from..end else hour >= from || hour <= end
}

val COLOR_SWATCHES: List<Int> = listOf(
    0xFF000000, 0xFF1C1C1E, 0xFF37474F, 0xFF0F2027, 0xFF2C5364, 0xFF1A237E,
    0xFF4A148C, 0xFF880E4F, 0xFFB71C1C, 0xFFE65100, 0xFF1B5E20, 0xFF004D40,
    0xFF80DEEA, 0xFFFFD54F, 0xFFFFAB91, 0xFF9E9E9E, 0xFFBDBDBD, 0xFFF2F2F7, 0xFFFFFFFF,
).map { it.toInt() }
