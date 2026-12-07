package com.karelisio.kalisto.player

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.karelisio.kalisto.R
import com.karelisio.kalisto.domain.FlexKind
import com.karelisio.kalisto.domain.Settings
import com.karelisio.kalisto.domain.SoundProfile
import com.karelisio.kalisto.player.engine.PlayerEvent
import com.karelisio.kalisto.player.engine.PlayerState
import com.karelisio.kalisto.player.sound.BeepPlayer
import com.karelisio.kalisto.player.sound.BeepProfile
import com.karelisio.kalisto.player.sound.Beeps
import com.karelisio.kalisto.player.sound.Tone
import java.util.Locale

/**
 * Sons, vibrations et annonces vocales du lecteur, selon les réglages (son, vibration, voix).
 *
 * - Bips : synthèse PCM ([com.karelisio.kalisto.player.sound.BeepSynth]) jouée par [BeepPlayer]
 *   sur l'usage alarme (audible même téléphone en mode vibreur, comme un minuteur), avec la
 *   sonorité choisie (`SOUND_PROFILES`) ; désactivables dans les réglages.
 * - Voix : [TextToSpeech] en fr-FR, attributs « guidage » (comme un GPS).
 * - Bips et voix demandent un focus audio transitoire « may duck » : la musique est atténuée
 *   puis rendue juste après.
 *
 * Toute erreur matérielle est avalée : un son raté ne doit jamais interrompre la séance.
 * Fil principal uniquement.
 */
class PlayerFeedback(context: Context, private val settings: () -> Settings) : PlayerEffects {

    private val app = context.applicationContext
    private val handler = Handler(Looper.getMainLooper())
    private val audio: AudioManager? = app.getSystemService(AudioManager::class.java)

    private val guidance: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    private val focusRequest: AudioFocusRequest =
        AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            .setAudioAttributes(guidance)
            .setOnAudioFocusChangeListener { }
            .build()

    /** Nombre de sons / phrases en cours qui ont besoin du focus audio. */
    private var focusHolds = 0

    private val beeps = BeepPlayer()
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private val pendingSpeech = mutableListOf<String>()
    private var utteranceCount = 0

    override fun onStart() {
        if (settings().tts) ensureTts()
    }

    override fun onEvents(state: PlayerState, events: List<PlayerEvent>) {
        val s = settings()
        if (s.sound) playTone(events)
        if (s.vibrate) vibrate(events)
        if (s.tts) phrase(events)?.let(::speak)
    }

