package com.karelisio.kalisto.ui.transfer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karelisio.kalisto.data.KalistoRepository
import com.karelisio.kalisto.exchange.ImportException
import com.karelisio.kalisto.exchange.ImportMode
import com.karelisio.kalisto.exchange.ImportPreview
import com.karelisio.kalisto.transfer.ImportInbox
import com.karelisio.kalisto.transfer.ImportIntents
import com.karelisio.kalisto.transfer.ImportSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class ImportStep { Sources, Working, Preview, Done }

data class ImportUiState(
    val step: ImportStep = ImportStep.Sources,
    /** Texte collé dans le champ multi-ligne. */
    val text: String = "",
    /** Motif du refus (message de [ImportException]), affiché sous les sources. */
    val error: String? = null,
    /** Le texte du presse-papiers n'est pas un export : invitation à le vérifier dans le champ. */
    val pastedNotExport: Boolean = false,
    val preview: ImportPreview? = null,
    /** Rien à perdre : un seul bouton « Importer » (remplace). */
    val silent: Boolean = true,
)

/**
 * Écran d'import : sources (lien, fichier, presse-papiers, texte) → résumé → confirmation.
 * Consomme les demandes reçues par l'activité ([ImportInbox]).
 *
 * @param readUri lecture d'un `content://` (ContentResolver), lève [ImportException].
 */
class ImportViewModel(
    private val repository: KalistoRepository,
    inbox: ImportInbox,
    private val readUri: suspend (String) -> String,
) : ViewModel() {

    private val _state = MutableStateFlow(ImportUiState())
    val state: StateFlow<ImportUiState> = _state.asStateFlow()

    private var job: Job? = null

    init {
        viewModelScope.launch {
            inbox.pending.filterNotNull().collect { inbox.take()?.let(::handle) }
        }
    }

    fun onTextChange(text: String) = _state.update { it.copy(text = text, error = null, pastedNotExport = false) }

    fun submitText() {
        val text = _state.value.text
        if (text.isNotBlank()) handle(ImportSource.Text(text))
    }

    /** Fichier choisi dans le sélecteur. */
    fun onFilePicked(uri: String) = handle(ImportSource.Uri(uri))

    /** Texte lu dans le presse-papiers (au toucher) : résumé direct s'il ressemble à un export. */
    fun onPasted(text: String) {
        if (ImportIntents.looksLikeExport(text)) {
            handle(ImportSource.Text(text))
        } else {
            _state.update { it.copy(step = ImportStep.Sources, text = text, error = null, pastedNotExport = true) }
        }
    }

    fun handle(source: ImportSource) {
        job?.cancel()
        _state.update { it.copy(step = ImportStep.Working, error = null, pastedNotExport = false, preview = null) }
        job = viewModelScope.launch {
            try {
                val text = when (source) {
                    is ImportSource.Payload -> source.text
                    is ImportSource.Text -> source.text
                    is ImportSource.Uri -> readUri(source.uri)
                }
                val preview = withContext(Dispatchers.Default) { repository.parseImport(text) }
                val silent = repository.canReplaceSilently()
                _state.update { it.copy(step = ImportStep.Preview, preview = preview, silent = silent) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: ImportException) {
                refuse(e.message)
            } catch (_: Exception) {
                refuse(null)
            }
        }
    }

    /** Confirmation : remplace ou fusionne (sauvegarde d'annulation faite par le dépôt). */
    fun confirm(mode: ImportMode) {
        val preview = _state.value.preview ?: return
        if (_state.value.step != ImportStep.Preview) return
        _state.update { it.copy(step = ImportStep.Working) }
        job = viewModelScope.launch {
            try {
                repository.applyImport(preview.data, mode)
                _state.update { it.copy(step = ImportStep.Done, text = "") }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _state.update { it.copy(step = ImportStep.Preview) }
                refuse(null)
            }
        }
    }

    /** Retour du résumé aux sources (« Annuler » sur la confirmation). */
    fun backToSources() = _state.update { it.copy(step = ImportStep.Sources, preview = null) }

    private fun refuse(message: String?) {
        _state.update { it.copy(step = ImportStep.Sources, preview = null, error = message ?: "") }
    }
}
