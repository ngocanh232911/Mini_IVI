package com.example.mini_ivi

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mini_ivi.theme.MiniIVITheme

class BluetoothActivity : ComponentActivity() {
    private val TAG = "BluetoothAct_Lifecycle"

    private val bluetoothReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            Log.d(TAG, "BroadcastReceiver onReceive: \${intent?.action}")
            Toast.makeText(context, "Bluetooth Broadcast Received!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate called")
        enableEdgeToEdge()
        
        val filter = IntentFilter("com.example.mini_ivi.BLUETOOTH_ACTION")
        registerReceiver(bluetoothReceiver, filter, RECEIVER_EXPORTED)

        setContent {
            MiniIVITheme(darkTheme = true) {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF121212)) {
                    PremiumBluetoothScreen(
                        onSendBroadcast = {
                            val intent = Intent("com.example.mini_ivi.BLUETOOTH_ACTION")
                            sendBroadcast(intent)
                        }
                    )
                }
            }
        }
    }

    // Các hàm vòng đời vẫn giữ nguyên để log
    override fun onStart() { super.onStart(); Log.d(TAG, "onStart called") }
    override fun onResume() { super.onResume(); Log.d(TAG, "onResume called") }
    override fun onPause() { super.onPause(); Log.d(TAG, "onPause called") }
    override fun onStop() { super.onStop(); Log.d(TAG, "onStop called") }
    override fun onDestroy() { 
        super.onDestroy()
        Log.d(TAG, "onDestroy called")
        unregisterReceiver(bluetoothReceiver)
    }
}

@Composable
fun PremiumBluetoothScreen(onSendBroadcast: () -> Unit) {
    var isSimulatedOn by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1B2236), Color(0xFF121212))))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(48.dp))
        Text(
            text = "Connectivity",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(64.dp))
        
        // Icon trạng thái
        Box(
            modifier = Modifier
                .size(160.dp)
                .clip(RoundedCornerShape(80.dp))
                .background(if (isSimulatedOn) Color(0xFF4776E6).copy(alpha = 0.2f) else Color.DarkGray.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isSimulatedOn) Icons.Default.BluetoothConnected else Icons.Default.Bluetooth,
                contentDescription = "Bluetooth Status",
                tint = if (isSimulatedOn) Color(0xFF4776E6) else Color.Gray,
                modifier = Modifier.size(80.dp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            text = if (isSimulatedOn) "Bluetooth is ON" else "Bluetooth is OFF",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = "Tap to toggle & trigger Broadcast",
            color = Color.Gray,
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(modifier = Modifier.height(64.dp))

        // Nút bấm premium
        Button(
            onClick = {
                isSimulatedOn = !isSimulatedOn
                onSendBroadcast()
            },
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(64.dp),
            shape = RoundedCornerShape(32.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isSimulatedOn) Color(0xFF4776E6) else Color(0xFF333333)
            )
        ) {
            Text(
                text = if (isSimulatedOn) "Disable Bluetooth" else "Enable Bluetooth",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}
