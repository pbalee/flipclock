package hu.pbalee.flipclock.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import hu.pbalee.flipclock.MainActivity
import hu.pbalee.flipclock.R
import hu.pbalee.flipclock.data.ClockSettings
import hu.pbalee.flipclock.data.SettingsRepository

/**
 * Kezdőképernyős widget. Az időt a rendszer TextClock-ja frissíti, így az
 * alkalmazásnak nem kell futnia hozzá, és gyakorlatilag nem fogyaszt.
 */
class FlipClockWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val settings = SettingsRepository.get(context).state.value
        ids.forEach { manager.updateAppWidget(it, buildViews(context, settings)) }
    }

    companion object {
        /** Minden kihelyezett widget frissítése (pl. beállítás-változáskor). */
        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(context, FlipClockWidget::class.java))
            if (ids.isEmpty()) return
            val settings = SettingsRepository.get(context).state.value
            ids.forEach { manager.updateAppWidget(it, buildViews(context, settings)) }
        }

        private fun buildViews(context: Context, s: ClockSettings): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_flipclock)

            val hourFormat = if (s.use24h) "HH" else "h"
            views.setCharSequence(R.id.clock_hours, "setFormat24Hour", hourFormat)
            views.setCharSequence(R.id.clock_hours, "setFormat12Hour", hourFormat)
            views.setCharSequence(R.id.clock_minutes, "setFormat24Hour", "mm")
            views.setCharSequence(R.id.clock_minutes, "setFormat12Hour", "mm")

            listOf(R.id.card_bg_hours, R.id.card_bg_minutes).forEach {
                views.setInt(it, "setColorFilter", s.cardColor)
            }
            listOf(R.id.clock_hours, R.id.clock_minutes, R.id.clock_date).forEach {
                views.setTextColor(it, s.digitColor)
            }
            views.setViewVisibility(R.id.clock_date, if (s.showDate) View.VISIBLE else View.GONE)

            val open = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            views.setOnClickPendingIntent(R.id.widget_root, open)
            return views
        }
    }
}
