package hu.pbalee.flipclock

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import hu.pbalee.flipclock.data.BackgroundType
import hu.pbalee.flipclock.data.ClockFont
import hu.pbalee.flipclock.data.SettingsRepository
import hu.pbalee.flipclock.ui.SettingsScreen
import hu.pbalee.flipclock.ui.customFontFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class SettingsActivity : ComponentActivity() {

    private val repo by lazy { SettingsRepository.get(this) }

    private val pickPhoto = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (e: SecurityException) {
                // Nem minden forrás ad tartós engedélyt; ilyenkor a kép később eltűnhet.
            }
            repo.update { it.copy(photoUri = uri.toString(), background = BackgroundType.PHOTO) }
        }
    }

    private val pickVideo = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            persist(uri)
            repo.update { it.copy(videoUri = uri.toString(), background = BackgroundType.VIDEO) }
        }
    }

    private val pickWidgetPhoto = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            persist(uri)
            repo.update { it.copy(widgetPhotoUri = uri.toString(), widgetCardPhoto = true) }
        }
    }

    private fun persist(uri: Uri) {
        try {
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } catch (e: SecurityException) {
            // Nem minden forrás ad tartós engedélyt.
        }
    }

    private val pickFont = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            lifecycleScope.launch {
                val ok = withContext(Dispatchers.IO) { importFont(uri) }
                if (ok) {
                    repo.update { it.copy(font = ClockFont.CUSTOM, customFontStamp = System.currentTimeMillis()) }
                } else {
                    Toast.makeText(this@SettingsActivity, "Ez a fájl nem használható betűtípusként.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(Modifier.fillMaxSize()) {
                    SettingsScreen(
                        repo = repo,
                        onPickPhoto = { pickPhoto.launch(arrayOf("image/*")) },
                        onPickVideo = { pickVideo.launch(arrayOf("video/*")) },
                        onPickWidgetPhoto = { pickWidgetPhoto.launch(arrayOf("image/*")) },
                        onPickFont = { pickFont.launch(arrayOf("*/*")) },
                        onPreviewFireworks = ::previewFireworks,
                        onOpenDreamSettings = ::openDreamSettings,
                    )
                }
            }
        }
    }

    private fun previewFireworks() {
        startActivity(
            Intent(this, MainActivity::class.java)
                .putExtra(MainActivity.EXTRA_FIREWORKS, true)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        )
        finish()
    }

    private fun openDreamSettings() {
        try {
            startActivity(Intent(Settings.ACTION_DREAM_SETTINGS))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "Ezen a telefonon nem található a képernyőkímélő beállítása.", Toast.LENGTH_LONG).show()
        }
    }

    /** Átmásolja a kiválasztott TTF/OTF fájlt az alkalmazás saját mappájába, ha érvényes. */
    private fun importFont(uri: Uri): Boolean {
        val temp = File(filesDir, "font_import.tmp")
        return try {
            contentResolver.openInputStream(uri)?.use { input ->
                temp.outputStream().use { output -> input.copyTo(output) }
            } ?: return false
            Typeface.createFromFile(temp) // kivételt dob, ha nem betűtípus
            val target = customFontFile(this)
            target.delete()
            temp.renameTo(target)
        } catch (e: Exception) {
            false
        } finally {
            temp.delete()
        }
    }
}
