package com.konforik.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context

object Notif {
    private const val CH = "konforik"
    fun build(ctx: Context, text: String): Notification {
        val nm = ctx.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CH, "Konforik app", NotificationManager.IMPORTANCE_LOW)
        )
        return Notification.Builder(ctx, CH)
            .setContentTitle("Konforik app")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .build()
    }
}
