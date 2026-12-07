package com.karelisio.kalisto.data

import com.karelisio.kalisto.domain.AppData
import com.karelisio.kalisto.domain.CustomExo
import com.karelisio.kalisto.domain.Equipment
import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.SessionExo
import com.karelisio.kalisto.domain.Settings
import com.karelisio.kalisto.exchange.ImportException
import com.karelisio.kalisto.exchange.TestSupport
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** Écritures des écrans : séances, exercices perso, réglages ; positions et ids. */
class EditRepositoryTest {

    private val library = TestSupport.library

    private fun exo(name: String = "Pompes", sets: Int = 3) = SessionExo("pushup", name, "💪", ExoType.REPS, sets, 12, 60)
    private fun session(id: String, restBetween: Double? = null) =
        Session(id, "Séance $id", restBetween = restBetween, exos = listOf(exo()))
    private fun custom(id: String, name: String = "Perso $id") = CustomExo(id, name, "Cardio", ExoType.REPS, "⭐", 3, 12, 45)

    /** Générateur d'ids prévisible : renvoie d'abord [first] puis id1, id2… */
    private class Ids(vararg first: String) {
        private val queue = ArrayDeque(first.toList())
        private var n = 0
        fun next(prefix: String): String = queue.removeFirstOrNull() ?: "$prefix${++n}"
    }

    private fun repo(storage: InMemoryStorage, ids: Ids = Ids()) =
        KalistoRepository(storage, InMemoryBackup(), library, newId = ids::next)

    private suspend fun sessions(storage: InMemoryStorage) = storage.snapshot().sessions.orEmpty()

    @Test
    fun `nouvelle seance - id s_ unique genere et ajoutee a la fin`() = runBlocking<Unit> {
        // Le générateur propose d'abord un id déjà pris : il doit être écarté.
        val storage = InMemoryStorage(AppData(sessions = listOf(session("a"), session("s_1"))))
        val id = repo(storage, Ids("s_1")).saveSession(Session("", "Nouvelle", exos = listOf(exo())))
        assertEquals("s_2", id)
        assertEquals(listOf("a", "s_1", "s_2"), sessions(storage).map { it.id })
        assertEquals(1, storage.replaceCount)
    }

    @Test
    fun `edition - remplacee a sa place, restBetween conserve`() = runBlocking<Unit> {
        val storage = InMemoryStorage(AppData(sessions = listOf(session("a"), session("b", restBetween = 15.0), session("c"))))
        val r = repo(storage)
        r.saveSession(Session("b", "Renommée", restBetween = 15.0, exos = listOf(exo("Squats", 4), exo())))
        val list = sessions(storage)
        assertEquals(listOf("a", "b", "c"), list.map { it.id })
        assertEquals("Renommée", list[1].name)
        assertEquals(15.0, list[1].restBetween)
        assertEquals(listOf("Squats", "Pompes"), list[1].exos.map { it.name })
    }

    @Test
    fun `bornes de cleanSession appliquees`() = runBlocking<Unit> {
        val storage = InMemoryStorage()
        val r = repo(storage)
        val id = r.saveSession(
            Session("", "   ", exos = listOf(SessionExo("pushup", "Pompes", "💪", ExoType.REPS, 500, 0, 99999))),
        )
        val saved = sessions(storage).single { it.id == id }
        assertEquals("Séance sans nom", saved.name)
        assertEquals(99, saved.exos[0].sets)
        assertEquals(1, saved.exos[0].value)
        assertEquals(3600, saved.exos[0].rest)
        try {
            r.saveSession(Session("", "Vide", exos = emptyList()))
            fail("séance sans exercice acceptée")
        } catch (_: IllegalArgumentException) {
        }
    }

