package id.waktusalat.ui

import android.annotation.SuppressLint
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import id.waktusalat.data.Place
import id.waktusalat.data.Prayer
import id.waktusalat.data.PrayerDay
import id.waktusalat.data.PrayerMonth
import id.waktusalat.data.PrayerRepository
import id.waktusalat.data.PrayerTime
import id.waktusalat.data.Preferences
import id.waktusalat.reminder.PrayerAlarms
import id.waktusalat.widget.PrayerWidget
import androidx.glance.appwidget.updateAll
import java.time.Instant
import java.time.YearMonth
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.round

data class HomeState(
    val place: Place,
    val now: Instant = Instant.now(),
    val months: Map<YearMonth, PrayerMonth> = emptyMap(),
    val loading: Boolean = true,
    val locating: Boolean = false,
    val offline: Boolean = false,
    val message: String? = null,
    val dark: Boolean,
    val audioAzanEnabled: Boolean = true,
    val preAlarmMinutes: Int = 10,
    val compassInverted: Boolean = true,
    val reminders: Set<Prayer>,
    val calendar: YearMonth = YearMonth.from(now.atZone(place.zoneId())),
    val calendarLoading: Boolean = false,
    val calendarMessage: String? = null
) {
    val date get() = now.atZone(place.zoneId()).toLocalDate()
    val today get() = months[YearMonth.from(date)]?.days?.firstOrNull { it.date == date }
    val active get() = activePeriod(now, today, months[YearMonth.from(date.minusDays(1))]
        ?.days?.firstOrNull { it.date == date.minusDays(1) })
    val next get() = nextPrayer(now, (0L..1L).mapNotNull { offset ->
        val target = date.plusDays(offset)
        months[YearMonth.from(target)]?.days?.firstOrNull { it.date == target }
    })
    val remaining get() = next?.instant?.let { java.time.Duration.between(now, it) }
    val isNextTomorrow get() = next?.instant?.atZone(place.zoneId())?.toLocalDate() != date
    val coordinates get() = months[YearMonth.from(date)]?.let { it.lat to it.lon }
        ?: place.lat?.let { lat -> place.lon?.let { lat to it } }
}

internal fun activePeriod(now: Instant, today: PrayerDay?, yesterday: PrayerDay?): Prayer? =
    if (today == null) null else (yesterday?.times.orEmpty() + today.times)
        .filter { !it.instant.isAfter(now) }.maxByOrNull { it.instant }?.prayer

internal fun nextPrayer(now: Instant, days: List<PrayerDay>): PrayerTime? = days
    .flatMap { it.times }.filter { it.prayer.obligatory && it.instant.isAfter(now) }
    .minByOrNull { it.instant }

class PrayerViewModel(private val app: Application) : AndroidViewModel(app) {
    private val prefs = Preferences(app)
    private val repo = PrayerRepository(app)
    private val alarms = PrayerAlarms(app)
    private val mutable = MutableStateFlow(
        HomeState(
            prefs.place,
            dark = prefs.dark,
            audioAzanEnabled = prefs.audioAzanEnabled,
            preAlarmMinutes = prefs.preAlarmMinutes,
            compassInverted = prefs.compassInverted,
            reminders = prefs.enabled
        )
    )
    val state = mutable.asStateFlow()
    private var homeJob: Job? = null
    private var calendarJob: Job? = null
    private var locationJob: Job? = null

    init {
        refresh()
        viewModelScope.launch {
            while (true) {
                delay(1_000)
                val priorDate = mutable.value.date
                mutable.update { it.copy(now = Instant.now()) }
                if (priorDate != mutable.value.date) refresh()
            }
        }
    }

    fun choose(place: Place) {
        locationJob?.cancel()
        switchPlace(place)
    }

    private fun switchPlace(place: Place) {
        calendarJob?.cancel()
        prefs.place = place
        mutable.update {
            it.copy(place = place, months = emptyMap(), locating = false, offline = false,
                message = null, calendar = YearMonth.from(it.now.atZone(place.zoneId())),
                calendarLoading = false, calendarMessage = null)
        }
        reschedule()
        refresh()
    }

    fun refresh() {
        homeJob?.cancel()
        homeJob = viewModelScope.launch(Dispatchers.IO) {
            val place = mutable.value.place
            val month = YearMonth.from(mutable.value.date)
            mutable.update { it.copy(loading = true, message = null) }
            val cached = listOf(month.minusMonths(1), month, month.plusMonths(1)).mapNotNull {
                repo.cached(place, it)?.let { data -> it to data }
            }.toMap()
            mutable.update { it.copy(months = it.months + cached) }
            val zone = cached[month]?.zone ?: place.zoneId()
            adoptZone(place, zone.id)
            val current = YearMonth.from(mutable.value.date)
            val primary = attempt { repo.fetch(place, current) }
            if (primary != null) {
                adoptZone(place, primary.zone.id)
                store(current, primary)
            }
            val actual = YearMonth.from(mutable.value.date)
            if (actual != current) {
                val correct = loadMonth(place, actual)
                if (correct != null) store(actual, correct)
            }
            mutable.update {
                it.copy(loading = false, offline = primary == null && it.today != null,
                    message = if (it.today == null) "Jadwal belum tersedia. Periksa koneksi lalu coba lagi." else null)
            }
            reschedule()
            val upcoming = actual.plusMonths(1)
            if (primary != null && mutable.value.months[upcoming] == null) {
                loadMonth(place, upcoming)?.let { store(upcoming, it); reschedule() }
            }
        }
    }

