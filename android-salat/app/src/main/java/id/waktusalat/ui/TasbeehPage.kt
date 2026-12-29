package id.waktusalat.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.waktusalat.data.Preferences

data class DzikirItem(val name: String, val arabic: String, val target: Int)

val defaultDzikirList = listOf(
    DzikirItem("Subhanallah", "سُبْحَانَ اللَّهِ", 33),
    DzikirItem("Alhamdulillah", "الْحَمْدُ لِلَّهِ", 33),
    DzikirItem("Allahu Akbar", "اللَّهُ أَكْبَرُ", 33),
    DzikirItem("Astaghfirullah", "أَسْتَغْفِرُ اللَّهَ", 100),
    DzikirItem("Laa ilaha illallah", "لَا إِلَٰهَ إِلَّا اللَّهُ", 100),
    DzikirItem("Dzikir Bebas", "ذِكْرٌ", 0)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TasbeehPage() {
    val context = LocalContext.current
    val prefs = remember(context) { Preferences(context) }
    val haptic = LocalHapticFeedback.current

    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }
    var count by rememberSaveable { mutableIntStateOf(prefs.tasbeehCount) }
    var expanded by remember { mutableStateOf(false) }

    val currentDzikir = defaultDzikirList[selectedIndex]

    Page {
        item {
            PageTitle("TASBIH DIGITAL", "Hitungan Dzikir", "Sentuh lingkaran di bawah untuk menghitung dzikir.")
        }

        item {
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = currentDzikir.name,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Pilihan Dzikir", fontWeight = FontWeight.Bold) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    defaultDzikirList.forEachIndexed { index, item ->
                        DropdownMenuItem(
                            text = { Text("${item.name} (${if (item.target > 0) "${item.target}x" else "Bebas"})", fontWeight = FontWeight.SemiBold) },
                            onClick = {
                                selectedIndex = index
                                count = 0
                                prefs.tasbeehCount = 0
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Text(
                        text = currentDzikir.arabic,
                        fontSize = 38.sp,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = currentDzikir.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Surface(
                        modifier = Modifier
                            .size(210.dp)
                            .border(4.dp, Color(0xFFD4AF37), CircleShape)
                            .clickable {
                                count++
                                prefs.tasbeehCount = count
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shadowElevation = 8.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$count",
                                    fontSize = 52.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                if (currentDzikir.target > 0) {
                                    Text(
                                        text = "Target: ${currentDzikir.target}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (currentDzikir.target > 0 && count >= currentDzikir.target) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "🎉 Target $count Dzikir Selesai!",
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                count = 0
                                prefs.tasbeehCount = 0
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Reset Counter", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                count++
                                prefs.tasbeehCount = count
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Tambah (+1)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
