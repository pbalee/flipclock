package hu.pbalee.flipclock

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import hu.pbalee.flipclock.data.SettingsRepository
import hu.pbalee.flipclock.ui.ClockScreen
import hu.pbalee.flipclock.weather.WeatherScheduler
import hu.pbalee.flipclock.widget.FlipClockWidget

class MainActivity : ComponentActivity() {

    private var fireworksRequest by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        hideSystemBars()
        handleIntent(intent)

        val repo = SettingsRepository.get(this)
        WeatherScheduler.sync(this)
        FlipClockWidget.updateAll(this)
        setContent {
            val settings by repo.state.collectAsState()
            LaunchedEffect(settings.orientation) {
                requestedOrientation = settings.orientation.activityInfo
            }
            ClockScreen(
                settings = settings,
                fireworksRequest = fireworksRequest,
                onOpenSettings = {
                    startActivity(Intent(this, SettingsActivity::class.java))
                },
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(EXTRA_FIREWORKS, false) == true) {
            intent.removeExtra(EXTRA_FIREWORKS)
            fireworksRequest++
        }
    }

    private fun hideSystemBars() {
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    companion object {
        const val EXTRA_FIREWORKS = "hu.pbalee.flipclock.FIREWORKS"
    }
}
