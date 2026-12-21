package com.konforik.app.service

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.ServiceCompat

/** Klonlarga beriladigan MediaProjection shu yerda saqlanadi. */
object ProjectionHolder {
    @Volatile var projection: MediaProjection? = null
}

class CaptureService : Service() {
    override fun onBind(i: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ServiceCompat.startForeground(
            this, 3, Notif.build(this, "Ekran ulashish yoqilgan"),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
        )
        val code = intent?.getIntExtra("code", 0) ?: 0
        val data = readData(intent)
        if (data != null) {
            val mpm = getSystemService(MediaProjectionManager::class.java)
            val p = mpm.getMediaProjection(code, data)
            p.registerCallback(object : MediaProjection.Callback() {
                override fun onStop() { ProjectionHolder.projection = null; stopSelf() }
            }, Handler(Looper.getMainLooper()))
            ProjectionHolder.projection = p
        }
        return START_NOT_STICKY
    }

    @Suppress("DEPRECATION")
    private fun readData(i: Intent?): Intent? =
        if (Build.VERSION.SDK_INT >= 33) i?.getParcelableExtra("data", Intent::class.java)
        else i?.getParcelableExtra("data")

    override fun onDestroy() {
        ProjectionHolder.projection?.stop()
        ProjectionHolder.projection = null
    }
}
