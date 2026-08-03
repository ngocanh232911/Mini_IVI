package com.example.mini_ivi.viewmodel

import androidx.lifecycle.ViewModel
import com.example.mini_ivi.data.bluetooth.BluetoothRepository
import com.example.mini_ivi.model.BluetoothUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class BluetoothViewModel : ViewModel() {
    private val repository = BluetoothRepository()
    private val _uiState = MutableStateFlow(repository.getInitialState())
    val uiState: StateFlow<BluetoothUiState> = _uiState.asStateFlow()

    fun toggleBluetooth() {
        val current = _uiState.value
        val newState = !current.isEnabled
        _uiState.value = current.copy(isEnabled = newState, isConnected = newState)
    }
}
