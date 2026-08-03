package com.example.mini_ivi.data.bluetooth

import com.example.mini_ivi.model.BluetoothUiState

class BluetoothRepository {
    fun getInitialState() = BluetoothUiState(isEnabled = false, isConnected = false)
}
