package com.konforik.app.audio

import java.util.concurrent.TimeUnit

/** Klon ilovaning AudioRecord o'rniga beriladi: ma'lumotni MicHub'dan oladi. */
class ProxyAudioRecord {
    private val q = MicHub.subscribe()

    fun read(out: ShortArray, off: Int, size: Int): Int {
        val chunk = q.poll(100, TimeUnit.MILLISECONDS) ?: return 0
        val n = minOf(size, chunk.size)
        System.arraycopy(chunk, 0, out, off, n)
        return n
    }

    fun release() = MicHub.unsubscribe(q)
}
