package com.example.tiotecpreventivo

import com.example.tiotecpreventivo.viewmodel.EvaluacionViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EvaluacionViewModelTest {
    @Test
    fun exige_responder_cada_pregunta_antes_de_avanzar_o_finalizar() {
        val viewModel = EvaluacionViewModel()

        viewModel.preguntas.indices.forEach { indice ->
            assertFalse(viewModel.siguiente())
            assertEquals(indice, viewModel.uiState.indiceActual)
            assertFalse(viewModel.uiState.finalizada)
            assertEquals("Selecciona Sí o No para continuar.", viewModel.uiState.errorRespuesta)

            viewModel.responder(false)
            assertNull(viewModel.uiState.errorRespuesta)
            assertEquals(indice == viewModel.preguntas.lastIndex, viewModel.siguiente())
        }
        assertTrue(viewModel.uiState.finalizada)
    }

    @Test
    fun clasifica_riesgo_con_todos_los_puntajes_posibles() {
        val nivelesEsperados = listOf(
            "Riesgo alto", "Riesgo alto", "Riesgo alto",
            "Riesgo medio", "Riesgo medio", "Riesgo bajo", "Riesgo bajo"
        )
        nivelesEsperados.forEachIndexed { puntaje, nivel ->
            val viewModel = EvaluacionViewModel()
            viewModel.preguntas.indices.forEach { indice ->
                viewModel.responder(indice < puntaje)
                viewModel.siguiente()
            }
            assertEquals(puntaje, viewModel.respuestasSeguras())
            assertEquals(nivel, viewModel.nivelRiesgo())
        }
    }

    @Test
    fun recomienda_solo_las_acciones_asociadas_a_respuestas_inseguras() {
        val viewModel = EvaluacionViewModel()
        listOf(true, false, true, true, false, true).forEach {
            viewModel.responder(it)
            viewModel.siguiente()
        }

        assertEquals(
            listOf(
                "Realiza copias de seguridad periódicas de tu información importante.",
                "Utiliza contraseñas distintas y seguras para cada cuenta."
            ),
            viewModel.recomendaciones()
        )
        assertEquals(listOf(1, 4), viewModel.accionesPreventivas().map { it.indice })
        viewModel.marcarAccionCompletada(4, true)
        assertEquals(listOf(false, true), viewModel.accionesPreventivas().map { it.completada })

        viewModel.reiniciar()
        assertEquals(List<Boolean?>(6) { null }, viewModel.uiState.respuestas)
        assertFalse(viewModel.uiState.finalizada)
    }

    @Test
    fun recomienda_mantener_habitos_si_todas_las_respuestas_son_seguras() {
        val viewModel = EvaluacionViewModel()
        repeat(viewModel.preguntas.size) {
            viewModel.responder(true)
            viewModel.siguiente()
        }
        assertEquals(listOf("Mantén estos hábitos de seguridad digital."), viewModel.recomendaciones())
        assertTrue(viewModel.accionesPreventivas().isEmpty())
    }
}
