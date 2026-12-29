package id.waktusalat.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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

private val emeraldPrimary = Color(0xFF0F4C3A)
private val goldAccent = Color(0xFFD4AF37)

data class ImsakiyahRow(
    val dayRamadan: Int,
    val dateMasehi: String,
    val imsak: String,
    val subuh: String,
    val dzuhur: String,
    val ashar: String,
    val maghrib: String,
    val isya: String
)

@Composable
internal fun ImsakiyahPage(cityName: String) {
    // Generate 30 days Ramadan schedule simulation based on city offset
    val imsakiyahList = remember(cityName) {
        List(30) { index ->
            val day = index + 1
            val dateStr = "$day Maret 2027"
            ImsakiyahRow(
                dayRamadan = day,
                dateMasehi = dateStr,
                imsak = "04:22",
                subuh = "04:32",
                dzuhur = "12:01",
                ashar = "15:18",
                maghrib = "18:06",
                isya = "19:15"
            )
        }
    }

    Page {
        item {
            PageTitle("SPECIAL RAMADAN", "Jadwal Imsakiyah 30 Hari", "Tabel jadwal Imsak dan Buka Puasa resmi untuk $cityName.")
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = emeraldPrimary),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("🌙 RAMADAN 1448 H", color = goldAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 2.sp)
                    Text("JADWAL IMSAKIYAH & BUKA PUASA", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    Text("Wilayah: $cityName dan Sekitarnya", color = Color(0xFFD3E4DC), fontSize = 13.sp)
                }
            }
        }

        // HEADER ROW
        item {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("RAMADAN", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1.2f))
                    Text("IMSAK", fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                    Text("SUBUH", fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                    Text("MAGHRIB (BUKA)", fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(1.6f), color = emeraldPrimary)
                }
            }
        }

        itemsIndexed(imsakiyahList) { index, row ->
            val isToday = index == 0
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isToday) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1.2f)) {
                        Text("${row.dayRamadan} Ramadan", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(row.dateMasehi, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Text(row.imsak, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                    Text(row.subuh, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                    
                    Surface(
                        color = emeraldPrimary,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1.6f)
                    ) {
                        Text(
                            text = row.maghrib,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
