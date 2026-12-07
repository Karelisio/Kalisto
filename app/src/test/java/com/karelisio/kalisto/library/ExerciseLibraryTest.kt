package com.karelisio.kalisto.library

import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.exchange.Clean
import com.karelisio.kalisto.exchange.TestSupport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseLibraryTest {

    private val library = TestSupport.library

    /** `EXO_LIB` de la PWA main (iPhone), dans son ordre : tous gardés, au même rang relatif. */
    private val mainIds = listOf(
        "pushup", "pushup_diamond", "pushup_incline", "pike_pushup", "triceps_dip_air", "table_row", "ytw_raise",
        "towel_row_door", "towel_pullup_door", "pull_up", "bar_dip", "chair_dip", "squat", "jump_squat", "lunge",
        "jump_lunge", "glute_bridge", "bench_hip_thrust", "calf_raise", "wall_sit", "hip_abduction", "frog_pump",
        "standing_kickback", "standing_abduction", "standing_combo", "plank", "side_plank", "crunch", "leg_raise",
        "superman", "bird_dog", "l_sit", "hollow_hold", "dragon_flag", "mountain_climber", "burpee", "jumping_jack",
        "high_knees",
    )

    @Test
    fun `charge les 43 exercices de material-design avec des ids uniques`() {
        assertEquals(43, library.exercises.size)
        assertEquals(43, library.exerciseIds.toSet().size)
        val pushup = library.exercise("pushup")!!
        assertEquals("Pompes", pushup.name)
        assertEquals(12, pushup.value)
        assertTrue(pushup.tips.isNotEmpty() && pushup.muscles.isNotEmpty())
        assertTrue(library.exercises.any { it.equip != null && it.level != null })
        assertTrue(library.exercises.any { it.bandTip != null })
        // Champs propres à material-design : exercices unilatéraux et fentes.
        assertTrue(library.exercise("pistol_squat")!!.sides)
        assertFalse(library.exercise("squat")!!.sides)
        assertEquals(listOf("lunge", "jump_lunge"), library.exercises.filter { it.lunge }.map { it.id })
    }

    @Test
    fun `les 38 exercices de la PWA main existent toujours, 5 nouveaux`() {
        assertEquals(38, mainIds.toSet().size)
        mainIds.forEach { assertNotNull("$it doit exister", library.exercise(it)) }
        assertEquals(mainIds, library.exerciseIds.filter { it in mainIds })
        assertEquals(
            listOf("pushup_decline", "chin_up", "pistol_squat_assisted", "pistol_squat", "step_up_low"),
            library.exerciseIds.filterNot { it in mainIds },
        )
    }

    @Test
    fun `echauffements et etirements - 30 et 20, ids reserves uniques`() {
        assertEquals(30, library.warmup.size)
        assertEquals(20, library.stretches.size)
        assertTrue(library.warmup.all { it.id.startsWith("w_") && it.cat in library.warmupCats.keys })
        assertTrue(library.stretches.all { it.id.startsWith("s_") && it.cat in library.stretchCats.keys })
        assertEquals(43 + 30 + 20, library.reservedIds.size)
        assertEquals(library.reservedIds.size, library.reservedIds.toSet().size)
        assertEquals(listOf("short", "long"), library.flexPlan.keys.toList())
        assertEquals(17, library.muscleOptions.size)
        assertEquals(listOf("classic", "low", "high", "soft", "sharp"), library.soundProfiles.keys.toList())
    }

    @Test
    fun `echauffements et etirements resolus par lookup - nom, emoji, muscles, conseils`() {
        val lookup = library.lookup(emptyList()).associateBy { it.id }
        val ankles = lookup.getValue("w_ankles")
        assertEquals(library.warmup.first { it.id == "w_ankles" }.name, ankles.name)
        assertEquals(ExoType.TIME, ankles.type)
        assertEquals(library.flexSessionDefaults.getValue("warmup").sets, ankles.sets)
        assertTrue(ankles.icon.isNotBlank() && ankles.muscles.isNotEmpty() && ankles.tips.isNotEmpty())
        val quads = lookup.getValue("s_quads")
        assertEquals(library.flexSessionDefaults.getValue("stretch").rest, quads.rest)
        assertTrue(quads.muscles.isNotEmpty() && quads.tips.isNotEmpty())
        // Le catalogue (bibliothèque, ajout à une séance) ne mélange pas échauffements et étirements.
        assertFalse(library.catalog(emptyList()).any { it.id == "w_ankles" || it.id == "s_quads" })
        assertEquals(43 + 30 + 20, lookup.size)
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
