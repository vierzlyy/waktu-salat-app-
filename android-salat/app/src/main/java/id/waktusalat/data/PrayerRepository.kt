package id.waktusalat.data

import android.content.Context
import com.google.gson.Gson
import java.security.MessageDigest
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class Prayer(val label: String, val key: String, val obligatory: Boolean = true) {
    IMSAK("Imsak", "Imsak", false), FAJR("Subuh", "Fajr"),
    SUNRISE("Syuruq", "Sunrise", false), DHUHR("Dzuhur", "Dhuhr"),
    ASR("Ashar", "Asr"), MAGHRIB("Maghrib", "Maghrib"), ISHA("Isya", "Isha")
}

data class Place(val label: String, val zone: String, val lat: Double? = null, val lon: Double? = null) {
    val cacheId: String get() = if (lat != null && lon != null) "gps:$lat,$lon" else "city:$label"
    fun zoneId(): ZoneId = ZoneId.of(zone)
}

val cities = listOf(
    Place("Jakarta", "Asia/Jakarta"), Place("Bandung", "Asia/Jakarta"),
    Place("Yogyakarta", "Asia/Jakarta"), Place("Surabaya", "Asia/Jakarta"),
    Place("Medan", "Asia/Jakarta"), Place("Pontianak", "Asia/Pontianak"),
    Place("Denpasar", "Asia/Makassar"), Place("Makassar", "Asia/Makassar"),
    Place("Balikpapan", "Asia/Makassar"), Place("Jayapura", "Asia/Jayapura")
)

data class PrayerTime(val prayer: Prayer, val time: LocalTime, val instant: Instant)
data class PrayerDay(val date: LocalDate, val hijri: String, val times: List<PrayerTime>)
data class PrayerMonth(val days: List<PrayerDay>, val zone: ZoneId, val lat: Double, val lon: Double)

private val hijriMonths = listOf(
    "Muharam", "Safar", "Rabiulawal", "Rabiulakhir", "Jumadilawal", "Jumadilakhir",
    "Rajab", "Syakban", "Ramadan", "Syawal", "Zulkaidah", "Zulhijah"
)
private val apiDate = DateTimeFormatter.ofPattern("dd-MM-uuuu", Locale.ROOT)
private val apiTime = Regex("""^\d{2}:\d{2}(?=\s|$)""")

internal fun CalendarResponse.toMonth(month: YearMonth): PrayerMonth {
    require(code == 200 && data.isNotEmpty())
    val meta = data.first().meta
    val zone = ZoneId.of(meta.timezone)
    val days = data.map { row ->
        val date = LocalDate.parse(row.date.gregorian.date, apiDate)
        val h = row.date.hijri
        val times = Prayer.entries.map { prayer ->
            val time = LocalTime.parse(requireNotNull(apiTime.find(row.timings.getValue(prayer.key))).value)
            PrayerTime(prayer, time, date.atTime(time).atZone(zone).toInstant())
        }
        PrayerDay(date, "${h.day.toInt()} ${hijriMonths[h.month.number - 1]} ${h.year} H", times)
    }.sortedBy { it.date }
    require(days.map { it.date } == (1..month.lengthOfMonth()).map { month.atDay(it) })
    return PrayerMonth(days, zone, meta.latitude, meta.longitude)
}

class PrayerRepository(context: Context, private val api: PrayerApi = PrayerApi.create()) {
    private val prefs = context.getSharedPreferences("prayer_cache_v1", Context.MODE_PRIVATE)
    private val gson = Gson()

    private fun key(place: Place, month: YearMonth): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(place.cacheId.toByteArray())
        return "${digest.joinToString("") { "%02x".format(it) }}:$month"
    }

    fun cached(place: Place, month: YearMonth): PrayerMonth? = runCatching {
        prefs.getString(key(place, month), null)?.let {
            gson.fromJson(it, CalendarResponse::class.java).toMonth(month)
        }
    }.getOrNull()

    suspend fun fetch(place: Place, month: YearMonth): PrayerMonth = withContext(Dispatchers.IO) {
        val response = if (place.lat != null && place.lon != null) {
            api.byCoordinates(month.year, month.monthValue, place.lat, place.lon)
        } else {
            api.byCity(month.year, month.monthValue, place.label)
        }
        response.toMonth(month).also {
            prefs.edit().putString(key(place, month), gson.toJson(response)).apply()
        }
    }
}

class Preferences(context: Context) {
    private val prefs = context.getSharedPreferences("prayer_settings", Context.MODE_PRIVATE)
    private val gson = Gson()

    var dark: Boolean
        get() = prefs.getBoolean("dark", false)
        set(value) { prefs.edit().putBoolean("dark", value).apply() }
    var place: Place
        get() = runCatching {
            prefs.getString("place", null)?.let { gson.fromJson(it, Place::class.java) }
        }.getOrNull() ?: cities.first()
        set(value) { prefs.edit().putString("place", gson.toJson(value)).apply() }
    var enabled: Set<Prayer>
        get() = Prayer.entries.filter { it.obligatory && prefs.getBoolean(it.name, true) }.toSet()
        set(value) {
            val editor = prefs.edit()
            Prayer.entries.forEach { editor.putBoolean(it.name, it in value) }
            editor.apply()
        }
    var preAlarmMinutes: Int
        get() = prefs.getInt("pre_alarm_minutes", 10)
        set(value) { prefs.edit().putInt("pre_alarm_minutes", value).apply() }
    var audioAzanEnabled: Boolean
        get() = prefs.getBoolean("audio_azan_enabled", true)
        set(value) { prefs.edit().putBoolean("audio_azan_enabled", value).apply() }
    var tasbeehCount: Int
        get() = prefs.getInt("tasbeeh_count", 0)
        set(value) { prefs.edit().putInt("tasbeeh_count", value).apply() }
    var compassInverted: Boolean
        get() = prefs.getBoolean("compass_inverted", true)
        set(value) { prefs.edit().putBoolean("compass_inverted", value).apply() }
    var tahajjudAlarmEnabled: Boolean
        get() = prefs.getBoolean("tahajjud_alarm_enabled", false)
        set(value) { prefs.edit().putBoolean("tahajjud_alarm_enabled", value).apply() }
    var dhuhaAlarmEnabled: Boolean
        get() = prefs.getBoolean("dhuha_alarm_enabled", false)
        set(value) { prefs.edit().putBoolean("dhuha_alarm_enabled", value).apply() }
    var tahajjudTime: String
        get() = prefs.getString("tahajjud_time", "03:30") ?: "03:30"
        set(value) { prefs.edit().putString("tahajjud_time", value).apply() }
    var dhuhaTime: String
        get() = prefs.getString("dhuha_time", "07:00") ?: "07:00"
        set(value) { prefs.edit().putString("dhuha_time", value).apply() }
}
