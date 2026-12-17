package com.example.tiotecpreventivo.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiotecpreventivo.data.remote.AlertasRepository
import com.example.tiotecpreventivo.data.remote.KevVulnerability
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

sealed interface AlertasUiState {

    data object Cargando : AlertasUiState

    data class Exito(
        val alertas: List<KevVulnerability>
    ) : AlertasUiState

    data class Error(
        val mensaje: String
    ) : AlertasUiState
}

class AlertasViewModel(private val repository: AlertasRepository = AlertasRepository()) : ViewModel() {

    var uiState: AlertasUiState by mutableStateOf(
        AlertasUiState.Cargando
    )
        private set

    init {
        cargarAlertas()
    }

    fun cargarAlertas() {
        viewModelScope.launch {
            uiState = AlertasUiState.Cargando

            uiState = try {
                val alertas = repository.obtenerAlertas()

                AlertasUiState.Exito(alertas)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AlertasUiState.Error(
                    "No se pudieron cargar las alertas de seguridad."
                )
            }
        }
    }
}