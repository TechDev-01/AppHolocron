package com.steban.holocron.data.mapper

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Verificaciones del Paso 3.4 del taller.
 */
class StarWarsMappersTest {

    @Test
    fun `idDesdeUrl extrae el id de un personaje`() {
        assertEquals(1, "https://swapi.dev/api/people/1/".idDesdeUrl())
    }

    @Test
    fun `idDesdeUrl extrae el id de un planeta`() {
        assertEquals(10, "https://swapi.dev/api/planets/10/".idDesdeUrl())
    }

    @Test
    fun `aDoubleONull limpia el separador de miles`() {
        assertEquals(1358.0, "1,358".aDoubleONull())
    }

    @Test
    fun `aDoubleONull devuelve null para unknown`() {
        assertNull("unknown".aDoubleONull())
    }

    @Test
    fun `aIntONull devuelve null para unknown`() {
        assertNull("unknown".aIntONull())
    }
}
