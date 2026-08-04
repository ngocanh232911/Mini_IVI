package com.example.mini_ivi.ui

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.core.content.ContextCompat
import com.example.mini_ivi.model.BluetoothBondState
import com.example.mini_ivi.model.BluetoothDeviceItem
import com.example.mini_ivi.receiver.BluetoothStateReceiver
import com.example.mini_ivi.service.BluetoothService
import com.example.mini_ivi.ui.screen.BluetoothScreen
import com.example.mini_ivi.viewmodel.BluetoothViewModel

class BluetoothActivity : ComponentActivity() {

    private val tag = "BluetoothLifecycle"
    private var isReceiverRegistered = false

    private val bluetoothViewModel: BluetoothViewModel by viewModels()

    private val bluetoothStateReceiver by lazy {
        BluetoothStateReceiver(
            onBluetoothStateChanged = { isEnabled ->
                bluetoothViewModel.updateBluetoothState(isEnabled)
            },
            onDeviceFound = { device ->
                bluetoothViewModel.addDiscoveredDevice(device)
            },
            onDiscoveryStarted = {
                bluetoothViewModel.startScanning()
            },
            onDiscoveryFinished = {
                bluetoothViewModel.finishScanning()
            },
            onBondStateChanged = { deviceAddress, deviceName, bondState ->
                when (bondState) {
                    BluetoothBondState.BONDING -> {
                        bluetoothViewModel.pairingStarted(
                            deviceAddress
                        )
                    }

                    BluetoothBondState.BONDED -> {
                        bluetoothViewModel.pairingSucceeded(
                            deviceAddress = deviceAddress,
                            deviceName = deviceName
                        )
                    }

                    BluetoothBondState.NONE -> {
                        bluetoothViewModel.pairingFailed(
                            deviceAddress = deviceAddress,
                            deviceName = deviceName
                        )
                    }
                }
            }
        )
    }

    private val bluetoothPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissionResults ->

            val allGranted = permissionResults.values.all { granted ->
                granted
            }

            if (allGranted) {
                Log.d(
                    "MiniIVI_Bluetooth",
                    "Bluetooth permissions granted"
                )

                startBluetoothDiscovery()
            } else {
                Log.d(
                    "MiniIVI_Bluetooth",
                    "Bluetooth permissions denied"
                )

                bluetoothViewModel.showMessage(
                    "Bluetooth permission was denied"
                )
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d(tag, "onCreate")

        setContent {
            MaterialTheme {
                BluetoothScreen(
                    viewModel = bluetoothViewModel,
                    onStartService = {
                        startBluetoothService()
                    },
                    onStopService = {
                        stopBluetoothService()
                    },
                    onScanClick = {
                        requestScanBluetoothDevices()
                    },
                    onDeviceClick = { device ->
                        pairBluetoothDevice(device)
                    }
                )
            }
        }
    }

