package com.example.solotieba

import android.app.Application
import android.content.Intent
import androidx.core.content.ContextCompat
import com.example.solotieba.server.LocalBackendService

class SoloApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ContextCompat.startForegroundService(
            this,
            Intent(this, LocalBackendService::class.java)
        )
    }
}