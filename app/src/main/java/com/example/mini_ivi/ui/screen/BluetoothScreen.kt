package com.example.mini_ivi.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mini_ivi.model.BluetoothBondState
import com.example.mini_ivi.model.BluetoothDeviceItem
import com.example.mini_ivi.viewmodel.BluetoothViewModel

@Composable
fun BluetoothScreen(
    viewModel: BluetoothViewModel,
    onStartService: () -> Unit = {},
    onStopService: () -> Unit = {},
    onScanClick: () -> Unit = {},
    onDeviceClick: (BluetoothDeviceItem) -> Unit = {}
) {

    val uiState =
        viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Bluetooth",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = if (uiState.value.isBluetoothEnabled) {
                "Status: ON"
            } else {
                "Status: OFF"
            },
            modifier = Modifier.padding(top = 16.dp)
        )

        Text(
            text = uiState.value.connectedDeviceName
                ?: "No device connected",
            modifier = Modifier.padding(top = 12.dp)
        )

        Text(
            text = uiState.value.statusMessage,
            modifier = Modifier.padding(top = 12.dp)
        )

        if (uiState.value.discoveredDevices.isNotEmpty()) {
            Text(
                text = "Discovered devices",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 20.dp)
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 220.dp)
                    .padding(top = 8.dp)
            ) {
                items(
                    items = uiState.value.discoveredDevices,
                    key = { device ->
                        device.address
                    }
                ) { device ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onDeviceClick(device)
                            }
                            .padding(vertical = 10.dp)
                    ) {
                        Text(
                            text = device.name,
                            style = MaterialTheme.typography.bodyLarge
                        )

                        Text(
                            text = device.address,
                            style = MaterialTheme.typography.bodySmall
                        )

                        Text(
                            text = when (device.bondState) {
                                BluetoothBondState.NONE -> {
                                    "Tap to pair"
                                }

                                BluetoothBondState.BONDING -> {
                                    "Pairing..."
                                }

                                BluetoothBondState.BONDED -> {
                                    "Paired"
                                }
                            },
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    HorizontalDivider()
                }
            }
        }

        Button(
            onClick = onScanClick,
            enabled = !uiState.value.isScanning,
            modifier = Modifier.padding(top = 24.dp)
        ) {
            Text(
                text = if (uiState.value.isScanning) {
                    "Scanning..."
                } else {
                    "Scan Devices"
                }
            )
        }

        Button(
            onClick = {
                val newState = !uiState.value.isServiceRunning
                viewModel.updateServiceState(newState)
                if (newState) {
                    onStartService()
                } else {
                    onStopService()
                }
            },
            modifier = Modifier.padding(top = 24.dp)
        ) {
            Text(
                text = if (uiState.value.isServiceRunning) {
                    "Stop Service"
                } else {
                    "Start Service"
                }
            )
        }
    }
}