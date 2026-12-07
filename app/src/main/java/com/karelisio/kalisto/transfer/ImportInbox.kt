package com.karelisio.kalisto.transfer

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate

/**
 * Import reçu par l'activité (lien, partage, fichier) en attente de l'écran d'import.
 * L'interface navigue vers l'écran dès qu'une demande arrive ; l'écran la consomme ([take]).
 */
class ImportInbox {
    private val _pending = MutableStateFlow<ImportSource?>(null)
    val pending: StateFlow<ImportSource?> = _pending.asStateFlow()

    fun offer(source: ImportSource) {
        _pending.value = source
    }

    fun take(): ImportSource? = _pending.getAndUpdate { null }
}
