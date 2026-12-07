package com.karelisio.kalisto.library

import com.karelisio.kalisto.exchange.Clean
import com.karelisio.kalisto.exchange.TestSupport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseLibraryTest {

    private val library = TestSupport.library

    @Test
    fun `charge les 38 exercices de la PWA avec des ids uniques`() {
        assertEquals(38, library.exercises.size)
        assertEquals(38, library.exerciseIds.toSet().size)
        val pushup = library.exercise("pushup")!!
        assertEquals("Pompes", pushup.name)
        assertEquals(12, pushup.value)
        assertTrue(pushup.tips.isNotEmpty() && pushup.muscles.isNotEmpty())
        assertTrue(library.exercises.any { it.equip != null && it.level != null })
        assertTrue(library.exercises.any { it.bandTip != null })
    }

    @Test
    fun `six seances par defaut aux ids de la PWA`() {
        assertEquals(listOf("s_full", "s_push", "s_pull", "s_legs", "s_hiit", "s_abs"), library.defaultSessions.map { it.id })
        library.defaultSessions.forEach { s ->
            assertTrue(s.exos.isNotEmpty())
            s.exos.forEach { assertTrue("${it.libId} doit exister", library.exercise(it.libId) != null) }
        }
        // Surcharge de defaultSessions() : pick('pushup', {val:10}) dans « Full Body ».
        assertEquals(10, library.defaultSessions[0].exos.first { it.libId == "pushup" }.value)
    }

    @Test
    fun `equipement et conseils generiques`() {
        assertEquals(Clean.EQUIPMENT_KEYS, library.equipmentLabels.keys.toList())
        assertEquals(Clean.EQUIPMENT_KEYS, library.equipmentNotes.keys.toList())
        assertEquals("Barre de traction", library.equipmentLabels["pullupBar"])
        assertEquals(4, library.genericTips.size)
    }
}
