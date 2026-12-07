package com.karelisio.kalisto.domain

import com.karelisio.kalisto.domain.flex.Flex
import com.karelisio.kalisto.domain.progression.Progression
import com.karelisio.kalisto.exchange.TestSupport
import com.karelisio.kalisto.player.review.SessionReview
import com.karelisio.kalisto.ui.sessions.exerciseIndex
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

/** « Éviter les fentes » sur la copie jouée : bilan, suivi et progression restent cohérents. */
class LungesTest {

    private val library = TestSupport.library
    private val byId = exerciseIndex(library.lookup(emptyList()))

    private fun exo(id: String, value: Int = 10) = library.exercise(id)!!.toExercise().toSessionExo().copy(value = value)

    /** squat, fente, pompes, fente sautée, pompes (deux fois le même exercice). */
    private val saved = Session(
        id = "s_legs",
        name = "Jambes et pompes",
        exos = listOf(exo("squat"), exo("lunge"), exo("pushup"), exo("jump_lunge"), exo("pushup")),
    )

    @Test
    fun `option desactivee - copie identique`() {
        assertSame(saved, Lunges.filter(saved, avoidLunges = false, lookup = byId::get))
    }

    @Test
    fun `fentes retirees de la copie, seance enregistree intacte`() {
        val played = Lunges.filter(saved, avoidLunges = true, lookup = byId::get)
        assertEquals(listOf("squat", "pushup", "pushup"), played.exos.map { it.libId })
        assertEquals(5, saved.exos.size)
        // Échauffement des fentes (w_dyn_lunge…) également évité, et calculé sur la copie.
        val withFlex = Flex.withFlex(played, library.flexCatalog, Settings(avoidLunges = true), Equipment(), byId::get) { 0.5 }
        assertTrue(withFlex.exos.none { byId[it.libId]?.lunge == true })
        assertTrue(Lunges.isBlocked(exo("lunge"), true, byId::get))
        // libId inconnu (exercice perso supprimé) ou vide : jamais une fente.
        assertTrue(!Lunges.isBlocked(exo("lunge").copy(libId = ""), true, byId::get))
        assertTrue(!Lunges.isBlocked(exo("lunge").copy(libId = "custom_x"), true, byId::get))
    }

    @Test
    fun `index dans la seance enregistree - alignement exact, doublons compris`() {
        val played = Lunges.filter(saved, avoidLunges = true, lookup = byId::get)
        assertEquals(listOf(0, 2, 4), played.exos.indices.map { Lunges.savedIndex(saved, played, it) })
        assertNull(Lunges.savedIndex(saved, played, 3))
        // Séance modifiée entre-temps (pompes retirées) : introuvable.
        val edited = saved.copy(exos = saved.exos.filter { it.libId != "pushup" })
        assertNull(Lunges.savedIndex(edited, played, 1))
        // Sans fente retirée, l'index est le même.
        assertEquals(3, Lunges.savedIndex(saved, saved, 3))
    }

    @Test
    fun `bilan et suivi sans les fentes, progression appliquee au bon exercice`() {
        val main = Lunges.filter(saved, avoidLunges = true, lookup = byId::get)
        val played = Flex.withFlex(main, library.flexCatalog, Settings(avoidLunges = true), Equipment(), byId::get) { 0.3 }
        val answers = SessionReview.initialAnswers(played)
        val log = SessionReview.buildLog(played, answers, Instant.parse("2026-12-01T10:00:00Z"))
        assertEquals(listOf("Squats", "Pompes", "Pompes"), log.exercises.map { it.name })

        // Une première fois enregistrée : la deuxième propose la progression sur les 3 exercices joués.
        val (reviewed, reviewedAnswers) = SessionReview.withoutFlex(played, answers)
        val suggestions = Progression.suggest(reviewed, SessionReview.completed(reviewed, reviewedAnswers), listOf(log))
        assertEquals(listOf(0, 1, 2), suggestions.map { it.exoIndex })
        val savedIndices = suggestions.map { Lunges.savedIndex(saved, reviewed, it.exoIndex) }
        assertEquals(listOf(0, 2, 4), savedIndices)
        savedIndices.zip(suggestions).forEach { (i, s) -> assertEquals(saved.exos[i!!].name, s.exo.name) }
    }
}
