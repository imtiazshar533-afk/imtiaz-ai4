package com.example.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.AppProfileEntity
import com.example.data.local.UdharEntry
import com.example.ui.components.NoticeCallout
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkyInfo
import com.example.ui.viewmodel.UdharSummary
import com.example.util.ExternalIntents
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.sqrt

@Composable
fun MagneticMeterPanel() {
    val context = LocalContext.current
    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    }
    val magSensor = remember { sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD) }

    var magX by remember { mutableFloatStateOf(0f) }
    var magY by remember { mutableFloatStateOf(0f) }
    var magZ by remember { mutableFloatStateOf(0f) }
    var totalUt by remember { mutableFloatStateOf(0f) }
    var baselineUt by remember { mutableFloatStateOf(0f) }
    var hasBaseline by remember { mutableStateOf(false) }
    var beepEnabled by remember { mutableStateOf(false) }
    var thresholdDelta by remember { mutableFloatStateOf(40f) }
    var toneGenerator by remember { mutableStateOf<ToneGenerator?>(null) }
    val currentBeepEnabled by rememberUpdatedState(beepEnabled)
    val currentThreshold by rememberUpdatedState(thresholdDelta)
    val currentBaseline by rememberUpdatedState(baselineUt)
    val currentHasBaseline by rememberUpdatedState(hasBaseline)
    val currentToneGen by rememberUpdatedState(toneGenerator)

    DisposableEffect(beepEnabled) {
        if (beepEnabled) {
            val tg = runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 65) }.getOrNull()
            toneGenerator = tg
            onDispose {
                toneGenerator = null
                runCatching { tg?.release() }
            }
        } else {
            onDispose { }
        }
    }

    val deltaUt = abs(totalUt - baselineUt)
    val isSpike = hasBaseline && deltaUt >= thresholdDelta

    // Register SensorManager exactly ONCE and throttle UI updates (~8 Hz) to prevent mobile hang
    DisposableEffect(magSensor) {
        var lastUiUpdateMs = 0L
        var lastBeepMs = 0L
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                val magnitude = sqrt(x * x + y * y + z * z)
                val now = System.currentTimeMillis()

                if (!currentHasBaseline) {
                    baselineUt = magnitude
                    hasBaseline = true
                }

                if (now - lastUiUpdateMs >= 125L) {
                    lastUiUpdateMs = now
                    magX = x
                    magY = y
                    magZ = z
                    totalUt = magnitude
                }

                val delta = abs(magnitude - currentBaseline)
                if (currentBeepEnabled && currentHasBaseline && delta >= currentThreshold) {
                    val intervalMs = (380L - ((delta - currentThreshold) * 2f).toLong()).coerceIn(140L, 380L)
                    if (now - lastBeepMs >= intervalMs) {
                        lastBeepMs = now
                        runCatching { currentToneGen?.startTone(ToneGenerator.TONE_PROP_BEEP, 55) }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (sensorManager != null && magSensor != null) {
            sensorManager.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (isSpike) GoldBright.copy(alpha = 0.8f) else SkyInfo.copy(alpha = 0.45f),
                RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        color = ObsidianCard
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (magSensor == null) {
                NoticeCallout(
                    text = "This device does not have a built-in magnetic field sensor (magnetometer), so live µT readings cannot be taken here.",
                    isWarning = true
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(if (isSpike) GoldContainer else SkyContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Sensors,
                                contentDescription = "Magnetic sensor",
                                tint = if (isSpike) GoldBright else SkyInfo
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "${String.format(Locale.US, "%.1f", totalUt)} µT",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isSpike) GoldBright else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isSpike) "Magnetic spike detected (+${String.format(Locale.US, "%.1f", deltaUt)} µT)"
                                else "Ambient / baseline: ${String.format(Locale.US, "%.1f", baselineUt)} µT",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isSpike) GoldBright else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { baselineUt = totalUt },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("mag_calibrate_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Zero")
                    }
                }

                // Total strength bar
                val strengthFraction = (totalUt / 250f).coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { strengthFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = if (isSpike) GoldBright else EmeraldAccent,
                    trackColor = MaterialTheme.colorScheme.surface
                )

                // X / Y / Z Axes
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AxisReadingBox("X", magX, Modifier.weight(1f))
                    AxisReadingBox("Y", magY, Modifier.weight(1f))
                    AxisReadingBox("Z", magZ, Modifier.weight(1f))
                }

                // Optional real beep on real magnetic spike
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = SkyInfo, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Beep on magnetic spike",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Triggers real tone when Δ > ${thresholdDelta.toInt()} µT",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = beepEnabled,
                        onCheckedChange = { beepEnabled = it },
                        modifier = Modifier.testTag("mag_beep_switch")
                    )
                }

                Slider(
                    value = thresholdDelta,
                    onValueChange = { thresholdDelta = it },
                    valueRange = 20f..150f,
                    modifier = Modifier.fillMaxWidth()
                )

                NoticeCallout(
                    text = "Real sensor honesty: Phone magnetometers only detect ferromagnetic objects (iron, steel, magnets) within a few cm. They CANNOT detect gold, silver, diamonds, or anything 40 feet away.",
                    isWarning = true
                )
            }
        }
    }
}

