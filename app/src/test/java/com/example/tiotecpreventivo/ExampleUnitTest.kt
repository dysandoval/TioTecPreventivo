package com.example.tiotecpreventivo

import com.example.tiotecpreventivo.viewmodel.PerfilViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PerfilViewModelTest {

    @Test
    fun formulario_es_invalido_si_el_nombre_tiene_menos_de_tres_letras() {
        val viewModel = PerfilViewModel()

        viewModel.cambiarNombre("Al")
        viewModel.cambiarNivel("Básico")

        val resultado = viewModel.validarFormulario()

        assertFalse(resultado)
        assertEquals(
            "Ingresa un nombre ficticio de al menos 3 letras.",
            viewModel.uiState.nombreError
        )
    }

    @Test
    fun formulario_es_invalido_si_el_nivel_esta_vacio() {
        val viewModel = PerfilViewModel()

        viewModel.cambiarNombre("Ana")
        viewModel.cambiarNivel("")

        val resultado = viewModel.validarFormulario()

        assertFalse(resultado)
        assertEquals(
            "Indica tu nivel de experiencia digital.",
            viewModel.uiState.nivelError
        )
    }

    @Test
    fun formulario_es_valido_con_datos_correctos() {
        val viewModel = PerfilViewModel()

        viewModel.cambiarNombre("Ana")
        viewModel.cambiarNivel("Básico")

        val resultado = viewModel.validarFormulario()

        assertTrue(resultado)
    }
}