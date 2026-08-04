package com.example.mini_ivi.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.mini_ivi.data.bluetooth.BluetoothRepository
import com.example.mini_ivi.model.BluetoothBondState
import com.example.mini_ivi.model.BluetoothDeviceItem
import com.example.mini_ivi.model.BluetoothUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class BluetoothViewModel : ViewModel() {

    private val repository = BluetoothRepository()

    private val _uiState = MutableStateFlow(
        repository.getInitialState()
    )

    val uiState: StateFlow<BluetoothUiState> =
        _uiState.asStateFlow()

    fun updateBluetoothState(isEnabled: Boolean) {
        _uiState.value = _uiState.value.copy(
            isBluetoothEnabled = isEnabled,
            statusMessage = if (isEnabled) {
                "Bluetooth is enabled"
            } else {
                "Bluetooth is disabled"
            }
        )

        Log.d(
            "MiniIVI_Bluetooth",
            "Bluetooth enabled: $isEnabled"
        )
    }

    fun updateServiceState(isRunning: Boolean) {
        _uiState.value = _uiState.value.copy(
            isServiceRunning = isRunning,
            statusMessage = if (isRunning) {
                "Bluetooth service started"
            } else {
                "Bluetooth service stopped"
            }
        )

        Log.d(
            "MiniIVI_Bluetooth",
            "Service running: $isRunning"
        )
    }

    fun startScanning() {
        _uiState.value = _uiState.value.copy(
            isScanning = true,
            discoveredDevices = emptyList(),
            statusMessage = "Scanning for Bluetooth devices..."
        )

        Log.d(
            "MiniIVI_Bluetooth",
            "Bluetooth discovery started"
        )
    }

    fun addDiscoveredDevice(device: BluetoothDeviceItem) {
        val currentDevices = _uiState.value.discoveredDevices

        val alreadyExists = currentDevices.any {
            it.address == device.address
        }

        if (alreadyExists) {
            return
        }

        _uiState.value = _uiState.value.copy(
            discoveredDevices = currentDevices + device,
            statusMessage = "Found ${currentDevices.size + 1} device(s)"
        )

        Log.d(
            "MiniIVI_Bluetooth",
            "Device found: ${device.name} - ${device.address}"
        )
    }

    fun finishScanning() {
        _uiState.value = _uiState.value.copy(
            isScanning = false,
            statusMessage = if (
                _uiState.value.discoveredDevices.isEmpty()
            ) {
                "No Bluetooth devices found"
            } else {
                "Scan completed"
            }
        )

        Log.d(
            "MiniIVI_Bluetooth",
            "Bluetooth discovery finished"
        )
    }

    fun showMessage(message: String) {
        _uiState.value = _uiState.value.copy(
            isScanning = false,
            statusMessage = message
        )

        Log.d(
            "MiniIVI_Bluetooth",
            message
        )
    }

    fun selectDevice(device: BluetoothDeviceItem) {
        _uiState.value = _uiState.value.copy(
            selectedDeviceAddress = device.address,
            statusMessage = "Selected: ${device.name}"
        )

        Log.d(
            "MiniIVI_Bluetooth",
            "Selected device: ${device.name} - ${device.address}"
        )
    }

    fun pairingStarted(deviceAddress: String) {
        updateDeviceBondState(
            deviceAddress = deviceAddress,
            bondState = BluetoothBondState.BONDING
        )

        _uiState.value = _uiState.value.copy(
            selectedDeviceAddress = deviceAddress,
            statusMessage = "Pairing..."
        )

        Log.d(
            "MiniIVI_Bluetooth",
            "Pairing started: $deviceAddress"
        )
    }

    fun pairingSucceeded(
        deviceAddress: String,
        deviceName: String
    ) {
        updateDeviceBondState(
            deviceAddress = deviceAddress,
            bondState = BluetoothBondState.BONDED
        )

        _uiState.value = _uiState.value.copy(
            connectedDeviceName = deviceName,
            selectedDeviceAddress = deviceAddress,
            statusMessage = "Paired with $deviceName"
        )

        Log.d(
            "MiniIVI_Bluetooth",
            "Pairing succeeded: $deviceName"
        )
    }

    fun pairingFailed(
        deviceAddress: String,
        deviceName: String
    ) {
        updateDeviceBondState(
            deviceAddress = deviceAddress,
            bondState = BluetoothBondState.NONE
        )

        _uiState.value = _uiState.value.copy(
            statusMessage = "Pairing failed or cancelled: $deviceName"
        )

        Log.d(
            "MiniIVI_Bluetooth",
            "Pairing failed: $deviceName"
        )
    }

    private fun updateDeviceBondState(
        deviceAddress: String,
        bondState: BluetoothBondState
    ) {
        val updatedDevices =
            _uiState.value.discoveredDevices.map { device ->
                if (device.address == deviceAddress) {
                    device.copy(bondState = bondState)
                } else {
                    device
                }
            }

        _uiState.value = _uiState.value.copy(
            discoveredDevices = updatedDevices
        )
    }
}