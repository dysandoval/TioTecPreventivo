package com.example.tiotecpreventivo.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tiotecpreventivo.viewmodel.HistorialViewModel

@Composable
fun HistorialScreen(onVolver: () -> Unit, historialViewModel: HistorialViewModel = viewModel(factory = HistorialViewModel.Factory)) {
    val historial = historialViewModel.historial.collectAsState().value
    var confirmar by remember { mutableStateOf<Long?>(null) }
    val disponible = !historialViewModel.guardando

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            TextButton(onClick = onVolver) { Text("Volver") }
            Text("Historial de evaluaciones", style = MaterialTheme.typography.headlineMedium)
            Text("Copias guardadas en este dispositivo")
            historialViewModel.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            if (historial.isEmpty()) Text("Aún no hay evaluaciones guardadas.")
        }
        items(historial, key = { it.id }) { evaluacion ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(evaluacion.nivelRiesgo, style = MaterialTheme.typography.titleLarge)
                    Text(evaluacion.fecha)
                    Text("${evaluacion.respuestasSeguras} de 6 respuestas seguras")
                    Text("${evaluacion.accionesCompletadas} de ${evaluacion.accionesTotales} acciones completadas")
                    if (evaluacion.accionesTotales > 0) {
                        TextButton(
                            onClick = { historialViewModel.cambiarAvance(evaluacion.id, 1) },
                            enabled = disponible && evaluacion.accionesCompletadas < evaluacion.accionesTotales
                        ) { Text("Marcar una acción completada") }
                        TextButton(
                            onClick = { historialViewModel.cambiarAvance(evaluacion.id, -1) },
                            enabled = disponible && evaluacion.accionesCompletadas > 0
                        ) { Text("Desmarcar una acción") }
                    }
                    Text(evaluacion.recomendaciones)
                    TextButton(onClick = { confirmar = evaluacion.id }, enabled = disponible) {
                        Text("Eliminar copia local")
                    }
                }
            }
        }
    }
    confirmar?.let { id ->
        AlertDialog(
            onDismissRequest = { confirmar = null },
            title = { Text("Eliminar copia local") },
            text = { Text("El registro del servidor seguirá disponible.") },
            confirmButton = {
                Button(onClick = { historialViewModel.eliminar(id); confirmar = null }) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { confirmar = null }) { Text("Cancelar") } }
        )
    }
}
