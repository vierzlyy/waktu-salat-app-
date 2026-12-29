package id.waktusalat.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.waktusalat.data.Prayer
import id.waktusalat.data.cities
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun AppLogo(modifier: Modifier = Modifier.size(46.dp)) {
    val emerald = Color(0xFF0F4C3A)
    val gold = Color(0xFFD4AF37)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Outer Emerald Crescent
        drawPath(
            path = Path().apply {
                moveTo(w * 0.5f, h * 0.11f)
                cubicTo(w * 0.28f, h * 0.11f, w * 0.11f, h * 0.28f, w * 0.11f, h * 0.50f)
                cubicTo(w * 0.11f, h * 0.71f, w * 0.28f, h * 0.89f, w * 0.50f, h * 0.89f)
                cubicTo(w * 0.62f, h * 0.89f, w * 0.73f, h * 0.83f, w * 0.80f, h * 0.74f)
                cubicTo(w * 0.69f, h * 0.81f, w * 0.55f, h * 0.81f, w * 0.44f, h * 0.74f)
                cubicTo(w * 0.32f, h * 0.66f, w * 0.26f, h * 0.51f, w * 0.31f, h * 0.37f)
                cubicTo(w * 0.36f, h * 0.23f, w * 0.50f, h * 0.14f, w * 0.64f, h * 0.15f)
                cubicTo(w * 0.60f, h * 0.12f, w * 0.55f, h * 0.11f, w * 0.50f, h * 0.11f)
                close()
            },
            color = emerald
        )

        // Inner Gold Crescent
        drawPath(
            path = Path().apply {
                moveTo(w * 0.53f, h * 0.16f)
                cubicTo(w * 0.34f, h * 0.16f, w * 0.18f, h * 0.31f, w * 0.18f, h * 0.50f)
                cubicTo(w * 0.18f, h * 0.69f, w * 0.34f, h * 0.84f, w * 0.53f, h * 0.84f)
                cubicTo(w * 0.64f, h * 0.84f, w * 0.73f, h * 0.79f, w * 0.79f, h * 0.71f)
                cubicTo(w * 0.69f, h * 0.77f, w * 0.57f, h * 0.77f, w * 0.47f, h * 0.71f)
                cubicTo(w * 0.36f, h * 0.64f, w * 0.31f, h * 0.50f, w * 0.36f, h * 0.38f)
                cubicTo(w * 0.40f, h * 0.25f, w * 0.52f, h * 0.17f, w * 0.65f, h * 0.19f)
                cubicTo(w * 0.61f, h * 0.17f, w * 0.57f, h * 0.16f, w * 0.53f, h * 0.16f)
                close()
            },
            color = gold
        )

        // Mosque Dome Base
        drawPath(
            path = Path().apply {
                moveTo(w * 0.50f, h * 0.31f)
                cubicTo(w * 0.39f, h * 0.41f, w * 0.39f, h * 0.50f, w * 0.39f, h * 0.68f)
                lineTo(w * 0.61f, h * 0.68f)
                cubicTo(w * 0.61f, h * 0.50f, w * 0.61f, h * 0.41f, w * 0.50f, h * 0.31f)
                close()
            },
            color = emerald
        )

        // Mosque Dome Gold Outline
        drawPath(
            path = Path().apply {
                moveTo(w * 0.50f, h * 0.28f)
                cubicTo(w * 0.37f, h * 0.39f, w * 0.37f, h * 0.49f, w * 0.37f, h * 0.69f)
                lineTo(w * 0.63f, h * 0.69f)
                cubicTo(w * 0.63f, h * 0.49f, w * 0.63f, h * 0.39f, w * 0.50f, h * 0.28f)
                close()
            },
            color = gold,
            style = Stroke(width = 2.dp.toPx())
        )

        // Crescent Ornament on Dome
        drawCircle(color = gold, radius = 2.5.dp.toPx(), center = Offset(w * 0.50f, h * 0.23f))

        // Clock Face
        drawCircle(color = gold, radius = 8.dp.toPx(), center = Offset(w * 0.50f, h * 0.50f), style = Stroke(width = 1.5.dp.toPx()))

        // Clock Hands
        drawLine(color = gold, start = Offset(w * 0.50f, h * 0.50f), end = Offset(w * 0.55f, h * 0.44f), strokeWidth = 2.dp.toPx())
        drawLine(color = gold, start = Offset(w * 0.50f, h * 0.50f), end = Offset(w * 0.43f, h * 0.57f), strokeWidth = 1.8.dp.toPx())
    }
}

