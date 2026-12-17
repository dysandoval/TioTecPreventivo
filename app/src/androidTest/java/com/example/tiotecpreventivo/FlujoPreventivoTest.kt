package com.example.tiotecpreventivo

import android.graphics.Bitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class FlujoPreventivoTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun registra_perfil_y_dispositivo_evalua_y_consulta_el_resultado() {
        compose.onNodeWithText("Crear cuenta").performScrollTo().pulsar()
        completar("cuenta-nombre", "Evaluación QA")
        completar("cuenta-usuario", "qa${System.currentTimeMillis()}")
        compose.onNodeWithTag("cuenta-clave").performScrollTo().performTextInput("ClaveDemo2026")
        compose.onNodeWithTag("cuenta-enviar").performScrollTo().pulsar()
        esperar("Guardé el código")
        compose.onNodeWithText("Guardé el código").performScrollTo().pulsar()
        esperar("Comenzar evaluación")
        val perfil = "Perfil QA ${System.currentTimeMillis()}"
        compose.onNodeWithText("Comenzar evaluación").performScrollTo().pulsar()
        completar("perfil-nombre", perfil)
        completar("perfil-experiencia", "Básico")
        compose.onNodeWithText("Continuar").performScrollTo().pulsar()

        esperar("Registrar dispositivo")
        completar("dispositivo-nombre", "Teléfono QA")
        completar("dispositivo-tipo", "Teléfono")
        completar("dispositivo-sistema", "Android")
        compose.onNodeWithText("Continuar a evaluación").performScrollTo().pulsar()

        esperar("Pregunta 1 de 6")
        compose.onNodeWithText("Siguiente").pulsar()
        compose.onNodeWithText("Selecciona Sí o No para continuar.").assertIsDisplayed()
        repeat(6) { indice ->
            compose.onNodeWithText(if (indice < 2) "Sí" else "No").pulsar()
            compose.onNodeWithText(if (indice == 5) "Ver resultado" else "Siguiente").pulsar()
        }

        esperar("Evaluación guardada en el servidor")
        compose.onNodeWithText("Riesgo alto").assertIsDisplayed()
        capturar("resultado-sincronizado")
        compose.onNodeWithText("Ver checklist preventivo").performScrollTo().pulsar()
        compose.onNodeWithText("Acciones completadas: 0 de 4").assertIsDisplayed()
        compose.onNodeWithText("Volver al resultado").performScrollTo().pulsar()
        compose.onNodeWithText("Guardar en historial").performScrollTo().pulsar()
        esperar("Evaluación guardada")
        compose.onNodeWithText("Ver historial").performScrollTo().pulsar()
        esperar("Riesgo alto")
        esperar("0 de 4 acciones completadas")
        compose.onNodeWithText("Marcar una acción completada").pulsar()
        esperar("1 de 4 acciones completadas")
        compose.onNodeWithText("Volver").pulsar()
        compose.onNodeWithText("Volver al inicio").performScrollTo().pulsar()

        compose.onNodeWithText("Consultar registros").performScrollTo().pulsar()
        esperar("$perfil · Básico")
        compose.onNodeWithText("$perfil · Básico").pulsar()
        esperar("Teléfono QA · Teléfono · Android")
        compose.onNodeWithTag("registros-lista").performScrollToNode(
            hasText("Riesgo alto · 2 de 6 respuestas seguras")
        )
        compose.onNodeWithText("Riesgo alto · 2 de 6 respuestas seguras").assertIsDisplayed()
        capturar("registros-servidor")
        compose.onNodeWithTag("registros-lista").performScrollToNode(hasText("Editar dispositivo"))
        compose.onNodeWithText("Editar dispositivo").pulsar()
        compose.onNode(hasSetTextAction() and hasText("Teléfono QA")).performTextReplacement("Teléfono editado")
        compose.onNodeWithText("Guardar").pulsar()
        esperar("Teléfono editado · Teléfono · Android")
    }

    @Test
    fun muestra_alertas_del_catalogo_cisa() {
        compose.onNodeWithText("Alertas de seguridad").performScrollTo().pulsar()
        esperar("Últimas incorporaciones al catálogo público CISA KEV")
        compose.waitUntil(timeoutMillis = 25_000) {
            compose.onAllNodesWithText("CVE-", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        capturar("alertas-cisa")
    }

    private fun completar(etiqueta: String, texto: String) {
        val campo = compose.onNodeWithTag(etiqueta).performScrollTo()
        campo.performTextInput(texto)
        campo.assertTextContains(texto)
    }

    private fun SemanticsNodeInteraction.pulsar() {
        performSemanticsAction(SemanticsActions.OnClick) { accion -> accion() }
    }

    private fun esperar(texto: String) {
        compose.waitUntil(conditionDescription = "Aparece $texto", timeoutMillis = 30_000) {
            compose.onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun capturar(nombre: String) {
        if (InstrumentationRegistry.getArguments().getString("capturas") != "true") return
        val instrumentacion = InstrumentationRegistry.getInstrumentation()
        val destino = requireNotNull(instrumentacion.targetContext.getExternalFilesDir("evidence"))
        val imagen = requireNotNull(instrumentacion.uiAutomation.takeScreenshot())
        File(destino, "$nombre.png").outputStream().use {
            check(imagen.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }
}