@Composable
private fun AxisReadingBox(axis: String, value: Float, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "$axis-axis", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = "${String.format(Locale.US, "%.1f", value)} µT",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun EarthquakeSensorPanel() {
    val context = LocalContext.current
    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    }
    val accelSensor = remember { sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }

    var deltaMs2 by remember { mutableFloatStateOf(0f) }
    var peakMs2 by remember { mutableFloatStateOf(0f) }

    // Throttle accelerometer UI updates (~7 Hz) so motion never stalls UI frames
    DisposableEffect(accelSensor) {
        var lastUiUpdateMs = 0L
        var localPeak = 0f
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                val mag = sqrt(x * x + y * y + z * z)
                val tremor = abs(mag - SensorManager.GRAVITY_EARTH)
                if (tremor > localPeak) {
                    localPeak = tremor
                }
                val now = System.currentTimeMillis()
                if (now - lastUiUpdateMs >= 150L) {
                    lastUiUpdateMs = now
                    deltaMs2 = tremor
                    if (localPeak > peakMs2) {
                        peakMs2 = localPeak
                    }
                    localPeak = 0f
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (sensorManager != null && accelSensor != null) {
            sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    val isShaking = deltaMs2 >= 2.2f

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (isShaking) CoralAlert.copy(alpha = 0.8f) else ObsidianBorder,
                RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        color = ObsidianCard
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (accelSensor == null) {
                NoticeCallout(
                    text = "Accelerometer sensor is unavailable on this device.",
                    isWarning = true
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(if (isShaking) CoralContainer else EmeraldContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Vibration,
                                contentDescription = "Shake monitor",
                                tint = if (isShaking) CoralAlert else EmeraldAccent
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isShaking) "Strong Motion Detected" else "Steady / Calm",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (isShaking) CoralAlert else EmeraldAccent
                            )
                            Text(
                                text = "Live Δ: ${String.format(Locale.US, "%.2f", deltaMs2)} m/s² • Peak: ${String.format(Locale.US, "%.2f", peakMs2)} m/s²",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { peakMs2 = 0f },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("quake_reset_peak_button")
                    ) {
                        Text("Reset")
                    }
                }

                LinearProgressIndicator(
                    progress = { (deltaMs2 / 12f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = if (isShaking) CoralAlert else EmeraldAccent,
                    trackColor = MaterialTheme.colorScheme.surface
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Earthquake Safety: Drop • Cover • Hold On",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = GoldBright
                )
                Text(
                    text = "1. Drop to hands and knees away from glass and shelves.\n2. Cover head & neck under a sturdy table.\n3. Hold on until shaking stops; do not use elevators.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = { ExternalIntents.dialNumber(context, "1122") },
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoralContainer,
                    contentColor = CoralAlert
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("quake_dial_1122")
            ) {
                Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Emergency Rescue 1122")
            }

            NoticeCallout(
                text = "Note: This reads only local phone motion/vibration. It is NOT a regional early-warning seismic alert network; enable Android Earthquake Alerts in system settings for official alerts.",
                isWarning = false
            )
        }
    }
}

@Composable
fun UdharSummaryHeader(
    summary: UdharSummary,
    onAddClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, GoldBright.copy(alpha = 0.45f), RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        color = ObsidianCard
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(GoldContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = GoldBright)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Udhar Book (Local Khata)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${summary.pendingCount} pending customer${if (summary.pendingCount == 1) "" else "s"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Button(
                    onClick = onAddClick,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("udhar_add_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                UdharMetricBox(
                    label = "Pending Udhar",
                    value = "PKR ${String.format(Locale.US, "%.0f", summary.totalPending)}",
                    valueColor = CoralAlert,
                    modifier = Modifier.weight(1f)
                )
                UdharMetricBox(
                    label = "Collected / Paid",
                    value = "PKR ${String.format(Locale.US, "%.0f", summary.totalSettled)}",
                    valueColor = EmeraldAccent,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun UdharEmptyCard() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        color = ObsidianCard
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(34.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "No Udhar entries saved yet",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Tap Add to record customer credit in PKR offline.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun UdharEntryCard(
    entry: UdharEntry,
    dateFormat: SimpleDateFormat,
    onToggleSettled: (UdharEntry) -> Unit,
    onDeleteEntry: (Long) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (entry.isSettled) EmeraldAccent.copy(alpha = 0.35f) else ObsidianBorder,
                RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        color = ObsidianCard
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.customerName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "PKR ${String.format(Locale.US, "%.0f", entry.amountPkr)} • ${if (entry.isSettled) "Paid" else "Pending"}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (entry.isSettled) EmeraldAccent else CoralAlert
                )
                val meta = remember(entry.phone, entry.timestamp, entry.note) {
                    buildString {
                        if (entry.phone.isNotBlank()) append("${entry.phone} • ")
                        append(dateFormat.format(Date(entry.timestamp)))
                        if (entry.note.isNotBlank()) append("\n${entry.note}")
                    }
                }
                Text(
                    text = meta,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = { onToggleSettled(entry) },
                modifier = Modifier.testTag("udhar_toggle_${entry.id}")
            ) {
                Icon(
                    imageVector = if (entry.isSettled) Icons.Rounded.Undo else Icons.Rounded.CheckCircle,
                    contentDescription = if (entry.isSettled) "Mark unpaid" else "Mark paid",
                    tint = EmeraldAccent
                )
            }
            IconButton(
                onClick = { onDeleteEntry(entry.id) },
                modifier = Modifier.testTag("udhar_delete_${entry.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = "Delete entry",
                    tint = CoralAlert
                )
            }
        }
    }
}

@Composable
fun AddUdharDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Double, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    val parsedAmount = amount.toDoubleOrNull() ?: 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = { Text("Add Udhar Entry") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Customer Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("udhar_name_input")
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount (PKR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("udhar_amount_input")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone (optional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Item / Note (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, phone, parsedAmount, note) },
                enabled = name.isNotBlank() && parsedAmount > 0.0,
                modifier = Modifier.testTag("udhar_save_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun UdharMetricBox(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(12.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = valueColor
        )
    }
}

@Composable
fun OwnerLockPanel(
    profile: AppProfileEntity,
    onSavePin: (String) -> Unit,
    onClearPin: () -> Unit,
    onSetOwnerMode: (Boolean) -> Unit
) {
    val hasPin = profile.ownerPin.isNotEmpty()
    var newPin by remember { mutableStateOf("") }
    var verifyPin by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (hasPin) GoldBright.copy(alpha = 0.65f) else ObsidianBorder,
                RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        color = ObsidianCard
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (hasPin) GoldContainer else EmeraldContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (hasPin) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                        contentDescription = "Owner lock status",
                        tint = if (hasPin) GoldBright else EmeraldAccent
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (hasPin) "Owner PIN Active" else "Owner PIN Not Set",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (hasPin) GoldBright else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Owner: Imtiaz Shar • imtiazshar533@gmail.com",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!hasPin) {
                Text(
                    text = "Set a 4 to 6 digit local PIN to protect switching back into Owner FREE Mode from Guest Mode.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { if (it.length <= 6 && it.all { ch -> ch.isDigit() }) newPin = it },
                    label = { Text("New 4–6 Digit Owner PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldBright,
                        unfocusedBorderColor = ObsidianBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("owner_new_pin_input")
                )
                Button(
                    onClick = {
                        onSavePin(newPin)
                        newPin = ""
                        statusMessage = "Owner PIN saved locally on this device."
                        isError = false
                    },
                    enabled = newPin.length in 4..6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("owner_save_pin_button")
                ) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Activate Owner Special Lock")
                }
            } else {
                OutlinedTextField(
                    value = verifyPin,
                    onValueChange = { if (it.length <= 6 && it.all { ch -> ch.isDigit() }) verifyPin = it },
                    label = { Text("Enter Owner PIN to Verify / Unlock") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldBright,
                        unfocusedBorderColor = ObsidianBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("owner_verify_pin_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            if (verifyPin == profile.ownerPin) {
                                onSetOwnerMode(true)
                                statusMessage = "Verified! Owner Imtiaz Shar FREE Mode unlocked."
                                isError = false
                                verifyPin = ""
                            } else {
                                statusMessage = "Incorrect PIN. Try again."
                                isError = true
                            }
                        },
                        enabled = verifyPin.length in 4..6,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("owner_unlock_button")
                    ) {
                        Text("Unlock Owner")
                    }
                    OutlinedButton(
                        onClick = {
                            if (verifyPin == profile.ownerPin) {
                                onClearPin()
                                statusMessage = "Owner PIN removed."
                                isError = false
                                verifyPin = ""
                            } else {
                                statusMessage = "Enter current PIN first to remove lock."
                                isError = true
                            }
                        },
                        enabled = verifyPin.length in 4..6,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("owner_remove_pin_button")
                    ) {
                        Text("Remove PIN")
                    }
                }
            }

            statusMessage?.let { msg ->
                NoticeCallout(text = msg, isWarning = isError)
            }

            NoticeCallout(
                text = "Device-local lock: This PIN protects Owner Mode inside this phone's Room database. Cloud-enforced owner verification requires Firebase Google Sign-In.",
                isWarning = false
            )
        }
    }
}
