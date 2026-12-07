package com.karelisio.kalisto.player.review

import com.karelisio.kalisto.domain.Feeling
import com.karelisio.kalisto.domain.Log
import com.karelisio.kalisto.domain.LogExo
import com.karelisio.kalisto.domain.LogReview
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.SessionExo
import com.karelisio.kalisto.exchange.Clean
import com.karelisio.kalisto.exchange.ExchangeFormat
import com.karelisio.kalisto.exchange.Js
import kotlin.math.max

/**
 * Réponse du bilan pour un exercice (`player.review[i]` de la version material-design) :
 * « Comme prévu » ([detailed] faux) ou détail série par série ([reps] : texte saisi, une case
 * par série, préremplie avec l'objectif), lu comme la PWA (`parseInt`) à l'enregistrement.
 */
data class ReviewAnswer(val detailed: Boolean, val reps: List<String>) {

    /** `completed` de `saveReview` : comme prévu, ou chaque série au moins à l'objectif. */
    fun completed(exo: SessionExo): Boolean = !detailed || reps.all { SessionReview.readCount(it) >= exo.value }

    companion object {
        /** `startSession` : comme prévu, une case par série (au moins une) valant l'objectif. */
        fun initial(exo: SessionExo) = ReviewAnswer(false, List(max(1, exo.sets)) { exo.value.toString() })
    }
}

/** Bilan de fin de séance et entrée de suivi au format material-design (`saveReview`). */
object SessionReview {

    const val LOG_ID_PREFIX = "log_"

    /** Une réponse par exercice de la séance jouée, échauffement / étirements compris (`player.review`). */
    fun initialAnswers(session: Session): List<ReviewAnswer> = session.exos.map(ReviewAnswer::initial)

    /**
     * Séance et réponses sans l'échauffement ni les étirements automatiques (`!e.meta`) : ce que
     * le bilan affiche et enregistre. Si des fentes ont été retirées de la copie jouée, l'index
     * dans la séance enregistrée se retrouve par [com.karelisio.kalisto.domain.Lunges.savedIndex].
     */
    fun withoutFlex(session: Session, answers: List<ReviewAnswer>): Pair<Session, List<ReviewAnswer>> {
        require(answers.size == session.exos.size) { "une réponse par exercice" }
        val kept = session.exos.indices.filter { session.exos[it].meta == null }
        return session.copy(exos = kept.map(session.exos::get)) to kept.map(answers::get)
    }

    /**
     * `Math.max(0, parseInt(v) || 0)`, plafonné à [Clean.MAX_VAL] pour que l'entrée passe
     * `cleanLog` sans modification (la PWA ne plafonnait pas, son import le fait).
     */
    fun readCount(text: String): Int {
        val n = Js.parseInt(text)
        return if (n.isNaN() || n <= 0) 0 else minOf(n, Clean.MAX_VAL.toDouble()).toInt()
    }

    /** `completed` de chaque exercice (progression suggérée). */
    fun completed(session: Session, answers: List<ReviewAnswer>): List<Boolean> =
        session.exos.zip(answers).map { (e, a) -> a.completed(e) }

    /** Séries réellement faites selon le bilan (compteur animé) : séries non nulles si détaillé. */
    fun setsDone(session: Session, answers: List<ReviewAnswer>): Int =
        session.exos.zip(answers).filter { it.first.meta == null }
            .sumOf { (e, a) -> if (a.detailed) a.reps.count { readCount(it) > 0 } else e.sets }

    /**
     * `saveReview` : `{id: 'log_' + Date.now(), sessionName, dateISO: toISOString(), exercises,
     * feeling, note}` ; par exercice, l'objectif, `completed` et `reps` (valeur par série si
     * détaillé, sinon null). [feeling] et [note] : ressenti et note du bilan (facultatifs).
     * L'échauffement et les étirements automatiques (`meta`) ne sont pas enregistrés.
     */
    fun buildLog(
        session: Session,
        answers: List<ReviewAnswer>,
        now: java.time.Instant,
        feeling: Feeling? = null,
        note: String = "",
    ): Log {
        require(answers.size == session.exos.size) { "une réponse par exercice" }
        return Log(
            id = LOG_ID_PREFIX + now.toEpochMilli(),
            sessionName = session.name,
            dateISO = ExchangeFormat.isoString(now),
            exercises = session.exos.zip(answers).filter { it.first.meta == null }.map { (e, a) ->
                LogExo(
                    name = e.name,
                    icon = e.icon,
                    type = e.type,
                    plannedSets = e.sets,
                    plannedVal = e.value,
                    completed = a.completed(e),
                    reps = if (a.detailed) a.reps.map(::readCount) else null,
                    hasReps = true,
                )
            },
            review = LogReview(feeling, Js.trim(note).take(Clean.MAX_NOTE)),
        )
    }
}
