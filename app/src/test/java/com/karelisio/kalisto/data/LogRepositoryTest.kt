package com.karelisio.kalisto.data

import com.karelisio.kalisto.domain.AppData
import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Log
import com.karelisio.kalisto.domain.LogExo
import com.karelisio.kalisto.exchange.TestSupport
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Écritures du suivi : ajout, suppression annulable, « Tout supprimer » annulable. */
class LogRepositoryTest {

    private fun log(id: String, name: String = "Séance $id") = Log(
        id, name, "2026-12-0${(id.hashCode() and 7) + 1}T10:00:00.000Z",
        listOf(LogExo("Pompes", "💪", ExoType.REPS, 3, 12, true, 3, 12)),
    )

    private fun repo(storage: InMemoryStorage) = KalistoRepository(storage, InMemoryBackup(), TestSupport.library)
    private suspend fun logs(storage: InMemoryStorage) = storage.snapshot().logs.orEmpty()

    @Test
    fun `ajout - a la fin, en une ecriture, tel quel s il est deja propre`() = runBlocking {
        val storage = InMemoryStorage(AppData(logs = listOf(log("a"))))
        repo(storage).addLog(log("b"))
        assertEquals(listOf(log("a"), log("b")), logs(storage))
        assertEquals(1, storage.replaceCount)
    }

    @Test
    fun `ajout - bornes de cleanLog appliquees`() = runBlocking {
        val storage = InMemoryStorage()
        val dirty = log("x").copy(sessionName = "  ", exercises = listOf(LogExo("", "", ExoType.TIME, 3, 30, false, 12_000, -4)))
        repo(storage).addLog(dirty)
        val saved = logs(storage).single()
        assertEquals("Séance", saved.sessionName)
        assertEquals(LogExo("Exercice", "⭐", ExoType.TIME, 3, 30, false, 9999, 0), saved.exercises.single())
    }

    @Test
    fun `suppression puis annulation - meme position, doublons d id respectes`() = runBlocking {
        val dup = log("", "Sans id")
        val storage = InMemoryStorage(AppData(logs = listOf(log("a"), dup, log("b"), dup)))
        val r = repo(storage)
        val removed = r.deleteLog(3, dup)!!
        assertEquals(3, removed.index)
        assertEquals(listOf(log("a"), dup, log("b")), logs(storage))
        r.restoreLog(removed.item, removed.index)
        assertEquals(listOf(log("a"), dup, log("b"), dup), logs(storage))
    }

    @Test
    fun `suppression - position perimee, l entree attendue est retrouvee, absente, rien`() = runBlocking {
        val storage = InMemoryStorage(AppData(logs = listOf(log("a"), log("b"), log("c"))))
        val r = repo(storage)
        assertEquals(1, r.deleteLog(0, log("b"))!!.index)
        assertEquals(listOf(log("a"), log("c")), logs(storage))
        assertNull(r.deleteLog(0, log("zzz")))
        assertEquals(2, logs(storage).size)
    }

    @Test
    fun `annulation - position bornee a la taille actuelle`() = runBlocking {
        val storage = InMemoryStorage(AppData(logs = listOf(log("a"))))
        repo(storage).restoreLog(log("b"), 10)
        assertEquals(listOf(log("a"), log("b")), logs(storage))
    }

    @Test
    fun `tout supprimer puis annuler - l ancien suivi revient devant les ajouts recents`() = runBlocking {
        val storage = InMemoryStorage(AppData(logs = listOf(log("a"), log("b"))))
        val r = repo(storage)
        val previous = r.clearLogs()
        assertEquals(listOf(log("a"), log("b")), previous)
        assertEquals(emptyList<Log>(), logs(storage))
        r.addLog(log("c"))
        r.restoreLogs(previous)
        assertEquals(listOf(log("a"), log("b"), log("c")), logs(storage))
    }

    @Test
    fun `tout supprimer sur un suivi vide - aucune ecriture`() = runBlocking {
        val storage = InMemoryStorage()
        val r = repo(storage)
        assertEquals(emptyList<Log>(), r.clearLogs())
        r.restoreLogs(emptyList())
        assertEquals(0, storage.replaceCount)
    }
}
