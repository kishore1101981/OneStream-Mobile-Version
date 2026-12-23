package com.example

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

enum class SoundEffect {
  LOGGED_IN,
  LOGGED_OUT,
  VPN_CONNECTED,
  VPN_DISCONNECTED,
}

/**
 * Zero-asset synthesized chime engine using AudioTrack PCM so sound effects add ~0 KB to the APK.
 */
object OneStreamSoundEffects {
  private const val SAMPLE_RATE = 24_000

  private data class Note(
    val freqHz: Double,
    val startMs: Int,
    val durationMs: Int,
    val gain: Double,
  )

  private fun notesFor(effect: SoundEffect): List<Note> =
    when (effect) {
      // Bright rising 2-note crystalline chime
      SoundEffect.LOGGED_IN ->
        listOf(
          Note(freqHz = 523.25, startMs = 0, durationMs = 220, gain = 0.50),    // C5
          Note(freqHz = 783.99, startMs = 110, durationMs = 290, gain = 0.45),  // G5
        )
      // Warm descending 2-note chime
      SoundEffect.LOGGED_OUT ->
        listOf(
          Note(freqHz = 783.99, startMs = 0, durationMs = 200, gain = 0.46),    // G5
          Note(freqHz = 523.25, startMs = 110, durationMs = 290, gain = 0.44),  // C5
        )
      // Secure rising 3-note triad chime
      SoundEffect.VPN_CONNECTED ->
        listOf(
          Note(freqHz = 440.00, startMs = 0, durationMs = 160, gain = 0.42),    // A4
          Note(freqHz = 554.37, startMs = 90, durationMs = 180, gain = 0.44),   // C#5
          Note(freqHz = 659.25, startMs = 180, durationMs = 260, gain = 0.46),  // E5
        )
      // Soft descending 3-note triad chime
      SoundEffect.VPN_DISCONNECTED ->
        listOf(
          Note(freqHz = 659.25, startMs = 0, durationMs = 160, gain = 0.44),    // E5
          Note(freqHz = 554.37, startMs = 90, durationMs = 170, gain = 0.42),   // C#5
          Note(freqHz = 440.00, startMs = 180, durationMs = 250, gain = 0.40),  // A4
        )
    }

  private fun synthesizePcm(notes: List<Note>): ShortArray {
    val totalMs = notes.maxOf { it.startMs + it.durationMs } + 20
    val totalSamples = (SAMPLE_RATE * totalMs) / 1000
    val mix = DoubleArray(totalSamples)

    for (note in notes) {
      val startIdx = (SAMPLE_RATE * note.startMs) / 1000
      val length = (SAMPLE_RATE * note.durationMs) / 1000
      val attackSamples = (SAMPLE_RATE * 10) / 1000
      val twoPiF = 2.0 * PI * note.freqHz

      for (i in 0 until length) {
        val outIdx = startIdx + i
        if (outIdx >= totalSamples) break
        val tSec = i.toDouble() / SAMPLE_RATE
        val attack =
          if (i < attackSamples) 0.5 * (1.0 - cos(PI * i / attackSamples)) else 1.0
        val decay = exp(-tSec * 7.5)
        val envelope = attack * decay
        // Fundamental + gentle harmonic overtone for a soft bell-like chime
        val sample =
          (sin(twoPiF * tSec) + 0.22 * sin(twoPiF * 2.0 * tSec)) * envelope * note.gain
        mix[outIdx] += sample
      }
    }

    val pcm = ShortArray(totalSamples)
    val masterGain = 0.55
    for (i in 0 until totalSamples) {
      val v = (mix[i] * masterGain).coerceIn(-1.0, 1.0)
      pcm[i] = (v * Short.MAX_VALUE).toInt().toShort()
    }
    return pcm
  }

  fun play(context: Context, effect: SoundEffect) {
    val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    if (audioManager != null && audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL) {
      return
    }
    Thread {
      var track: AudioTrack? = null
      try {
        val pcm = synthesizePcm(notesFor(effect))
        val byteSize = pcm.size * 2
        val attrs =
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val format =
          AudioFormat.Builder()
            .setSampleRate(SAMPLE_RATE)
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()
        track =
          AudioTrack.Builder()
            .setAudioAttributes(attrs)
            .setAudioFormat(format)
            .setBufferSizeInBytes(byteSize)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(pcm, 0, pcm.size)
        track.play()
        val playDurationMs = (pcm.size * 1000L) / SAMPLE_RATE + 60L
        Thread.sleep(playDurationMs)
      } catch (_: Exception) {
        // Ignore audio errors on headless/restricted devices
      } finally {
        runCatching {
          track?.stop()
          track?.release()
        }
      }
    }.apply {
      isDaemon = true
      name = "onestream-chime-${effect.name.lowercase()}"
      start()
    }
  }
}
