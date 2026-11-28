package com.example.tiotecpreventivo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tiotecpreventivo.viewmodel.AlertasUiState
import com.example.tiotecpreventivo.viewmodel.AlertasViewModel

@Composable
fun AlertasScreen(onVolver: () -> Unit, viewModel: AlertasViewModel = viewModel()) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Button(onClick = onVolver) { Text("Volver") }
            Text("Alertas de seguridad", style = MaterialTheme.typography.headlineMedium)
            Text("Últimas incorporaciones al catálogo público CISA KEV")
        }

        when (val state = viewModel.uiState) {
            AlertasUiState.Cargando -> item {
                CircularProgressIndicator()
                Text("Cargando alertas…")
            }
            is AlertasUiState.Error -> item {
                Text(state.mensaje, color = MaterialTheme.colorScheme.error)
                Button(onClick = viewModel::cargarAlertas) { Text("Reintentar") }
            }
            is AlertasUiState.Exito -> {
                if (state.alertas.isEmpty()) item { Text("El catálogo no tiene alertas disponibles.") }
                items(state.alertas, key = { it.cveId }) { alerta ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(alerta.cveId, style = MaterialTheme.typography.titleMedium)
                            Text("${alerta.proveedor} · ${alerta.producto}")
                            Text("Fecha de incorporación · ${alerta.fechaAgregada}")
                            Text(alerta.accionRequerida)
                        }
                    }
                }
            }
        }
    }
}
