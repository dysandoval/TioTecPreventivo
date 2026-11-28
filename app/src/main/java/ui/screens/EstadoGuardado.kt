package com.example.tiotecpreventivo.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun EstadoGuardado(cargando: Boolean, guardado: Boolean, error: String?) {
    BackHandler(enabled = cargando) {}
    when {
        cargando -> Text("Guardando en el servidor…")
        error != null -> Text(error, color = MaterialTheme.colorScheme.error)
        guardado -> Text("Guardado en el servidor", color = MaterialTheme.colorScheme.primary)
    }
}
