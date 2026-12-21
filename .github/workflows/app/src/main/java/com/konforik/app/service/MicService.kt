package com.konforik.app.service

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import androidx.core.app.ServiceCompat
import com.konforik.app.audio.MicHub

class MicService : Service() {
    override fun onBind(i: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ServiceCompat.startForeground(
            this, 2, Notif.build(this, "Yagona mikrofon ishlayapti"),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
        )
        MicHub.start()
        return START_STICKY
    }

    override fun onDestroy() { MicHub.stop() }
}
