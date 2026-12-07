package com.karelisio.kalisto.domain

import com.karelisio.kalisto.exchange.TestSupport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Bibliothèque à 3 onglets (`LIB_TABS`), recherche `matchesSearch`, verrous matériel / fentes. */
class LibraryTabsTest {

    private val library = TestSupport.library
    private val custom = CustomExo("custom_1", "Planche latérale perso", "Abdos / Core", ExoType.TIME, "⭐", 3, 30, 45, muscles = listOf("Obliques"))
    private val all = library.catalog(listOf(custom)) + library.flexExercises

    @Test
    fun `trois onglets - 30 echauffements, 43 exercices + perso, 20 etirements`() {
        assertEquals(30, Catalog.forTab(all, LibTab.WARMUP).size)
        assertEquals(44, Catalog.forTab(all, LibTab.EXOS).size)
        assertEquals(20, Catalog.forTab(all, LibTab.STRETCH).size)
        assertTrue(Catalog.forTab(all, LibTab.WARMUP).all { it.id.startsWith("w_") && it.flex == FlexKind.WARMUP })
        assertTrue(Catalog.forTab(all, LibTab.STRETCH).all { it.id.startsWith("s_") && it.flex == FlexKind.STRETCH })
        assertEquals("custom_1", Catalog.forTab(all, LibTab.EXOS).last().id)
    }

    @Test
    fun `categories des onglets - libelles WARMUP_CATS et STRETCH_CATS dans l ordre MD`() {
        assertEquals(
            listOf("Élévation cardio", "Mobilité articulaire", "Activation musculaire", "Préparation spécifique"),
            Catalog.categories(Catalog.forTab(all, LibTab.WARMUP)),
        )
        assertEquals(listOf("Haut du corps", "Tronc & dos", "Bas du corps"), Catalog.categories(Catalog.forTab(all, LibTab.STRETCH)))
    }

    @Test
    fun `recherche sans accents ni casse, chaque mot, sur l onglet`() {
        val warm = Catalog.forTab(all, LibTab.WARMUP)
        // "elevation" trouve la catégorie « Élévation cardio » et le nom « Élévations Y-T-W ».
        val raise = Catalog.filter(warm, Equipment(), query = "ELEVATION")
        assertTrue(raise.containsAll(warm.filter { it.cat == "Élévation cardio" }))
        assertTrue("w_ytw" in raise.map { it.id })
        assertEquals(raise.size, warm.count { it.cat == "Élévation cardio" } + warm.count { it.cat != "Élévation cardio" && Catalog.normalize(it.name).contains("elevation") })
        // Plusieurs mots : tous requis (nom + muscle).
        val exos = Catalog.forTab(all, LibTab.EXOS)
        val pompesTriceps = Catalog.filter(exos, Equipment(), query = "pompes triceps")
        assertTrue(pompesTriceps.isNotEmpty())
        assertTrue(pompesTriceps.all { Catalog.normalize(it.name).contains("pompes") && it.muscles.any { m -> Catalog.normalize(m).contains("triceps") } })
        // Niveau compris dans la recherche (`exo.level`).
        val level = exos.first { it.level != null }.level!!
        assertTrue(Catalog.filter(exos, Equipment(), query = Catalog.normalize(level).uppercase()).any { it.level == level })
        // Un étirement n'apparaît pas dans l'onglet Exercices.
        assertTrue(Catalog.filter(exos, Equipment(), query = "etirement").none { it.flex != null })
        assertTrue(Catalog.matches(all.first { it.id == "s_chest" }, "ÉTIREMENT pectoraux"))
    }