    override fun onStop() {
        safely {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        ttsReady = false
        pendingSpeech.clear()
        safely { beeps.releaseAll() }
        handler.removeCallbacksAndMessages(null)
        focusHolds = 0
        safely { audio?.abandonAudioFocusRequest(focusRequest) }
    }

    // ---------- Bips ----------

    private fun playTone(events: List<PlayerEvent>) {
        // Le dernier événement sonore l'emporte (fin de décompte puis fin de séance → fin de séance).
        val tones = events.mapNotNull(::tonesFor).lastOrNull() ?: return
        play(tones, settings().soundProfile)
    }

    /** Écoute d'une sonorité dans les réglages : jouée même si le son est coupé (`playTone`). */
    fun preview(profile: SoundProfile) = play(Beeps.PREVIEW, profile)

    private fun play(tones: List<Tone>, profile: SoundProfile) {
        safely {
            holdFocus()
            val duration = beeps.play(tones, BeepProfile.of(profile))
            handler.postDelayed({ releaseFocus() }, duration + FOCUS_TAIL_MS)
        }
    }

    private fun tonesFor(event: PlayerEvent): List<Tone>? = when (event) {
        is PlayerEvent.CountdownBeep -> Beeps.COUNTDOWN
        PlayerEvent.CountdownEnded -> Beeps.PHASE_END
        PlayerEvent.SetCompleted -> Beeps.SET_DONE
        PlayerEvent.SideSwitch -> Beeps.SIDE_SWITCH
        is PlayerEvent.SideBreakBeep, is PlayerEvent.ResumeBeep -> Beeps.TICK
        PlayerEvent.SideBreakEnded -> Beeps.SIDE_RESUME
        PlayerEvent.SessionFinished -> Beeps.FINISHED
        else -> null
    }

    // ---------- Vibrations (motifs de la PWA) ----------

    private fun vibrate(events: List<PlayerEvent>) {
        val pattern = events.mapNotNull(::patternFor).lastOrNull() ?: return
        safely {
            val vibrator = vibrator() ?: return@safely
            if (!vibrator.hasVibrator()) return@safely
            val effect = VibrationEffect.createWaveform(pattern, -1)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                vibrator.vibrate(effect, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_ALARM))
            } else {
                vibrator.vibrate(effect)
            }
        }
    }

    private fun patternFor(event: PlayerEvent): LongArray? = when (event) {
        PlayerEvent.CountdownEnded -> longArrayOf(0, 120, 60, 120)
        PlayerEvent.SetCompleted, PlayerEvent.SideBreakEnded -> longArrayOf(0, 80)
        PlayerEvent.SideSwitch -> longArrayOf(0, 50, 40, 50)
        PlayerEvent.SessionFinished -> longArrayOf(0, 100, 50, 100, 50, 150)
        else -> null
    }

    private fun vibrator(): Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        app.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        app.getSystemService(Vibrator::class.java)
    }

    // ---------- Voix ----------

    /** « Échauffement », « Pompes », « Dernière série », « Changez de côté », « Repos 45 secondes », « Séance terminée ». */
    private fun phrase(events: List<PlayerEvent>): String? {
        val r = app.resources
        val parts = events.mapNotNull { e ->
            when (e) {
                is PlayerEvent.FlexStarted -> r.getString(if (e.kind == FlexKind.WARMUP) R.string.tts_warmup else R.string.tts_stretch)
                is PlayerEvent.ExerciseStarted -> e.name
                PlayerEvent.SideSwitch -> r.getString(R.string.tts_side_switch)
                PlayerEvent.LastSet -> r.getString(R.string.tts_last_set)
                is PlayerEvent.RestStarted -> if (e.seconds > 0) r.getQuantityString(R.plurals.tts_rest, e.seconds, e.seconds) else null
                PlayerEvent.SessionFinished -> r.getString(R.string.tts_finished)
                else -> null
            }
        }
        return parts.takeIf { it.isNotEmpty() }?.joinToString(". ")
    }

    private fun ensureTts() {
        if (tts != null) return
        safely {
            tts = TextToSpeech(app) { status -> handler.post { onTtsReady(status) } }
        }
    }

    private fun onTtsReady(status: Int) {
        val engine = tts ?: return
        if (status != TextToSpeech.SUCCESS) {
            Log.w(TAG, "synthèse vocale indisponible ($status)")
            return
        }
        safely {
            val lang = engine.setLanguage(Locale.FRANCE)
            ttsReady = lang != TextToSpeech.LANG_MISSING_DATA && lang != TextToSpeech.LANG_NOT_SUPPORTED
            engine.setAudioAttributes(guidance)
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) = Unit
                override fun onDone(utteranceId: String?) {
                    handler.post { releaseFocus() }
                }

                @Deprecated("Remplacée par onError(String, Int)", ReplaceWith("onError(utteranceId, 0)"))
                override fun onError(utteranceId: String?) {
                    handler.post { releaseFocus() }
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    handler.post { releaseFocus() }
                }
            })
        }
        if (ttsReady) pendingSpeech.forEach(::speakNow)
        pendingSpeech.clear()
    }

    private fun speak(text: String) {
        ensureTts()
        if (ttsReady) {
            speakNow(text)
        } else if (tts != null) {
            pendingSpeech += text
        }
    }

    private fun speakNow(text: String) {
        val engine = tts ?: return
        safely {
            holdFocus()
            val result = engine.speak(text, TextToSpeech.QUEUE_ADD, null, "kalisto-${utteranceCount++}")
            if (result != TextToSpeech.SUCCESS) releaseFocus()
        }
    }

    // ---------- Focus audio ----------

    private fun holdFocus() {
        if (focusHolds++ == 0) safely { audio?.requestAudioFocus(focusRequest) }
    }

    private fun releaseFocus() {
        if (focusHolds == 0) return
        if (--focusHolds == 0) safely { audio?.abandonAudioFocusRequest(focusRequest) }
    }

    private inline fun safely(block: () -> Unit) {
        try {
            block()
        } catch (e: Throwable) {
            Log.w(TAG, "retour sonore ou haptique impossible", e)
        }
    }

    private companion object {
        const val TAG = "PlayerFeedback"
        const val FOCUS_TAIL_MS = 150L
    }
}
