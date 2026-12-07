package com.karelisio.kalisto.ui.customexo

import com.karelisio.kalisto.domain.ExoType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Option « Unilatéral » des exercices perso (`saveCustomExo` : durée seulement). */
class SidesToSaveTest {

    @Test
    fun `unilateral en duree seulement, cle absente sinon`() {
        assertEquals(true, sidesToSave(CustomExoForm(type = ExoType.TIME, sides = true), previous = null))
        assertNull(sidesToSave(CustomExoForm(type = ExoType.TIME, sides = false), previous = null))
        // Répétitions : option non proposée, rien d'ajouté.
        assertNull(sidesToSave(CustomExoForm(type = ExoType.REPS, sides = true), previous = null))
    }

    @Test
    fun `exercice importe - valeur d origine gardee ou decochee`() {
        assertEquals(false, sidesToSave(CustomExoForm(type = ExoType.TIME, sides = false), previous = true))
        assertEquals(true, sidesToSave(CustomExoForm(type = ExoType.REPS), previous = true))
        assertEquals(false, sidesToSave(CustomExoForm(type = ExoType.REPS), previous = false))
    }
}