private val dateFormat = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale("id", "ID"))
private val emeraldPrimary = Color(0xFF0F4C3A)
private val creamBackground = Color(0xFFFAF7EE)
private val cardSurface = Color(0xFFFFFFFF)
private val textDark = Color(0xFF1B382F)
private val textMuted = Color(0xFF5A756C)
private val goldAccent = Color(0xFFD4AF37)

private val dayColors = lightColorScheme(
    primary = emeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE2F0D9),
    onPrimaryContainer = Color(0xFF0E382B),
    secondaryContainer = Color(0xFFEFE8D8),
    onSecondaryContainer = Color(0xFF332A1B),
    background = creamBackground,
    onBackground = textDark,
    surface = cardSurface,
    onSurface = textDark,
    onSurfaceVariant = textMuted
)

private val nightColors = darkColorScheme(
    primary = Color(0xFF81C784),
    onPrimary = Color(0xFF09291F),
    primaryContainer = Color(0xFF194034),
    onPrimaryContainer = Color(0xFFE0F2F1),
    secondaryContainer = Color(0xFF233E35),
    onSecondaryContainer = Color(0xFFC8E6C9),
    background = Color(0xFF0E1A16),
    onBackground = Color(0xFFE8F2EE),
    surface = Color(0xFF162722),
    onSurface = Color(0xFFE8F2EE),
    onSurfaceVariant = Color(0xFFA5C1B6)
)

// Primary Bottom Navigation Items (Home, Kalender, Kiblat, + Menu Sidebar)
private val bottomTabs = listOf("Home", "Kalender", "Kiblat", "Menu")
private val bottomTabMarks = listOf("⌂", "▦", "◇", "≡")

private val prayerIcons = mapOf(
    Prayer.IMSAK to "🌙", Prayer.FAJR to "🌅", Prayer.SUNRISE to "☀️",
    Prayer.DHUHR to "🌤️", Prayer.ASR to "☀️", Prayer.MAGHRIB to "🌆", Prayer.ISHA to "🌌"
)

@Composable
private fun SplashScreen(onTimeout: () -> Unit) {
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(1400)
        onTimeout()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F4C3A)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            AppLogo(modifier = Modifier.size(120.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "WAKTU SALAT",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 3.sp
                )
                Text(
                    text = "RUANG IBADAH LENGKAP",
                    color = Color(0xFFFFDF93),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            }
        }
    }
}

