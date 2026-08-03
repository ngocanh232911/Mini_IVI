package com.example.mini_ivi.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.mini_ivi.ui.screen.DashboardScreen
import com.example.mini_ivi.ui.theme.MiniIVITheme

class MainActivity : ComponentActivity() {
    private val TAG = "MainActivity_Lifecycle"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate called")
        enableEdgeToEdge()
        setContent {
            MiniIVITheme(darkTheme = true) {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF121212)) {
                    DashboardScreen(
                        onNavigateToMedia = {
                            startActivity(Intent(this, MediaActivity::class.java))
                        },
                        onNavigateToBluetooth = {
                            startActivity(Intent(this, BluetoothActivity::class.java))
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
    override fun onDestroy() { super.onDestroy(); Log.d(TAG, "onDestroy called") }
}
