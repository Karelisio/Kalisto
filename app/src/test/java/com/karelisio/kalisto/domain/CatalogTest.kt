package com.karelisio.kalisto.domain

import com.karelisio.kalisto.exchange.TestSupport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Filtre d'équipement (`hasEquipment` / `availableExoLibrary`), recherche et regroupement. */
class CatalogTest {

    private val library = TestSupport.library
    private val all = library.catalog(emptyList())

    @Test
    fun `sans equipement - les 7 exercices a materiel sont verrouilles`() {
        val none = Equipment()
        val locked = all.filterNot(none::allows).map { it.id }
        assertEquals(listOf("pushup_decline", "pull_up", "chin_up", "bar_dip", "chair_dip", "step_up_low", "bench_hip_thrust"), locked)
        val available = Catalog.filter(all, none, onlyAvailable = true)
        assertEquals(all.size - 7, available.size)
        // Sans le filtre, tout reste listé (grisé à l'écran).
        assertEquals(all.size, Catalog.filter(all, none).size)
    }

    @Test
    fun `chaque materiel debloque ses exercices, les elastiques n empechent rien`() {
        assertTrue(Equipment(pullupBar = true).allows(library.builtIn.first { it.id == "pull_up" }))
        assertFalse(Equipment(dipBar = true).allows(library.builtIn.first { it.id == "pull_up" }))
        assertTrue(Equipment(bench = true).allows(library.builtIn.first { it.id == "bench_hip_thrust" }))
        val everything = EquipmentKeys.ALL.fold(Equipment()) { e, k -> e.with(k, true) }
        assertEquals(all.size, Catalog.filter(all, everything, onlyAvailable = true).size)
        // bands : aucun exercice ne l'exige.
        assertTrue(all.none { it.equip == EquipmentKeys.BANDS })
        assertEquals(Catalog.filter(all, Equipment(), onlyAvailable = true), Catalog.filter(all, Equipment(bands = true), onlyAvailable = true))
    }

    @Test
    fun `cle inconnue = non possedee, with et owns coherents`() {
        assertFalse(Equipment().owns("trampoline"))
        val custom = CustomExo("custom_1", "X", "Cardio", ExoType.REPS, "⭐", 3, 12, 45, equip = "trampoline").toExercise()
        assertFalse(EquipmentKeys.ALL.fold(Equipment()) { e, k -> e.with(k, true) }.allows(custom))
        EquipmentKeys.ALL.forEach { k ->
            assertTrue(Equipment().with(k, true).owns(k))
            assertEquals(1, EquipmentKeys.ALL.count(Equipment().with(k, true)::owns))
        }
    }

    @Test
    fun `recherche insensible aux accents et a la casse, sur nom, categorie et muscles`() {
        val byName = Catalog.filter(all, Equipment(), query = "POMPES").map { it.id }
        assertTrue("pushup" in byName && "pushup_diamond" in byName)
        val byMuscle = Catalog.filter(all, Equipment(), query = "epaules")
        assertTrue(byMuscle.isNotEmpty() && byMuscle.all { e -> e.muscles.any { Catalog.normalize(it).contains("epaules") } || Catalog.normalize(e.name).contains("epaules") })
        assertEquals(all.filter { it.cat == "Cardio" }, Catalog.filter(all, Equipment(), category = "Cardio"))
    }

    @Test
    fun `categories dans l ordre de premiere apparition, perso a la suite`() {
        val custom = CustomExo("custom_1", "Perso", "Personnalisé", ExoType.REPS, "⭐", 3, 12, 45)
        val cats = Catalog.categories(library.catalog(listOf(custom)))
        assertEquals(listOf("Haut du corps – Push", "Haut du corps – Pull", "Bas du corps", "Abdos / Core", "Cardio", "Personnalisé"), cats)
        val groups = Catalog.groupByCategory(library.catalog(listOf(custom.copy(cat = "Cardio"))))
        assertEquals("custom_1", groups.first { it.category == "Cardio" }.exercises.last().id)
    }
}