@Composable
fun SalatApp(state: HomeState, model: PrayerViewModel, locate: () -> Unit,
    notificationsAllowed: Boolean, requestNotifications: () -> Unit, exactSettings: () -> Unit) {
    var showSplash by remember { mutableStateOf(true) }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var showCities by rememberSaveable { mutableStateOf(false) }
    var settings by rememberSaveable { mutableStateOf(false) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    if (showSplash) {
        MaterialTheme(colorScheme = if (state.dark) nightColors else dayColors) {
            SplashScreen { showSplash = false }
        }
        return
    }

    BackHandler(drawerState.isOpen || settings || tab != 0) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else if (settings) {
            settings = false
        } else {
            tab = 0
        }
    }

    MaterialTheme(colorScheme = if (state.dark) nightColors else dayColors) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = true,
            drawerContent = {
                ModalDrawerSheet(
                    drawerContainerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.width(310.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // HEADER SIDEBAR
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AppLogo(modifier = Modifier.size(46.dp))
                            Column {
                                Text("RUANG IBADAH", fontSize = 10.sp, letterSpacing = 1.5.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                Text("Waktu Salat", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        // SIDEBAR MENU ITEMS
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            item { Text("NAVIGASI UTAMA", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) }
                            item { DrawerMenuItem("⌂", "Home (Jadwal Salat)", selected = tab == 0) { tab = 0; scope.launch { drawerState.close() } } }
                            item { DrawerMenuItem("▦", "Kalender & Libur Nasional", selected = tab == 1) { tab = 1; scope.launch { drawerState.close() } } }
                            item { DrawerMenuItem("◇", "Kompas & Peta Kiblat", selected = tab == 2) { tab = 2; scope.launch { drawerState.close() } } }

                            item { Spacer(modifier = Modifier.height(10.dp)); Text("FITUR IBADAH & AL-QUR'AN", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) }
                            item { DrawerMenuItem("🎯", "Jurnal Ibadah (Mutaba'ah)", selected = tab == 8) { tab = 8; scope.launch { drawerState.close() } } }
                            item { DrawerMenuItem("📖", "Al-Qur'an Digital 30 Juz", selected = tab == 3) { tab = 3; scope.launch { drawerState.close() } } }
                            item { DrawerMenuItem("🌙", "Kalender & Niat Puasa", selected = tab == 4) { tab = 4; scope.launch { drawerState.close() } } }
                            item { DrawerMenuItem("🕌", "Jadwal Imsakiyah Ramadan", selected = tab == 5) { tab = 5; scope.launch { drawerState.close() } } }
                            item { DrawerMenuItem("📿", "Tasbih Digital", selected = tab == 6) { tab = 6; scope.launch { drawerState.close() } } }
                            item { DrawerMenuItem("🤲", "Niat Salat & Doa Harian", selected = tab == 7) { tab = 7; scope.launch { drawerState.close() } } }

                            item { Spacer(modifier = Modifier.height(10.dp)); Text("PENGATURAN", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) }
                            item { DrawerMenuItem("⚙️", "Pengaturan Suara & Alarm", selected = settings) { settings = true; scope.launch { drawerState.close() } } }
                        }
                    }
                }
            }
        ) {
            Scaffold(bottomBar = {
                if (!settings) Surface(
                    tonalElevation = 8.dp,
                    shadowElevation = 12.dp,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        bottomTabs.forEachIndexed { index, label ->
                            val isSelected = when (index) {
                                0 -> tab == 0
                                1 -> tab == 1
                                2 -> tab == 2
                                else -> drawerState.isOpen || (tab != 0 && tab != 1 && tab != 2)
                            }
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = {
                                    if (index == 3) {
                                        scope.launch {
                                            if (drawerState.isOpen) drawerState.close() else drawerState.open()
                                        }
                                    } else {
                                        tab = index
                                    }
                                },
                                icon = { Text(bottomTabMarks[index], fontSize = 20.sp) },
                                label = { Text(label, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) }
                            )
                        }
                    }
                }
            }) { insets ->
                Box(Modifier.fillMaxSize().padding(insets)) {
                    when {
                        settings -> SettingsPage(state, model, notificationsAllowed, requestNotifications,
                            exactSettings) { settings = false }
                        tab == 0 -> Home(state, { showCities = true }, { settings = true }, model::refresh)
                        tab == 1 -> CalendarPage(state, model)
                        tab == 2 -> QiblaPage(state.coordinates?.first, state.coordinates?.second, state.compassInverted)
                        tab == 3 -> QuranPage()
                        tab == 4 -> FastingPage()
                        tab == 5 -> ImsakiyahPage(state.place.label)
                        tab == 6 -> TasbeehPage()
                        tab == 7 -> ReadingPage()
                        else -> TrackerPage(state, model)
                    }
                }
            }
        }

        if (showCities) AlertDialog(
            onDismissRequest = { showCities = false },
            title = { Text("Pilih Lokasi Jadwal", fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(Modifier.heightIn(max = 360.dp)) {
                    item {
                        Button(
                            onClick = { showCities = false; locate() },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            enabled = !state.locating,
                            colors = ButtonDefaults.buttonColors(containerColor = emeraldPrimary)
                        ) { Text("📍 Deteksi Lokasi Perangkat (GPS)", fontWeight = FontWeight.Bold) }
                    }
                    items(cities) { city ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable { showCities = false; model.choose(city) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (state.place.cacheId == city.cacheId) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(city.label, fontWeight = FontWeight.SemiBold)
                                if (state.place.cacheId == city.cacheId) {
                                    Text("✓ Dipilih", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showCities = false }) { Text("Tutup") } }
        )
    }
}

@Composable
private fun DrawerMenuItem(icon: String, label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(icon, fontSize = 20.sp)
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
internal fun Page(content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = content
        )
    }
}

@Composable
internal fun PageTitle(eyebrow: String, title: String, note: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = eyebrow,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                letterSpacing = 1.5.sp,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
        Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(note, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun Home(state: HomeState, choosePlace: () -> Unit, settings: () -> Unit, refresh: () -> Unit) = Page {
    item {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(22.dp)
        ) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AppLogo(modifier = Modifier.size(42.dp))
                        Column {
                            Text("RUANG IBADAH", fontSize = 10.sp, letterSpacing = 1.5.sp,
                                color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)
                            Text("Waktu Salat", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    OutlinedButton(
                        onClick = settings,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("⚙️ Pengaturan", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.clickable(onClick = choosePlace),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (state.locating) "📍 Mencari GPS…" else "📍 ${state.place.label} ▾",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(state.date.format(dateFormat), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Text(state.today?.hijri ?: "Hijriah", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    item { Countdown(state) }

    item {
        PageTitle("JADWAL HARIAN", "Waktu Hari Ini", "Jam lokal di ${state.place.label}")
    }

    if (state.loading && state.today == null) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
    if (state.offline) item {
        Surface(color = Color(0xFFFFF3CD), shape = RoundedCornerShape(12.dp)) {
            Text("ℹ️ Menampilkan jadwal tersimpan (Mode Offline).", modifier = Modifier.padding(12.dp), color = Color(0xFF856404), fontSize = 13.sp)
        }
    }

    state.message?.let { message ->
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                Column(Modifier.padding(16.dp)) {
                    Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onErrorContainer)
                    TextButton(onClick = refresh) { Text("Coba Lagi") }
                }
            }
        }
    }

    val times = state.today?.times?.associateBy { it.prayer }.orEmpty()
    items(Prayer.entries, key = { it.name }) { prayer ->
        val selected = prayer == state.active
        Surface(
            color = if (selected) emeraldPrimary else MaterialTheme.colorScheme.surface,
            contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            shape = RoundedCornerShape(18.dp),
            shadowElevation = if (selected) 4.dp else 1.dp,
            modifier = Modifier.border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) goldAccent else Color.Transparent,
                shape = RoundedCornerShape(18.dp)
            )
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) Color.White.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(prayerIcons[prayer] ?: "✨", fontSize = 20.sp)
                    }
                }

                Column(Modifier.weight(1f)) {
                    Text(prayer.label, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    if (selected) Text("Periode Aktif Saat Ini", fontSize = 11.sp, color = goldAccent, fontWeight = FontWeight.Bold)
                }

                Text(
                    text = times[prayer]?.time?.toString() ?: "--:--",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun Countdown(state: HomeState) {
    val active = state.today?.times?.firstOrNull { it.prayer == state.active }
    val remaining = state.remaining
    val isNextTomorrow = state.isNextTomorrow

    Card(
        colors = CardDefaults.cardColors(containerColor = emeraldPrimary),
        shape = RoundedCornerShape(26.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = Color(0xFF204C3E),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color(0xFF729482))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(modifier = Modifier.size(8.dp).background(goldAccent, CircleShape))
                    Text("SALAT BERIKUTNYA", color = goldAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
            }

            Text(
                text = state.active?.label ?: "—",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                text = remaining?.let { formatDuration(it) } ?: "00:00:00",
                color = Color.White,
                fontSize = 46.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                text = if (isNextTomorrow) "Besok · Jam ${active?.time ?: "--:--"}" else "Hari ini · Jam ${active?.time ?: "--:--"}",
                color = Color(0xFFE1EADE),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

private fun formatDuration(duration: java.time.Duration): String {
    val seconds = duration.seconds.coerceAtLeast(0)
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return String.format(Locale.getDefault(), "%02d:%02d:%02d", h, m, s)
}

@Composable
private fun CalendarPage(state: HomeState, model: PrayerViewModel) {
    var activeMonth by remember { mutableStateOf(state.calendar) }
    var selectedDay by remember { mutableIntStateOf(state.date.dayOfMonth) }

    LaunchedEffect(activeMonth) {
        model.openMonth(activeMonth)
    }

    val monthData = state.months[activeMonth]
    val totalDays = activeMonth.lengthOfMonth()

    val firstDayOfWeek = activeMonth.atDay(1).dayOfWeek.value // 1 (Mon) .. 7 (Sun)
    val firstOffset = firstDayOfWeek - 1 // 0 (Mon) .. 6 (Sun)

    val monthTitle = activeMonth.format(DateTimeFormatter.ofPattern("MMMM uuuu", Locale("id", "ID")))

    Page {
        item {
            PageTitle("KALENDER HIJRIAH & LIBUR", monthTitle, "Tampilan 7 Kolom (Senin - Minggu) dengan Navigasi Antar Bulan.")
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(Modifier.padding(18.dp)) {
                    // MONTH NAVIGATOR (◄ MMMM uuuu ►)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            activeMonth = activeMonth.minusMonths(1)
                            selectedDay = 1
                        }) {
                            Text("◄", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = emeraldPrimary)
                        }

                        Text(
                            text = monthTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = emeraldPrimary
                        )

                        IconButton(onClick = {
                            activeMonth = activeMonth.plusMonths(1)
                            selectedDay = 1
                        }) {
                            Text("►", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = emeraldPrimary)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 7 COLUMN DAY HEADERS
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        val days = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
                        days.forEachIndexed { idx, d ->
                            Text(
                                text = d,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (idx == 6) Color(0xFFD32F2F) else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (state.calendarLoading && monthData == null) {
                        LinearProgressIndicator(Modifier.fillMaxWidth().padding(vertical = 12.dp))
                    }

                    // 7 COLUMN MONTH GRID
                    val rows = ((firstOffset + totalDays + 6) / 7).coerceAtLeast(5)

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (row in 0 until rows) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                for (col in 0..6) {
                                    val index = row * 7 + col
                                    val dayNum = index - firstOffset + 1
                                    val isValid = dayNum in 1..totalDays
                                    val isSelected = isValid && dayNum == selectedDay
                                    val dateObj = if (isValid) activeMonth.atDay(dayNum) else null
                                    val dayData = dateObj?.let { d -> monthData?.days?.firstOrNull { it.date == d } }

                                    val holiday = dateObj?.let { id.waktusalat.data.getNationalHoliday(it, dayData?.hijri) }
                                    val forbidden = dateObj?.let { id.waktusalat.data.getForbiddenFastingInfo(it, dayData?.hijri) }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .padding(2.dp)
                                            .then(
                                                if (isValid) {
                                                    Modifier
                                                        .background(
                                                            color = when {
                                                                isSelected -> emeraldPrimary
                                                                else -> Color.Transparent
                                                            },
                                                            shape = CircleShape
                                                        )
                                                        .clickable { selectedDay = dayNum }
                                                } else Modifier
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isValid) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = "$dayNum",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp,
                                                    color = when {
                                                        isSelected -> Color.White
                                                        forbidden != null -> Color(0xFFC62828)
                                                        holiday != null -> Color(0xFFD32F2F)
                                                        col == 6 -> Color(0xFFD32F2F)
                                                        else -> MaterialTheme.colorScheme.onSurface
                                                    }
                                                )
                                                if (holiday != null || forbidden != null) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(4.dp)
                                                            .background(
                                                                if (isSelected) goldAccent else if (forbidden != null) Color(0xFFC62828) else Color(0xFFD32F2F),
                                                                CircleShape
                                                            )
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // SELECTED DATE DETAILS CARD
        item {
            val safeDay = selectedDay.coerceIn(1, totalDays)
            val dateObj = activeMonth.atDay(safeDay)
            val dayData = monthData?.days?.firstOrNull { it.date == dateObj }
            val hijriStr = dayData?.hijri ?: "Tanggal Hijriah"
            val holiday = id.waktusalat.data.getNationalHoliday(dateObj, dayData?.hijri)
            val forbiddenFasting = id.waktusalat.data.getForbiddenFastingInfo(dateObj, dayData?.hijri)

            val fullFormattedDate = dateObj.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale("id", "ID")))

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = fullFormattedDate,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "$hijriStr · ${state.place.label}",
                                fontSize = 12.sp,
                                color = emeraldPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (holiday != null) {
                                Surface(
                                    color = Color(0xFFD32F2F),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "🚩 Libur: $holiday",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            if (forbiddenFasting != null) {
                                Surface(
                                    color = Color(0xFFC62828),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "⛔ HARAM BERPUASA",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (forbiddenFasting != null) {
                        Surface(
                            color = Color(0xFFFFEBEE),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("📖 ALASAN LARANGAN BERPUASA", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                                Text(forbiddenFasting.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFB71C1C))
                                Text(forbiddenFasting.reason, fontSize = 12.sp, color = Color(0xFF333333))
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Text("Jadwal Salat Tanggal Ini:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                    val times = dayData?.times?.associateBy { it.prayer }.orEmpty()
                    Prayer.entries.forEach { prayer ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(prayer.label, fontWeight = FontWeight.SemiBold)
                            Text(times[prayer]?.time?.toString() ?: "--:--", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsPage(
    state: HomeState,
    model: PrayerViewModel,
    notificationsAllowed: Boolean,
    requestNotifications: () -> Unit,
    exactSettings: () -> Unit,
    onClose: () -> Unit
) {
    Page {
        item {
            Button(
                onClick = onClose,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
            ) { Text("◄ Kembali ke Utama", fontWeight = FontWeight.Bold) }
        }

        item {
            PageTitle("PENGATURAN", "Suara & Notifikasi", "Atur nada azan, pengingat awal, dan tema aplikasi.")
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("TEMA & TAMPILAN", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = emeraldPrimary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Mode Gelap (Dark Mode)", fontWeight = FontWeight.Bold)
                        Switch(checked = state.dark, onCheckedChange = { model.toggleDark() })
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Text("AUDIO AZAN & PRE-ALARM", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = emeraldPrimary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Audio Suara Azan", fontWeight = FontWeight.Bold)
                            Text("Bunyikan suara azan saat waktu salat", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = state.audioAzanEnabled, onCheckedChange = { model.setAudioAzanEnabled(it) })
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Pre-Alarm Pengingat Awal", fontWeight = FontWeight.Bold)
                            Text("Bunyikan alarm sebelum masuk waktu salat", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        OutlinedButton(onClick = {
                            val nextMinutes = when (state.preAlarmMinutes) {
                                0 -> 5
                                5 -> 10
                                10 -> 15
                                else -> 0
                            }
                            model.setPreAlarmMinutes(nextMinutes)
                        }) {
                            Text(if (state.preAlarmMinutes == 0) "OFF" else "${state.preAlarmMinutes} Min", fontWeight = FontWeight.Bold)
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Text("SENSOR KOMPAS & KIBLAT", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = emeraldPrimary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Balik Jarum Kompas (180° Inverted)", fontWeight = FontWeight.Bold)
                            Text("Aktifkan jika sensor HP fisik Anda terbalik ke belakang", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = state.compassInverted, onCheckedChange = { model.setCompassInverted(it) })
                    }
                }
            }
        }
    }
}
