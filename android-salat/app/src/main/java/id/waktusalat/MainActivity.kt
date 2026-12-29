package id.waktusalat

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.waktusalat.ui.PrayerViewModel
import id.waktusalat.ui.SalatApp

class MainActivity : ComponentActivity() {
    private lateinit var model: PrayerViewModel
    private val locationPermission = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { if (hasLocation()) model.locate() else model.locationDenied() }
    private val notificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { model.reschedule(); setNotificationStatus() }
    private val notificationsAllowed = androidx.compose.runtime.mutableStateOf(true)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        model = ViewModelProvider(this)[PrayerViewModel::class.java]
        setNotificationStatus()
        if (hasLocation()) {
            model.locate()
        }
        setContent {
            SalatApp(
                model.state.collectAsStateWithLifecycle().value, model,
                locate = {
                    if (hasLocation()) model.locate() else locationPermission.launch(
                        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                    )
                },
                notificationsAllowed = notificationsAllowed.value,
                requestNotifications = {
                    if (Build.VERSION.SDK_INT >= 33 &&
                        checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                    ) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    else startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, packageName))
                },
                exactSettings = {
                    if (Build.VERSION.SDK_INT >= 31) {
                        startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName")))
                    }
                }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        setNotificationStatus()
        if (::model.isInitialized) model.reschedule()
    }

    private fun setNotificationStatus() {
        notificationsAllowed.value = androidx.core.app.NotificationManagerCompat.from(this).areNotificationsEnabled()
    }

    private fun hasLocation() = listOf(Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION).any { checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }
}