    @Test
    fun `suppression puis annulation - meme seance a la meme position`() = runBlocking<Unit> {
        val original = listOf(session("a"), session("b", restBetween = 30.0), session("c"))
        val storage = InMemoryStorage(AppData(sessions = original))
        val r = repo(storage)
        val removed = r.deleteSession("b")!!
        assertEquals(1, removed.index)
        assertEquals(listOf("a", "c"), sessions(storage).map { it.id })
        r.restoreSession(removed.item, removed.index)
        assertEquals(original, sessions(storage))
        assertNull(r.deleteSession("absente"))
    }

    @Test
    fun `annulation apres d autres suppressions - position bornee, pas de doublon`() = runBlocking<Unit> {
        val storage = InMemoryStorage(AppData(sessions = listOf(session("a"), session("b"), session("c"))))
        val r = repo(storage)
        val c = r.deleteSession("c")!!
        r.deleteSession("a")
        r.restoreSession(c.item, c.index) // index 2 > taille 1 → à la fin
        assertEquals(listOf("b", "c"), sessions(storage).map { it.id })
        r.restoreSession(c.item, 0) // déjà présente : déplacée, jamais dupliquée
        assertEquals(listOf("c", "b"), sessions(storage).map { it.id })
    }

    @Test
    fun `exercice perso - id custom_ distinct des exercices integres et des perso existants`() = runBlocking<Unit> {
        val storage = InMemoryStorage(AppData(customExos = listOf(custom("custom_1"))))
        // Propositions : un id d'EXO_LIB, puis un id perso existant, puis un libre.
        val r = repo(storage, Ids("pushup", "custom_1"))
        val id = r.saveCustomExo(custom("", "Pompes archer"))
        assertFalse(id in library.exerciseIds)
        assertNotEquals("custom_1", id)
        assertTrue(id.startsWith("custom_"))
        assertEquals(listOf("custom_1", id), storage.snapshot().customExos!!.map { it.id })
    }

    @Test
    fun `exercice perso - bornes de cleanCustomExo, edition en place, nom obligatoire`() = runBlocking<Unit> {
        val storage = InMemoryStorage(AppData(customExos = listOf(custom("custom_a"), custom("custom_b"))))
        val r = repo(storage)
        r.saveCustomExo(
            custom("custom_a", "  Renommé  ").copy(
                cat = "", sets = 0, value = 100000, rest = -5, equip = "trampoline",
                muscles = (1..20).map { "M$it" }, tips = listOf("", "Conseil"),
            ),
        )
        val a = storage.snapshot().customExos!!.first()
        assertEquals("custom_a", a.id)
        assertEquals("Renommé", a.name)
        assertEquals("Personnalisé", a.cat)
        assertEquals(1, a.sets)
        assertEquals(9999, a.value)
        assertEquals(0, a.rest)
        assertNull(a.equip)
        assertEquals(12, a.muscles.size)
        assertEquals(listOf("Conseil"), a.tips)
        try {
            r.saveCustomExo(custom("", "   "))
            fail("nom vide accepté")
        } catch (_: ImportException) {
        }
    }

    @Test
    fun `exercice perso - suppression annulable a sa position`() = runBlocking<Unit> {
        val original = listOf(custom("custom_a"), custom("custom_b").copy(equip = "bands", level = "Débutant"), custom("custom_c"))
        val storage = InMemoryStorage(AppData(customExos = original))
        val r = repo(storage)
        val removed = r.deleteCustomExo("custom_b")!!
        assertEquals(listOf("custom_a", "custom_c"), storage.snapshot().customExos!!.map { it.id })
        r.restoreCustomExo(removed.item, removed.index)
        assertEquals(original, storage.snapshot().customExos)
    }

    @Test
    fun `reglages et equipement - lecture modification ecriture`() = runBlocking<Unit> {
        val storage = InMemoryStorage()
        val r = repo(storage)
        r.updateSettings { it.copy(tts = false) }
        r.updateEquipment { it.copy(bands = true) }
        assertEquals(Settings(tts = false), storage.snapshot().settings)
        assertEquals(Equipment(bands = true), storage.snapshot().equipment)
    }
}
