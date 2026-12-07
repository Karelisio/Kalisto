package com.karelisio.kalisto.data.db

import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Feeling
import com.karelisio.kalisto.domain.Log
import com.karelisio.kalisto.domain.LogExo
import com.karelisio.kalisto.domain.LogReview
import com.karelisio.kalisto.exchange.NativeDataset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Domaine ⇄ lignes Room : ordre (position), ids de suivi vides ou dupliqués, dates. */
class EntityMapperTest {

    private val data = NativeDataset.data

    @Test
    fun `aller-retour domaine lignes sans perte`() {
        val (sessions, sessionExos) = EntityMapper.sessionRows(data.sessions!!)
        assertEquals(data.sessions, EntityMapper.sessions(sessions.reversed(), sessionExos.shuffled()))

        val customs = EntityMapper.customExoRows(data.customExos!!)
        assertEquals(data.customExos, customs.sortedBy { it.position }.map(EntityMapper::customExo))

        val (logs, logExos) = EntityMapper.logRows(data.logs!!)
        assertEquals(data.logs.size, logs.map { it.rowId }.toSet().size) // ids PWA en double : clés distinctes
        assertEquals(data.logs, EntityMapper.logs(logs.shuffled(), logExos.reversed()))
    }

    @Test
    fun `format material-design - reps, actual nullables et bilan distinguent absent, null et vide`() {
        assertTrue(data.logs!!.any { it.review != null } && data.logs.any { l -> l.exercises.any { it.hasReps } })
        val planned = LogExo("Squats", "🦵", ExoType.REPS, 3, 20, true, hasReps = true) // comme prévu : reps null
        val detailed = LogExo("Pompes", "💪", ExoType.REPS, 3, 10, false, reps = listOf(10, 8, 0))
        val web = LogExo("Gainage", "🧘", ExoType.TIME, 3, 30, false, 2, 25) // ancien format
        val both = LogExo("Dips", "💺", ExoType.REPS, 3, 8, false, 2, 6, listOf(8, 6)) // les deux, gardés
        assertEquals("null", EntityMapper.encodeReps(planned))
        assertEquals("[10,8,0]", EntityMapper.encodeReps(detailed))
        assertNull(EntityMapper.encodeReps(web))
        val logs = listOf(
            Log("log_1", "A", "2026-12-01T10:00:00.000Z", listOf(planned, detailed, web, both), LogReview(Feeling.HARD, "Genou\nsensible")),
            Log("log_2", "B", "2026-12-02T10:00:00.000Z", listOf(planned), LogReview()), // feeling null, note ""
            Log("log_3", "C", "2026-12-03T10:00:00.000Z", listOf(web)), // pas de bilan
        )
        val (rows, exoRows) = EntityMapper.logRows(logs)
        assertEquals(listOf("hard", null, null), rows.map { it.feeling })
        assertEquals(listOf("Genou\nsensible", "", null), rows.map { it.note })
        assertEquals(listOf(null, null, 2, 2, null, 2), exoRows.map { it.actualSets })
        assertEquals(logs, EntityMapper.logs(rows, exoRows))
    }

    @Test
    fun `lecture des dates du suivi`() {
        assertEquals(1_796_064_312_345L, EntityMapper.parseInstantMillis("2026-11-30T18:45:12.345Z"))
        assertEquals(1_771_054_200_000L, EntityMapper.parseInstantMillis("2026-02-14T07:30:00Z"))
        assertEquals(1_771_051_500_000L, EntityMapper.parseInstantMillis("2026-02-14T07:45:00+01:00"))
        assertEquals(1_736_035_200_000L, EntityMapper.parseInstantMillis("2025-01-05"))
        assertNull(EntityMapper.parseInstantMillis(""))
        assertNull(EntityMapper.parseInstantMillis("hier soir"))
    }
}
