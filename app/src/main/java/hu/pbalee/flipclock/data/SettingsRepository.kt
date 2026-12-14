package hu.pbalee.flipclock.data

import android.content.Context
import hu.pbalee.flipclock.widget.FlipClockWidget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Egyszerű, SharedPreferences-alapú beállítástár, egy közös példánnyal. */
class SettingsRepository private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext
        .getSharedPreferences("flipclock_settings", Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(load())
    val state: StateFlow<ClockSettings> = _state.asStateFlow()

    fun update(block: (ClockSettings) -> ClockSettings) {
        val updated = block(_state.value)
        _state.value = updated
        save(updated)
        FlipClockWidget.updateAll(appContext)
    }

    private fun load(): ClockSettings {
        val d = ClockSettings()
        return with(prefs) {
            ClockSettings(
                font = enumOr(getString("font", null), d.font),
                boldFont = getBoolean("boldFont", d.boldFont),
                use24h = getBoolean("use24h", d.use24h),
                showSeconds = getBoolean("showSeconds", d.showSeconds),
                showDate = getBoolean("showDate", d.showDate),
                cardColor = getInt("cardColor", d.cardColor),
                digitColor = getInt("digitColor", d.digitColor),
                cardAlpha = getFloat("cardAlpha", d.cardAlpha),
                textColor = getInt("textColor", d.textColor),
                customFontStamp = getLong("customFontStamp", d.customFontStamp),
                background = enumOr(getString("background", null), d.background),
                solidColor = getInt("solidColor", d.solidColor),
                gradientTop = getInt("gradientTop", d.gradientTop),
                gradientBottom = getInt("gradientBottom", d.gradientBottom),
                photoUri = getString("photoUri", d.photoUri),
                photoDim = getFloat("photoDim", d.photoDim),
                videoUri = getString("videoUri", d.videoUri),
                animation = enumOr(getString("animation", null), d.animation),
                orientation = enumOr(getString("orientation", null), d.orientation),
                burnInShift = getBoolean("burnInShift", d.burnInShift),
                nightDimEnabled = getBoolean("nightDimEnabled", d.nightDimEnabled),
                nightFrom = getInt("nightFrom", d.nightFrom),
                nightTo = getInt("nightTo", d.nightTo),
                nightDimLevel = getFloat("nightDimLevel", d.nightDimLevel),
                chimeEnabled = getBoolean("chimeEnabled", d.chimeEnabled),
                chimeDouble = getBoolean("chimeDouble", d.chimeDouble),
                chimeFrom = getInt("chimeFrom", d.chimeFrom),
                chimeTo = getInt("chimeTo", d.chimeTo),
                fireworksEnabled = getBoolean("fireworksEnabled", d.fireworksEnabled),
                widgetCardColor = getInt("widgetCardColor", d.widgetCardColor),
                widgetDigitColor = getInt("widgetDigitColor", d.widgetDigitColor),
                widgetLabelColor = getInt("widgetLabelColor", d.widgetLabelColor),
                widgetCardAlpha = getFloat("widgetCardAlpha", d.widgetCardAlpha),
                widgetCardPhoto = getBoolean("widgetCardPhoto", d.widgetCardPhoto),
                widgetPhotoUri = getString("widgetPhotoUri", d.widgetPhotoUri),
                widgetNameDay = getBoolean("widgetNameDay", d.widgetNameDay),
                screenNameDay = getBoolean("screenNameDay", d.screenNameDay),
                weatherEnabled = getBoolean("weatherEnabled", d.weatherEnabled),
                weatherOnScreen = getBoolean("weatherOnScreen", d.weatherOnScreen),
                weatherOnWidget = getBoolean("weatherOnWidget", d.weatherOnWidget),
                weatherCity = getString("weatherCity", d.weatherCity),
                weatherLat = getFloat("weatherLat", d.weatherLat),
                weatherLon = getFloat("weatherLon", d.weatherLon),
            )
        }
    }

    private fun save(s: ClockSettings) {
        prefs.edit()
            .putString("font", s.font.name)
            .putBoolean("boldFont", s.boldFont)
            .putBoolean("use24h", s.use24h)
            .putBoolean("showSeconds", s.showSeconds)
            .putBoolean("showDate", s.showDate)
            .putInt("cardColor", s.cardColor)
            .putInt("digitColor", s.digitColor)
            .putFloat("cardAlpha", s.cardAlpha)
            .putInt("textColor", s.textColor)
            .putLong("customFontStamp", s.customFontStamp)
            .putString("background", s.background.name)
            .putInt("solidColor", s.solidColor)
            .putInt("gradientTop", s.gradientTop)
            .putInt("gradientBottom", s.gradientBottom)
            .putString("photoUri", s.photoUri)
            .putFloat("photoDim", s.photoDim)
            .putString("videoUri", s.videoUri)
            .putString("animation", s.animation.name)
            .putString("orientation", s.orientation.name)
            .putBoolean("burnInShift", s.burnInShift)
            .putBoolean("nightDimEnabled", s.nightDimEnabled)
            .putInt("nightFrom", s.nightFrom)
            .putInt("nightTo", s.nightTo)
            .putFloat("nightDimLevel", s.nightDimLevel)
            .putBoolean("chimeEnabled", s.chimeEnabled)
            .putBoolean("chimeDouble", s.chimeDouble)
            .putInt("chimeFrom", s.chimeFrom)
            .putInt("chimeTo", s.chimeTo)
            .putBoolean("fireworksEnabled", s.fireworksEnabled)
            .putInt("widgetCardColor", s.widgetCardColor)
            .putInt("widgetDigitColor", s.widgetDigitColor)
            .putInt("widgetLabelColor", s.widgetLabelColor)
            .putFloat("widgetCardAlpha", s.widgetCardAlpha)
            .putBoolean("widgetCardPhoto", s.widgetCardPhoto)
            .putString("widgetPhotoUri", s.widgetPhotoUri)
            .putBoolean("widgetNameDay", s.widgetNameDay)
            .putBoolean("screenNameDay", s.screenNameDay)
            .putBoolean("weatherEnabled", s.weatherEnabled)
            .putBoolean("weatherOnScreen", s.weatherOnScreen)
            .putBoolean("weatherOnWidget", s.weatherOnWidget)
            .putString("weatherCity", s.weatherCity)
            .putFloat("weatherLat", s.weatherLat)
            .putFloat("weatherLon", s.weatherLon)
            .apply()
    }

    companion object {
        @Volatile
        private var instance: SettingsRepository? = null

        fun get(context: Context): SettingsRepository =
            instance ?: synchronized(this) {
                instance ?: SettingsRepository(context).also { instance = it }
            }
    }
}

private inline fun <reified T : Enum<T>> enumOr(name: String?, default: T): T =
    name?.let { n -> enumValues<T>().firstOrNull { it.name == n } } ?: default
