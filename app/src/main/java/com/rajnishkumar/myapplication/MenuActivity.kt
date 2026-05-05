package com.rajnishkumar.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MenuActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        findViewById<Button>(R.id.btnWifi).setOnClickListener {
            startActivity(Intent(this, WifiActivity::class.java))
        }

        findViewById<Button>(R.id.btnBluetooth).setOnClickListener {
            startActivity(Intent(this, BlueToothActivity::class.java))
        }

        findViewById<Button>(R.id.btnAnimations).setOnClickListener {
            startActivity(Intent(this, Animations::class.java))
        }

        findViewById<Button>(R.id.btnApi).setOnClickListener {
            startActivity(Intent(this, ApiCalls::class.java))
        }

        findViewById<Button>(R.id.btnLogin).setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }

        findViewById<Button>(R.id.btnWebView).setOnClickListener {
            startActivity(Intent(this, WebViewActivity::class.java))
        }

        findViewById<Button>(R.id.btnFirebase).setOnClickListener {
            startActivity(Intent(this, FirebaseCrudActivity::class.java))
        }

        findViewById<Button>(R.id.btnSensors).setOnClickListener {
            startActivity(Intent(this, SensorsActivity::class.java))
        }

        findViewById<Button>(R.id.btnRocket).setOnClickListener {
            startActivity(Intent(this, RocketCanvasActivity::class.java))
        }
    }
}