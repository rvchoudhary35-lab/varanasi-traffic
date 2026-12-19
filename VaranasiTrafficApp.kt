package com.varanasi.traffic

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import org.osmdroid.config.Configuration

class VaranasiTrafficApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Configure osmdroid user agent as required by OpenStreetMap tile policy
        Configuration.getInstance().apply {
            userAgentValue = "${packageName}/${BuildConfig.VERSION_NAME}"
            load(applicationContext, getSharedPreferences("osmdroid", MODE_PRIVATE))
        }
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Varanasi Traffic Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Verified accidents, jams, diversions, and road closures in Varanasi."
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "varanasi_traffic_alerts"
    }
}
