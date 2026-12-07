package com.karelisio.kalisto.exchange

import com.karelisio.kalisto.domain.AppData
import com.karelisio.kalisto.domain.CustomExo
import com.karelisio.kalisto.domain.Log
import com.karelisio.kalisto.domain.Session

/** Mode d'application d'un import. */
enum class ImportMode {
    /** Chaque section présente remplace la section actuelle (comme `applyData` de la PWA). */
    REPLACE,

    /** Fusion sans perte avec les données actuelles (voir [ImportMerge.merge]). */
    MERGE,
}

/** Règles de fusion d'un import avec les données actuelles (logique pure, testable). */
class ImportMerge(private val clean: Clean, private val libraryIds: Collection<String>) {

    /**
     * Sections à écrire pour appliquer [imported] sur [current] (toutes sections présentes).
     * - REPLACE : sections présentes de l'import, telles quelles.
     * - MERGE : séances et exercices perso dédoublonnés par id (l'importé remplace l'existant
     *   de même id ; ordre : existants puis nouveaux), suivi complété des entrées absentes
     *   (id non vide inconnu ; sans id : sauf doublon strictement identique), réglages et
     *   équipement importés s'ils sont présents ; ids rendus uniques ensuite.
     */
    fun resolve(current: AppData, imported: AppData, mode: ImportMode): AppData = when (mode) {
        ImportMode.REPLACE -> imported
        ImportMode.MERGE -> AppData(
            sessions = imported.sessions?.let { mergeSessions(current.sessions.orEmpty(), it) },
            customExos = imported.customExos?.let { mergeCustomExos(current.customExos.orEmpty(), it) },
            settings = imported.settings,
            equipment = imported.equipment,
            logs = imported.logs?.let { mergeLogs(current.logs.orEmpty(), it) },
            absentSettings = imported.absentSettings,
        )
    }

    fun mergeSessions(current: List<Session>, imported: List<Session>): List<Session> {
        val merged = mergeById(current, imported) { it.id }
        val ids = clean.uniqueIdStrings(merged.map { it.id }, "s_", emptyList())
        return merged.mapIndexed { i, s -> if (s.id == ids[i]) s else s.copy(id = ids[i]) }
    }

    fun mergeCustomExos(current: List<CustomExo>, imported: List<CustomExo>): List<CustomExo> {
        val merged = mergeById(current, imported) { it.id }
        val ids = clean.uniqueIdStrings(merged.map { it.id }, "custom_", libraryIds)
        return merged.mapIndexed { i, e -> if (e.id == ids[i]) e else e.copy(id = ids[i]) }
    }

    fun mergeLogs(current: List<Log>, imported: List<Log>): List<Log> {
        val knownIds = current.mapNotNullTo(HashSet()) { it.id.ifEmpty { null } }
        val known = current.toHashSet()
        val added = imported.filter { log ->
            if (log.id.isNotEmpty()) log.id !in knownIds else log !in known
        }
        return current + added
    }

    /**
     * Existants (remplacés par l'importé de même id), puis les autres importés. Les ids
     * importés sont déjà uniques (sortie de cleanData) ; un doublon éventuel est gardé en
     * plus (son id sera régénéré) plutôt que perdu.
     */
    private fun <T> mergeById(current: List<T>, imported: List<T>, id: (T) -> String): List<T> {
        val firstImport = LinkedHashMap<String, Int>()
        imported.forEachIndexed { i, e -> firstImport.putIfAbsent(id(e), i) }
        val usedImports = HashSet<Int>()
        val replaced = current.map { e ->
            val i = firstImport[id(e)]
            if (i != null && usedImports.add(i)) imported[i] else e
        }
        return replaced + imported.filterIndexed { i, _ -> i !in usedImports }
    }
}
