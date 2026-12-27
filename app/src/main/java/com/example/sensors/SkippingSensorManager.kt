package com.example.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.abs
import kotlin.math.sqrt

class SkippingSensorManager(
    context: Context,
    private val onJumpDetected: () -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    private var lastAccelMag = 9.81
    private var gyroMagnitude = 0.0
    private var lastJumpMs = 0L

    val hasMotionSensors: Boolean
        get() = accelerometer != null

    fun start() {
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
        gyroscope?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        when (event.sensor.type) {
            Sensor.TYPE_GYROSCOPE -> {
                val gx = event.values[0]
                val gy = event.values[1]
                val gz = event.values[2]
                gyroMagnitude = sqrt((gx * gx + gy * gy + gz * gz).toDouble())
            }
            Sensor.TYPE_ACCELEROMETER -> {
                val ax = event.values[0]
                val ay = event.values[1]
                val az = event.values[2]
                val mag = sqrt((ax * ax + ay * ay + az * az).toDouble())
                val spike = abs(mag - lastAccelMag)
                lastAccelMag = mag
                val now = System.currentTimeMillis()
                // Detect vertical rope jump peak with gyro corroboration when available
                val threshold = if (gyroscope != null && gyroMagnitude > 0.6) 6.2 else 7.8
                if (mag > 14.5 && spike > threshold && now - lastJumpMs > 240L) {
                    lastJumpMs = now
                    onJumpDetected()
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
