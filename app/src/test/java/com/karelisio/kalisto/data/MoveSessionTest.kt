package com.karelisio.kalisto.data

import com.karelisio.kalisto.domain.AppData
import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.SessionExo
import com.karelisio.kalisto.exchange.TestSupport
import com.karelisio.kalisto.ui.sessions.applyOrder
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Réordonnancement des séances (flèches ↑↓ de la version material-design, glisser). */
class MoveSessionTest {

    private fun session(id: String) = Session(id, "Séance $id", exos = listOf(SessionExo("pushup", "Pompes", "💪", ExoType.REPS, 3, 12, 60)))

    private fun setup(): Pair<InMemoryStorage, KalistoRepository> {
        val storage = InMemoryStorage(AppData(sessions = listOf("a", "b", "c", "d").map(::session)))
        return storage to KalistoRepository(storage, InMemoryBackup(), TestSupport.library)
    }

    private suspend fun ids(storage: InMemoryStorage) = storage.snapshot().sessions.orEmpty().map { it.id }

    @Test
    fun `deplacer une seance - ordre persistant, une seule ecriture`() = runBlocking {
        val (storage, repo) = setup()
        assertTrue(repo.moveSession("a", 2))
        assertEquals(listOf("b", "c", "a", "d"), ids(storage))
        assertEquals(1, storage.replaceCount)
        assertTrue(repo.moveSession("d", 0))
        assertEquals(listOf("d", "b", "c", "a"), ids(storage))
        // Export dans le nouvel ordre.
        val exported = Json.parseToJsonElement(repo.export()).jsonObject.getValue("sessions").jsonArray
        assertEquals(listOf("d", "b", "c", "a"), exported.map { it.jsonObject.getValue("id").jsonPrimitive.content })
    }

    @Test
    fun `bornes - position bornee, seance absente ou immobile`() = runBlocking {
        val (storage, repo) = setup()
        assertTrue(repo.moveSession("b", 99))
        assertEquals(listOf("a", "c", "d", "b"), ids(storage))
        assertTrue(repo.moveSession("b", -5))
        assertEquals(listOf("b", "a", "c", "d"), ids(storage))
        assertFalse(repo.moveSession("b", 0))
        assertFalse(repo.moveSession("zz", 1))
        assertEquals(2, storage.replaceCount)
    }

    @Test
    fun `ordre de glisser applique a l affichage, nouvelles seances a la fin`() {
        val list = listOf("a", "b", "c").map(::session)
        assertEquals(listOf("c", "a", "b"), applyOrder(list, listOf("c", "a", "b")).map { it.id })
        assertEquals(listOf("b", "a", "c"), applyOrder(list, listOf("b", "a")).map { it.id })
        assertEquals(listOf("a", "b"), applyOrder(list.take(2), listOf("c", "a", "b")).map { it.id })
    }
}
