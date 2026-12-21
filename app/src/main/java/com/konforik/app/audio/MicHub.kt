package com.konforik.app.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.CopyOnWriteArraySet
import kotlin.concurrent.thread

/** Mikrofonni bir marta ochadi va hamma klonlarga bir xil ovozni tarqatadi. */
object MicHub {
    const val RATE = 48000
    private val subs = CopyOnWriteArraySet<ArrayBlockingQueue<ShortArray>>()
    @Volatile var running = false
        private set

    @SuppressLint("MissingPermission")
    fun start() {
        if (running) return
        val min = AudioRecord.getMinBufferSize(
            RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT
        )
        val rec = AudioRecord(
            MediaRecorder.AudioSource.MIC, RATE,
            AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, min * 2
        )
        if (rec.state != AudioRecord.STATE_INITIALIZED) { rec.release(); return }
        running = true
        rec.startRecording()
        thread(name = "MicHub") {
            val buf = ShortArray(960) // 20 ms
            while (running) {
                val n = rec.read(buf, 0, buf.size)
                if (n > 0) {
                    val chunk = buf.copyOf(n)
                    subs.forEach { it.offer(chunk) }
                }
            }
            rec.stop(); rec.release()
        }
    }

    fun stop() { running = false }

    fun subscribe() = ArrayBlockingQueue<ShortArray>(50).also { subs += it }
    fun unsubscribe(q: ArrayBlockingQueue<ShortArray>) { subs -= q }
}
