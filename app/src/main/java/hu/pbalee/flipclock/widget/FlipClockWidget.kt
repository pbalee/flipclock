package hu.pbalee.flipclock.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.AlarmClock
import android.view.View
import android.widget.RemoteViews
import hu.pbalee.flipclock.MainActivity
import hu.pbalee.flipclock.R
import hu.pbalee.flipclock.data.ClockSettings
import hu.pbalee.flipclock.data.NameDays
import hu.pbalee.flipclock.data.SettingsRepository
import hu.pbalee.flipclock.weather.WeatherScheduler
import hu.pbalee.flipclock.weather.WeatherStore
import java.time.LocalDate
import kotlin.math.roundToInt
import hu.pbalee.flipclock.ui.renderWeatherIcon
import java.time.ZoneId

/**
 * Kezdőképernyős widget. Az időt a rendszer TextClock-ja frissíti, így az
 * alkalmazásnak nem kell futnia hozzá. Éjfélkor egy riasztás frissíti a névnapot,
 * az időjárást pedig félóránként a WeatherWorker.
 */
class FlipClockWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        updateAll(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        manager: AppWidgetManager,
        id: Int,
        options: android.os.Bundle,
    ) {
        updateAll(context)
    }

    override fun onEnabled(context: Context) {
        WeatherScheduler.sync(context, refreshNow = true)
    }

    override fun onDisabled(context: Context) {
        val am = context.getSystemService(AlarmManager::class.java)
        am?.cancel(midnightIntent(context))
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_MIDNIGHT) updateAll(context)
    }

    companion object {
        private const val ACTION_MIDNIGHT = "hu.pbalee.flipclock.widget.MIDNIGHT"

        /** Minden kihelyezett widget frissítése (pl. beállítás-változáskor). */
        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(context, FlipClockWidget::class.java))
            if (ids.isEmpty()) return
            val settings = SettingsRepository.get(context).state.value
            ids.forEach { id ->
                val o = manager.getAppWidgetOptions(id)
                val wDp = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH).takeIf { it > 0 } ?: 320
                val hDp = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT).takeIf { it > 0 } ?: 160
                manager.updateAppWidget(id, buildViews(context, settings, wDp, hDp))
            }
            scheduleMidnight(context)
        }

        private fun buildViews(context: Context, s: ClockSettings, wDp: Int, hDp: Int): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_flipclock)

            val hourFormat = if (s.use24h) "HH" else "h"
            views.setCharSequence(R.id.clock_hours, "setFormat24Hour", hourFormat)
            views.setCharSequence(R.id.clock_hours, "setFormat12Hour", hourFormat)
            views.setCharSequence(R.id.clock_minutes, "setFormat24Hour", "mm")
            views.setCharSequence(R.id.clock_minutes, "setFormat12Hour", "mm")

            val cardAlpha = (s.widgetCardAlpha.coerceIn(0f, 1f) * 255).toInt()
            val photos = if (s.widgetCardPhoto && s.widgetPhotoUri != null) {
                CardPhotos.get(context, s.widgetPhotoUri, wDp, hDp)
            } else {
                null
            }
            val bgIds = listOf(R.id.card_bg_hours, R.id.card_bg_minutes)
            bgIds.forEachIndexed { i, id ->
                if (photos != null) {
                    views.setImageViewBitmap(id, if (i == 0) photos.first else photos.second)
                    views.setInt(id, "setColorFilter", 0) // nincs színezés
                } else {
                    views.setImageViewResource(id, R.drawable.widget_card)
                    views.setInt(id, "setColorFilter", s.widgetCardColor)
                }
                views.setInt(id, "setImageAlpha", cardAlpha)
            }
            views.setTextColor(R.id.clock_hours, s.widgetDigitColor)
            views.setTextColor(R.id.clock_minutes, s.widgetDigitColor)

            val labels = listOf(R.id.label_date, R.id.label_weekday, R.id.label_nameday, R.id.label_weather)
            labels.forEach { views.setTextColor(it, s.widgetLabelColor) }

            val dateVisibility = if (s.showDate) View.VISIBLE else View.INVISIBLE
            views.setViewVisibility(R.id.label_date, dateVisibility)
            views.setViewVisibility(R.id.label_weekday, dateVisibility)

            views.setTextViewText(
                R.id.label_nameday,
                if (s.widgetNameDay) NameDays.forDate(LocalDate.now()) else "",
            )

            val weather = (if (s.weatherEnabled && s.weatherOnWidget) WeatherStore.load(context) else null)
                ?.takeIf { it.isFresh } // három óránál régebbi adatot nem mutatunk
            if (weather != null) {
                views.setTextViewText(R.id.label_weather, "${weather.temperature.roundToInt()}°")
                val px = (64 * context.resources.displayMetrics.density).toInt()
                views.setImageViewBitmap(R.id.weather_icon, renderWeatherIcon(weather.code, weather.isDay, px))
                views.setViewVisibility(R.id.weather_icon, View.VISIBLE)
            } else {
                views.setTextViewText(R.id.label_weather, "")
                views.setViewVisibility(R.id.weather_icon, View.GONE)
            }

            val open = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            views.setOnClickPendingIntent(R.id.widget_root, open)
            // Bal kártya: az óra megnyitása; jobb kártya: a telefon ébresztői.
            views.setOnClickPendingIntent(R.id.card_hours, open)
            views.setOnClickPendingIntent(R.id.card_minutes, alarmsIntent(context) ?: open)
            return views
        }

        /** A rendszer órájának ébresztő-képernyője, ha van ilyen alkalmazás. */
        private fun alarmsIntent(context: Context): PendingIntent? {
            val intent = Intent(AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (intent.resolveActivity(context.packageManager) == null) return null
            return PendingIntent.getActivity(
                context,
                2,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }

        private fun midnightIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
            context,
            1,
            Intent(context, FlipClockWidget::class.java).setAction(ACTION_MIDNIGHT),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        /** A következő éjfél utánra ütemez egy frissítést (névnap). */
        private fun scheduleMidnight(context: Context) {
            val am = context.getSystemService(AlarmManager::class.java) ?: return
            val next = LocalDate.now().plusDays(1).atStartOfDay().plusSeconds(30)
            val millis = next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            am.set(AlarmManager.RTC, millis, midnightIntent(context))
        }
    }
}

