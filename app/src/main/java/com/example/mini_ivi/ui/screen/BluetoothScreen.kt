package com.example.mini_ivi.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()
    val isEnabled = uiState.value.isBluetoothEnabled
    val isScanning = uiState.value.isScanning
    val message = uiState.value.statusMessage
    val isServiceRunning = uiState.value.isServiceRunning
    
    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0F172A), // Slate 900
            Color(0xFF1E293B)  // Slate 800
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Bluetooth Settings",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                Switch(
                    checked = isEnabled,
                    onCheckedChange = { checked ->
                        viewModel.updateBluetoothState(checked)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF34D399),
                        checkedTrackColor = Color(0xFF064E3B)
                    )
                )
            }
            
            Text(
                text = uiState.value.connectedDeviceName ?: "No device connected",
                color = Color.White,
                modifier = Modifier.padding(top = 12.dp)
            )

            Text(
                text = message,
                color = Color(0xFFFBBF24), // Amber 400
                modifier = Modifier.padding(top = 12.dp)
            )

            Button(
                onClick = onScanClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                enabled = isEnabled,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF3B82F6), // Blue 500
                    disabledContainerColor = Color(0xFF334155)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (isScanning) "Scanning..." else "Scan Devices",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
            
            Button(
                onClick = {
                    val newState = !isServiceRunning
                    viewModel.updateServiceState(newState)
                    if (newState) {
                        onStartService()
                    } else {
                        onStopService()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF10B981)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (isServiceRunning) "Stop Service" else "Start Service",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            Text(
                text = "Available Devices",
                color = Color(0xFF94A3B8), // Slate 400
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
            )

            LazyColumn(
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = uiState.value.discoveredDevices,
                    key = { device -> device.address }
                ) { device ->
                    DeviceItemCard(
                        device = device,
                        onClick = { onDeviceClick(device) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DeviceItemCard(
    device: BluetoothDeviceItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1E293B) // Slate 800
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Bluetooth,
                contentDescription = null,
                tint = Color(0xFF60A5FA), // Blue 400
                modifier = Modifier.size(32.dp)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = device.name,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )

                Text(
                    text = device.address,
                    color = Color(0xFF64748B), // Slate 500
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            val bondText = when (device.bondState) {
                BluetoothBondState.BONDED -> "Paired"
                BluetoothBondState.BONDING -> "Pairing..."
                BluetoothBondState.NONE -> "Pair"
            }

            Text(
                text = bondText,
                color = if (device.bondState == BluetoothBondState.BONDED) Color(0xFF34D399) else Color(0xFFFBBF24),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}