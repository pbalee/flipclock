@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package hu.pbalee.flipclock.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import hu.pbalee.flipclock.data.AnimatedBackground
import hu.pbalee.flipclock.data.BackgroundType
import hu.pbalee.flipclock.data.COLOR_SWATCHES
import hu.pbalee.flipclock.data.ClockFont
import hu.pbalee.flipclock.data.ClockSettings
import hu.pbalee.flipclock.data.OrientationMode
import hu.pbalee.flipclock.data.SettingsRepository
import kotlinx.coroutines.launch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.graphics.Brush
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import hu.pbalee.flipclock.weather.WeatherClient
import hu.pbalee.flipclock.weather.WeatherScheduler
import hu.pbalee.flipclock.weather.WeatherStore
import hu.pbalee.flipclock.weather.describe
import hu.pbalee.flipclock.widget.FlipClockWidget

@Composable
fun SettingsScreen(
    repo: SettingsRepository,
    onPickPhoto: () -> Unit,
    onPickVideo: () -> Unit,
    onPickWidgetPhoto: () -> Unit,
    onPickFont: () -> Unit,
    onPreviewFireworks: () -> Unit,
    onOpenDreamSettings: () -> Unit,
) {
    val s by repo.state.collectAsState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val update: ((ClockSettings) -> ClockSettings) -> Unit = repo::update

    Column(
        Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text("Flip óra – beállítások", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))

        // Élő előnézet
        Box(
            Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(16.dp))
        ) {
            ClockScreen(settings = s, isPreview = true, showControls = false)
        }

        // ------------------------------------------------------------ Óra
        Section("Óra")
        Label("Betűtípus")
        Chips(ClockFont.entries, s.font, { it.label }) { f ->
            if (f == ClockFont.CUSTOM) onPickFont() else update { it.copy(font = f) }
        }
        SwitchRow("Félkövér számok", s.boldFont) { v -> update { it.copy(boldFont = v) } }
        SwitchRow("24 órás formátum", s.use24h) { v -> update { it.copy(use24h = v) } }
        SwitchRow("Másodpercek mutatása", s.showSeconds) { v -> update { it.copy(showSeconds = v) } }
        SwitchRow("Dátum mutatása", s.showDate) { v -> update { it.copy(showDate = v) } }
        Label("Kártya színe")
        Swatches(s.cardColor) { c -> update { it.copy(cardColor = c) } }
        Label("Kártyák fedettsége: ${(s.cardAlpha * 100).toInt()}%")
        Slider(
            value = s.cardAlpha,
            onValueChange = { v -> update { it.copy(cardAlpha = v) } },
            valueRange = 0.1f..1f,
        )
        Label("Számok színe")
        Swatches(s.digitColor) { c -> update { it.copy(digitColor = c) } }
        Label("Feliratok színe (dátum, névnap, település, időjárás)")
        Swatches(s.textColor) { c -> update { it.copy(textColor = c) } }

        // ------------------------------------------------------------ Háttér
        Section("Háttér")
        Chips(BackgroundType.entries, s.background, { it.label }) { b ->
            if (b == BackgroundType.PHOTO && s.photoUri == null) onPickPhoto()
            else if (b == BackgroundType.VIDEO && s.videoUri == null) onPickVideo()
            else update { it.copy(background = b) }
        }
        when (s.background) {
            BackgroundType.SOLID -> {
                Label("Szín")
                Swatches(s.solidColor) { c -> update { it.copy(solidColor = c) } }
            }
            BackgroundType.GRADIENT -> {
                Label("Felső szín")
                Swatches(s.gradientTop) { c -> update { it.copy(gradientTop = c) } }
                Label("Alsó szín")
                Swatches(s.gradientBottom) { c -> update { it.copy(gradientBottom = c) } }
            }
            BackgroundType.PHOTO -> {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onPickPhoto) { Text("Fénykép kiválasztása…") }
                Label("Sötétítés: ${(s.photoDim * 100).toInt()}%")
                Slider(
                    value = s.photoDim,
                    onValueChange = { v -> update { it.copy(photoDim = v) } },
                    valueRange = 0f..0.8f,
                )
            }
            BackgroundType.VIDEO -> {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onPickVideo) { Text("Videó kiválasztása…") }
                Text(
                    "Rövid, ismétlődő MP4 ajánlott (pl. 5–30 mp). Hang nélkül, végtelenítve, a képernyőhöz igazítva játssza le.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Label("Sötétítés: ${(s.photoDim * 100).toInt()}%")
                Slider(
                    value = s.photoDim,
                    onValueChange = { v -> update { it.copy(photoDim = v) } },
                    valueRange = 0f..0.8f,
                )
            }
            BackgroundType.ANIMATED -> {
                Label("Animáció")
                Chips(AnimatedBackground.entries, s.animation, { it.label }) { a ->
                    update { it.copy(animation = a) }
                }
            }
        }

        // ------------------------------------------------------------ Kijelző
        Section("Kijelző")
        Label("Tájolás")
        Chips(OrientationMode.entries, s.orientation, { it.label }) { o -> update { it.copy(orientation = o) } }
        SwitchRow(
            "Beégés elleni védelem",
            s.burnInShift,
            "Percenként pár képponttal arrébb csúsztatja az órát (AMOLED kijelzőhöz).",
        ) { v -> update { it.copy(burnInShift = v) } }
        SwitchRow("Éjszakai halványítás", s.nightDimEnabled) { v -> update { it.copy(nightDimEnabled = v) } }
        if (s.nightDimEnabled) {
            HourRange(
                from = s.nightFrom,
                to = s.nightTo,
                onFrom = { h -> update { it.copy(nightFrom = h) } },
                onTo = { h -> update { it.copy(nightTo = h) } },
            )
            Label("Halványítás mértéke: ${(s.nightDimLevel * 100).toInt()}%")
            Slider(
                value = s.nightDimLevel,
                onValueChange = { v -> update { it.copy(nightDimLevel = v) } },
                valueRange = 0.2f..0.9f,
            )
        }

        // ------------------------------------------------------------ Hang
        Section("Óránkénti csippanás")
        SwitchRow("Csippanás kerek órakor", s.chimeEnabled) { v -> update { it.copy(chimeEnabled = v) } }
        if (s.chimeEnabled) {
            SwitchRow("Dupla csippanás (retro karóra)", s.chimeDouble) { v -> update { it.copy(chimeDouble = v) } }
            HourRange(
                from = s.chimeFrom,
                to = s.chimeTo,
                onFrom = { h -> update { it.copy(chimeFrom = h) } },
                onTo = { h -> update { it.copy(chimeTo = h) } },
            )
            OutlinedButton(onClick = { scope.launch { Chime.play(s.chimeDouble) } }) {
                Text("Kipróbálás")
            }
        }

        // ------------------------------------------------------------ Szilveszter
        Section("Szilveszter")
        SwitchRow(
            "Tűzijáték éjfélkor",
            s.fireworksEnabled,
            "Január 1-jén 0:00-kor egy percig tűzijáték megy az óra fölött.",
        ) { v -> update { it.copy(fireworksEnabled = v) } }
        OutlinedButton(onClick = onPreviewFireworks) { Text("Tűzijáték kipróbálása") }

        // ------------------------------------------------------------ Widget színei
        Section("Widget színei")
        Label("Kártyák háttere")
        Chips(listOf(false, true), s.widgetCardPhoto, { if (it) "Fénykép" else "Szín" }) { photo ->
            if (photo && s.widgetPhotoUri == null) onPickWidgetPhoto()
            else update { it.copy(widgetCardPhoto = photo) }
        }
        if (s.widgetCardPhoto) {
            Spacer(Modifier.height(6.dp))
            OutlinedButton(onClick = onPickWidgetPhoto) { Text("Kép kiválasztása…") }
            Text(
                "A kép a két kártyán át folytatólagosan jelenik meg.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Label("Kártya színe")
            Swatches(s.widgetCardColor) { c -> update { it.copy(widgetCardColor = c) } }
        }
        Label("Számok színe")
        Swatches(s.widgetDigitColor) { c -> update { it.copy(widgetDigitColor = c) } }
        Label("Feliratok színe (dátum, nap, névnap, hőfok)")
        Swatches(s.widgetLabelColor) { c -> update { it.copy(widgetLabelColor = c) } }
        Label("Kártyák fedettsége: ${(s.widgetCardAlpha * 100).toInt()}%")
        Slider(
            value = s.widgetCardAlpha,
            onValueChange = { v -> update { it.copy(widgetCardAlpha = v) } },
            valueRange = 0.2f..1f,
        )

        // ------------------------------------------------------------ Névnap
        Section("Névnap")
        SwitchRow("Teljes képernyőn", s.screenNameDay) { v -> update { it.copy(screenNameDay = v) } }
        SwitchRow("A widget bal kártyáján", s.widgetNameDay) { v -> update { it.copy(widgetNameDay = v) } }

        // ------------------------------------------------------------ Időjárás
        Section("Időjárás")
        SwitchRow(
            "Időjárás lekérése",
            s.weatherEnabled,
            "Az Open-Meteo ingyenes szolgáltatásából, félóránként frissül. Internet kell hozzá.",
        ) { v ->
            update { it.copy(weatherEnabled = v) }
            WeatherScheduler.sync(context, refreshNow = v)
            FlipClockWidget.updateAll(context)
        }
        if (s.weatherEnabled) {
            var city by remember(s.weatherCity) { mutableStateOf(s.weatherCity ?: "") }
            var status by remember { mutableStateOf<String?>(null) }
            var weather by remember { mutableStateOf(WeatherStore.load(context)) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("Település") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    enabled = city.isNotBlank(),
                    onClick = {
                        status = "Keresés…"
                        scope.launch {
                            val place = withContext(Dispatchers.IO) { WeatherClient.geocode(city) }
                            if (place == null) {
                                status = "Nem található ilyen település (vagy nincs internet)."
                            } else {
                                update { it.copy(weatherCity = place.name, weatherLat = place.lat, weatherLon = place.lon) }
                                val now = withContext(Dispatchers.IO) { WeatherClient.current(place.lat, place.lon) }
                                if (now != null) {
                                    WeatherStore.save(context, now)
                                    weather = now
                                }
                                WeatherScheduler.sync(context)
                                FlipClockWidget.updateAll(context)
                                status = null
                            }
                        }
                    },
                ) { Text("Beállítás") }
            }
            val w = weather
            val info = when {
                status != null -> status!!
                s.weatherCity == null -> "Add meg a települést."
                w == null -> "${s.weatherCity}: még nincs adat."
                else -> "${s.weatherCity}: ${w.short()}, ${describe(w.code)}"
            }
            Spacer(Modifier.height(6.dp))
            Text(info, style = MaterialTheme.typography.bodyMedium)
            SwitchRow("Teljes képernyőn", s.weatherOnScreen) { v -> update { it.copy(weatherOnScreen = v) } }
            SwitchRow("A widget jobb kártyáján", s.weatherOnWidget) { v -> update { it.copy(weatherOnWidget = v) } }
        }

        // ------------------------------------------------------------ Képernyőkímélő
        Section("Képernyőkímélő")
        Text(
            "Az óra az Android képernyőkímélőjeként is beállítható, így töltés közben magától elindul. " +
                "Válaszd ki a „Flip óra” elemet, és állítsd „Töltés közben” indulásra.",
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(8.dp))
        Button(onClick = onOpenDreamSettings) { Text("Képernyőkímélő beállításai") }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun Section(title: String) {
    Spacer(Modifier.height(20.dp))
    HorizontalDivider()
    Spacer(Modifier.height(12.dp))
    Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
}