    @Test
    fun `verrous - materiel avant fente, filtre ce que je peux faire`() {
        val lunge = all.first { it.id == "lunge" }
        assertTrue(lunge.lunge)
        assertNull(Catalog.lockOf(lunge, Equipment(), avoidLunges = false))
        assertEquals(Lock.LUNGE, Catalog.lockOf(lunge, Equipment(), avoidLunges = true))
        assertEquals(Lock.EQUIPMENT, Catalog.lockOf(all.first { it.id == "pull_up" }, Equipment(), avoidLunges = true))
        val lunges = all.filter { it.lunge }.map { it.id }.toSet()
        assertEquals(setOf("lunge", "jump_lunge", "w_worlds_greatest", "w_dyn_lunge", "s_hip_flexors"), lunges)
        val canDo = Catalog.filter(all, Equipment(), onlyAvailable = true, avoidLunges = true)
        assertTrue(canDo.none { it.lunge || it.equip != null })
        assertEquals(canDo.size + lunges.size, Catalog.filter(all, Equipment(), onlyAvailable = true).size)
    }

    @Test
    fun `selecteur - un onglet sans recherche, les trois en recherche`() {
        val groups = Catalog.pickerGroups(all, LibTab.STRETCH, query = "")
        assertTrue(groups.all { it.tab == LibTab.STRETCH })
        assertEquals(20, groups.sumOf { it.exercises.size })
        val cat = Catalog.pickerGroups(all, LibTab.WARMUP, query = "", category = "Élévation cardio")
        assertEquals(listOf("Élévation cardio"), cat.map { it.category })
        // « pectoraux » : pompes, échauffement et étirement ; ordre des onglets 🔥 💪 🧘.
        val search = Catalog.pickerGroups(all, LibTab.EXOS, query = "pectoraux")
        val tabs = search.map { it.tab }.distinct()
        assertEquals(LibTab.entries.toList(), tabs)
        assertTrue(search.flatMap { it.exercises }.all { e -> e.muscles.any { Catalog.normalize(it).contains("pectoraux") } || Catalog.normalize(e.name).contains("pectoraux") })
        assertTrue(Catalog.pickerGroups(all, LibTab.EXOS, query = "zzzz").isEmpty())
    }

    @Test
    fun `selecteur - valeurs par defaut FLEX_SESSION_DEFAULTS, sides repris`() {
        val warm = all.first { it.id == "w_high_knees" }.toSessionExo()
        assertEquals(ExoType.TIME, warm.type)
        assertEquals(3, warm.sets)
        assertEquals(30, warm.rest)
        assertEquals(library.warmup.first { it.id == "w_high_knees" }.value, warm.value)
        val stretch = all.first { it.id == "s_chest" }.toSessionExo()
        assertEquals(1, stretch.sets)
        assertEquals(15, stretch.rest)
        assertEquals(true, stretch.sides)
        assertEquals(false, all.first { it.id == "pushup" }.toSessionExo().sides)
        assertEquals(true, all.first { it.id == "side_plank" }.toSessionExo().sides)
    }

    @Test
    fun `choix Duree ou Reps d un echauffement, bornes de saisie`() {
        val source = all.first { it.id == "w_high_knees" }
        val time = source.toSessionExo()
        val reps = time.withFlexType(ExoType.REPS, source, library.flexDefaultReps)
        assertEquals(ExoType.REPS, reps.type)
        assertEquals(10, reps.value)
        assertEquals(time, reps.copy(value = 99).withFlexType(ExoType.TIME, source, 10))
        assertEquals(reps, reps.withFlexType(ExoType.REPS, source, 10))
        assertEquals(5..9999, ExoBounds.valueRange(ExoType.TIME))
        assertEquals(1..9999, ExoBounds.valueRange(ExoType.REPS))
        assertFalse(5 > ExoBounds.valueRange(ExoType.TIME).first)
    }

    @Test
    fun `theme - clair, sombre ou systeme`() {
        assertFalse(ThemeMode.LIGHT.isDark(systemDark = true))
        assertTrue(ThemeMode.DARK.isDark(systemDark = false))
        assertTrue(ThemeMode.SYSTEM.isDark(systemDark = true))
        assertFalse(ThemeMode.SYSTEM.isDark(systemDark = false))
    }
}
