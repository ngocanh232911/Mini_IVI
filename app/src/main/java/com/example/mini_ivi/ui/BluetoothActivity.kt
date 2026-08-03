package com.example.mini_ivi.ui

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.mini_ivi.ui.screen.BluetoothScreen
import com.example.mini_ivi.ui.theme.MiniIVITheme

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
                    BluetoothScreen(
                        onSendBroadcast = {
                            val intent = Intent("com.example.mini_ivi.BLUETOOTH_ACTION")
                            sendBroadcast(intent)
                        }
                    )
                }
            }
        }
    }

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
