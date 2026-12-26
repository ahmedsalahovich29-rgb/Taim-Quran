package com.example.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.util.QiblaCalculator
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SectionCard
import com.example.ui.components.ShareHelper
import com.example.ui.theme.CalmGold
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldCyan
import com.example.ui.theme.ErrorCrimson
import com.example.ui.viewmodel.MainViewModel
import kotlin.math.abs

@Composable
fun QiblaScreen(
    vm: MainViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val isAr = prefs.language == "ar"

    val qiblaBearing = remember(prefs.latitude, prefs.longitude) {
        QiblaCalculator.calculateBearing(prefs.latitude, prefs.longitude)
    }
    val distanceKm = remember(prefs.latitude, prefs.longitude) {
        QiblaCalculator.distanceToKaabaKm(prefs.latitude, prefs.longitude)
    }

    var deviceAzimuth by remember { mutableFloatStateOf(0f) }
    var sensorAvailable by remember { mutableStateOf(true) }
    var lowAccuracy by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val dm = context.getSystemService(DisplayManager::class.java)
        val rotSensor = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (rotSensor == null && (accelSensor == null || magSensor == null)) {
            sensorAvailable = false
            return@DisposableEffect onDispose { }
        }

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGravity = false
        var hasMag = false

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val rotMatrix = FloatArray(9)
                val outMatrix = FloatArray(9)
                val ok = when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                        true
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasGravity = true
                        hasMag && SensorManager.getRotationMatrix(rotMatrix, null, gravity, geomagnetic)
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasMag = true
                        hasGravity && SensorManager.getRotationMatrix(rotMatrix, null, gravity, geomagnetic)
                    }
                    else -> false
                }
                if (ok) {
                    val rotation = dm?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
                    when (rotation) {
                        Surface.ROTATION_90 -> SensorManager.remapCoordinateSystem(rotMatrix, SensorManager.AXIS_Y, SensorManager.AXIS_MINUS_X, outMatrix)
                        Surface.ROTATION_180 -> SensorManager.remapCoordinateSystem(rotMatrix, SensorManager.AXIS_MINUS_X, SensorManager.AXIS_MINUS_Y, outMatrix)
                        Surface.ROTATION_270 -> SensorManager.remapCoordinateSystem(rotMatrix, SensorManager.AXIS_MINUS_Y, SensorManager.AXIS_X, outMatrix)
                        else -> System.arraycopy(rotMatrix, 0, outMatrix, 0, 9)
                    }
                    val orient = FloatArray(3)
                    SensorManager.getOrientation(outMatrix, orient)
                    val deg = ((Math.toDegrees(orient[0].toDouble()) + 360.0) % 360.0).toFloat()
                    deviceAzimuth = deg
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                lowAccuracy = accuracy == SensorManager.SENSOR_STATUS_UNRELIABLE ||
                    accuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW
            }
        }

        if (rotSensor != null) {
            sm.registerListener(listener, rotSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            sm.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
            sm.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose { sm.unregisterListener(listener) }
    }

    val needleAngle by animateFloatAsState(
        targetValue = (qiblaBearing.toFloat() - deviceAzimuth + 360f) % 360f,
        label = "qibla_angle"
    )
    val aligned = abs(needleAngle) < 8f || abs(needleAngle - 360f) < 8f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopBar(
            title = if (isAr) "اتجاه القبلة" else "Qibla Compass",
            subtitle = if (isAr) prefs.selectedCityNameAr else prefs.selectedCityNameEn,
            onBack = onBack
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!sensorAvailable) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, null, tint = ErrorCrimson)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "هذا الجهاز لا يحتوي على مستشعر بوصلة مغناطيسية. زاوية القبلة المحسوبة جغرافيًا هي ${qiblaBearing.toInt()}° (${QiblaCalculator.cardinalDirectionAr(qiblaBearing)}) من الشمال الحقيقي، ويمكنك عرض الخط على الخريطة أدناه.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            } else if (lowAccuracy) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, null, tint = CalmGold)
                            Spacer(Modifier.width(8.dp))
                            Text("تنبيه: قد يوجد تداخل مغناطيسي. يرجى تحريك الهاتف على شكل رقم (8) لمعايرة البوصلة.")
                        }
                    }
                }
            }

            item {
                SectionCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (aligned && sensorAvailable) "أنت متجه نحو القبلة ✓" else "زاوية القبلة: ${qiblaBearing.toInt()}° (${QiblaCalculator.cardinalDirectionAr(qiblaBearing)})",
                            style = MaterialTheme.typography.titleLarge,
                            color = if (aligned && sensorAvailable) EmeraldCyan else CalmGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "المسافة إلى الكعبة المشرفة: ${"%,.0f".format(distanceKm)} كم",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(18.dp))

                        Canvas(modifier = Modifier.size(250.dp)) {
                            val r = size.minDimension / 2f - 12f
                            val center = Offset(size.width / 2f, size.height / 2f)

                            // Outer ring
                            drawCircle(color = DeepNavy.copy(alpha = 0.08f), radius = r, center = center)
                            drawCircle(color = CalmGold.copy(alpha = 0.65f), radius = r, center = center, style = Stroke(width = 6f))
                            drawCircle(color = EmeraldCyan.copy(alpha = 0.35f), radius = r * 0.78f, center = center, style = Stroke(width = 3f))

                            // Tick marks rotating with North
                            rotate(degrees = -deviceAzimuth, pivot = center) {
                                for (i in 0 until 36) {
                                    rotate(degrees = i * 10f, pivot = center) {
                                        val isCardinal = i % 9 == 0
                                        drawLine(
                                            color = if (i == 0) ErrorCrimson else CalmGold.copy(alpha = if (isCardinal) 0.9f else 0.35f),
                                            start = Offset(center.x, center.y - r + 4f),
                                            end = Offset(center.x, center.y - r + (if (isCardinal) 26f else 14f)),
                                            strokeWidth = if (isCardinal) 5f else 2f
                                        )
                                    }
                                }
                            }

                            // Qibla pointer arrow
                            rotate(degrees = if (sensorAvailable) needleAngle else qiblaBearing.toFloat(), pivot = center) {
                                val arrow = Path().apply {
                                    moveTo(center.x, center.y - r * 0.85f)
                                    lineTo(center.x - 22f, center.y + 12f)
                                    lineTo(center.x, center.y - 10f)
                                    lineTo(center.x + 22f, center.y + 12f)
                                    close()
                                }
                                drawPath(arrow, color = if (aligned && sensorAvailable) EmeraldCyan else CalmGold)
                            }

                            // Center hub
                            drawCircle(color = DeepNavy, radius = 14f, center = center)
                            drawCircle(color = CalmGold, radius = 7f, center = center)
                        }

                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = { ShareHelper.openQiblaOnMap(context, prefs.latitude, prefs.longitude) },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Map, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isAr) "عرض اتجاه القبلة على الخريطة" else "View Qibla on Map")
                        }
                    }
                }
            }

            item {
                SectionCard {
                    Text(if (isAr) "إرشادات معايرة البوصلة" else "Calibration Guide", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "• ضع الهاتف بشكل مسطح أفقيًا بعيدًا عن المعادن والأجهزة المغناطيسية.\n• حرّك الهاتف على شكل رقم (8) في الهواء عدة مرات عند ملاحظة اهتزاز الإبرة.\n• تعتمد دقة البوصلة على جودة مستشعرات الهاتف.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
