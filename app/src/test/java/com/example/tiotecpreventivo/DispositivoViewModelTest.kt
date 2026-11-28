package com.example.tiotecpreventivo

import com.example.tiotecpreventivo.viewmodel.DispositivoViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DispositivoViewModelTest {

    @Test
    fun formulario_es_invalido_si_el_nombre_es_muy_corto() {
        val viewModel = DispositivoViewModel()

        viewModel.cambiarNombre("PC")
        viewModel.cambiarTipo("Computador")
        viewModel.cambiarSistemaOperativo("Windows")

        val resultado = viewModel.validarFormulario()

        assertFalse(resultado)
        assertEquals(
            "Ingresa un nombre de al menos 3 letras.",
            viewModel.uiState.nombreError
        )
    }

    @Test
    fun formulario_es_invalido_si_falta_el_tipo() {
        val viewModel = DispositivoViewModel()

        viewModel.cambiarNombre("Notebook")
        viewModel.cambiarTipo("")
        viewModel.cambiarSistemaOperativo("Windows")

        val resultado = viewModel.validarFormulario()

        assertFalse(resultado)
        assertEquals(
            "Indica el tipo de dispositivo.",
            viewModel.uiState.tipoError
        )
    }

    @Test
    fun formulario_es_invalido_si_falta_el_sistema_operativo() {
        val viewModel = DispositivoViewModel()
        viewModel.cambiarNombre("Notebook")
        viewModel.cambiarTipo("Computador")
        viewModel.cambiarSistemaOperativo("  ")

        assertFalse(viewModel.validarFormulario())
        assertEquals("Indica el sistema operativo.", viewModel.uiState.sistemaError)

        viewModel.cambiarSistemaOperativo("Windows")
        assertEquals(null, viewModel.uiState.sistemaError)
        assertTrue(viewModel.validarFormulario())
        assertTrue(viewModel.uiState.validado)

        viewModel.cambiarNombre("PC")
        assertFalse(viewModel.uiState.validado)
        assertFalse(viewModel.validarFormulario())
    }

    @Test
    fun formulario_es_valido_con_todos_los_datos() {
        val viewModel = DispositivoViewModel()

        viewModel.cambiarNombre("Notebook")
        viewModel.cambiarTipo("Computador")
        viewModel.cambiarSistemaOperativo("Windows")

        val resultado = viewModel.validarFormulario()

        assertTrue(resultado)
    }
}