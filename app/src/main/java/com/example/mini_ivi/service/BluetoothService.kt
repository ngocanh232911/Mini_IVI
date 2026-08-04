package com.example.mini_ivi.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log

class BluetoothService : Service() {
    private val tag = "MiniIVI_BluetoothService"

    override fun onCreate() {
        super.onCreate()
        Log.d(tag, "Service created")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(tag, "Service started")
        return START_STICKY
    }

    override fun onDestroy() {
        Log.d(tag, "Service stopped")
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}
