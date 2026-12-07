package com.karelisio.kalisto.player.engine

import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.FlexKind
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.player.review.ReviewAnswer
import com.karelisio.kalisto.player.review.SessionReview

/** Phase du lecteur (`player.phase` de la PWA ; [FINISHED] = `review`). */
enum class PlayerPhase { WORK, REST, FINISHED }

/**
 * Décompte d'une étape à durée (travail chronométré ou repos), en millisecondes d'horloge
 * monotone. En marche, [endAt] fixe la fin : le temps restant se recalcule depuis l'horloge,
 * sans dériver. En pause (ou pas encore lancé), [endAt] est nul et [remainingMs] fait foi.
 *
 * [shownSecond] = dernière seconde affichée (`player.remaining`), [beeped] = secondes 3-2-1 déjà
 * annoncées pendant ce décompte (`player.beepedAt`).
 */
data class Countdown(
    val totalMs: Long,
    val remainingMs: Long,
    val endAt: Long?,
    val shownSecond: Int,
    val beeped: Set<Int> = emptySet(),
) {
    val running: Boolean get() = endAt != null

    fun remainingAt(now: Long): Long = endAt?.let { (it - now).coerceAtLeast(0) } ?: remainingMs

    /** Secondes affichées : `Math.ceil(ms / 1000)`, jamais négatives. */
    fun secondsAt(now: Long): Int = ceilSeconds(remainingAt(now))

    /** Part restante (1 → 0) pour l'anneau ; 0 pour un décompte nul. */
    fun fractionAt(now: Long): Float =
        if (totalMs <= 0) 0f else (remainingAt(now).toFloat() / totalMs).coerceIn(0f, 1f)

    companion object {
        fun ceilSeconds(ms: Long): Int = ((ms.coerceAtLeast(0) + 999) / 1000).toInt()

        /** `startCountdown(seconds)` : lancé tout de suite. */
        fun started(seconds: Int, now: Long): Countdown {
            val ms = seconds * 1000L
            return Countdown(totalMs = ms, remainingMs = ms, endAt = now + ms, shownSecond = seconds)
        }

        /** Premier minuteur de la séance : affiché mais en attente de « Démarrer ». */
        fun waiting(seconds: Int): Countdown {
            val ms = seconds * 1000L
            return Countdown(totalMs = ms, remainingMs = ms, endAt = null, shownSecond = seconds)
        }
    }
}

/** Ce que le lecteur annonce : sons, vibrations et phrases sont choisis par l'appelant. */
sealed interface PlayerEvent {
    /** Début d'un exercice (première série) : son nom est annoncé. */
    data class ExerciseStarted(val exoIndex: Int, val name: String) : PlayerEvent

    /** Dernière série d'un exercice qui en compte plusieurs. */
    data object LastSet : PlayerEvent

    /** Début d'un repos de [seconds] secondes. */
    data class RestStarted(val seconds: Int) : PlayerEvent

    /** Bip des 3 dernières secondes (`beep(880)`) : [secondsLeft] = 3, 2 ou 1. */
    data class CountdownBeep(val secondsLeft: Int) : PlayerEvent

    /** Fin d'un décompte (`beep(1200, 260)` + vibration `[120, 60, 120]`). */
    data object CountdownEnded : PlayerEvent

    /** « Série faite » sur une série à répétitions (`beep(1200, 220)` + vibration 80 ms). */
    data object SetCompleted : PlayerEvent

    /** Séance terminée : bilan (3 bips montants + vibration `[100, 50, 100, 50, 150]`). */
    data object SessionFinished : PlayerEvent

    /** Début du bloc d'échauffement ou d'étirements automatiques (annonce vocale). */
    data class FlexStarted(val kind: FlexKind) : PlayerEvent

    /**
     * « Changez de côté » (`beep(700, 150)` + vibration `[50, 40, 50]`) : mi-temps d'un exercice
     * `sides` chronométré (pause [PlayerEngine.SIDE_SWITCH_SEC] s) ou fin du 1er côté en répétitions.
     */
    data object SideSwitch : PlayerEvent

