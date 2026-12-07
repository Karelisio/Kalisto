package com.karelisio.kalisto.data

import com.karelisio.kalisto.domain.AppData
import com.karelisio.kalisto.domain.CustomExo
import com.karelisio.kalisto.domain.Equipment
import com.karelisio.kalisto.domain.Log
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.Settings
import kotlinx.coroutines.flow.Flow

/**
 * Stockage des données de l'appli (Room + DataStore en production, mémoire en test).
 * Abstrait pour tester import, fusion et annulation sans Android.
 */
interface DataStorage {
    val sessions: Flow<List<Session>>
    val customExos: Flow<List<CustomExo>>
    val logs: Flow<List<Log>>
    val settings: Flow<Settings>
    val equipment: Flow<Equipment>
    val importUndoVisible: Flow<Boolean>

    /** État complet : toutes les sections non nulles. */
    suspend fun snapshot(): AppData

    /**
     * Remplace les sections présentes de [data] (null = inchangée). Les listes (séances,
     * exercices perso, suivi) sont écrites en une seule transaction.
     */
    suspend fun replace(data: AppData)

    /** Vrai une fois les séances par défaut semées (jamais re-semées ensuite). */
    suspend fun isInitialized(): Boolean
    suspend fun setInitialized()
    suspend fun setImportUndoVisible(visible: Boolean)
}

/** Copie des données d'avant le dernier import (format d'échange JSON). */
interface BackupStore {
    suspend fun read(): String?
    suspend fun write(text: String)
}
