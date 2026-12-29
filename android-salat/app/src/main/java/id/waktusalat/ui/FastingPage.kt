package id.waktusalat.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.waktusalat.data.ForbiddenFasting

private val emeraldPrimary = Color(0xFF0F4C3A)
private val goldAccent = Color(0xFFD4AF37)

data class FastingScheduleItem(
    val title: String,
    val dateDesc: String,
    val type: String,
    val icon: String
)

data class FastingNiat(
    val title: String,
    val arabic: String,
    val latin: String,
    val meaning: String
)

private val upcomingFasting = listOf(
    FastingScheduleItem("Puasa Senin - Kamis", "Setiap Hari Senin & Kamis", "Sunnah Muakkad", "🌙"),
    FastingScheduleItem("Puasa Ayyamul Bidh", "13, 14, 15 Rajab 1448 H (Pertengahan Bulan)", "Sunnah", "🌕"),
    FastingScheduleItem("Puasa Ramadan 1448 H", "Maret - April 2027", "Wajib", "🕌"),
    FastingScheduleItem("Puasa 'Arafah", "9 Dzulhijjah (Sebelum Idul Adha)", "Sunnah Muakkad", "🏔️")
)

private val forbiddenFastingDays = listOf(
    ForbiddenFasting(
        name = "Hari Raya Idul Fitri (1 Syawal)",
        reason = "Hari perayaan kemenangan Umat Islam setelah sebulan puasa. Rasulullah SAW melarang berpuasa agar umat merayakan nikmat dan menikmati hidangan nikmat Allah SWT (HR. Bukhari & Muslim)."
    ),
    ForbiddenFasting(
        name = "Hari Raya Idul Adha (10 Dzulhijjah)",
        reason = "Hari Raya Kurban disyariatkan menyembelih kurban dan memakan dagingnya. Rasulullah SAW melarang berpuasa pada hari ini (HR. Muslim)."
    ),
    ForbiddenFasting(
        name = "Hari-Hari Tasyrik (11, 12, 13 Dzulhijjah)",
        reason = "Hari Tasyrik adalah hari makan, minum, dan berdzikir kepada Allah SWT. Sabda Rasulullah SAW: 'Hari Tasyrik adalah hari makan, minum, dan berdzikir kepada Allah' (HR. Muslim no. 1141)."
    ),
    ForbiddenFasting(
        name = "Hari Syak (30 Syakban)",
        reason = "Haram mendahului puasa Ramadan pada hari keraguan / hari syak tentang awal masuknya bulan Ramadan (HR. Bukhari)."
    )
)

private val fastingNiats = listOf(
    FastingNiat(
        title = "Niat Puasa Senin",
        arabic = "نَوَيْتُ صَوْمَ يَوْمِ الاِثْنَيْنِ سُنَّةً لِلَّهِ تَعَالَى",
        latin = "Nawaitu shauma yaumal itsnaini sunnatan lillâhi ta'âlâ.",
        meaning = "Saya niat puasa sunnah hari Senin karena Allah Ta'ala."
    ),
    FastingNiat(
        title = "Niat Puasa Kamis",
        arabic = "نَوَيْتُ صَوْمَ يَوْمِ الْخَمِيسِ سُنَّةً لِلَّهِ تَعَالَى",
        latin = "Nawaitu shauma yaumal khamîsi sunnatan lillâhi ta'âlâ.",
        meaning = "Saya niat puasa sunnah hari Kamis karena Allah Ta'ala."
    ),
    FastingNiat(
        title = "Niat Puasa Ayyamul Bidh",
        arabic = "نَوَيْتُ صَوْمَ أَيَّامِ الْبِيضِ سُنَّةً لِلَّهِ تَعَالَى",
        latin = "Nawaitu shauma ayyâmil bîdhi sunnatan lillâhi ta'âlâ.",
        meaning = "Saya niat puasa sunnah Ayyamul Bidh (hari-hari putih) karena Allah Ta'ala."
    ),
    FastingNiat(
        title = "Doa Berbuka Puasa",
        arabic = "ذَهَبَ الظَّمَأُ وَابْتَلَّتِ الْعُرُوقُ وَثَبَتَ الأَجْرُ إِنْ شَاءَ اللَّهُ",
        latin = "Dzahabadh-dhama'u wabtallatil 'urûqu wa tsabatal ajru insyâ'allâh.",
        meaning = "Telah hilang rasa dahaga, basahlah urat-urat, dan tetaplah pahala insya Allah."
    )
)

@Composable
internal fun FastingPage() {
    var sahurReminder by remember { mutableStateOf(true) }
    var iftarReminder by remember { mutableStateOf(true) }

    Page {
        item {
            PageTitle("IBADAH PUASA", "Kalender & Pengingat Puasa", "Jadwal puasa sunnah & wajib beserta lafaz niat dan doa berbuka.")
        }

        // REMINDER TOGGLE CARD
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("🔔 PENGINGAT PUASA", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = emeraldPrimary, letterSpacing = 1.5.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Alarm Sahur (30 Min Sebelum Subuh)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Pengingat bangun sahur & imsak", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = sahurReminder, onCheckedChange = { sahurReminder = it })
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Notifikasi Waktu Berbuka Puasa", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Suara azan saat masuk waktu Maghrib", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = iftarReminder, onCheckedChange = { iftarReminder = it })
                    }
                }
            }
        }

        // UPCOMING FASTING DAYS
        item {
            Text("JADWAL PUASA SUNNAH & WAJIB", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
        }

        items(upcomingFasting) { item ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) { Text(item.icon, fontSize = 22.sp) }
                    }

                    Column(Modifier.weight(1f)) {
                        Text(item.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(item.dateDesc, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Surface(
                        color = emeraldPrimary,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(item.type, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
            }
        }

        // FORBIDDEN FASTING DAYS SECTION
        item {
            Text("🚫 HARI HARAM BERPUASA Dlm FIQIH", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color(0xFFC62828))
        }

        items(forbiddenFastingDays) { item ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF5F5)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.border(1.dp, Color(0xFFFFCDD2), RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(item.name, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = Color(0xFFC62828))
                        Surface(color = Color(0xFFC62828), shape = RoundedCornerShape(6.dp)) {
                            Text("⛔ HARAM", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
                        }
                    }
                    Text(item.reason, fontSize = 12.sp, color = Color(0xFF333333))
                }
            }
        }

        // NIAT & DOA PUASA
        item {
            Text("NIAT & DOA BACAAN PUASA", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
        }

        items(fastingNiats) { niat ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(niat.title, fontWeight = FontWeight.Bold, color = emeraldPrimary, fontSize = 15.sp)
                    Text(
                        text = niat.arabic,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = emeraldPrimary,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(niat.latin, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                    Text(niat.meaning, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}
