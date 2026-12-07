package com.karelisio.kalisto.player.sound

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import android.util.Log

/**
 * Joue les bips synthétisés par [BeepSynth] avec un [AudioTrack] statique, usage « alarme »
 * (audible téléphone en mode vibreur, comme un minuteur). Chaque séquence a sa piste, libérée
 * dès la fin ; le focus audio est géré par l'appelant. Fil principal uniquement.
 */
class BeepPlayer {

    private val handler = Handler(Looper.getMainLooper())
    private val tracks = mutableListOf<AudioTrack>()

    private val attributes: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ALARM)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    /** Joue [tones] avec [profile] ; renvoie la durée en ms (0 si rien n'a pu être joué). */
    fun play(tones: List<Tone>, profile: BeepProfile): Long {
        val pcm = BeepSynth.render(tones, profile)
        if (pcm.isEmpty()) return 0
        return try {
            val track = AudioTrack.Builder()
                .setAudioAttributes(attributes)
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(BeepSynth.SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(pcm.size * 2)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            tracks += track
            val duration = BeepSynth.durationMs(tones).toLong()
            handler.postDelayed({ release(track) }, duration + RELEASE_MARGIN_MS)
            duration
        } catch (e: RuntimeException) {
            Log.w(TAG, "bip impossible", e)
            0
        }
    }

    /** Arrête et libère toutes les pistes. */
    fun releaseAll() {
        handler.removeCallbacksAndMessages(null)
        tracks.toList().forEach(::release)
    }

    private fun release(track: AudioTrack) {
        tracks -= track
        try {
            track.stop()
        } catch (_: IllegalStateException) {
        }
        track.release()
    }

    private companion object {
        const val TAG = "BeepPlayer"
        const val RELEASE_MARGIN_MS = 200L
    }
}
