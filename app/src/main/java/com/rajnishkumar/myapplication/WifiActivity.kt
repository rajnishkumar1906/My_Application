package com.rajnishkumar.myapplication

import android.Manifest
import android.content.*
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.wifi.WifiManager
import android.os.Bundle
import android.widget.*
import androidx.annotation.RequiresPermission
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class WifiActivity : AppCompatActivity() {

    private lateinit var wifiManager: WifiManager
    private lateinit var listView: ListView
    private lateinit var adapter: ArrayAdapter<String>

    private val wifiList = ArrayList<String>()
    private val REQUEST_CODE = 200

    private var isReceiverRegistered = false

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val success = intent?.getBooleanExtra(
                WifiManager.EXTRA_RESULTS_UPDATED, false
            ) ?: false

            if (success) {
                showResults()
            } else {
                // Scan results might still be available even if 'success' is false
                showResults()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_wifi)

        wifiManager = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager

        val btnCheck = findViewById<Button>(R.id.btnCheck)
        val btnScan = findViewById<Button>(R.id.btnScan)
        val btnBluetooth = findViewById<Button>(R.id.btnBluetooth)
        listView = findViewById(R.id.listView)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, wifiList)
        listView.adapter = adapter

        btnCheck.setOnClickListener {
            if (wifiManager.isWifiEnabled) {
                toast("WiFi is ON")
            } else {
                toast("WiFi is OFF")
            }
        }

        btnBluetooth.setOnClickListener {
            startActivity(Intent(this, BlueToothActivity::class.java))
        }

        btnScan.setOnClickListener {
            checkPermissionAndScan()
        }
    }

    private fun checkPermissionAndScan() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), REQUEST_CODE)
            return
        }

        val locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            toast("Turn ON Location/GPS to scan")
            startActivity(Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS))
            return
        }

        startScan()
    }

    private fun startScan() {
        if (!wifiManager.isWifiEnabled) {
            toast("Turn ON WiFi first")
            return
        }

        // It's better to register the receiver right before scanning or in onStart
        if (!isReceiverRegistered) {
            registerReceiver(receiver, IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION))
            isReceiverRegistered = true
        }

        val success = wifiManager.startScan()
        if (!success) {
            toast("Scan throttled or failed. Try again in a minute.")
        } else {
            toast("Scanning...")
        }
    }

    private fun showResults() {
        // Double check permission to satisfy Lint
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
            != PackageManager.PERMISSION_GRANTED) return

        val results = wifiManager.scanResults
        wifiList.clear()

        if (results.isEmpty()) {
            wifiList.add("No networks found (Ensure GPS is ON)")
        } else {
            for (r in results) {
                val name = r.SSID.ifEmpty { "[Hidden Network]" }
                wifiList.add("$name\nSignal: ${r.level} dBm")
            }
        }
        adapter.notifyDataSetChanged()
    }

    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            checkPermissionAndScan()
        } else {
            toast("Location permission is required to scan WiFi")
        }
    }

    override fun onStop() {
        super.onStop()
        if (isReceiverRegistered) {
            unregisterReceiver(receiver)
            isReceiverRegistered = false
        }
    }
}