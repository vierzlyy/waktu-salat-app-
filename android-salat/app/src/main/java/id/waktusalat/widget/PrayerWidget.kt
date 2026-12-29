package id.waktusalat.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import id.waktusalat.MainActivity
import id.waktusalat.data.Prayer
import id.waktusalat.data.PrayerRepository
import id.waktusalat.data.Preferences
import id.waktusalat.ui.nextPrayer
import java.time.Instant
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

class PrayerWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = Preferences(context)
        val repo = PrayerRepository(context)
        val place = prefs.place
        val now = Instant.now()
        val zone = place.zoneId()
        val date = now.atZone(zone).toLocalDate()
        val month = YearMonth.from(date)
        val cached = repo.cached(place, month)
        val today = cached?.days?.firstOrNull { it.date == date }
        val tomorrow = cached?.days?.firstOrNull { it.date == date.plusDays(1) }
        val days = listOfNotNull(today, tomorrow)
        val next = nextPrayer(now, days)

        val dateFormat = DateTimeFormatter.ofPattern("EEEE, d MMM yyyy", Locale.forLanguageTag("id-ID"))
        val timeFormat = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)

        provideContent {
            GlanceTheme {
                WidgetContent(
                    placeName = place.label,
                    dateString = date.format(dateFormat),
                    hijriString = today?.hijri ?: "",
                    nextPrayerLabel = next?.prayer?.label ?: "—",
                    nextPrayerTime = next?.time?.format(timeFormat) ?: "—",
                    todayTimes = today?.times?.associate { it.prayer to it.time.format(timeFormat) }.orEmpty()
                )
            }
        }
    }
}

class PrayerWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = PrayerWidget()
}

private fun glanceColor(hex: Long) = ColorProvider(day = Color(hex), night = Color(hex))

@Composable
private fun WidgetContent(
    placeName: String,
    dateString: String,
    hijriString: String,
    nextPrayerLabel: String,
    nextPrayerTime: String,
    todayTimes: Map<Prayer, String>
) {
    val bgGreen = glanceColor(0xFF123E33)
    val cardBg = glanceColor(0xFF1D5244)
    val gold = glanceColor(0xFFFFDF93)
    val textWhite = glanceColor(0xFFFFFFFF)
    val textSub = glanceColor(0xFFD3E4DC)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(bgGreen)
            .padding(12.dp)
            .clickable(actionStartActivity<MainActivity>())
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = "📍 $placeName",
                    style = TextStyle(
                        color = gold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = dateString,
                    style = TextStyle(
                        color = textSub,
                        fontSize = 11.sp
                    )
                )
            }
            if (hijriString.isNotEmpty()) {
                Text(
                    text = hijriString,
                    style = TextStyle(
                        color = textSub,
                        fontSize = 11.sp
                    )
                )
            }
        }

        Spacer(modifier = GlanceModifier.height(8.dp))

        Box(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(cardBg)
                .padding(8.dp)
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = "SALAT BERIKUTNYA",
                        style = TextStyle(
                            color = gold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = nextPrayerLabel,
                        style = TextStyle(
                            color = textWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Text(
                    text = nextPrayerTime,
                    style = TextStyle(
                        color = gold,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        Spacer(modifier = GlanceModifier.height(8.dp))

        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val prayersToShow = listOf(Prayer.FAJR, Prayer.DHUHR, Prayer.ASR, Prayer.MAGHRIB, Prayer.ISHA)
            prayersToShow.forEach { prayer ->
                Column(
                    modifier = GlanceModifier.defaultWeight(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = prayer.label,
                        style = TextStyle(
                            color = textSub,
                            fontSize = 10.sp
                        )
                    )
                    Text(
                        text = todayTimes[prayer] ?: "—",
                        style = TextStyle(
                            color = textWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}
