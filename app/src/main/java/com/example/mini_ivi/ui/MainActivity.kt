package com.example.mini_ivi.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import com.example.mini_ivi.ui.screen.DashboardScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d("MiniIVI_Main", "MainActivity onCreate")

        setContent {
            MaterialTheme {
                DashboardScreen(
                    onMediaClick = {
                        Log.d("MiniIVI_Main", "Media card clicked")

                        val intent = Intent(
                            this@MainActivity,
                            MediaActivity::class.java
                        )

                        startActivity(intent)
                    },
                    onBluetoothClick = {
                        Log.d("MiniIVI_Main", "Bluetooth card clicked")

                        val intent = Intent(
                            this@MainActivity,
                            BluetoothActivity::class.java
                        )

                        startActivity(intent)
                    }
                )
            }
        }
    }
}