    /** Bip des 2 dernières secondes de la pause de côté (`beep(700, 90)`). */
    data class SideBreakBeep(val secondsLeft: Int) : PlayerEvent

    /** Fin de la pause de côté, reprise du chrono (`beep(1000, 150)` + vibration 80 ms). */
    data object SideBreakEnded : PlayerEvent

    /** Décompte de reprise après les conseils (`beep(700, 90)` à chaque seconde). */
    data class ResumeBeep(val secondsLeft: Int) : PlayerEvent
}

/**
 * Pause « Changez de côté » d'un exercice `sides` chronométré : [work] = décompte de travail figé
 * à mi-temps (reste exact en ms), relancé à la fin de la pause ou sur « Reprendre ».
 */
data class SideBreak(val work: Countdown)

/** Instantané immuable du lecteur. */
data class PlayerState(
    val session: Session,
    val steps: List<PlayerStep>,
    val stepIndex: Int,
    val phase: PlayerPhase,
    val countdown: Countdown?,
    /** Durée du repos en cours telle que lancée (`player.restDuration`, pour « Recommencer »). */
    val restDuration: Int?,
    val startedAt: Long,
    val finishedAt: Long? = null,
    /** Début et fin en heure murale (ms epoch) : début / fin réels envoyés à Health Connect. */
    val startedAtWallMs: Long = 0L,
    val finishedAtWallMs: Long? = null,
    /** Pause de côté en cours ([countdown] est alors celui de la pause, `player.sideBreak`). */
    val sideBreak: SideBreak? = null,
    /** La pause de côté de ce décompte a déjà eu lieu (`player.sideSwitchDone`). */
    val sideSwitchDone: Boolean = false,
    /** Série à répétitions `sides` : 1er (1) ou 2e (2) côté, null sinon (`player.sideHalf`). */
    val sideHalf: Int? = null,
    /** Entre les deux côtés d'une série à répétitions : on attend « Reprendre ». */
    val awaitingSideSwitch: Boolean = false,
    /** Saisie « Rep max » d'une série ratée ou passée (`player.enteringRepCount`). */
    val enteringRepCount: Boolean = false,
    /** Bilan préparé dès le début (une réponse par exercice de [session]), complété par « Rep max ». */
    val answers: List<ReviewAnswer> = SessionReview.initialAnswers(session),
    /** Décompte de reprise après la lecture des conseils (`player.resumeIn`), chrono en pause. */
    val resumeDelay: Countdown? = null,
) {
    val step: PlayerStep get() = steps[stepIndex]
    val nextStep: PlayerStep? get() = steps.getOrNull(stepIndex + 1)
    val isLastStep: Boolean get() = stepIndex == steps.lastIndex
    val isFinished: Boolean get() = phase == PlayerPhase.FINISHED

    /** Série à répétitions en cours : on attend « Série faite ». */
    val awaitsSetDone: Boolean
        get() = phase == PlayerPhase.WORK && !step.isTimed && !awaitingSideSwitch && !enteringRepCount

    /** Échauffement ou étirement automatique en cours (pas de compteur de séries, hors bilan). */
    val flexKind: FlexKind? get() = if (isFinished) null else step.exo.meta

    /** Fin du minuteur à surveiller (reprise après conseils, sinon décompte en marche). */
    val timerEndAt: Long? get() = resumeDelay?.endAt ?: countdown?.endAt

    val running: Boolean get() = countdown?.running == true
    val canPause: Boolean get() = running
    val canResume: Boolean get() = countdown != null && !running && !isFinished

    /** Premier minuteur pas encore lancé (bouton « Démarrer » plutôt que « Reprendre »). */
    val notStarted: Boolean get() = countdown?.let { !it.running && it.remainingMs == it.totalMs } == true

    /** Le repos qui suit l'étape de travail en cours ; null après la dernière série. */
    val restAfterCurrent: Int? get() = if (isLastStep) null else step.exo.rest

    /** Durée totale de la séance (pauses comprises), une fois terminée. */
    val elapsedMs: Long? get() = finishedAt?.let { it - startedAt }
}

