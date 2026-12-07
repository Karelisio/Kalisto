package com.karelisio.kalisto.player.review

import com.karelisio.kalisto.domain.Log
import com.karelisio.kalisto.domain.LogExo
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.SessionExo
import com.karelisio.kalisto.exchange.Clean
import com.karelisio.kalisto.exchange.ExchangeFormat
import com.karelisio.kalisto.exchange.Js
import java.time.Instant

/**
 * Réponse du bilan pour un exercice (`player.review[i]`). Les valeurs réelles restent du
 * texte saisi, lu comme la PWA (`parseInt`) seulement à l'enregistrement.
 */
data class ReviewAnswer(val completed: Boolean, val actualSets: String, val actualVal: String) {
    companion object {
        /** `finishSession` : réussi, valeurs réelles préremplies avec l'objectif. */
        fun initial(exo: SessionExo) = ReviewAnswer(true, exo.sets.toString(), exo.value.toString())
    }
}

/** Bilan de fin de séance et entrée de suivi au format de la PWA (`saveReview`). */
object SessionReview {

    const val LOG_ID_PREFIX = "log_"

    fun initialAnswers(session: Session): List<ReviewAnswer> = session.exos.map(ReviewAnswer::initial)

    /**
     * `Math.max(0, parseInt(v) || 0)`, plafonné à [Clean.MAX_VAL] pour que l'entrée passe
     * `cleanLog` sans modification (la PWA ne plafonnait pas, son import le fait).
     */
    fun readCount(text: String): Int {
        val n = Js.parseInt(text)
        return if (n.isNaN() || n <= 0) 0 else minOf(n, Clean.MAX_VAL.toDouble()).toInt()
    }

    /** Séries réellement faites selon le bilan (compteur animé). */
    fun setsDone(session: Session, answers: List<ReviewAnswer>): Int =
        session.exos.zip(answers).sumOf { (e, a) -> if (a.completed) e.sets else readCount(a.actualSets) }

    /**
     * `saveReview` : `{id: 'log_' + Date.now(), sessionName, dateISO: toISOString(), exercises}`
     * avec, par exercice, l'objectif et le réel (= objectif si réussi).
     */
    fun buildLog(session: Session, answers: List<ReviewAnswer>, now: Instant): Log {
        require(answers.size == session.exos.size) { "une réponse par exercice" }
        return Log(
            id = LOG_ID_PREFIX + now.toEpochMilli(),
            sessionName = session.name,
            dateISO = ExchangeFormat.isoString(now),
            exercises = session.exos.zip(answers).map { (e, a) ->
                LogExo(
                    name = e.name,
                    icon = e.icon,
                    type = e.type,
                    plannedSets = e.sets,
                    plannedVal = e.value,
                    completed = a.completed,
                    actualSets = if (a.completed) e.sets else readCount(a.actualSets),
                    actualVal = if (a.completed) e.value else readCount(a.actualVal),
                )
            },
        )
    }
}
