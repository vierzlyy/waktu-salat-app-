package id.waktusalat.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.waktusalat.data.AyatItem
import id.waktusalat.data.LastRead
import id.waktusalat.data.QuranRepository
import id.waktusalat.data.SurahDetailData
import id.waktusalat.data.SurahItem
import kotlinx.coroutines.launch

private val emeraldPrimary = Color(0xFF0F4C3A)
private val goldAccent = Color(0xFFD4AF37)

@Composable
internal fun QuranPage() {
    val context = LocalContext.current
    val repo = remember(context) { QuranRepository(context) }
    val scope = rememberCoroutineScope()

    var surahList by remember { mutableStateOf<List<SurahItem>>(repo.getSurahListCache().orEmpty()) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedSurah by remember { mutableStateOf<SurahItem?>(null) }
    var selectedDetail by remember { mutableStateOf<SurahDetailData?>(null) }
    var isLoadingList by remember { mutableStateOf(surahList.isEmpty()) }
    var isLoadingDetail by remember { mutableStateOf(false) }
    var lastRead by remember { mutableStateOf<LastRead?>(repo.getLastRead()) }

    LaunchedEffect(Unit) {
        if (surahList.isEmpty()) {
            isLoadingList = true
            runCatching { repo.fetchSurahList() }
                .onSuccess { surahList = it }
            isLoadingList = false
        }
    }

    val filteredList = remember(surahList, searchQuery) {
        if (searchQuery.isBlank()) surahList
        else surahList.filter {
            it.namaLatin.contains(searchQuery, ignoreCase = true) ||
                    it.nomor.toString() == searchQuery.trim() ||
                    it.arti.contains(searchQuery, ignoreCase = true)
        }
    }

    if (selectedSurah == null) {
        // SURAH LIST VIEW
        Page {
            item {
                PageTitle("AL-QUR'AN DIGITAL", "30 Juz & Terjemahan", "Teks Arab Rasm Utsmani lengkap dengan terjemahan Kemenag RI.")
            }

            if (lastRead != null) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth().clickable {
                            val surah = surahList.firstOrNull { it.nomor == lastRead?.surahNomor }
                            if (surah != null) {
                                selectedSurah = surah
                                isLoadingDetail = true
                                scope.launch {
                                    runCatching {
                                        repo.getSurahDetailCache(surah.nomor) ?: repo.fetchSurahDetail(surah.nomor)
                                    }.onSuccess { selectedDetail = it }
                                    isLoadingDetail = false
                                }
                            }
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("📖", fontSize = 24.sp)
                            Column(Modifier.weight(1f)) {
                                Text("Lanjutkan Membaca", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = emeraldPrimary)
                                Text("${lastRead?.surahName} · Ayat ${lastRead?.ayatNomor}", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            }
                            Text("Buka ►", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = emeraldPrimary)
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("🔍 Cari nama atau nomor Surah...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true
                )
            }

            if (isLoadingList) {
                item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            }

            items(filteredList, key = { it.nomor }) { surah ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth().clickable {
                        selectedSurah = surah
                        selectedDetail = repo.getSurahDetailCache(surah.nomor)
                        isLoadingDetail = selectedDetail == null
                        scope.launch {
                            runCatching { repo.fetchSurahDetail(surah.nomor) }
                                .onSuccess { selectedDetail = it }
                            isLoadingDetail = false
                        }
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("${surah.nomor}", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = emeraldPrimary)
                            }
                        }

                        Column(Modifier.weight(1f)) {
                            Text(surah.namaLatin, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("${surah.arti} · ${surah.tempatTurun.uppercase()} (${surah.jumlahAyat} AYAT)",
                                fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Text(
                            text = surah.nama,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = emeraldPrimary
                        )
                    }
                }
            }
        }
    } else {
        // DETAIL SURAH READER VIEW
        val surah = selectedSurah!!
        val detail = selectedDetail

        Page {
            item {
                Button(
                    onClick = {
                        selectedSurah = null
                        selectedDetail = null
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                ) { Text("◄ Kembali ke Daftar Surah", fontWeight = FontWeight.Bold) }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = emeraldPrimary),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("SURAH KE-${surah.nomor}", fontSize = 11.sp, color = goldAccent, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        Text(surah.namaLatin, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Text("${surah.arti} · ${surah.tempatTurun.uppercase()} (${surah.jumlahAyat} AYAT)", fontSize = 13.sp, color = Color(0xFFD3E4DC))
                    }
                }
            }

            if (surah.nomor != 1 && surah.nomor != 9) {
                item {
                    Text(
                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = emeraldPrimary,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                    )
                }
            }

            if (isLoadingDetail && detail == null) {
                item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            }

            items(detail?.ayat.orEmpty(), key = { it.nomorAyat }) { ayat ->
                val isLastRead = lastRead?.surahNomor == surah.nomor && lastRead?.ayatNomor == ayat.nomorAyat
                AyatCard(
                    ayat = ayat,
                    isLastRead = isLastRead,
                    onMarkLastRead = {
                        val newLastRead = LastRead(surah.nomor, surah.namaLatin, ayat.nomorAyat)
                        repo.setLastRead(newLastRead)
                        lastRead = newLastRead
                    }
                )
            }
        }
    }
}

@Composable
private fun AyatCard(
    ayat: AyatItem,
    isLastRead: Boolean,
    onMarkLastRead: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isLastRead) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth().border(
            width = if (isLastRead) 2.dp else 1.dp,
            color = if (isLastRead) goldAccent else MaterialTheme.colorScheme.outlineVariant,
            shape = RoundedCornerShape(18.dp)
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = emeraldPrimary,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Ayat ${ayat.nomorAyat}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                TextButton(onClick = onMarkLastRead) {
                    Text(
                        text = if (isLastRead) "✓ Terakhir Dibaca" else "🔖 Tandai Dibaca",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isLastRead) emeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = ayat.teksArab,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Right,
                style = MaterialTheme.typography.headlineMedium.copy(textDirection = TextDirection.Rtl),
                fontWeight = FontWeight.Bold,
                color = emeraldPrimary,
                lineHeight = 44.sp
            )

            Text(
                text = ayat.teksLatin,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = ayat.teksIndonesia,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
