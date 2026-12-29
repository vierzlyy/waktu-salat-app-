package id.waktusalat.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class Reading(val title: String, val arabic: String, val latin: String, val meaning: String)
private val intentions = listOf(
    Reading("Niat Subuh", "أُصَلِّي فَرْضَ الصُّبْحِ رَكْعَتَيْنِ لِلَّهِ تَعَالَى",
        "Ushollī fardhash-shubhi rak‘ataini lillāhi ta‘ālā.", "Saya berniat salat fardu Subuh dua rakaat karena Allah Taala."),
    Reading("Niat Dzuhur", "أُصَلِّي فَرْضَ الظُّهْرِ أَرْبَعَ رَكَعَاتٍ لِلَّهِ تَعَالَى",
        "Ushollī fardhazh-zhuhri arba‘a raka‘ātin lillāhi ta‘ālā.", "Saya berniat salat fardu Dzuhur empat rakaat karena Allah Taala."),
    Reading("Niat Ashar", "أُصَلِّي فَرْضَ الْعَصْرِ أَرْبَعَ رَكَعَاتٍ لِلَّهِ تَعَالَى",
        "Ushollī fardhal-‘ashri arba‘a raka‘ātin lillāhi ta‘ālā.", "Saya berniat salat fardu Ashar empat rakaat karena Allah Taala."),
    Reading("Niat Maghrib", "أُصَلِّي فَرْضَ الْمَغْرِبِ ثَلَاثَ رَكَعَاتٍ لِلَّهِ تَعَالَى",
        "Ushollī fardhal-maghribi tsalātsa raka‘ātin lillāhi ta‘ālā.", "Saya berniat salat fardu Maghrib tiga rakaat karena Allah Taala."),
    Reading("Niat Isya", "أُصَلِّي فَرْضَ الْعِشَاءِ أَرْبَعَ رَكَعَاتٍ لِلَّهِ تَعَالَى",
        "Ushollī fardhal-‘isyā’i arba‘a raka‘ātin lillāhi ta‘ālā.", "Saya berniat salat fardu Isya empat rakaat karena Allah Taala.")
)
private val prayers = listOf(
    Reading("Doa sebelum tidur", "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
        "Bismika Allāhumma amūtu wa ahyā.", "Dengan nama-Mu, ya Allah, aku mati dan aku hidup."),
    Reading("Doa bangun tidur", "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
        "Alhamdulillāhilladzī ahyānā ba‘da mā amātanā wa ilaihin-nusyūr.",
        "Segala puji bagi Allah yang menghidupkan kami setelah mematikan kami. Kepada-Nya kami dibangkitkan."),
    Reading("Doa memohon ilmu", "رَبِّ زِدْنِي عِلْمًا",
        "Rabbi zidnī ‘ilmā.", "Ya Tuhanku, tambahkanlah ilmu kepadaku. (QS. Taha: 114)"),
    Reading("Doa kebaikan dunia dan akhirat", "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
        "Rabbanā ātinā fid-dunyā hasanatan wa fil-ākhirati hasanatan wa qinā ‘adzāban-nār.",
        "Ya Tuhan kami, berilah kami kebaikan di dunia dan akhirat, serta lindungilah kami dari azab neraka. (QS. Al-Baqarah: 201)")
)

@Composable
internal fun ReadingPage() = Page {
    item { PageTitle("BACAAN", "Niat & doa harian", "Arab, transliterasi Latin, dan arti dalam bahasa Indonesia.") }
    item {
        Text("Niat salat fardu", style = MaterialTheme.typography.titleLarge)
        Text("Niat ada di hati. Lafal berikut adalah contoh untuk belajar, bukan syarat salat.")
    }
    items(intentions, key = { it.title }) { ReadingCard(it) }
    item { Text("Doa harian", style = MaterialTheme.typography.titleLarge) }
    items(prayers, key = { it.title }) { ReadingCard(it) }
}

@Composable
private fun ReadingCard(reading: Reading) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text(reading.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(reading.arabic, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Right,
                style = MaterialTheme.typography.headlineSmall.copy(textDirection = TextDirection.Rtl),
                lineHeight = 38.sp)
            Text(reading.latin, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyLarge)
            Text(reading.meaning, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
