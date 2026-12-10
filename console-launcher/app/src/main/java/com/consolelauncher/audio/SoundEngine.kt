package com.consolelauncher.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.sin

/**
 * Sintetiza cliques da interface em memória (PCM em AudioTrack, modo estático).
 * Nenhum arquivo de áudio externo é utilizado; as ondas são geradas por código.
 */
class SoundEngine(context: Context) {

    enum class Cue { NAVIGATE, CONFIRM, BACK, OVERLAY_OPEN, OVERLAY_CLOSE }

    private val audioManager = context.applicationContext
        .getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private val tracks = LinkedHashMap<Cue, AudioTrack>()

    @Volatile
    var enabled: Boolean = true

    fun prepare() {
        if (tracks.isNotEmpty()) return
        val definitions = mapOf(
            Cue.NAVIGATE to Tone(880.0, 1120.0, 38, 0.30f),
            Cue.CONFIRM to Tone(520.0, 880.0, 90, 0.45f),
            Cue.BACK to Tone(620.0, 340.0, 80, 0.36f),
            Cue.OVERLAY_OPEN to Tone(300.0, 620.0, 110, 0.34f),
            Cue.OVERLAY_CLOSE to Tone(560.0, 300.0, 110, 0.30f)
        )
        definitions.forEach { (cue, tone) ->
            val track = runCatching { buildTrack(tone) }.getOrNull()
            if (track != null) tracks[cue] = track
        }
    }

    fun play(cue: Cue) {
        if (!enabled) return
        val track = tracks[cue] ?: return
        // Sons de sistema não devem tocar com o dispositivo em modo silencioso.
        if (audioManager.ringerMode == AudioManager.RINGER_MODE_SILENT) return
        runCatching {
            if (track.playState == AudioTrack.PLAYSTATE_PLAYING) track.stop()
            if (track.playState != AudioTrack.PLAYSTATE_STOPPED) track.stop()
            track.reloadStaticData()
            track.playbackHeadPosition = 0
            track.play()
        }
    }

    fun release() {
        tracks.values.forEach { track -> runCatching { track.release() } }
        tracks.clear()
    }

    private fun buildTrack(tone: Tone): AudioTrack {
        val samples = synthesize(tone)
        val byteCount = samples.size * 2
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val format = AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(SAMPLE_RATE)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()

        val track = AudioTrack.Builder()
            .setAudioAttributes(attributes)
            .setAudioFormat(format)
            .setBufferSizeInBytes(byteCount)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(samples, 0, samples.size)
        track.setVolume(tone.volume)
        return track
    }

    /** Envelope suave de ataque/decay com varredura de frequência. */
    private fun synthesize(tone: Tone): ShortArray {
        val frames = (SAMPLE_RATE * tone.durationMs / 1000.0).toInt().coerceAtLeast(1)
        val samples = ShortArray(frames)
        var phase = 0.0
        for (index in 0 until frames) {
            val progress = index.toDouble() / frames
            val frequency = tone.startHz + (tone.endHz - tone.startHz) * progress
            phase += 2.0 * PI * frequency / SAMPLE_RATE
            val envelope = sin(PI * progress)
            samples[index] = (sin(phase) * envelope * Short.MAX_VALUE * 0.9)
                .toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return samples
    }

    private data class Tone(
        val startHz: Double,
        val endHz: Double,
        val durationMs: Int,
        val volume: Float
    )

    private companion object {
        const val SAMPLE_RATE = 44_100
    }
}
