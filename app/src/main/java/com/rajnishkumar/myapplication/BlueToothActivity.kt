package com.rajnishkumar.myapplication

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.*
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class BlueToothActivity : AppCompatActivity() {

    private lateinit var bluetoothAdapter: BluetoothAdapter

    private lateinit var checkBt: Button
    private lateinit var onBtn: Button
    private lateinit var offBtn: Button
    private lateinit var getPairedBtn: Button
    private lateinit var scanDevicesBtn: Button
    private lateinit var pairedDevicesListView: ListView
    private lateinit var availableDevicesListView: ListView

    private val pairedList = ArrayList<String>()
    private val availableList = ArrayList<String>()

    private lateinit var pairedAdapter: ArrayAdapter<String>
    private lateinit var availableAdapter: ArrayAdapter<String>

    private val REQUEST_ENABLE_BT = 1
    private val REQUEST_CODE_BT = 100

    private var isReceiverRegistered = false

    // Updated permissions for better compatibility
    private val BT_PERMISSIONS = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        arrayOf(
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
    } else {
        arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    }

    private val receiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                BluetoothDevice.ACTION_FOUND -> {
                    val device: BluetoothDevice? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                    }

                    val name = device?.name ?: "Unknown Device"
                    val address = device?.address ?: "No Address"
                    val info = "$name\n$address"

                    if (!availableList.contains(info)) {
                        availableList.add(info)
                        availableAdapter.notifyDataSetChanged()
                    }
                }
                BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                    toast("Scan Finished")
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_blue_tooth)

        val manager = getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        bluetoothAdapter = manager.adapter

        checkBt = findViewById(R.id.checkBt)
        onBtn = findViewById(R.id.onBtn)
        offBtn = findViewById(R.id.offBtn)
        getPairedBtn = findViewById(R.id.getPairedBtn)
        scanDevicesBtn = findViewById(R.id.scanDevicesBtn)
        pairedDevicesListView = findViewById(R.id.pairedDevicesList)
        availableDevicesListView = findViewById(R.id.availableDevicesList)

        pairedAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, pairedList)
        pairedDevicesListView.adapter = pairedAdapter

        availableAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, availableList)
        availableDevicesListView.adapter = availableAdapter

        checkBt.setOnClickListener {
            if (bluetoothAdapter == null) toast("Bluetooth NOT supported")
            else toast("Bluetooth is ${if (bluetoothAdapter.isEnabled) "ON" else "OFF"}")
        }

        onBtn.setOnClickListener { enableBluetooth() }
        offBtn.setOnClickListener { disableBluetooth() }
        getPairedBtn.setOnClickListener { showPairedDevices() }
        scanDevicesBtn.setOnClickListener { checkPermissionsAndDiscover() }
    }

    private fun checkPermissionsAndDiscover() {
        val missing = BT_PERMISSIONS.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missing.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, missing.toTypedArray(), REQUEST_CODE_BT)
            return
        }

        // Check if Bluetooth is actually ON
        if (!bluetoothAdapter.isEnabled) {
            toast("Turn ON Bluetooth first")
            enableBluetooth()
            return
        }

        // Location check
        val locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val isLocationOn = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) || 
                           locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)

        if (!isLocationOn) {
            toast("Turn ON Location/GPS to scan")
            startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
            return
        }

        discoverDevices()
    }

    private fun enableBluetooth() {
        if (!bluetoothAdapter.isEnabled) {
            val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            startActivityForResult(enableBtIntent, REQUEST_ENABLE_BT)
        } else {
            toast("Bluetooth is already ON")
        }
    }

    @SuppressLint("MissingPermission")
    private fun disableBluetooth() {
        if (!bluetoothAdapter.isEnabled) {
            toast("Already OFF")
            return
        }
        // Discovery must be cancelled before turning off
        if (bluetoothAdapter.isDiscovering) bluetoothAdapter.cancelDiscovery()
        
        toast("Please turn off Bluetooth from settings")
        startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
    }

    @SuppressLint("MissingPermission")
    private fun showPairedDevices() {
        if (!bluetoothAdapter.isEnabled) {
            toast("Turn ON Bluetooth")
            return
        }

        pairedList.clear()
        val devices = bluetoothAdapter.bondedDevices
        if (devices.isEmpty()) {
            pairedList.add("No paired devices found")
        } else {
            for (d in devices) {
                pairedList.add("${d.name}\n${d.address}")
            }
        }
        pairedAdapter.notifyDataSetChanged()
    }

    @SuppressLint("MissingPermission")
    private fun discoverDevices() {
        if (bluetoothAdapter.isDiscovering) {
            bluetoothAdapter.cancelDiscovery()
        }

        availableList.clear()
        availableAdapter.notifyDataSetChanged()

        if (!isReceiverRegistered) {
            val filter = IntentFilter().apply {
                addAction(BluetoothDevice.ACTION_FOUND)
                addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
            }
            registerReceiver(receiver, filter)
            isReceiverRegistered = true
        }

        val started = bluetoothAdapter.startDiscovery()
        if (started) {
            toast("Scanning for devices...")
        } else {
            toast("Failed to start scan. Try again.")
        }
    }

    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_BT && grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
            checkPermissionsAndDiscover()
        } else {
            toast("Permissions required for scanning")
        }
    }

    override fun onStop() {
        super.onStop()
        // Good practice to unregister in onStop to save battery
        if (isReceiverRegistered) {
            try {
                unregisterReceiver(receiver)
            } catch (e: Exception) { }
            isReceiverRegistered = false
        }
    }

    @SuppressLint("MissingPermission")
    override fun onDestroy() {
        super.onDestroy()
        if (bluetoothAdapter.isDiscovering) {
            bluetoothAdapter.cancelDiscovery()
        }
    }
}