package com.example.tiotecpreventivo.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tiotecpreventivo.data.remote.backend.Cuenta
import com.example.tiotecpreventivo.viewmodel.*

@Composable
fun RegistrosScreen(
    cuenta: Cuenta, onVolver: () -> Unit, onEvaluar: (Long, Long, Long?) -> Unit,
    viewModel: RegistrosViewModel = viewModel()
) {
    val estado = viewModel.uiState
    val perfil = estado.seleccionado
    val propio = perfil?.cuentaId == cuenta.id
    val editar = cuenta.rol.puedeEditar(propio)
    val eliminar = cuenta.rol.puedeEliminar(propio)

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("registros-lista").padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            TextButton(onClick = onVolver) { Text("Volver") }
            Text("Registros del servidor", style = MaterialTheme.typography.headlineMedium)
            AnimatedVisibility(estado.cargando) { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            if (estado.editor == null && estado.confirmar == null) {
                estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        }
        if (perfil == null) {
            item {
                Text("Perfiles", style = MaterialTheme.typography.titleLarge)
                if (!estado.cargando && estado.perfiles.isEmpty()) Text("No hay perfiles registrados.")
            }
            items(estado.perfiles, key = { it.id }) { opcion ->
                Button(
                    onClick = { viewModel.cargarPerfil(opcion) },
                    enabled = !estado.cargando, modifier = Modifier.fillMaxWidth()
                ) { Text("${opcion.nombre} · ${opcion.nivelExperiencia}") }
            }
        } else {
            item {
                Text("${perfil.nombre} · ${perfil.nivelExperiencia}")
                TextButton(onClick = viewModel::cargarPerfiles, enabled = !estado.cargando) { Text("Ver perfiles") }
                AccionesRegistro(editar, eliminar, !estado.cargando, "perfil",
                    { viewModel.editarPerfil(perfil) },
                    { viewModel.solicitarEliminar(RegistroObjetivo(TipoRegistro.PERFIL, perfil.id)) })
                Text("Dispositivos", style = MaterialTheme.typography.titleLarge)
                if (estado.dispositivos.isEmpty()) Text("Este perfil aún no tiene dispositivos.")
                if (editar) Button(onClick = { viewModel.editarDispositivo(null) }, enabled = !estado.cargando) {
                    Text("Agregar dispositivo")
                }
            }
            items(estado.dispositivos, key = { "equipo-${it.id}" }) { equipo ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text("${equipo.nombre} · ${equipo.tipo} · ${equipo.sistemaOperativo}")
                        AccionesRegistro(editar, eliminar, !estado.cargando, "dispositivo",
                            { viewModel.editarDispositivo(equipo) },
                            { viewModel.solicitarEliminar(RegistroObjetivo(TipoRegistro.DISPOSITIVO, equipo.id)) })
                        if (editar) TextButton(
                            onClick = { onEvaluar(perfil.id, equipo.id, null) }, enabled = !estado.cargando
                        ) { Text("Nueva evaluación") }
                    }
                }
            }
            item {
                Text("Evaluaciones", style = MaterialTheme.typography.titleLarge)
                if (estado.evaluaciones.isEmpty()) Text("Este perfil aún no tiene evaluaciones.")
            }
            items(estado.evaluaciones, key = { "evaluacion-${it.id}" }) { resultado ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val equipo = estado.dispositivos.firstOrNull { it.id == resultado.dispositivoId }
                        Text(equipo?.nombre ?: "Dispositivo ${resultado.dispositivoId}")
                        Text("${resultado.nivelRiesgo} · ${resultado.respuestasSeguras} de 6 respuestas seguras")
                        Text(resultado.recomendaciones.orEmpty())
                        AccionesRegistro(editar && equipo != null, eliminar, !estado.cargando, "evaluación",
                            { onEvaluar(perfil.id, resultado.dispositivoId, resultado.id) },
                            { viewModel.solicitarEliminar(RegistroObjetivo(TipoRegistro.EVALUACION, resultado.id)) })
                    }
                }
            }
        }
        item {
            OutlinedButton(onClick = viewModel::recargar, enabled = !estado.cargando) { Text("Actualizar registros") }
        }
    }

    estado.editor?.let { editor ->
        val esEquipo = editor.objetivo.tipo == TipoRegistro.DISPOSITIVO
        AlertDialog(
            onDismissRequest = viewModel::cancelar,
            title = { Text(if (editor.objetivo.id == 0L) "Agregar dispositivo" else "Editar ${editor.objetivo.tipo.etiqueta}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CampoValidado("Nombre", editor.nombre, editor.errores[0], !estado.cargando) {
                        viewModel.editarCampo(0, it)
                    }
                    CampoValidado(if (esEquipo) "Tipo" else "Experiencia digital", editor.detalle,
                        editor.errores[1], !estado.cargando) { viewModel.editarCampo(1, it) }
                    if (esEquipo) CampoValidado("Sistema operativo", editor.sistema, editor.errores[2],
                        !estado.cargando) { viewModel.editarCampo(2, it) }
                    estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                Button(onClick = viewModel::guardarEdicion, enabled = !estado.cargando) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = viewModel::cancelar, enabled = !estado.cargando) { Text("Cancelar") } }
        )
    }
    estado.confirmar?.let { objetivo ->
        AlertDialog(
            onDismissRequest = viewModel::cancelar,
            title = { Text("Eliminar ${objetivo.tipo.etiqueta}") },
            text = { Text(estado.error ?: "¿Confirmas que quieres eliminar este registro del servidor?") },
            confirmButton = { Button(onClick = viewModel::eliminar, enabled = !estado.cargando) { Text("Eliminar") } },
            dismissButton = { TextButton(onClick = viewModel::cancelar, enabled = !estado.cargando) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun AccionesRegistro(
    editar: Boolean, eliminar: Boolean, habilitado: Boolean, nombre: String,
    onEditar: () -> Unit, onEliminar: () -> Unit
) {
    if (editar) TextButton(onClick = onEditar, enabled = habilitado) { Text("Editar $nombre") }
    if (eliminar) TextButton(onClick = onEliminar, enabled = habilitado) { Text("Eliminar $nombre") }
}