@Composable
private fun Label(text: String) {
    Spacer(Modifier.height(10.dp))
    Text(text, style = MaterialTheme.typography.labelLarge)
    Spacer(Modifier.height(4.dp))
}

@Composable
private fun <T> Chips(options: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            FilterChip(
                selected = option == selected,
                onClick = { onSelect(option) },
                label = { Text(label(option)) },
            )
        }
    }
}

@Composable
private fun SwitchRow(title: String, checked: Boolean, subtitle: String? = null, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onChange(!checked) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun Swatches(selected: Int, onSelect: (Int) -> Unit) {
    var picker by remember { mutableStateOf(false) }
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val custom = selected !in COLOR_SWATCHES
        val colors = if (custom) listOf(selected) + COLOR_SWATCHES else COLOR_SWATCHES
        colors.forEach { c ->
            val isSelected = c == selected
            Box(
                Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(c))
                    .border(
                        width = if (isSelected) 3.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray,
                        shape = CircleShape,
                    )
                    .clickable { onSelect(c) }
            )
        }
        // Egyéni szín
        Box(
            Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(
                    Brush.sweepGradient(
                        listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red)
                    )
                )
                .border(1.dp, Color.Gray, CircleShape)
                .clickable { picker = true },
            contentAlignment = Alignment.Center,
        ) {
            Text("+", color = Color.White, style = MaterialTheme.typography.titleMedium)
        }
    }
    if (picker) {
        ColorPickerDialog(
            initial = selected,
            onDismiss = { picker = false },
            onPick = {
                picker = false
                onSelect(it)
            },
        )
    }
}