/**
 * Moteur pur du lecteur, port fidèle de la logique de la PWA (`startSession`, `tick`,
 * `pausePlayer`, `resumePlayer`, `skipCurrent`, `completeRepsSet`, `adjustRest`,
 * `resetPlayerPhase`, `goToRestOrNext`, `goToNextStep`, `finishSession`) et de la version
 * material-design : pause « Changez de côté » des exercices `sides` (`triggerSideBreak`,
 * `skipSideBreak`, `confirmSideSwitch`), « Rep max » (`confirmRepCount`), reprise différée
 * après les conseils (`startResumeCountdown`). L'échauffement / les étirements arrivent déjà
 * dans [session] (exercices `meta`, voir `domain.flex.Flex`).
 *
 * Écarts volontaires : la pause garde le reste à la milliseconde (la PWA l'arrondissait à la
 * seconde supérieure, d'où une dérive à chaque pause) ; un réglage du repos réarme les bips
 * 3-2-1 (la PWA ne rebipait pas après « +15 s » si les bips avaient déjà sonné).
 *
 * Non thread-safe : à appeler depuis un seul fil (le fil principal dans l'appli).
 * @param clock horloge monotone en ms (`SystemClock.elapsedRealtime` dans l'appli).
 * @param wallClock heure murale en ms epoch (début / fin réels de la séance).
 */
