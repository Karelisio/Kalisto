package com.karelisio.kalisto.domain

/**
 * Option « Éviter les fentes » (`avoidLunges`) appliquée à la séance jouée (`startSession` de la
 * version material-design) : les exercices dont l'exercice source est une fente sont retirés de
 * la COPIE jouée, jamais de la séance enregistrée. Le bilan et le suivi ne voient donc que les
 * exercices joués ; [savedIndex] retrouve, pour la progression, l'exercice de la séance enregistrée.
 */
object Lunges {

    /** `isBlockedExo` : l'exercice source (`getExoById(libId)`) est une fente et l'option est active. */
    fun isBlocked(exo: SessionExo, avoidLunges: Boolean, lookup: (String) -> Exercise?): Boolean =
        avoidLunges && exo.libId.isNotEmpty() && lookup(exo.libId)?.lunge == true

    /** Copie jouée sans les fentes (séance inchangée si l'option est désactivée). */
    fun filter(session: Session, avoidLunges: Boolean, lookup: (String) -> Exercise?): Session =
        if (!avoidLunges) session else session.copy(exos = session.exos.filterNot { isBlocked(it, true, lookup) })

    /**
     * Index dans [saved] de l'exercice [playedIndex] de [played] (séance jouée sans échauffement
     * ni étirements, fentes éventuellement retirées) : [played] est une sous-suite de [saved],
     * alignée de gauche à droite sur des exercices égaux. Les exercices identiques ont la même
     * source, donc sont tous gardés ou tous retirés : l'alignement est exact. Null si
     * [saved] a changé entre-temps au point de ne plus contenir la séance jouée.
     */
    fun savedIndex(saved: Session, played: Session, playedIndex: Int): Int? {
        if (playedIndex !in played.exos.indices) return null
        var j = 0
        played.exos.forEachIndexed { i, exo ->
            while (j < saved.exos.size && saved.exos[j] != exo) j++
            if (j == saved.exos.size) return null
            if (i == playedIndex) return j
            j++
        }
        return null
    }
}
