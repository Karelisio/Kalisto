package com.karelisio.kalisto.ui.transfer

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalResources
import com.karelisio.kalisto.R
import com.karelisio.kalisto.data.KalistoRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Bandeau « Annuler l'import / Garder », partagé par les Séances et les Réglages. */
class ImportUndoActions(private val repository: KalistoRepository, private val scope: CoroutineScope) {

    val visible: StateFlow<Boolean> = repository.importUndoVisible
        .stateIn(scope, SharingStarted.WhileSubscribed(5_000), false)

    private val results = Channel<Boolean>(Channel.BUFFERED)

    /** Vrai : import annulé ; faux : copie d'avant l'import illisible, rien n'a changé. */
    val undone: Flow<Boolean> = results.receiveAsFlow()

    fun undo() {
        scope.launch { results.send(repository.undoImport()) }
    }

    fun keep() {
        scope.launch { repository.hideUndo() }
    }
}

/** Confirme le résultat de « Annuler l'import » dans la Snackbar de l'écran. */
@Composable
fun ImportUndoMessages(actions: ImportUndoActions, snackbar: SnackbarHostState) {
    val resources = LocalResources.current
    LaunchedEffect(actions) {
        actions.undone.collect { ok ->
            snackbar.showSnackbar(resources.getString(if (ok) R.string.import_undone else R.string.import_undo_unreadable))
        }
    }
}
