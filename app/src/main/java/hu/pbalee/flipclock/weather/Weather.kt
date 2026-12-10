package hu.pbalee.flipclock.weather

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import hu.pbalee.flipclock.data.SettingsRepository
import hu.pbalee.flipclock.widget.FlipClockWidget
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

/** Az utoljára lekért időjárás. */
data class WeatherNow(
    val temperature: Float,
    val code: Int,
    val isDay: Boolean,
    val updatedAt: Long,
) {
    /** Rövid szöveg a widgetre, pl. "☁ 5°". */
    fun short(): String = "${icon(code, isDay)} ${temperature.roundToInt()}°"
}

data class Place(val name: String, val lat: Float, val lon: Float)

/** Open-Meteo: ingyenes, regisztráció és API-kulcs nélkül. */
object WeatherClient {

    fun geocode(name: String): Place? {
        val q = URLEncoder.encode(name.trim(), "UTF-8")
        val json = get("https://geocoding-api.open-meteo.com/v1/search?name=$q&count=1&language=hu&format=json")
            ?: return null
        val results = JSONObject(json).optJSONArray("results") ?: return null
        if (results.length() == 0) return null
        val r = results.getJSONObject(0)
        return Place(
            name = r.optString("name", name),
            lat = r.getDouble("latitude").toFloat(),
            lon = r.getDouble("longitude").toFloat(),
        )
    }

    fun current(lat: Float, lon: Float): WeatherNow? {
        val json = get(
            "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
                "&current=temperature_2m,weather_code,is_day&timezone=auto"
        ) ?: return null
        val c = JSONObject(json).optJSONObject("current") ?: return null
        return WeatherNow(
            temperature = c.getDouble("temperature_2m").toFloat(),
            code = c.getInt("weather_code"),
            isDay = c.optInt("is_day", 1) == 1,
            updatedAt = System.currentTimeMillis(),
        )
    }

    private fun get(url: String): String? {
        val conn = URL(url).openConnection() as HttpURLConnection
        return try {
            conn.connectTimeout = 10_000
            conn.readTimeout = 10_000
            conn.setRequestProperty("User-Agent", "FlipClock-Android")
            if (conn.responseCode != 200) null else conn.inputStream.bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            null
        } finally {
            conn.disconnect()
        }
    }
}

/** Az utolsó időjárás tárolása (külön a beállításoktól). */
object WeatherStore {
    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences("flipclock_weather", Context.MODE_PRIVATE)

    fun load(context: Context): WeatherNow? {
        val p = prefs(context)
        if (!p.contains("updatedAt")) return null
        return WeatherNow(
            temperature = p.getFloat("temperature", 0f),
            code = p.getInt("code", 0),
            isDay = p.getBoolean("isDay", true),
            updatedAt = p.getLong("updatedAt", 0L),
        )
    }

    fun save(context: Context, w: WeatherNow) {
        prefs(context).edit()
            .putFloat("temperature", w.temperature)
            .putInt("code", w.code)
            .putBoolean("isDay", w.isDay)
            .putLong("updatedAt", w.updatedAt)
            .apply()
    }

    fun clear(context: Context) = prefs(context).edit().clear().apply()
}

class WeatherWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val s = SettingsRepository.get(applicationContext).state.value
        if (!s.weatherEnabled || s.weatherCity == null) return Result.success()
        val w = WeatherClient.current(s.weatherLat, s.weatherLon) ?: return Result.retry()
        WeatherStore.save(applicationContext, w)
        FlipClockWidget.updateAll(applicationContext)
        return Result.success()
    }
}

object WeatherScheduler {
    private const val PERIODIC = "weather_periodic"
    private const val NOW = "weather_now"

    /** Bekapcsolt időjárásnál félóránkénti frissítést ütemez, egyébként leállítja. */
    fun sync(context: Context, refreshNow: Boolean = false) {
        val wm = WorkManager.getInstance(context)
        val s = SettingsRepository.get(context).state.value
        if (!s.weatherEnabled || s.weatherCity == null) {
            wm.cancelUniqueWork(PERIODIC)
            return
        }
        val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
        wm.enqueueUniquePeriodicWork(
            PERIODIC,
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<WeatherWorker>(30, TimeUnit.MINUTES).setConstraints(constraints).build(),
        )
        if (refreshNow) {
            wm.enqueueUniqueWork(
                NOW,
                androidx.work.ExistingWorkPolicy.REPLACE,
                OneTimeWorkRequestBuilder<WeatherWorker>().setConstraints(constraints).build(),
            )
        }
    }
}

/** WMO időjárás-kód → ikon. */
fun icon(code: Int, isDay: Boolean): String = when (code) {
    0 -> if (isDay) "☀" else "☾"
    1, 2 -> if (isDay) "⛅" else "☁"
    3 -> "☁"
    45, 48 -> "🌫"
    51, 53, 55, 56, 57 -> "🌦"
    61, 63, 65, 66, 67, 80, 81, 82 -> "🌧"
    71, 73, 75, 77, 85, 86 -> "❄"
    95, 96, 99 -> "⛈"
    else -> "•"
}

/** WMO időjárás-kód → magyar leírás. */
fun describe(code: Int): String = when (code) {
    0 -> "derült"
    1 -> "többnyire derült"
    2 -> "részben felhős"
    3 -> "borult"
    45, 48 -> "köd"
    51, 53, 55 -> "szitálás"
    56, 57 -> "ónos szitálás"
    61, 63, 65 -> "eső"
    66, 67 -> "ónos eső"
    71, 73, 75, 77 -> "havazás"
    80, 81, 82 -> "zápor"
    85, 86 -> "hózápor"
    95, 96, 99 -> "zivatar"
    else -> "ismeretlen"
}
