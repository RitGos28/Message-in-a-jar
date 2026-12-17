package com.ritwikg.messageinajar.ui.memory

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.ritwikg.messageinajar.data.Entry
import com.ritwikg.messageinajar.ui.home.EntryRow
import kotlin.math.sqrt

/** Shake or tap for a random note. [entries] must be from an open jar. */
@Composable
fun MemoryButton(entries: List<Entry>) {
    if (entries.isEmpty()) return
    var shown by rememberSaveable { mutableStateOf<Long?>(null) }
    val notes by rememberUpdatedState(entries)
    fun pick() {
        // Never the same note twice running, unless there is only one.
        shown = (notes.filter { it.id != shown }.ifEmpty { notes }).random().id
    }

    val context = LocalContext.current
    LifecycleResumeEffect(Unit) {
        val sensors = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accelerometer = sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val detector = ShakeDetector()
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val (x, y, z) = event.values
                val force = sqrt(x * x + y * y + z * z) / SensorManager.GRAVITY_EARTH
                if (detector.reading(force, SystemClock.elapsedRealtime())) pick()
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        accelerometer?.let { sensors.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        onPauseOrDispose { sensors.unregisterListener(listener) }
    }

    TextButton(onClick = ::pick) { Text("Shake for a memory") }

    entries.firstOrNull { it.id == shown }?.let { entry ->
        AlertDialog(
            onDismissRequest = { shown = null },
            confirmButton = { TextButton(onClick = { shown = null }) { Text("OK") } },
            text = { EntryRow(entry) },
        )
    }
}
