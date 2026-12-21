package com.konforik.app.clone

import android.content.Context
import android.content.Intent
import android.media.AudioTrack
import com.konforik.app.audio.AudioRouter
import com.konforik.app.audio.ProxyAudioRecord
import com.konforik.app.permissions.PermissionBridge

/** Virtual konteyner dvigateli shu funksiyalarni tegishli hook nuqtalaridan chaqiradi. */
class CloneHooks(private val ctx: Context, private val router: AudioRouter) {
    // Klon AudioTrack yaratganda / to'xtatganda
    fun onAudioTrackCreated(t: AudioTrack) = router.register(t)
    fun onAudioTrackReleased(t: AudioTrack) = router.unregister(t)

    // Klon AudioRecord yaratganda: haqiqiy o'rniga proksi beriladi
    fun onAudioRecordCreated() = ProxyAudioRecord()

    // Overlay ruxsati: klon Settings.canDrawOverlays so'rasa
    fun canDrawOverlays() = PermissionBridge.hasOverlay(ctx)

    // Klon yuborgan Intent'ni hostga moslab beradi
    fun rewriteIntent(i: Intent) = PermissionBridge.rewriteIntent(i, ctx.packageName)
}
