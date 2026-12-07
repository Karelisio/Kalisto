package com.karelisio.kalisto.data.db

import com.karelisio.kalisto.exchange.NativeDataset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
    fun `lecture des dates du suivi`() {
        assertEquals(1_796_064_312_345L, EntityMapper.parseInstantMillis("2026-11-30T18:45:12.345Z"))
        assertEquals(1_771_054_200_000L, EntityMapper.parseInstantMillis("2026-02-14T07:30:00Z"))
        assertEquals(1_771_051_500_000L, EntityMapper.parseInstantMillis("2026-02-14T07:45:00+01:00"))
        assertEquals(1_736_035_200_000L, EntityMapper.parseInstantMillis("2025-01-05"))
        assertNull(EntityMapper.parseInstantMillis(""))
        assertNull(EntityMapper.parseInstantMillis("hier soir"))
    }
}