    private fun registerBluetoothReceiver() {
        if (isReceiverRegistered) {
            return
        }

        val filter = IntentFilter().apply {
            addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
            addAction(BluetoothDevice.ACTION_FOUND)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_STARTED)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
            addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED)
        }

        ContextCompat.registerReceiver(
            this,
            bluetoothStateReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        isReceiverRegistered = true

        Log.d(
            "BluetoothReceiver",
            "Receiver registered"
        )
    }

    private fun unregisterBluetoothReceiver() {
        if (!isReceiverRegistered) {
            return
        }

        unregisterReceiver(bluetoothStateReceiver)
        isReceiverRegistered = false

        Log.d(
            "BluetoothReceiver",
            "Receiver unregistered"
        )
    }

    private fun startBluetoothService() {
        val serviceIntent = Intent(
            this,
            BluetoothService::class.java
        )

        startService(serviceIntent)

        Log.d(
            "MiniIVI_Bluetooth",
            "startService() requested"
        )
    }

    private fun stopBluetoothService() {
        val serviceIntent = Intent(
            this,
            BluetoothService::class.java
        )

        stopService(serviceIntent)

        Log.d(
            "MiniIVI_Bluetooth",
            "stopService() requested"
        )
    }

    private fun hasBluetoothPermissions(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val scanPermission = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.BLUETOOTH_SCAN
            )

            val connectPermission = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.BLUETOOTH_CONNECT
            )

            scanPermission == PackageManager.PERMISSION_GRANTED &&
                connectPermission == PackageManager.PERMISSION_GRANTED
        } else {
            val locationPermission = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            )

            locationPermission == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requiredBluetoothPermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT
            )
        } else {
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }
    }

    private fun requestScanBluetoothDevices() {
        if (hasBluetoothPermissions()) {
            startBluetoothDiscovery()
        } else {
            bluetoothPermissionLauncher.launch(
                requiredBluetoothPermissions()
            )
        }
    }

    private fun getBluetoothAdapter(): BluetoothAdapter? {
        val bluetoothManager = getSystemService(
            BluetoothManager::class.java
        )

        return bluetoothManager?.adapter
    }

    private fun startBluetoothDiscovery() {
        if (!hasBluetoothPermissions()) {
            bluetoothViewModel.showMessage(
                "Bluetooth permission is required"
            )
            return
        }

        val bluetoothAdapter = getBluetoothAdapter()

        if (bluetoothAdapter == null) {
            bluetoothViewModel.showMessage(
                "This device does not support Bluetooth"
            )
            return
        }

        if (!bluetoothAdapter.isEnabled) {
            bluetoothViewModel.showMessage(
                "Please turn on Bluetooth before scanning"
            )
            return
        }

        if (bluetoothAdapter.isDiscovering) {
            bluetoothAdapter.cancelDiscovery()
        }

        val discoveryStarted = bluetoothAdapter.startDiscovery()

        if (discoveryStarted) {
            bluetoothViewModel.startScanning()

            Log.d(
                "MiniIVI_Bluetooth",
                "startDiscovery() returned true"
            )
        } else {
            bluetoothViewModel.showMessage(
                "Unable to start Bluetooth scan"
            )

            Log.d(
                "MiniIVI_Bluetooth",
                "startDiscovery() returned false"
            )
        }
    }

    private fun cancelBluetoothDiscovery() {
        if (!hasBluetoothPermissions()) {
            return
        }

        val bluetoothAdapter = getBluetoothAdapter()

        if (bluetoothAdapter?.isDiscovering == true) {
            bluetoothAdapter.cancelDiscovery()

            Log.d(
                "MiniIVI_Bluetooth",
                "Bluetooth discovery cancelled"
            )
        }
    }

    private fun pairBluetoothDevice(
        deviceItem: BluetoothDeviceItem
    ) {
        if (!hasBluetoothPermissions()) {
            bluetoothViewModel.showMessage(
                "Bluetooth permission is required"
            )
            return
        }

        val bluetoothAdapter = getBluetoothAdapter()

        if (bluetoothAdapter == null) {
            bluetoothViewModel.showMessage(
                "Bluetooth is not supported"
            )
            return
        }

        if (!bluetoothAdapter.isEnabled) {
            bluetoothViewModel.showMessage(
                "Please turn on Bluetooth"
            )
            return
        }

        if (bluetoothAdapter.isDiscovering) {
            bluetoothAdapter.cancelDiscovery()
        }

        try {
            val remoteDevice =
                bluetoothAdapter.getRemoteDevice(
                    deviceItem.address
                )

            bluetoothViewModel.selectDevice(deviceItem)

            when (remoteDevice.bondState) {
                BluetoothDevice.BOND_BONDED -> {
                    bluetoothViewModel.pairingSucceeded(
                        deviceAddress = deviceItem.address,
                        deviceName = deviceItem.name
                    )
                }

                BluetoothDevice.BOND_BONDING -> {
                    bluetoothViewModel.pairingStarted(
                        deviceItem.address
                    )
                }

                else -> {
                    val started = remoteDevice.createBond()

                    if (started) {
                        bluetoothViewModel.pairingStarted(
                            deviceItem.address
                        )
                    } else {
                        bluetoothViewModel.showMessage(
                            "Unable to start pairing"
                        )
                    }

                    Log.d(
                        "MiniIVI_Bluetooth",
                        "createBond() returned $started"
                    )
                }
            }
        } catch (exception: IllegalArgumentException) {
            bluetoothViewModel.showMessage(
                "Invalid Bluetooth address"
            )

            Log.e(
                "MiniIVI_Bluetooth",
                "Invalid device address",
                exception
            )
        } catch (exception: SecurityException) {
            bluetoothViewModel.showMessage(
                "Bluetooth permission error"
            )

            Log.e(
                "MiniIVI_Bluetooth",
                "Pairing permission error",
                exception
            )
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(tag, "onStart")
        registerBluetoothReceiver()
    }

    override fun onResume() {
        super.onResume()
        Log.d(tag, "onResume")
    }

    override fun onPause() {
        Log.d(tag, "onPause")
        super.onPause()
    }

    override fun onStop() {
        Log.d(tag, "onStop")
        cancelBluetoothDiscovery()
        unregisterBluetoothReceiver()
        super.onStop()
    }

    override fun onDestroy() {
        Log.d(tag, "onDestroy")
        super.onDestroy()
    }
}