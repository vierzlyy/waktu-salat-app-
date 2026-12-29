package id.waktusalat.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.waktusalat.data.Preferences
import java.time.LocalDate

private val emeraldPrimary = Color(0xFF0F4C3A)
private val goldAccent = Color(0xFFD4AF37)

data class TrackerItem(
    val id: String,
    val title: String,
    val category: String,
    val icon: String
)

private val farduPrayers = listOf(
    TrackerItem("subuh", "Salat Subuh", "Fardu", "🌅"),
    TrackerItem("dzuhur", "Salat Dzuhur", "Fardu", "🌤️"),
    TrackerItem("ashar", "Salat Ashar", "Fardu", "☀️"),
    TrackerItem("maghrib", "Salat Maghrib", "Fardu", "🌆"),
    TrackerItem("isya", "Salat Isya", "Fardu", "🌌")
)

private val sunnahAmalan = listOf(
    TrackerItem("tahajud", "Salat Tahajud (Sepertiga Malam)", "Sunnah", "🌌"),
    TrackerItem("dhuha", "Salat Dhuha (Pagi Hari)", "Sunnah", "☀️"),
    TrackerItem("rawatib", "Salat Sunnah Rawatib", "Sunnah", "✨"),
    TrackerItem("tilawah", "Baca Al-Qur'an (Tilawah)", "Amalan", "📖"),
    TrackerItem("dzikir", "Dzikir Pagi & Petang", "Amalan", "📿"),
    TrackerItem("sedekah", "Sedekah Subuh / Harian", "Amalan", "🤲")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TrackerPage(state: HomeState, model: PrayerViewModel) {
    val context = LocalContext.current
    val prefs = remember(context) { Preferences(context) }

    val todayStr = remember { LocalDate.now().toString() }
    val sp = remember(context) { context.getSharedPreferences("worship_tracker", Context.MODE_PRIVATE) }

    var trackerStates by remember {
        mutableStateOf(
            (farduPrayers + sunnahAmalan).associate { item ->
                item.id to sp.getInt("${todayStr}_${item.id}", 0)
            }
        )
    }

    var tahajjudAlarm by remember { mutableStateOf(prefs.tahajjudAlarmEnabled) }
    var dhuhaAlarm by remember { mutableStateOf(prefs.dhuhaAlarmEnabled) }

    val completedCount = remember(trackerStates) {
        trackerStates.values.count { it > 0 }
    }
    val totalCount = farduPrayers.size + sunnahAmalan.size
    val progressPercent = ((completedCount.toFloat() / totalCount) * 100).toInt()

    Page {
        item {
            PageTitle("MUTABA'AH YAUMIYAH", "Jurnal Ibadah Harian", "Evaluasi konsistensi ibadah fardu & sunnah hari ini.")
        }

        // PROGRESS CARD
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = emeraldPrimary),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("TARGET IBADAH HARI INI", fontSize = 11.sp, color = goldAccent, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                            Text("$completedCount dari $totalCount Ibadah Selesai", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        }
                        Surface(
                            color = Color(0xFF1E3A32),
                            shape = CircleShape,
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("$progressPercent%", color = goldAccent, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { completedCount.toFloat() / totalCount },
                        modifier = Modifier.fillMaxWidth().height(10.dp),
                        color = goldAccent,
                        trackColor = Color(0xFF1E3A32)
                    )
                }
            }
        }

        // TAHAJUD & DHUHA ALARM CARD
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("🔔 ALARM SALAT TAHAJUD & DHUHA", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = emeraldPrimary, letterSpacing = 1.5.sp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Alarm Salat Tahajud (03:30 WIB)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Pengingat sepertiga malam terakhir", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = tahajjudAlarm,
                            onCheckedChange = {
                                tahajjudAlarm = it
                                prefs.tahajjudAlarmEnabled = it
                            }
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Alarm Salat Dhuha (07:00 WIB)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Pengingat salat sunnah pagi hari", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = dhuhaAlarm,
                            onCheckedChange = {
                                dhuhaAlarm = it
                                prefs.dhuhaAlarmEnabled = it
                            }
                        )
                    }
                }
            }
        }

        // SALAT FARDU 5 WAKTU CHECKLIST
        item {
            Text("CHECKLIST SALAT FARDU 5 WAKTU", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
        }

        items(farduPrayers, key = { it.id }) { prayer ->
            val currentState = trackerStates[prayer.id] ?: 0
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(prayer.icon, fontSize = 24.sp)
                    Column(Modifier.weight(1f)) {
                        Text(prayer.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(
                            text = when (currentState) {
                                2 -> "✓ Berjamaah (+27 Derajat)"
                                1 -> "✓ Munfarid / Sendiri"
                                else -> "Belum Dilaksanakan"
                            },
                            fontSize = 12.sp,
                            fontWeight = if (currentState > 0) FontWeight.Bold else FontWeight.Normal,
                            color = when (currentState) {
                                2 -> emeraldPrimary
                                1 -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = currentState == 2,
                            onClick = {
                                val newState = if (currentState == 2) 0 else 2
                                trackerStates = trackerStates + (prayer.id to newState)
                                sp.edit().putInt("${todayStr}_${prayer.id}", newState).apply()
                            },
                            label = { Text("Berjamaah", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        )
                        FilterChip(
                            selected = currentState == 1,
                            onClick = {
                                val newState = if (currentState == 1) 0 else 1
                                trackerStates = trackerStates + (prayer.id to newState)
                                sp.edit().putInt("${todayStr}_${prayer.id}", newState).apply()
                            },
                            label = { Text("Sendiri", fontSize = 11.sp) }
                        )
                    }
                }
            }
        }

        // SALAT SUNNAH & AMALAN HARIAN CHECKLIST
        item {
            Text("CHECKLIST SALAT SUNNAH & AMALAN", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
        }

        items(sunnahAmalan, key = { it.id }) { amalan ->
            val currentState = trackerStates[amalan.id] ?: 0
            val isDone = currentState > 0
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isDone) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.clickable {
                    val newState = if (isDone) 0 else 1
                    trackerStates = trackerStates + (amalan.id to newState)
                    sp.edit().putInt("${todayStr}_${amalan.id}", newState).apply()
                }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(amalan.icon, fontSize = 24.sp)
                    Column(Modifier.weight(1f)) {
                        Text(amalan.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(
                            text = if (isDone) "✓ Sudah Selesai Hari Ini" else "Ketuk untuk menandai selesai",
                            fontSize = 12.sp,
                            color = if (isDone) emeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Checkbox(
                        checked = isDone,
                        onCheckedChange = {
                            val newState = if (it) 1 else 0
                            trackerStates = trackerStates + (amalan.id to newState)
                            sp.edit().putInt("${todayStr}_${amalan.id}", newState).apply()
                        }
                    )
                }
            }
        }
    }
}
