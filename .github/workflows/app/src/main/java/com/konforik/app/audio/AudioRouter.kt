package com.konforik.app.audio

import android.content.Context
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.os.Handler
import android.os.Looper
import java.util.concurrent.CopyOnWriteArraySet

/** Ustuvorlik: simli quloqchin > Bluetooth > telefon karnayi. */
class AudioRouter(ctx: Context) {
    enum class Route(val title: String) {
        WIRED("Simli quloqchin"), BLUETOOTH("Bluetooth"), SPEAKER("Telefon karnayi")
    }

    private val am = ctx.getSystemService(AudioManager::class.java)
    private val tracks = CopyOnWriteArraySet<AudioTrack>()
    var onChanged: (() -> Unit)? = null

    private val wired = setOf(
        AudioDeviceInfo.TYPE_WIRED_HEADSET,
        AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
        AudioDeviceInfo.TYPE_USB_HEADSET
    )
    private val bluetooth: Set<Int> = buildSet {
        add(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)
        if (Build.VERSION.SDK_INT >= 31) {
            add(AudioDeviceInfo.TYPE_BLE_HEADSET)
            add(AudioDeviceInfo.TYPE_BLE_SPEAKER)
        }
    }

    fun best(): Pair<Route, AudioDeviceInfo?> {
        val devs = am.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        devs.firstOrNull { it.type in wired }?.let { return Route.WIRED to it }
        devs.firstOrNull { it.type in bluetooth }?.let { return Route.BLUETOOTH to it }
        return Route.SPEAKER to devs.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
    }

    /** Klon ilova AudioTrack yaratganda shu chaqiriladi. */
    fun register(track: AudioTrack) {
        tracks += track
        track.preferredDevice = best().second
    }

    fun unregister(track: AudioTrack) { tracks -= track }

    private val callback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(added: Array<out AudioDeviceInfo>) = reroute()
        override fun onAudioDevicesRemoved(removed: Array<out AudioDeviceInfo>) = reroute()
    }

    private fun reroute() {
        val dev = best().second
        tracks.forEach { it.preferredDevice = dev }
        onChanged?.invoke()
    }

    fun start() = am.registerAudioDeviceCallback(callback, Handler(Looper.getMainLooper()))
    fun stop() = am.unregisterAudioDeviceCallback(callback)
}
