package id.waktusalat.ui

import id.waktusalat.data.Prayer
import id.waktusalat.data.PrayerDay
import id.waktusalat.data.PrayerTime
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class PrayerLogicTest {
    private val zone = ZoneId.of("Asia/Jakarta")
    private val date = LocalDate.of(2026, 12, 31)
    private fun at(date: LocalDate, hour: Int, minute: Int = 0) =
        date.atTime(hour, minute).atZone(zone).toInstant()
    private fun entry(date: LocalDate, prayer: Prayer, hour: Int, minute: Int = 0) =
        PrayerTime(prayer, LocalTime.of(hour, minute), at(date, hour, minute))

    @Test fun countdownRollsIntoNextMonthAndSkipsImsak() {
        val tomorrow = date.plusDays(1)
        val isha = entry(date, Prayer.ISHA, 19)
        val fajr = entry(tomorrow, Prayer.FAJR, 4, 30)
        val days = listOf(
            PrayerDay(date, "", listOf(isha)),
            PrayerDay(tomorrow, "", listOf(entry(tomorrow, Prayer.IMSAK, 4, 20), fajr))
        )
        assertEquals(fajr, nextPrayer(at(date, 23), days))
    }

    @Test fun activePeriodChangesAtTheExactMinute() {
        val fajr = entry(date, Prayer.FAJR, 4, 30)
        val day = PrayerDay(date, "", listOf(entry(date, Prayer.IMSAK, 4, 20), fajr))
        assertEquals(Prayer.IMSAK, activePeriod(fajr.instant.minusSeconds(1), day, null))
        assertEquals(Prayer.FAJR, activePeriod(fajr.instant, day, null))
    }

    @Test fun jakartaQiblaIsWestNorthwest() {
        assertEquals(295.2, qiblaBearing(-6.175, 106.827), 0.3)
    }
}
