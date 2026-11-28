package com.example.tiotecpreventivo.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiotecpreventivo.data.remote.backend.BackendRetrofitClient
import com.example.tiotecpreventivo.data.remote.backend.DispositivoRemoteRepository
import com.example.tiotecpreventivo.data.remote.backend.DispositivoResponse
import com.example.tiotecpreventivo.data.remote.backend.EvaluacionRemoteRepository
import com.example.tiotecpreventivo.data.remote.backend.EvaluacionResponse
import com.example.tiotecpreventivo.data.remote.backend.PerfilResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

data class RegistrosUiState(
    val perfiles: List<PerfilResponse> = emptyList(),
    val seleccionado: PerfilResponse? = null,
    val dispositivos: List<DispositivoResponse> = emptyList(),
    val evaluaciones: List<EvaluacionResponse> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null
)

class RegistrosViewModel : ViewModel() {
    private val dispositivoRepository = DispositivoRemoteRepository()
    private val evaluacionRepository = EvaluacionRemoteRepository()

    var uiState by mutableStateOf(RegistrosUiState())
        private set

    init {
        cargarPerfiles()
    }

    fun cargarPerfiles() {
        cargar(RegistrosUiState()) {
            copy(perfiles = BackendRetrofitClient.perfiles.listarPerfiles().sortedByDescending { it.id })
        }
    }

    fun cargarPerfil(perfil: PerfilResponse) {
        cargar(RegistrosUiState(perfiles = uiState.perfiles, seleccionado = perfil)) {
            coroutineScope {
                val equipos = async { dispositivoRepository.listarPorPerfil(perfil.id) }
                val resultados = async { evaluacionRepository.listarPorPerfil(perfil.id) }
                copy(
                    dispositivos = equipos.await().sortedByDescending { it.id },
                    evaluaciones = resultados.await().sortedByDescending { it.id }
                )
            }
        }
    }

    private fun cargar(
        estado: RegistrosUiState,
        consulta: suspend RegistrosUiState.() -> RegistrosUiState
    ) {
        if (uiState.cargando) return
        uiState = estado.copy(cargando = true)
        viewModelScope.launch {
            uiState = try {
                estado.consulta()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                estado.copy(error = "No se pudieron consultar los registros. Revisa la conexión.")
            }
        }
    }
}
