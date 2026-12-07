package com.karelisio.kalisto.domain

/** Clés d'équipement, dans l'ordre de EQUIPMENT_LABELS de la PWA. */
object EquipmentKeys {
    const val PULLUP_BAR = "pullupBar"
    const val DIP_BAR = "dipBar"
    const val CHAIR = "chair"
    const val BENCH = "bench"
    const val BANDS = "bands"
    val ALL = listOf(PULLUP_BAR, DIP_BAR, CHAIR, BENCH, BANDS)
}

/** `!!equipment[key]` : une clé inconnue compte comme non possédée. */
fun Equipment.owns(key: String): Boolean = when (key) {
    EquipmentKeys.PULLUP_BAR -> pullupBar
    EquipmentKeys.DIP_BAR -> dipBar
    EquipmentKeys.CHAIR -> chair
    EquipmentKeys.BENCH -> bench
    EquipmentKeys.BANDS -> bands
    else -> false
}

fun Equipment.with(key: String, owned: Boolean): Equipment = when (key) {
    EquipmentKeys.PULLUP_BAR -> copy(pullupBar = owned)
    EquipmentKeys.DIP_BAR -> copy(dipBar = owned)
    EquipmentKeys.CHAIR -> copy(chair = owned)
    EquipmentKeys.BENCH -> copy(bench = owned)
    EquipmentKeys.BANDS -> copy(bands = owned)
    else -> this
}

/** `hasEquipment(exo)` de la PWA : sans matériel requis, ou matériel possédé. */
fun Equipment.allows(exercise: Exercise): Boolean = exercise.equip == null || owns(exercise.equip)
