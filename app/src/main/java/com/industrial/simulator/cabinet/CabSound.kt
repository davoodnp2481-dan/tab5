package com.industrial.simulator.cabinet

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/** Mechanical sound effects synthesised in code (no sound files, no microphone). Each effect is a short PCM buffer. */
enum class CabSfx { SWITCH, MCB, CONTACTOR, BUTTON, DOOR_OPEN, DOOR_CLOSE, RELAY }

object CabSound {
    private const val RATE = 22050
    private val cache = HashMap<CabSfx, ShortArray>()
    private var track: AudioTrack? = null
    var enabled = true

    private fun make(fx: CabSfx): ShortArray {
        val rnd = Random(fx.ordinal + 7)
        fun buf(sec: Float) = FloatArray((sec * RATE).toInt())
        // decaying burst: noise and a resonant tone starting at t0
        fun hit(b: FloatArray, t0: Float, freq: Float, decay: Float, noise: Float, amp: Float) {
            val s = (t0 * RATE).toInt()
            for (n in s until b.size) {
                val t = (n - s) / RATE.toFloat()
                val env = exp(-t * decay)
                if (env < 0.002f) break
                b[n] += amp * env * ((1 - noise) * sin(2 * PI * freq * t).toFloat() + noise * (rnd.nextFloat() * 2 - 1))
            }
        }
        val b = when (fx) {
            CabSfx.SWITCH -> buf(0.12f).also { hit(it, 0f, 2400f, 90f, 0.5f, 0.8f); hit(it, 0.035f, 900f, 60f, 0.3f, 0.5f) }
            CabSfx.MCB -> buf(0.2f).also { hit(it, 0f, 1500f, 60f, 0.6f, 0.9f); hit(it, 0.05f, 400f, 45f, 0.2f, 0.7f) }
            CabSfx.CONTACTOR -> buf(0.25f).also { hit(it, 0f, 180f, 35f, 0.4f, 1f); hit(it, 0f, 3000f, 120f, 0.8f, 0.6f); hit(it, 0.06f, 1200f, 70f, 0.7f, 0.4f) }
            CabSfx.BUTTON -> buf(0.08f).also { hit(it, 0f, 1800f, 130f, 0.6f, 0.7f) }
            CabSfx.RELAY -> buf(0.1f).also { hit(it, 0f, 2800f, 140f, 0.7f, 0.6f); hit(it, 0.03f, 1400f, 100f, 0.5f, 0.4f) }
            CabSfx.DOOR_OPEN -> buf(0.55f).also {
                // hinge creak followed by the latch release
                hit(it, 0f, 2000f, 220f, 0.9f, 0.5f)
                val s = (0.08f * RATE).toInt()
                for (n in s until (0.45f * RATE).toInt()) {
                    val t = (n - s) / RATE.toFloat()
                    it[n] += 0.18f * sin(2 * PI * (420 + 260 * t) * t).toFloat() * (1 - t / 0.37f) * (0.6f + 0.4f * sin(2 * PI * 34 * t).toFloat())
                }
            }
            CabSfx.DOOR_CLOSE -> buf(0.45f).also { hit(it, 0f, 110f, 14f, 0.35f, 1f); hit(it, 0f, 900f, 45f, 0.8f, 0.5f); hit(it, 0.14f, 2200f, 150f, 0.7f, 0.45f) }
        }
        val peak = b.maxOfOrNull { kotlin.math.abs(it) }?.takeIf { it > 0f } ?: 1f
        return ShortArray(b.size) { (b[it] / peak * 0.85f * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort() }
    }

    @Synchronized
    fun play(fx: CabSfx) {
        if (!enabled) return
        try {
            val pcm = cache.getOrPut(fx) { make(fx) }
            track?.release()
            track = AudioTrack.Builder()
                .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(RATE).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                .setBufferSizeInBytes(pcm.size * 2).setTransferMode(AudioTrack.MODE_STATIC).build().also {
                    it.write(pcm, 0, pcm.size); it.play()
                }
        } catch (_: Throwable) { /* sound is optional */ }
    }

    @Synchronized fun release() { try { track?.release() } catch (_: Throwable) {}; track = null }
}