/**
 * A widget kártyáinak fényképes háttere: a kép a két kártyán át folytatólagosan
 * jelenik meg, lekerekített sarkokkal és enyhe sötétítéssel. Méretenként gyorsítótárazva.
 */
private object CardPhotos {
    private var key: String? = null
    private var cached: Pair<android.graphics.Bitmap, android.graphics.Bitmap>? = null

    @Synchronized
    fun get(context: Context, uri: String, wDp: Int, hDp: Int): Pair<android.graphics.Bitmap, android.graphics.Bitmap>? {
        val k = "$uri|$wDp|$hDp"
        if (k == key) return cached
        val result = build(context, uri, wDp, hDp)
        key = k
        cached = result
        return result
    }

    private fun build(context: Context, uri: String, wDp: Int, hDp: Int): Pair<android.graphics.Bitmap, android.graphics.Bitmap>? {
        val src = hu.pbalee.flipclock.ui.decodeScaledBitmap(context, android.net.Uri.parse(uri), 1600) ?: return null
        val d = context.resources.displayMetrics.density
        // A layout méretei: 4 dp keret, a kártyák között 10 dp rés.
        var totalW = (wDp - 8) * d
        var totalH = (hDp - 8) * d
        val scale = minOf(1f, 1000f / totalW)
        totalW *= scale
        totalH *= scale
        val gap = 10 * d * scale
        val cardW = ((totalW - gap) / 2).toInt().coerceAtLeast(1)
        val cardH = totalH.toInt().coerceAtLeast(1)
        val radius = 22 * d * scale

        // A forráskép középre vágva a teljes widget-felületre.
        val s = maxOf(totalW / src.width, totalH / src.height)
        val dx = (totalW - src.width * s) / 2
        val dy = (totalH - src.height * s) / 2

        fun card(offsetX: Float): android.graphics.Bitmap {
            val bmp = android.graphics.Bitmap.createBitmap(cardW, cardH, android.graphics.Bitmap.Config.ARGB_8888)
            val c = android.graphics.Canvas(bmp)
            val path = android.graphics.Path().apply {
                addRoundRect(0f, 0f, cardW.toFloat(), cardH.toFloat(), radius, radius, android.graphics.Path.Direction.CW)
            }
            c.clipPath(path)
            val m = android.graphics.Matrix().apply {
                postScale(s, s)
                postTranslate(dx - offsetX, dy)
            }
            c.drawBitmap(src, m, android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG))
            c.drawColor(0x40000000) // enyhe sötétítés, hogy a számok jól látsszanak
            return bmp
        }
        return card(0f) to card(totalW - cardW)
    }
}