class PlayerEngine(
    session: Session,
    private val wallClock: () -> Long = System::currentTimeMillis,
    private val clock: () -> Long,
) {

    var state: PlayerState
        private set

    init {
        val steps = PlayerSteps.flatten(session)
        require(steps.isNotEmpty()) { "séance vide" }
        val first = steps.first()
        state = PlayerState(
            session = session,
            steps = steps,
            stepIndex = 0,
            phase = PlayerPhase.WORK,
            // Comme la PWA : un premier exercice chronométré attend qu'on lance le minuteur.
            countdown = if (first.isTimed) Countdown.waiting(first.exo.value) else null,
            restDuration = null,
            sideHalf = sideHalfFor(first),
            startedAt = clock(),
            startedAtWallMs = wallClock(),
        )
    }

    /** Événements d'entrée de la première étape ; à appeler une fois, juste après la création. */
    fun begin(): List<PlayerEvent> = entryEvents(state.step, null)

    /**
     * Fait avancer le temps jusqu'à maintenant : bips 3-2-1 au changement de seconde, puis fin
     * du décompte et passage à l'étape suivante. Sans effet hors décompte en marche.
     */
    fun tick(): List<PlayerEvent> {
        state.resumeDelay?.let { return tickResumeDelay(it) }
        val cd = state.countdown ?: return emptyList()
        val endAt = cd.endAt ?: return emptyList()
        val now = clock()
        val remainingMs = endAt - now
        val seconds = Countdown.ceilSeconds(remainingMs)
        val events = mutableListOf<PlayerEvent>()
        var next = cd
        val breaking = state.sideBreak
        if (seconds != cd.shownSecond) {
            next = next.copy(shownSecond = seconds)
            if (breaking != null) {
                if (seconds in 1..SIDE_BREAK_BEEP_SECONDS) events += PlayerEvent.SideBreakBeep(seconds)
            } else {
                val exo = state.step.exo
                if (state.phase == PlayerPhase.WORK && exo.type == ExoType.TIME && exo.sides == true && !state.sideSwitchDone &&
                    seconds > 0 && seconds <= exo.value / 2
                ) {
                    return triggerSideBreak(next, seconds)
                }
                if (seconds in 1..BEEP_SECONDS && seconds !in next.beeped) {
                    next = next.copy(beeped = next.beeped + seconds)
                    events += PlayerEvent.CountdownBeep(seconds)
                }
            }
        }
        if (remainingMs <= 0) {
            if (breaking != null) {
                // Fin de la pause : le travail reprend là où il s'était arrêté.
                val work = breaking.work
                state = state.copy(sideBreak = null, countdown = work.copy(endAt = now + work.remainingMs))
                return events + PlayerEvent.SideBreakEnded
            }
            state = state.copy(countdown = next.copy(endAt = null, remainingMs = 0))
            events += PlayerEvent.CountdownEnded
            events += if (state.phase == PlayerPhase.WORK) goToRestOrNext() else goToNextStep()
        } else if (next != cd) {
            state = state.copy(countdown = next)
        }
        return events
    }

    /** `triggerSideBreak` : travail figé à [seconds] s (comme la PWA), pause de [SIDE_SWITCH_SEC] s. */
    private fun triggerSideBreak(work: Countdown, seconds: Int): List<PlayerEvent> {
        val ms = seconds * 1000L
        val frozen = work.copy(remainingMs = ms, endAt = null, shownSecond = seconds)
        state = state.copy(
            sideSwitchDone = true,
            sideBreak = SideBreak(frozen),
            countdown = Countdown.started(SIDE_SWITCH_SEC, clock()),
        )
        return listOf(PlayerEvent.SideSwitch)
    }

    /** `skipSideBreak` (« Reprendre ») : fin anticipée de la pause, en marche ou en pause comme elle. */
    fun skipSideBreak(): List<PlayerEvent> {
        val breaking = state.sideBreak ?: return emptyList()
        val running = state.running
        val work = breaking.work
        state = state.copy(
            sideBreak = null,
            resumeDelay = null,
            countdown = if (running) work.copy(endAt = clock() + work.remainingMs) else work,
        )
        return emptyList()
    }

    private fun tickResumeDelay(delay: Countdown): List<PlayerEvent> {
        val endAt = delay.endAt ?: return emptyList()
        val remaining = endAt - clock()
        if (remaining <= 0) {
            state = state.copy(resumeDelay = null)
            return resume()
        }
        val seconds = maxOf(1, Countdown.ceilSeconds(remaining))
        if (seconds == delay.shownSecond) return emptyList()
        state = state.copy(resumeDelay = delay.copy(shownSecond = seconds))
        return listOf(PlayerEvent.ResumeBeep(seconds))
    }

    /** Délai avant le prochain changement (seconde affichée ou fin) ; null hors décompte en marche. */
    fun millisToNextTick(): Long? {
        val endAt = state.timerEndAt ?: return null
        val remaining = endAt - clock()
        if (remaining <= 0) return 0
        val toBoundary = remaining % 1000
        return if (toBoundary == 0L) 1000 else toBoundary
    }

    /** `pausePlayer` : fige le reste exact (un décompte déjà échu se termine plutôt). */
    fun pause(): List<PlayerEvent> {
        val cd = state.countdown ?: return emptyList()
        val endAt = cd.endAt ?: return emptyList()
        val remaining = endAt - clock()
        if (remaining <= 0) return tick()
        state = state.copy(countdown = cd.copy(endAt = null, remainingMs = remaining))
        return emptyList()
    }

    /** `resumePlayer` (aussi « Démarrer » du premier minuteur, et « Reprendre maintenant »). */
    fun resume(): List<PlayerEvent> {
        if (state.resumeDelay != null) state = state.copy(resumeDelay = null)
        val cd = state.countdown ?: return emptyList()
        if (cd.running || state.isFinished) return emptyList()
        state = state.copy(countdown = cd.copy(endAt = clock() + cd.remainingMs))
        return emptyList()
    }

    /**
     * Ouverture des conseils en pleine séance : le chrono ne tourne pas pendant la lecture.
     * @return vrai s'il tournait (il faudra le relancer en refermant, via [startResumeDelay]).
     */
    fun pauseForTips(): Boolean {
        // Conseils rouverts pendant le décompte de reprise : il repartira à la fermeture.
        val wasRunning = state.running || state.resumeDelay != null
        state = state.copy(resumeDelay = null)
        if (state.running) pause()
        return wasRunning && !state.isFinished
    }

    /** Conseils refermés : reprise automatique après [RESUME_DELAY_SEC] s (`startResumeCountdown`). */
    fun startResumeDelay(): List<PlayerEvent> {
        val cd = state.countdown ?: return emptyList()
        if (cd.running || state.isFinished) return emptyList()
        state = state.copy(resumeDelay = Countdown.started(RESUME_DELAY_SEC, clock()))
        return emptyList()
    }

    fun togglePause(): List<PlayerEvent> = if (state.running) pause() else resume()

    /**
     * `skipCurrent` sans saisie : travail → repos (ou fin), repos → série suivante, pause de côté
     * → reprise ([skipSideBreak]). Sans bip. L'écran passe une série à répétitions par
     * [askRepCount] (« Rep max ») ; la notification, elle, passe directement.
     */
    fun skip(): List<PlayerEvent> {
        if (state.sideBreak != null) return skipSideBreak()
        state = state.copy(resumeDelay = null)
        return when (state.phase) {
            PlayerPhase.WORK -> goToRestOrNext()
            PlayerPhase.REST -> goToNextStep()
            PlayerPhase.FINISHED -> emptyList()
        }
    }

    /** `completeRepsSet` : « Série faite » ; ignoré hors série à répétitions (action périmée). */
    fun completeSet(): List<PlayerEvent> {
        if (!state.awaitsSetDone) return emptyList()
        if (endsFirstSide()) return awaitSideSwitch()
        return listOf(PlayerEvent.SetCompleted) + goToRestOrNext()
    }

    /** « Passer » une série à répétitions (`skipCurrent`) : saisie « Rep max » de ce qui a été fait. */
    fun askRepCount(): List<PlayerEvent> {
        if (!state.awaitsSetDone) return emptyList()
        state = state.copy(enteringRepCount = true)
        return emptyList()
    }

    /** `cancelRepCount` : retour à la série. */
    fun cancelRepCount(): List<PlayerEvent> {
        if (state.enteringRepCount) state = state.copy(enteringRepCount = false)
        return emptyList()
    }

    /**
     * `confirmRepCount` : [count] répétitions faites sur cette série, écrites tout de suite dans le
     * bilan (détaillé), puis 2e côté (exercice `sides`) ou repos / suite, sans bip.
     */
    fun confirmRepCount(count: Int): List<PlayerEvent> {
        val s = state
        if (!s.enteringRepCount || s.phase != PlayerPhase.WORK) return emptyList()
        val step = s.step
        val answers = s.answers.mapIndexed { i, a ->
            if (i != step.exoIndex) {
                a
            } else {
                val reps = a.reps.mapIndexed { j, r -> if (j == step.setIndex) maxOf(0, count).toString() else r }
                a.copy(detailed = true, reps = reps)
            }
        }
        state = s.copy(answers = answers, enteringRepCount = false)
        if (endsFirstSide()) return awaitSideSwitch()
        return goToRestOrNext()
    }

    /** `confirmSideSwitch` : « Reprendre » sur le 2e côté de la série. */
    fun confirmSideSwitch(): List<PlayerEvent> {
        if (!state.awaitingSideSwitch) return emptyList()
        state = state.copy(awaitingSideSwitch = false, sideHalf = 2)
        return emptyList()
    }

    private fun endsFirstSide(): Boolean = state.step.exo.sides == true && state.sideHalf == 1

    private fun awaitSideSwitch(): List<PlayerEvent> {
        state = state.copy(awaitingSideSwitch = true, enteringRepCount = false)
        return listOf(PlayerEvent.SideSwitch)
    }

    /**
     * `adjustRest(delta)` : pendant un repos, reste arrondi à la seconde ± [deltaSeconds],
     * jamais sous [MIN_REST_AFTER_ADJUST] s. En pause, le repos reste en pause.
     */
    fun adjustRest(deltaSeconds: Int): List<PlayerEvent> {
        if (state.phase != PlayerPhase.REST) return emptyList()
        val cd = state.countdown ?: return emptyList()
        val now = clock()
        val seconds = maxOf(MIN_REST_AFTER_ADJUST, roundSeconds(cd.remainingAt(now)) + deltaSeconds)
        val ms = seconds * 1000L
        state = state.copy(
            countdown = cd.copy(
                totalMs = maxOf(cd.totalMs, ms),
                remainingMs = ms,
                endAt = if (cd.running) now + ms else null,
                shownSecond = seconds,
                beeped = emptySet(),
            ),
        )
        return emptyList()
    }

    /** `resetPlayerPhase` (« Recommencer ») : relance le minuteur de l'étape en cours. */
    fun restart(): List<PlayerEvent> {
        val s = state
        val seconds = when {
            s.phase == PlayerPhase.WORK && s.step.isTimed -> s.step.exo.value
            s.phase == PlayerPhase.REST -> s.restDuration ?: return emptyList()
            else -> return emptyList()
        }
        state = s.copy(countdown = Countdown.started(seconds, clock()), sideBreak = null, sideSwitchDone = false, resumeDelay = null)
        return emptyList()
    }

    private fun goToRestOrNext(): List<PlayerEvent> {
        if (state.isLastStep) return finish()
        val rest = state.step.exo.rest
        state = state.copy(
            phase = PlayerPhase.REST,
            restDuration = rest,
            countdown = Countdown.started(rest, clock()),
            sideBreak = null,
            sideSwitchDone = false,
            awaitingSideSwitch = false,
            enteringRepCount = false,
            resumeDelay = null,
        )
        return listOf(PlayerEvent.RestStarted(rest))
    }

    private fun goToNextStep(): List<PlayerEvent> {
        val index = state.stepIndex + 1
        if (index >= state.steps.size) return finish()
        val previous = state.step
        val step = state.steps[index]
        state = state.copy(
            stepIndex = index,
            phase = PlayerPhase.WORK,
            countdown = if (step.isTimed) Countdown.started(step.exo.value, clock()) else null,
            sideBreak = null,
            sideSwitchDone = false,
            sideHalf = sideHalfFor(step),
            awaitingSideSwitch = false,
            enteringRepCount = false,
            resumeDelay = null,
        )
        return entryEvents(step, previous)
    }

    private fun finish(): List<PlayerEvent> {
        state = state.copy(
            phase = PlayerPhase.FINISHED,
            countdown = null,
            finishedAt = clock(),
            finishedAtWallMs = wallClock(),
            sideBreak = null,
            awaitingSideSwitch = false,
            enteringRepCount = false,
            resumeDelay = null,
        )
        return listOf(PlayerEvent.SessionFinished)
    }

    private fun entryEvents(step: PlayerStep, previous: PlayerStep?): List<PlayerEvent> = buildList {
        val kind = step.exo.meta
        if (kind != null && previous?.exo?.meta != kind) add(PlayerEvent.FlexStarted(kind))
        if (step.isFirstSet) add(PlayerEvent.ExerciseStarted(step.exoIndex, step.exo.name))
        if (step.exo.sets > 1 && step.isLastSet) add(PlayerEvent.LastSet)
    }

    private fun sideHalfFor(step: PlayerStep): Int? = if (!step.isTimed && step.exo.sides == true) 1 else null

    companion object {
        /** Bips sur les 3 dernières secondes. */
        const val BEEP_SECONDS = 3

        /** Pause « Changez de côté » à mi-temps d'un exercice `sides` chronométré (`SIDE_SWITCH_SEC`). */
        const val SIDE_SWITCH_SEC = 5

        /** Bips des 2 dernières secondes de la pause de côté. */
        const val SIDE_BREAK_BEEP_SECONDS = 2

        /** Délai de reprise en sortant des conseils (`RESUME_DELAY_SEC`). */
        const val RESUME_DELAY_SEC = 3

        /** Pas des boutons « −15 s / +15 s » de la PWA. */
        const val REST_ADJUST_STEP = 15

        /** Plancher de `adjustRest` dans la PWA (`Math.max(5, …)`). */
        const val MIN_REST_AFTER_ADJUST = 5

        /** `Math.round(ms / 1000)` pour un reste positif ou nul. */
        fun roundSeconds(ms: Long): Int = ((ms.coerceAtLeast(0) + 500) / 1000).toInt()

        /** `formatTime` de la PWA : « mm:ss » (les minutes peuvent dépasser 59). */
        fun formatTime(seconds: Int): String {
            val s = seconds.coerceAtLeast(0)
            return "%02d:%02d".format(java.util.Locale.ROOT, s / 60, s % 60)
        }
    }
}
