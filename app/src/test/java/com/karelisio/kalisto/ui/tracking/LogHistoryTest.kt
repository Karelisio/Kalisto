package com.karelisio.kalisto.ui.tracking

import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Log
import com.karelisio.kalisto.domain.LogExo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.ZoneId

/** Dates du suivi en français (`formatLogDate`) et regroupement par mois. */
class LogHistoryTest {

    private val paris = ZoneId.of("Europe/Paris")
    private fun log(date: String, name: String = date) = Log("", name, date, emptyList())

    @Test
    fun `date lisible en francais, heure locale`() {
        assertEquals("Lundi 7 décembre 2026 à 10:05", LogHistory.label("2026-12-07T09:05:03.007Z", paris))
        assertEquals("Mercredi 1 juillet 2026 à 14:00", LogHistory.label("2026-07-01T12:00:00Z", paris))
        assertEquals("décalage explicite", "Lundi 7 décembre 2026 à 10:00", LogHistory.label("2026-12-07T04:00:00-05:00", paris))
        assertEquals("sans fuseau : heure locale", "Lundi 7 décembre 2026 à 08:30", LogHistory.label("2026-12-07T08:30", paris))
        assertEquals("date seule : minuit UTC", "Lundi 7 décembre 2026 à 01:00", LogHistory.label("2026-12-07", paris))
    }

    @Test
    fun `date illisible - texte brut`() {
        listOf("", "hier", "1700000000000", "2026-13-45T00:00:00Z").forEach { raw ->
            assertNull(raw, LogHistory.parse(raw, paris))
            assertEquals(raw, LogHistory.label(raw, paris))
        }
    }

    @Test
    fun `groupes par mois, du plus recent au plus ancien, illisibles a la fin`() {
        val logs = listOf(
            log("2026-11-03T10:00:00.000Z", "nov"),
            log("n'importe quoi", "illisible"),
            log("2026-12-07T10:00:00.000Z", "déc 7"),
            log("2026-12-01T10:00:00.000Z", "déc 1"),
            log("2026-12-07T10:00:00.000Z", "déc 7 bis"),
        )
        val groups = LogHistory.group(logs, paris)
        assertEquals(listOf("Décembre 2026", "Novembre 2026", null), groups.map { it.title })
        assertEquals(listOf("déc 7 bis", "déc 7", "déc 1"), groups[0].entries.map { it.log.sessionName })
        assertEquals("position dans la liste stockée", listOf(4, 2, 3), groups[0].entries.map { it.index })
        assertEquals("n'importe quoi", groups[2].entries.single().dateLabel)
    }

    @Test
    fun `mois selon le fuseau local`() {
        val groups = LogHistory.group(listOf(log("2026-11-30T23:30:00Z")), paris)
        assertEquals("Décembre 2026", groups.single().title)
    }

    @Test
    fun `statut d une ligne - detail, sinon fait, sinon ancien reel, sinon rate (ordre de material-design)`() {
        fun exo(type: ExoType = ExoType.REPS, completed: Boolean, actualSets: Int? = null, actualVal: Int? = null, reps: List<Int>? = null, hasReps: Boolean = reps != null) =
            LogExo("X", "💪", type, 3, 10, completed, actualSets, actualVal, reps, hasReps)
        assertEquals(LogExoStatus.Detailed("12 · 10 · 8", false), LogExoStatus.of(exo(completed = false, reps = listOf(12, 10, 8))))
        assertEquals(LogExoStatus.Detailed("30s · 25s", true), LogExoStatus.of(exo(ExoType.TIME, completed = true, reps = listOf(30, 25))))
        assertEquals(LogExoStatus.Done, LogExoStatus.of(exo(completed = true, hasReps = true)))
        assertEquals(LogExoStatus.Done, LogExoStatus.of(exo(completed = true, actualSets = 3, actualVal = 10)))
        assertEquals(LogExoStatus.Actual(2, 7), LogExoStatus.of(exo(completed = false, actualSets = 2, actualVal = 7)))
        assertEquals(LogExoStatus.Missed, LogExoStatus.of(exo(completed = false, hasReps = true)))
        // Liste vide : rien à détailler (comme `ex.reps.length` de material-design).
        assertEquals(LogExoStatus.Missed, LogExoStatus.of(exo(completed = false, reps = emptyList())))
    }
}
