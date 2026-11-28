package com.example.tiotecpreventivo

import com.example.tiotecpreventivo.viewmodel.EvaluacionViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EvaluacionViewModelTest {

    @Test
    fun no_avanza_si_no_se_responde_la_pregunta() {
        val viewModel = EvaluacionViewModel()

        val finalizo = viewModel.siguiente()

        assertFalse(finalizo)
        assertEquals(0, viewModel.uiState.indiceActual)
        assertEquals(
            "Selecciona Sí o No para continuar.",
            viewModel.uiState.errorRespuesta
        )
    }

    @Test
    fun calcula_riesgo_alto_si_hay_dos_o_menos_respuestas_seguras() {
        val viewModel = EvaluacionViewModel()

        repeat(6) {
            viewModel.responder(false)
            viewModel.siguiente()
        }

        assertEquals("Riesgo alto", viewModel.nivelRiesgo())
    }

    @Test
    fun calcula_riesgo_medio_con_tres_respuestas_seguras() {
        val viewModel = EvaluacionViewModel()

        repeat(3) {
            viewModel.responder(true)
            viewModel.siguiente()
        }

        repeat(3) {
            viewModel.responder(false)
            viewModel.siguiente()
        }

        assertEquals("Riesgo medio", viewModel.nivelRiesgo())
    }

    @Test
    fun calcula_riesgo_bajo_si_todas_las_respuestas_son_seguras() {
        val viewModel = EvaluacionViewModel()

        repeat(6) {
            viewModel.responder(true)
            viewModel.siguiente()
        }

        assertEquals("Riesgo bajo", viewModel.nivelRiesgo())
        assertTrue(
            viewModel.recomendaciones().contains(
                "Mantén estos hábitos de seguridad digital."
            )
        )
    }
}