    private fun adoptZone(original: Place, zone: String) {
        val current = mutable.value
        if (current.place.zone == zone) return
        val updated = original.copy(zone = zone)
        prefs.place = updated
        mutable.update {
            val oldMonth = YearMonth.from(it.date)
            val newMonth = YearMonth.from(it.now.atZone(updated.zoneId()))
            it.copy(place = updated, calendar = if (it.calendar == oldMonth) newMonth else it.calendar)
        }
    }

    fun openMonth(month: YearMonth) {
        calendarJob?.cancel()
        mutable.update { it.copy(calendar = month, calendarLoading = it.months[month] == null, calendarMessage = null) }
        if (mutable.value.months.containsKey(month)) return
        calendarJob = viewModelScope.launch(Dispatchers.IO) {
            val result = loadMonth(mutable.value.place, month)
            if (result != null) store(month, result)
            mutable.update {
                it.copy(calendarLoading = false,
                    calendarMessage = if (result == null && it.months[month] == null) "Bulan ini belum tersimpan. Sambungkan internet lalu coba lagi." else null)
            }
        }
    }

    private suspend fun loadMonth(place: Place, month: YearMonth): PrayerMonth? =
        withContext(Dispatchers.IO) { repo.cached(place, month) } ?: attempt { repo.fetch(place, month) }

    private fun store(month: YearMonth, data: PrayerMonth) =
        mutable.update { it.copy(months = it.months + (month to data)) }

    fun setDark(value: Boolean) {
        prefs.dark = value
        mutable.update { it.copy(dark = value) }
    }

    fun toggleDark() {
        val next = !mutable.value.dark
        setDark(next)
    }

    fun setAudioAzanEnabled(value: Boolean) {
        prefs.audioAzanEnabled = value
        mutable.update { it.copy(audioAzanEnabled = value) }
    }

    fun setPreAlarmMinutes(value: Int) {
        prefs.preAlarmMinutes = value
        mutable.update { it.copy(preAlarmMinutes = value) }
    }

    fun setCompassInverted(value: Boolean) {
        prefs.compassInverted = value
        mutable.update { it.copy(compassInverted = value) }
    }

    fun setReminder(prayer: Prayer, on: Boolean) {
        if (!prayer.obligatory) return
        val selected = if (on) mutable.value.reminders + prayer else mutable.value.reminders - prayer
        prefs.enabled = selected
        mutable.update { it.copy(reminders = selected) }
        reschedule()
    }

    private var alarmJob: Job? = null
    fun reschedule() {
        if (alarmJob?.isActive == true) {
            val previous = alarmJob
            alarmJob = viewModelScope.launch(Dispatchers.IO) {
                previous?.join()
                alarms.reschedule()
            }
        } else {
            alarmJob = viewModelScope.launch(Dispatchers.IO) {
                alarms.reschedule()
            }
        }
    }

    fun locationDenied() {
        mutable.update { it.copy(locating = false, message = "Izin lokasi tidak diberikan. Pilih kota secara manual.") }
    }

    private suspend fun getPlaceNameFromGeo(lat: Double, lon: Double): String = withContext(Dispatchers.IO) {
        try {
            val geocoder = android.location.Geocoder(app, Locale("id", "ID"))
            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocation(lat, lon, 1)
            val address = addresses?.firstOrNull()
            if (address != null) {
                val subLocality = address.subLocality ?: address.locality ?: address.subAdminArea ?: address.adminArea
                val adminArea = address.subAdminArea ?: address.adminArea
                if (subLocality != null && adminArea != null && subLocality != adminArea) {
                    "$subLocality, $adminArea"
                } else {
                    subLocality ?: adminArea ?: "Lokasi GPS (${round(lat * 100) / 100}, ${round(lon * 100) / 100})"
                }
            } else {
                "Lokasi GPS (${round(lat * 100) / 100}, ${round(lon * 100) / 100})"
            }
        } catch (_: Exception) {
            "Lokasi GPS (${round(lat * 100) / 100}, ${round(lon * 100) / 100})"
        }
    }

    @SuppressLint("MissingPermission") // MainActivity requests permission before calling this.
    fun locate() {
        locationJob?.cancel()
        locationJob = viewModelScope.launch {
            mutable.update { it.copy(locating = true, message = null) }
            val token = CancellationTokenSource()
            val fusedClient = LocationServices.getFusedLocationProviderClient(app)
            val location = try {
                attempt {
                    withTimeoutOrNull(12_000) {
                        fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, token.token).await()
                    }
                }
            } finally { token.cancel() } ?: try {
                attempt { fusedClient.lastLocation.await() }
            } catch (_: Exception) { null }

            if (location == null) {
                mutable.update { it.copy(locating = false, message = "Lokasi tidak ditemukan. Aktifkan layanan GPS pada HP Anda.") }
            } else {
                val placeName = getPlaceNameFromGeo(location.latitude, location.longitude)
                switchPlace(Place(placeName, java.time.ZoneId.systemDefault().id, location.latitude, location.longitude))
            }
        }
    }
}

private suspend fun <T> attempt(block: suspend () -> T): T? = try {
    block()
} catch (cancel: CancellationException) {
    throw cancel
} catch (_: Exception) {
    null
}
