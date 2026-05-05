package com.rajnishkumar.myapplication

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity

class SensorsActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private lateinit var ball: View
    private lateinit var root: FrameLayout

    private var xPos = 0f
    private var yPos = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sensors)

        ball = findViewById(R.id.ball)
        root = findViewById(R.id.sensor_root)

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    override fun onResume() {
        super.onResume()
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            // event.values[0] is X (tilt left/right)
            // event.values[1] is Y (tilt forward/backward)
            
            val xTilt = event.values[0]
            val yTilt = event.values[1]

            // Update positions
            xPos -= xTilt * 5f
            yPos += yTilt * 5f

            // Boundary checks
            val maxWidth = root.width - ball.width
            val maxHeight = root.height - ball.height

            if (xPos < 0) xPos = 0f
            if (xPos > maxWidth) xPos = maxWidth.toFloat()
            if (yPos < 0) yPos = 0f
            if (yPos > maxHeight) yPos = maxHeight.toFloat()

            // Apply movement
            ball.x = xPos
            ball.y = yPos
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}