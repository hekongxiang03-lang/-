package com.example.solotieba.server

import android.app.*
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.solotieba.R
import com.example.solotieba.data.AppDatabase
import io.ktor.server.cio.CIO
import io.ktor.server.engine.ApplicationEngine
import io.ktor.server.engine.embeddedServer

class LocalBackendService : Service() {

    private var engine: ApplicationEngine? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("单机贴吧运行中")
            .setContentText("本地服务器监听 127.0.0.1:18080")
            .setSmallIcon(android.R.drawable.stat_sys_upload)
            .build()

        // Android 14+ 必须传入 SPECIAL_USE 类型
        startForeground(
            NOTIF_ID,
            notification,
            if (android.os.Build.VERSION.SDK_INT >= 34)
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            else 0
        )

        if (engine == null) {
            val db = AppDatabase.get(this)
            engine = embeddedServer(CIO, port = 18080) {
                serverRoutes(db, filesDir)
            }.start(wait = false)
        }
        return START_STICKY
    }

    override fun onDestroy() {
        engine?.stop(1000, 2000)
        engine = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID, "本地后端服务",
            NotificationManager.IMPORTANCE_LOW
        )
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    companion object {
        private const val CHANNEL_ID = "local_backend"
        private const val NOTIF_ID = 1
    }
}