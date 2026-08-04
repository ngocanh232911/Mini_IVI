package com.example.mini_ivi.receiver

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.mini_ivi.model.BluetoothBondState
import com.example.mini_ivi.model.BluetoothDeviceItem

class BluetoothStateReceiver(
    private val onBluetoothStateChanged: (Boolean) -> Unit,
    private val onDeviceFound: (BluetoothDeviceItem) -> Unit,
    private val onDiscoveryStarted: () -> Unit,
    private val onDiscoveryFinished: () -> Unit,
    private val onBondStateChanged:
        (
            deviceAddress: String,
            deviceName: String,
            bondState: BluetoothBondState
        ) -> Unit
) : BroadcastReceiver() {

    override fun onReceive(
        context: Context?,
        intent: Intent?
    ) {
        val safeContext = context ?: return
        val action = intent?.action ?: return

        when (action) {
            BluetoothAdapter.ACTION_STATE_CHANGED -> {
                handleBluetoothState(intent)
            }

            BluetoothDevice.ACTION_FOUND -> {
                handleDeviceFound(
                    context = safeContext,
                    intent = intent
                )
            }

            BluetoothAdapter.ACTION_DISCOVERY_STARTED -> {
                Log.d(
                    "BluetoothReceiver",
                    "Discovery started"
                )

                onDiscoveryStarted()
            }

            BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                Log.d(
                    "BluetoothReceiver",
                    "Discovery finished"
                )

                onDiscoveryFinished()
            }

            BluetoothDevice.ACTION_BOND_STATE_CHANGED -> {
                handleBondStateChanged(
                    context = safeContext,
                    intent = intent
                )
            }
        }
    }

    private fun handleBluetoothState(intent: Intent) {
        val state = intent.getIntExtra(
            BluetoothAdapter.EXTRA_STATE,
            BluetoothAdapter.ERROR
        )

        when (state) {
            BluetoothAdapter.STATE_ON -> {
                Log.d(
                    "BluetoothReceiver",
                    "Bluetooth turned ON"
                )

                onBluetoothStateChanged(true)
            }

            BluetoothAdapter.STATE_OFF -> {
                Log.d(
                    "BluetoothReceiver",
                    "Bluetooth turned OFF"
                )

                onBluetoothStateChanged(false)
            }
        }
    }

    private fun handleDeviceFound(
        context: Context,
        intent: Intent
    ) {
        val device = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(
                BluetoothDevice.EXTRA_DEVICE,
                BluetoothDevice::class.java
            )
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(
                BluetoothDevice.EXTRA_DEVICE
            )
        } ?: return

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Log.d(
                "BluetoothReceiver",
                "BLUETOOTH_CONNECT permission missing"
            )
            return
        }

        val deviceName = device.name ?: "Unknown device"
        val deviceAddress = device.address

        val bondState = when (device.bondState) {
            BluetoothDevice.BOND_BONDED -> {
                BluetoothBondState.BONDED
            }

            BluetoothDevice.BOND_BONDING -> {
                BluetoothBondState.BONDING
            }

            else -> {
                BluetoothBondState.NONE
            }
        }

        Log.d(
            "BluetoothReceiver",
            "Device found: $deviceName - $deviceAddress"
        )

        onDeviceFound(
            BluetoothDeviceItem(
                name = deviceName,
                address = deviceAddress,
                bondState = bondState
            )
        )
    }

    private fun handleBondStateChanged(
        context: Context,
        intent: Intent
    ) {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Log.d(
                "BluetoothReceiver",
                "Cannot read bond state: permission missing"
            )
            return
        }

        val device =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(
                    BluetoothDevice.EXTRA_DEVICE,
                    BluetoothDevice::class.java
                )
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(
                    BluetoothDevice.EXTRA_DEVICE
                )
            } ?: return

        val androidBondState = intent.getIntExtra(
            BluetoothDevice.EXTRA_BOND_STATE,
            BluetoothDevice.ERROR
        )

        val appBondState = when (androidBondState) {
            BluetoothDevice.BOND_BONDING -> {
                BluetoothBondState.BONDING
            }

            BluetoothDevice.BOND_BONDED -> {
                BluetoothBondState.BONDED
            }

            else -> {
                BluetoothBondState.NONE
            }
        }

        val deviceName = device.name ?: "Unknown device"
        val deviceAddress = device.address

        Log.d(
            "BluetoothReceiver",
            "Bond state: $deviceName - $appBondState"
        )

        onBondStateChanged(
            deviceAddress,
            deviceName,
            appBondState
        )
    }
}