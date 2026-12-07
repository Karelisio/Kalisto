package com.karelisio.kalisto.ui

import com.karelisio.kalisto.data.KalistoRepository
import com.karelisio.kalisto.domain.Equipment
import com.karelisio.kalisto.domain.Exercise
import com.karelisio.kalisto.ui.exercises.TipsContext
import com.karelisio.kalisto.ui.sessions.exerciseIndex
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Bibliothèque complète (intégrés + perso) et équipement possédé, pour listes et fiches.
 * [flex] : échauffement et étirements (version material-design), non listés mais retrouvés
 * par [exercise] pour les séances qui en contiennent (`w_…`, `s_…`).
 */
data class LibraryUi(
    val exercises: List<Exercise> = emptyList(),
    val equipment: Equipment = Equipment(),
    val genericTips: List<String> = emptyList(),
    val equipmentLabels: Map<String, String> = emptyMap(),
    val flex: List<Exercise> = emptyList(),
) {
    private val byId: Map<String, Exercise> by lazy { exerciseIndex(exercises + flex) }

    fun exercise(id: String): Exercise? = byId[id]

    val tipsContext: TipsContext get() = TipsContext(genericTips, equipmentLabels, equipment)
}

fun KalistoRepository.libraryUi(): Flow<LibraryUi> = combine(customExos, equipment) { custom, eq ->
    LibraryUi(
        exercises = library.catalog(custom),
        equipment = eq,
        genericTips = library.genericTips,
        equipmentLabels = library.equipmentLabels,
        flex = library.flexExercises,
    )
}
