package com.ramirez.yourpeak.domain

import com.ramirez.yourpeak.data.model.ExclusionAlimentaria
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Debe coincidir con la comparación de Spring y de la web. */
class ExclusionesAlimentariasTest {
    @Test
    fun reconoceTildesMayusculasYPlurales() {
        assertTrue(menciona("Mantequilla de maní", "mani"))
        assertTrue(menciona("Huevo sancochado", "huevos"))
        assertTrue(menciona("Mix de nueces", "nuez"))
        assertFalse(menciona("Camote", "té"))
    }

    @Test
    fun priorizaLasAlergias() {
        val lista = listOf(ExclusionAlimentaria(1, "Leche", "PREFERENCIA"), ExclusionAlimentaria(2, "leche entera", "ALERGIA"))
        assertEquals("ALERGIA", exclusionPara("Leche entera", lista)?.tipo)
        assertNull(exclusionPara("Pechuga de pollo", lista))
    }
}
