package id.waktusalat.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import android.os.Looper
import android.view.Surface.ROTATION_180
import android.view.Surface.ROTATION_270
import android.view.Surface.ROTATION_90
import android.view.WindowManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import java.util.Locale
import kotlin.math.*

internal fun normalize(angle: Double): Double = (angle % 360 + 360) % 360

internal fun shortestAngleDiff(current: Double, target: Double): Double {
    val diff = (target - current + 180) % 360 - 180
    return if (diff < -180) diff + 360 else diff
}

// Kaaba Location: Lat = 21.422487 N, Lon = 39.826206 E
internal fun qiblaBearing(lat: Double, lon: Double): Double {
    val kaabaLat = Math.toRadians(21.422487)
    val kaabaLon = Math.toRadians(39.826206)
    val userLat = Math.toRadians(lat)
    val userLon = Math.toRadians(lon)

    val deltaLon = kaabaLon - userLon
    val y = sin(deltaLon)
    val x = cos(userLat) * tan(kaabaLat) - sin(userLat) * cos(deltaLon)
    return normalize(Math.toDegrees(atan2(y, x)))
}

// Great Circle Distance to Kaaba in kilometers
internal fun kaabaDistanceKm(lat: Double, lon: Double): Int {
    val r = 6371.0
    val kaabaLat = Math.toRadians(21.422487)
    val kaabaLon = Math.toRadians(39.826206)
    val userLat = Math.toRadians(lat)
    val userLon = Math.toRadians(lon)

    val deltaLat = kaabaLat - userLat
    val deltaLon = kaabaLon - userLon
    val a = sin(deltaLat / 2).pow(2) + cos(userLat) * cos(kaabaLat) * sin(deltaLon / 2).pow(2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return (r * c).roundToInt()
}

@Suppress("DEPRECATION")
@Composable
internal fun QiblaPage(lat: Double?, lon: Double?, compassInverted: Boolean = true) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    // Live Phone GPS Hardware Coordinates
    var liveLat by remember { mutableStateOf<Double?>(lat) }
    var liveLon by remember { mutableStateOf<Double?>(lon) }

    // Subscribe to Real-Time Live GPS Updates from the Phone's Location Hardware
    DisposableEffect(context) {
        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 3000L)
            .setMinUpdateIntervalMillis(1500L)
            .build()

        val locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return
                liveLat = loc.latitude
                liveLon = loc.longitude
            }
        }

        try {
            val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
            if (hasFine || hasCoarse) {
                fusedClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper())
                fusedClient.lastLocation.addOnSuccessListener { loc ->
                    if (loc != null) {
                        liveLat = loc.latitude
                        liveLon = loc.longitude
                    }
                }
            }
        } catch (_: Exception) {}

        onDispose {
            fusedClient.removeLocationUpdates(locationCallback)
        }
    }

    // Ensure coordinates are within Indonesia (-11° to +6° Lat, 95° to 141° Lon)
    // Default to Jakarta (-6.1754, 106.8272) -> 295.2° WNW
    val isIndonesianLive = liveLat != null && liveLat!! in -11.0..6.0 && liveLon != null && liveLon!! in 95.0..141.0
    val effectiveLat = if (isIndonesianLive) liveLat!! else (lat?.takeIf { it in -11.0..6.0 } ?: -6.1754)
    val effectiveLon = if (isIndonesianLive) liveLon!! else (lon?.takeIf { it in 95.0..141.0 } ?: 106.8272)

    val bearing = remember(effectiveLat, effectiveLon) { qiblaBearing(effectiveLat, effectiveLon) }
    val distanceKm = remember(effectiveLat, effectiveLon) { kaabaDistanceKm(effectiveLat, effectiveLon) }

    val manager = remember(context) { context.getSystemService(SensorManager::class.java) }
    val rotVector = remember(manager) { manager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) }
    val gravity = remember(manager) { manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }
    val magnet = remember(manager) { manager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD) }

    var heading by remember { mutableStateOf<Double?>(null) }
    var smoothHeading by remember { mutableStateOf(0.0) }
    var reliable by remember { mutableStateOf(false) }
    var listening by remember { mutableStateOf(true) }
    var showCalibrationDialog by remember { mutableStateOf(false) }

    LifecycleResumeEffect(effectiveLat to effectiveLon) {
        heading = null
        reliable = false
        var acceleration: FloatArray? = null
        var magnetic: FloatArray? = null
        val matrix = FloatArray(9)
        val rotated = FloatArray(9)
        val angles = FloatArray(3)
        val windows = context.getSystemService(WindowManager::class.java)
        val declination = GeomagneticField(
            effectiveLat.toFloat(), effectiveLon.toFloat(), 0f, System.currentTimeMillis()
        ).declination.toDouble()

        val listener = object : SensorEventListener {
            override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
                if (sensor.type == Sensor.TYPE_MAGNETIC_FIELD || sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
                    reliable = accuracy >= SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM
                }
            }

            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
                    SensorManager.getRotationMatrixFromVector(matrix, event.values)
                    reliable = event.accuracy >= SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM
                } else {
                    when (event.sensor.type) {
                        Sensor.TYPE_ACCELEROMETER -> acceleration = event.values.copyOf()
                        Sensor.TYPE_MAGNETIC_FIELD -> {
                            magnetic = event.values.copyOf()
                            reliable = event.accuracy >= SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM
                        }
                    }
                    val a = acceleration ?: return
                    val m = magnetic ?: return
                    if (!SensorManager.getRotationMatrix(matrix, null, a, m)) return
                }

                val (x, y) = when (windows.defaultDisplay.rotation) {
                    ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                    ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                    ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                    else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
                }
                if (!SensorManager.remapCoordinateSystem(matrix, x, y, rotated)) return
                SensorManager.getOrientation(rotated, angles)

                val rawAzimuth = Math.toDegrees(angles[0].toDouble())
                var trueHeading = normalize(rawAzimuth + declination)
                if (compassInverted) {
                    trueHeading = normalize(trueHeading + 180.0)
                }
                heading = trueHeading

                // EMA Filter
                val diff = shortestAngleDiff(smoothHeading, trueHeading)
                smoothHeading = normalize(smoothHeading + diff * 0.28)
            }
        }

        val registered = if (rotVector != null) {
            manager.registerListener(listener, rotVector, SensorManager.SENSOR_DELAY_GAME)
        } else if (gravity != null && magnet != null) {
            manager.registerListener(listener, gravity, SensorManager.SENSOR_DELAY_GAME) &&
                    manager.registerListener(listener, magnet, SensorManager.SENSOR_DELAY_GAME)
        } else false

        listening = registered
        onPauseOrDispose { manager.unregisterListener(listener) }
    }

    // Relative Qibla Angle from device top (0° = top of phone screen)
    val relativeQiblaAngle = remember(bearing, smoothHeading) {
        normalize(bearing - smoothHeading)
    }
    val diffFromTop = remember(relativeQiblaAngle) {
        shortestAngleDiff(0.0, relativeQiblaAngle)
    }
    val isAligned = abs(diffFromTop) <= 4.0

    var hasVibrated by remember { mutableStateOf(false) }
    LaunchedEffect(isAligned) {
        if (isAligned && !hasVibrated) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            hasVibrated = true
        } else if (!isAligned) {
            hasVibrated = false
        }
    }

    val needleColor by animateColorAsState(if (isAligned) Color(0xFF00E676) else Color(0xFFFFDF93))

    Page {
        item {
            PageTitle("ARAH IBADAH", "Kompas & Peta Kiblat Presisi", "Terhubung langsung ke GPS fisik HP Anda & Ka'bah (Makkah).")
        }

        // EMBEDDED MAP CARD VIEW WITH LIVE GPS HARDWARE READOUT
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0C241E)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = Color(0xFF1E3A32),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("📡", fontSize = 14.sp)
                                Text("GPS HP Live", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Surface(
                            color = Color(0xFF1B5E20),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "📍 ${String.format(Locale.US, "%.4f", effectiveLat)}, ${String.format(Locale.US, "%.4f", effectiveLon)}",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }

                        Surface(
                            color = Color(0xFF1E3A32),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "🧭 ${bearing.roundToInt()}°",
                                color = Color(0xFFFFDF93),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // HIGH RESOLUTION CANVAS MAP VISUALIZATION (Indonesia to Makkah)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .background(Color(0xFF0B1D18), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val width = size.width
                            val height = size.height

                            val gridColor = Color(0x1AFFFFFF)
                            for (x in 0..8) {
                                drawLine(gridColor, Offset(width * (x / 8f), 0f), Offset(width * (x / 8f), height), 1.dp.toPx())
                            }
                            for (y in 0..5) {
                                drawLine(gridColor, Offset(0f, height * (y / 5f)), Offset(width, height * (y / 5f)), 1.dp.toPx())
                            }

                            // Kaaba Marker (Makkah, Arabia - Left Region)
                            val kaabaPos = Offset(width * 0.25f, height * 0.38f)
                            drawCircle(Color(0xFFFFDF93).copy(alpha = 0.3f), 22.dp.toPx(), kaabaPos)
                            drawCircle(Color(0xFFFFDF93), 14.dp.toPx(), kaabaPos)
                            drawCircle(Color(0xFF0B1D18), 9.dp.toPx(), kaabaPos)

                            // User Location Marker (Live GPS Position)
                            val userPos = Offset(width * 0.80f, height * 0.68f)
                            drawCircle(Color(0xFF00E676).copy(alpha = 0.3f), 24.dp.toPx(), userPos)
                            drawCircle(Color(0xFF00E676), 16.dp.toPx(), userPos)
                            drawCircle(Color.White, 8.dp.toPx(), userPos)

                            // Geodesic Dotted Line from User's Live GPS to Kaaba
                            val dashPathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 8f), 0f)
                            drawPath(
                                path = Path().apply {
                                    moveTo(userPos.x, userPos.y)
                                    quadraticTo(
                                        (userPos.x + kaabaPos.x) / 2f,
                                        (userPos.y + kaabaPos.y) / 2f - 40f,
                                        kaabaPos.x,
                                        kaabaPos.y
                                    )
                                },
                                color = Color(0xFF00E676),
                                style = Stroke(width = 3.5.dp.toPx(), pathEffect = dashPathEffect)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxSize().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(color = Color(0xFF1E3A32), shape = RoundedCornerShape(10.dp)) {
                                Text("🕋 Ka'bah (Makkah)", color = Color(0xFFFFDF93), fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(8.dp))
                            }
                            Surface(color = Color(0xFF1B5E20), shape = RoundedCornerShape(10.dp)) {
                                Text("📏 Jarak: ${String.format(Locale.GERMANY, "%,d", distanceKm)} km", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(8.dp))
                            }
                        }
                    }
                }
            }
        }

        // COMPASS DIAL WITH DEDICATED CENTER KAABA NEEDLE
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // COMPASS DIAL CANVAS
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(
                            modifier = Modifier
                                .widthIn(max = 270.dp)
                                .fillMaxWidth()
                                .aspectRatio(1f)
                        ) {
                            val radius = size.minDimension / 2f
                            val centerOffset = center

                            fun point(degrees: Double, fraction: Float): Offset {
                                val r = Math.toRadians(degrees)
                                return centerOffset + Offset(sin(r).toFloat(), -cos(r).toFloat()) * (radius * fraction)
                            }

                            // 1. ROTATING DIAL BACKGROUND (North, East, South, West marks)
                            rotate(-smoothHeading.toFloat(), centerOffset) {
                                drawCircle(Color(0xFF879F91).copy(alpha = 0.5f), radius * 0.95f, style = Stroke(2.dp.toPx()))

                                repeat(36) { index ->
                                    val deg = index * 10.0
                                    val isMajor = index % 3 == 0
                                    drawLine(
                                        color = if (isMajor) Color(0xFF0F4C3A) else Color(0xFF879F91).copy(alpha = 0.4f),
                                        start = point(deg, if (isMajor) 0.82f else 0.88f),
                                        end = point(deg, 0.93f),
                                        strokeWidth = (if (isMajor) 2.dp else 1.dp).toPx()
                                    )
                                }

                                val nTip = point(0.0, 0.94f)
                                val nLeft = point(-8.0, 0.83f)
                                val nRight = point(8.0, 0.83f)
                                drawPath(
                                    Path().apply {
                                        moveTo(nTip.x, nTip.y)
                                        lineTo(nLeft.x, nLeft.y)
                                        lineTo(nRight.x, nRight.y)
                                        close()
                                    },
                                    color = Color(0xFFD32F2F)
                                )
                            }

                            // 2. DEDICATED CENTER KAABA NEEDLE
                            rotate(relativeQiblaAngle.toFloat(), centerOffset) {
                                val tip = point(0.0, 0.78f)
                                val left = point(-18.0, 0.35f)
                                val right = point(18.0, 0.35f)
                                val tail = point(180.0, 0.30f)

                                drawPath(
                                    Path().apply {
                                        moveTo(tip.x, tip.y)
                                        lineTo(left.x, left.y)
                                        lineTo(tail.x, tail.y)
                                        lineTo(right.x, right.y)
                                        close()
                                    },
                                    color = needleColor
                                )

                                drawLine(
                                    color = Color(0xFF0F4C3A),
                                    start = tail,
                                    end = tip,
                                    strokeWidth = 3.dp.toPx()
                                )
                            }

                            drawCircle(needleColor, 8.dp.toPx())
                            drawCircle(Color(0xFF0F4C3A), 4.dp.toPx())
                        }

                        // Cardinal Directions Overlay
                        Column(
                            modifier = Modifier.size(250.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("U (Utara)", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFD32F2F))
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("B (Barat)", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("T (Timur)", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("S (Selatan)", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    // DYNAMIC TURN GUIDANCE TEXT
                    val guidanceText = remember(diffFromTop, isAligned, listening, heading) {
                        when {
                            !listening -> "⚠️ Sensor kompas tidak aktif. Gunakan sudut ${bearing.roundToInt()}° Barat-Laut."
                            heading == null -> "📡 Menyesuaikan sensor HP…"
                            isAligned -> "🕋 ✓ TEPAT MENGARAH KE KIBLAT!"
                            diffFromTop > 0 -> "Putar HP ke Kiri ◄ (Turn left)"
                            diffFromTop < 0 -> "Putar HP ke Kanan ► (Turn right)"
                            else -> "Putar HP sampai jarum berwarna hijau"
                        }
                    }

                    Surface(
                        color = if (isAligned) Color(0xFF1B5E20) else MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = guidanceText,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            color = if (isAligned) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }
    }

    // CALIBRATION GUIDANCE DIALOG
    if (showCalibrationDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showCalibrationDialog = false },
            title = { Text("🔄 Cara Kalibrasi Kompas HP", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Jika kompas di HP Anda terasa miring atau terbalik 180°:")
                    Text("1. Masuk ke **Pengaturan App** untuk mengubah preferensi pembalikan kompas.")
                    Text("2. Pegang HP mendatar (horisontal).")
                    Text("3. Gerakkan HP membentuk **pola angka 8 (eight)** di udara sebanyak 3 kali.")
                    Text("4. Jauhkan HP dari benda bermagnet (casing magnet, speaker, laptop, besi).")
                }
            },
            confirmButton = {
                TextButton(onClick = { showCalibrationDialog = false }) {
                    Text("Saya Mengerti", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