/** Egyéni szín választása árnyalat / telítettség / fényesség csúszkákkal. */
@Composable
private fun ColorPickerDialog(initial: Int, onDismiss: () -> Unit, onPick: (Int) -> Unit) {
    val start = remember { FloatArray(3).also { android.graphics.Color.colorToHSV(initial, it) } }
    var hue by remember { mutableFloatStateOf(start[0]) }
    var sat by remember { mutableFloatStateOf(start[1]) }
    var value by remember { mutableFloatStateOf(start[2]) }
    val color = android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, value))

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Egyéni szín") },
        text = {
            Column {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(color))
                        .border(1.dp, Color.Gray, RoundedCornerShape(12.dp))
                )
                Spacer(Modifier.height(8.dp))
                Text("#%06X".format(color and 0xFFFFFF), style = MaterialTheme.typography.bodyMedium)
                Label("Árnyalat")
                Slider(value = hue, onValueChange = { hue = it }, valueRange = 0f..360f)
                Label("Telítettség")
                Slider(value = sat, onValueChange = { sat = it }, valueRange = 0f..1f)
                Label("Fényesség")
                Slider(value = value, onValueChange = { value = it }, valueRange = 0f..1f)
            }
        },
        confirmButton = { TextButton(onClick = { onPick(color) }) { Text("Kiválaszt") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Mégse") } },
    )
}

@Composable
private fun HourRange(from: Int, to: Int, onFrom: (Int) -> Unit, onTo: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        HourStepper("Ettől", from, onFrom)
        HourStepper("Eddig", to, onTo)
    }
}

@Composable
private fun HourStepper(label: String, value: Int, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.width(6.dp))
        OutlinedButton(onClick = { onChange((value + 23) % 24) }, contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp), modifier = Modifier.size(40.dp)) {
            Text("−")
        }
        Text("%02d:00".format(value), Modifier.padding(horizontal = 8.dp), style = MaterialTheme.typography.titleMedium)
        OutlinedButton(onClick = { onChange((value + 1) % 24) }, contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp), modifier = Modifier.size(40.dp)) {
            Text("+")
        }
    }
}
