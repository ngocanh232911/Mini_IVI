package com.example.mini_ivi.model

data class BluetoothUiState(
    val isBluetoothEnabled: Boolean = false,
    val connectedDeviceName: String? = null,
    val selectedDeviceAddress: String? = null,
    val isServiceRunning: Boolean = false,
    val isScanning: Boolean = false,
    val discoveredDevices: List<BluetoothDeviceItem> = emptyList(),
    val statusMessage: String = "Bluetooth is disabled"
)
