package id.waktusalat.reminder

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import id.waktusalat.MainActivity
import id.waktusalat.data.Prayer
import id.waktusalat.data.PrayerRepository
import id.waktusalat.data.Preferences
import androidx.glance.appwidget.updateAll
import java.time.Instant
import java.time.YearMonth
import kotlin.concurrent.thread

private const val RING = "id.waktusalat.RING"
private const val CHANNEL = "prayer_reminders"

class PrayerAlarms(private val context: Context) {
    private val manager = context.getSystemService(AlarmManager::class.java)
    private val settings = Preferences(context)
    val exactAvailable: Boolean get() = Build.VERSION.SDK_INT < 31 || manager.canScheduleExactAlarms()

    fun reschedule(only: Prayer? = null) {
        val place = settings.place
        val now = Instant.now()
        val month = YearMonth.from(now.atZone(place.zoneId()))
        val repo = PrayerRepository(context)
        val times = listOfNotNull(repo.cached(place, month), repo.cached(place, month.plusMonths(1)))
            .flatMap { it.days }.flatMap { it.times }
        val enabled = settings.enabled
        Prayer.entries.filter { it.obligatory && (only == null || only == it) }.forEach { prayer ->
            val pending = PendingIntent.getBroadcast(
                context, prayer.ordinal,
                Intent(context, PrayerReceiver::class.java).setAction(RING).putExtra("prayer", prayer.name),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            manager.cancel(pending)
            if (prayer !in enabled) return@forEach
            val next = times.filter { it.prayer == prayer && it.instant.isAfter(now) }
                .minByOrNull { it.instant } ?: return@forEach
            val millis = next.instant.toEpochMilli()
            if (exactAvailable) {
                try {
                    manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pending)
                    return@forEach
                } catch (_: SecurityException) { /* Permission may have changed. */ }
            }
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pending)
        }
    }
}

class PrayerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayer = if (intent.action == RING) {
            Prayer.entries.firstOrNull { it.name == intent.getStringExtra("prayer") && it.obligatory }
                ?: return
        } else null
        val pending = goAsync()
        thread {
            try {
                if (prayer != null && prayer in Preferences(context).enabled) notify(context, prayer)
                PrayerAlarms(context).reschedule(prayer)
            } finally {
                pending.finish()
            }
        }
    }

    private fun notify(context: Context, prayer: Prayer) {
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        val prefs = Preferences(context)
        if (Build.VERSION.SDK_INT >= 26) {
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(CHANNEL, "Pengingat waktu salat", NotificationManager.IMPORTANCE_HIGH)
            )
        }
        val open = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        val soundOption = if (prefs.audioAzanEnabled) NotificationCompat.DEFAULT_SOUND or NotificationCompat.DEFAULT_VIBRATE else NotificationCompat.DEFAULT_SOUND
        val preMin = prefs.preAlarmMinutes
        val text = if (preMin > 0) "${prefs.place.label} · Persiapan $preMin menit sebelum ${prayer.label}" else "${prefs.place.label} · Panggilan Waktu Salat"

        NotificationManagerCompat.from(context).notify(
            prayer.ordinal,
            NotificationCompat.Builder(context, CHANNEL)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("Waktu ${prayer.label} telah tiba")
                .setContentText(text)
                .setContentIntent(open)
                .setAutoCancel(true)
                .setDefaults(soundOption)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build()
        )
    }
}
