package com.karelisio.kalisto.player.engine

import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.SessionExo

/** Une série d'un exercice : `{exoIndex, setIndex, exo}` de `flattenSteps` (PWA). */
data class PlayerStep(val exoIndex: Int, val setIndex: Int, val exo: SessionExo) {
    val isFirstSet: Boolean get() = setIndex == 0
    val isLastSet: Boolean get() = setIndex == exo.sets - 1
    val isTimed: Boolean get() = exo.type == ExoType.TIME
}

object PlayerSteps {
    /**
     * `flattenSteps` : une étape par série, exercice après exercice, dans l'ordre de la séance.
     * Le repos n'est pas une étape : il suit chaque série sauf la toute dernière de la séance
     * (y compris entre deux exercices, avec le repos de l'exercice qui se termine).
     */
    fun flatten(session: Session): List<PlayerStep> =
        session.exos.flatMapIndexed { ei, exo -> (0 until exo.sets).map { s -> PlayerStep(ei, s, exo) } }
}
