package com.example.mini_ivi.model

data class BluetoothDeviceItem(
    val name: String,
    val address: String,
    val bondState: BluetoothBondState = BluetoothBondState.NONE
)

enum class BluetoothBondState {
    NONE,
    BONDING,
    BONDED
}
