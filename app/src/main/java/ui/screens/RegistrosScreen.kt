package com.example.tiotecpreventivo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tiotecpreventivo.viewmodel.RegistrosViewModel

@Composable
fun RegistrosScreen(onVolver: () -> Unit, viewModel: RegistrosViewModel = viewModel()) {
    val state = viewModel.uiState
    val perfil = state.seleccionado
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Button(onClick = onVolver) { Text("Volver") }
            Text("Registros del servidor", style = MaterialTheme.typography.headlineMedium)
        }

        when {
            state.cargando -> item {
                CircularProgressIndicator()
                Text("Cargando registros…")
            }
            state.error != null -> item {
                Text(state.error, color = MaterialTheme.colorScheme.error)
                Button(onClick = {
                    if (perfil == null) viewModel.cargarPerfiles() else viewModel.cargarPerfil(perfil)
                }) { Text("Reintentar") }
                if (perfil != null) {
                    Button(onClick = viewModel::cargarPerfiles) { Text("Ver perfiles") }
                }
            }
            perfil == null -> {
                item {
                    Text("Perfiles", style = MaterialTheme.typography.titleLarge)
                    if (state.perfiles.isEmpty()) Text("No hay perfiles registrados.")
                }
                items(state.perfiles, key = { it.id }) { opcion ->
                    Button(
                        onClick = { viewModel.cargarPerfil(opcion) },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("${opcion.nombre} · ${opcion.nivelExperiencia}") }
                }
                item { Button(onClick = viewModel::cargarPerfiles) { Text("Actualizar perfiles") } }
            }
            else -> {
                item {
                    Text("${perfil.nombre} · ${perfil.nivelExperiencia}")
                    Button(onClick = viewModel::cargarPerfiles) { Text("Ver perfiles") }
                    Text("Dispositivos", style = MaterialTheme.typography.titleLarge)
                    if (state.dispositivos.isEmpty()) Text("Este perfil aún no tiene dispositivos.")
                }
                items(state.dispositivos, key = { "dispositivo-${it.id}" }) { equipo ->
                    Text("${equipo.nombre} · ${equipo.tipo} · ${equipo.sistemaOperativo}")
                }
                item {
                    Text("Evaluaciones", style = MaterialTheme.typography.titleLarge)
                    if (state.evaluaciones.isEmpty()) Text("Este perfil aún no tiene evaluaciones.")
                }
                items(state.evaluaciones, key = { "evaluacion-${it.id}" }) { evaluacion ->
                    val equipo = state.dispositivos.firstOrNull { it.id == evaluacion.dispositivoId }
                    Text(equipo?.nombre ?: "Dispositivo ${evaluacion.dispositivoId}")
                    Text("${evaluacion.nivelRiesgo} · ${evaluacion.respuestasSeguras} de 6 respuestas seguras")
                    Text(evaluacion.recomendaciones)
                }
            }
        }
    }
}
