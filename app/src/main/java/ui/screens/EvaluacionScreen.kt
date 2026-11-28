package com.example.tiotecpreventivo.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tiotecpreventivo.viewmodel.EvaluacionViewModel

@Composable
fun EvaluacionScreen(
    viewModel: EvaluacionViewModel,
    perfilId: Long,
    dispositivoId: Long,
    onFinalizar: () -> Unit
) {
    val state = viewModel.uiState
    val respuestaActual = state.respuestas[state.indiceActual]

    val progreso = (state.indiceActual + 1) / viewModel.preguntas.size.toFloat()

    val progresoAnimado by animateFloatAsState(
        targetValue = progreso,
        animationSpec = tween(durationMillis = 450),
        label = "progresoEvaluacion"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "Evaluación preventiva",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Pregunta ${state.indiceActual + 1} de ${viewModel.preguntas.size}")

        LinearProgressIndicator(
            progress = { progresoAnimado },
            modifier = Modifier.fillMaxWidth()
        )

        AnimatedContent(
            targetState = state.indiceActual,
            transitionSpec = {
                (slideInHorizontally(
                    animationSpec = tween(300),
                    initialOffsetX = { it }
                ) + fadeIn(animationSpec = tween(300))) togetherWith
                        (slideOutHorizontally(
                            animationSpec = tween(250),
                            targetOffsetX = { -it }
                        ) + fadeOut(animationSpec = tween(250)))
            },
            label = "preguntaEvaluacion"
        ) { indice ->
            Text(
                text = viewModel.preguntas[indice].texto,
                style = MaterialTheme.typography.titleLarge
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { viewModel.responder(true) },
                enabled = !state.cargandoServidor,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (respuestaActual == true) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    }
                )
            ) {
                Text("Sí")
            }

            Button(
                onClick = { viewModel.responder(false) },
                enabled = !state.cargandoServidor,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (respuestaActual == false) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    }
                )
            ) {
                Text("No")
            }
        }

        state.errorRespuesta?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error
            )
        }

        EstadoGuardado(
            cargando = state.cargandoServidor,
            guardado = state.evaluacionId != null,
            error = state.errorServidor
        )

        Button(
            onClick = {
                if (viewModel.siguiente()) {
                    viewModel.guardarEnBackend(perfilId, dispositivoId, onFinalizar)
                }
            },
            enabled = !state.cargandoServidor,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (state.indiceActual == viewModel.preguntas.lastIndex) {
                    "Ver resultado"
                } else {
                    "Siguiente"
                }
            )
        }
    }
}