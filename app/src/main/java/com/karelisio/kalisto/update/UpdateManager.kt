package com.karelisio.kalisto.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.provider.Settings
import androidx.core.net.toUri
import com.karelisio.kalisto.R
import com.karelisio.kalisto.data.prefs.PreferencesStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import java.io.File

/** État de la mise à jour in-app, affiché par la feuille de mise à jour. */
sealed interface UpdateState {
    data object Idle : UpdateState
    data class Available(val release: ReleaseInfo) : UpdateState
    /** « Installer des applis inconnues » refusé : expliquer et ouvrir le réglage. */
    data class NeedsInstallPermission(val release: ReleaseInfo) : UpdateState
    /** [progress] 0..1, ou null si la taille est inconnue. */
    data class Downloading(val release: ReleaseInfo, val progress: Float?) : UpdateState
    data class Installing(val release: ReleaseInfo) : UpdateState
    data class Failed(val release: ReleaseInfo, val message: String) : UpdateState
}

/** Résultat d'une recherche manuelle sans mise à jour à proposer. */
enum class UpdateCheckResult { UP_TO_DATE, FAILED }

/**
 * Vérifie la dernière GitHub Release (au plus toutes les 6 h au lancement), télécharge l'APK
 * et l'installe avec PackageInstaller.
 *
 * @param automatic faux en debug : pas de vérification réseau au lancement (tests, émulateur).
 */
class UpdateManager(
    context: Context,
    private val prefs: PreferencesStore,
    private val installed: AppVersion,
    private val scope: CoroutineScope,
    private val automatic: Boolean,
    private val fetchLatest: suspend () -> String? = GitHubReleases::fetchLatest,
    private val now: () -> Long = System::currentTimeMillis,
) {
    private val appContext = context.applicationContext

    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state: StateFlow<UpdateState> = _state.asStateFlow()

    private val checkResults = Channel<UpdateCheckResult>(Channel.CONFLATED)

    /** Réponses des recherches manuelles (« à jour », « impossible de vérifier »). */
    val manualCheckResults: Flow<UpdateCheckResult> = checkResults.receiveAsFlow()

    private var checkJob: Job? = null
    private var downloadJob: Job? = null

    /** Lancement de l'appli : vérification silencieuse si la dernière date d'au moins 6 h. */
    fun checkOnLaunch() {
        if (!automatic) return
        check(force = false)
    }

    /** « Rechercher une mise à jour » (Réglages) : ignore le délai et la version ignorée. */
    fun checkNow() = check(force = true)

    private fun check(force: Boolean) {
        if (checkJob?.isActive == true || _state.value !is UpdateState.Idle) return
        checkJob = scope.launch {
            if (!UpdatePolicy.shouldCheck(prefs.lastUpdateCheck(), now(), force)) return@launch
            prefs.setLastUpdateCheck(now())
            val release = fetchLatest()?.let(ReleaseParser::parse)
            when {
                release != null && UpdatePolicy.shouldOffer(release, installed, prefs.ignoredUpdate(), force) ->
                    _state.value = UpdateState.Available(release)
                !force -> Unit // échec ou rien de neuf : silencieux
                release == null -> checkResults.trySend(UpdateCheckResult.FAILED)
                else -> checkResults.trySend(UpdateCheckResult.UP_TO_DATE)
            }
        }
    }

    /** « Plus tard » : la version n'est plus proposée automatiquement jusqu'à la suivante. */
    fun later() {
        val release = releaseOf(_state.value) ?: return
        downloadJob?.cancel()
        _state.value = UpdateState.Idle
        scope.launch { prefs.setIgnoredUpdate(release.tag) }
    }

    /** Ferme la feuille sans rien mémoriser (erreur, retour). */
    fun dismiss() {
        downloadJob?.cancel()
        _state.value = UpdateState.Idle
    }

    /** « Mettre à jour » : vérifie l'autorisation d'installer, télécharge puis installe. */
    fun start() {
        val release = releaseOf(_state.value) ?: return
        if (downloadJob?.isActive == true) return
        if (!appContext.packageManager.canRequestPackageInstalls()) {
            _state.value = UpdateState.NeedsInstallPermission(release)
            return
        }
        downloadJob = scope.launch { downloadAndInstall(release) }
    }

    /** Retour des réglages système : reprend si l'autorisation vient d'être accordée. */
    fun onResume() {
        val s = _state.value
        if (s is UpdateState.NeedsInstallPermission && appContext.packageManager.canRequestPackageInstalls()) {
            _state.value = UpdateState.Available(s.release)
            start()
        }
    }

    /** Réglage « Installer des applis inconnues » de Kalisto. */
    fun installPermissionIntent(): Intent =
        Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, "package:${appContext.packageName}".toUri())

    private suspend fun downloadAndInstall(release: ReleaseInfo) {
        val asset = release.asset ?: return
        val dir = File(appContext.cacheDir, "updates").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() } // anciens téléchargements
        val apk = File(dir, "kalisto-${release.tag}.apk")
        _state.value = UpdateState.Downloading(release, 0f)
        try {
            val written = GitHubReleases.download(asset.url, apk, asset.size) { progress ->
                _state.value = UpdateState.Downloading(release, progress)
            }
            if (asset.size > 0 && written != asset.size) {
                fail(release, R.string.update_error_incomplete)
                return
            }
            if (!UpdateInstaller.isSamePackage(appContext, apk)) {
                fail(release, R.string.update_error_package)
                return
            }
            _state.value = UpdateState.Installing(release)
            UpdateInstaller.install(appContext, apk)
        } catch (e: CancellationException) {
            apk.delete()
            throw e
        } catch (_: Exception) {
            apk.delete()
            val s = _state.value
            fail(release, if (s is UpdateState.Installing) R.string.update_error_install else R.string.update_error_download)
        }
    }

    /** Statut final transmis par [InstallResultReceiver]. */
    fun onInstallResult(status: Int) {
        val release = releaseOf(_state.value) ?: return
        val message = when (status) {
            PackageInstaller.STATUS_SUCCESS -> {
                _state.value = UpdateState.Idle
                return
            }
            PackageInstaller.STATUS_FAILURE_ABORTED -> {
                // Confirmation système refusée : on repropose simplement la mise à jour.
                _state.value = UpdateState.Available(release)
                return
            }
            PackageInstaller.STATUS_FAILURE_BLOCKED -> R.string.update_error_blocked
            PackageInstaller.STATUS_FAILURE_CONFLICT -> R.string.update_error_conflict
            PackageInstaller.STATUS_FAILURE_INCOMPATIBLE -> R.string.update_error_incompatible
            PackageInstaller.STATUS_FAILURE_INVALID -> R.string.update_error_invalid
            PackageInstaller.STATUS_FAILURE_STORAGE -> R.string.update_error_storage
            else -> R.string.update_error_install
        }
        fail(release, message)
    }

    private fun fail(release: ReleaseInfo, message: Int) {
        _state.value = UpdateState.Failed(release, appContext.getString(message))
    }

    private fun releaseOf(state: UpdateState): ReleaseInfo? = when (state) {
        UpdateState.Idle -> null
        is UpdateState.Available -> state.release
        is UpdateState.NeedsInstallPermission -> state.release
        is UpdateState.Downloading -> state.release
        is UpdateState.Installing -> state.release
        is UpdateState.Failed -> state.release
    }
}
