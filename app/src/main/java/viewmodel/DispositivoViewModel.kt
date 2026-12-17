package com.example.tiotecpreventivo.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiotecpreventivo.data.remote.backend.DispositivoRemoteRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class DispositivoUiState(
    val nombre: String = "",
    val tipo: String = "",
    val sistemaOperativo: String = "",
    val nombreError: String? = null,
    val tipoError: String? = null,
    val sistemaError: String? = null,
    val validado: Boolean = false,
    val cargando: Boolean = false,
    val errorServidor: String? = null,
    val dispositivoId: Long? = null
)

class DispositivoViewModel(
    private val repository: DispositivoRemoteRepository = DispositivoRemoteRepository()
) : ViewModel() {
    var uiState by mutableStateOf(DispositivoUiState())
        private set

    private var perfilGuardado: Long? = null

    fun reiniciar() {
        perfilGuardado = null
        uiState = DispositivoUiState()
    }

    fun cambiarNombre(nombre: String) {
        uiState = uiState.copy(
            nombre = nombre,
            nombreError = null,
            validado = false,
            dispositivoId = null,
            errorServidor = null
        )
    }

    fun cambiarTipo(tipo: String) {
        uiState = uiState.copy(
            tipo = tipo,
            tipoError = null,
            validado = false,
            dispositivoId = null,
            errorServidor = null
        )
    }

    fun cambiarSistemaOperativo(sistemaOperativo: String) {
        uiState = uiState.copy(
            sistemaOperativo = sistemaOperativo,
            sistemaError = null,
            validado = false,
            dispositivoId = null,
            errorServidor = null
        )
    }

    fun validarFormulario(): Boolean {
        val errorNombre =
            if (uiState.nombre.trim().length > 80) {
                "Usa hasta 80 caracteres."
            } else if (uiState.nombre.trim().length < 3) {
                "Ingresa un nombre de al menos 3 letras."
            } else {
                null
            }

        val errorTipo =
            if (uiState.tipo.trim().length > 80) {
                "Usa hasta 80 caracteres."
            } else if (uiState.tipo.trim().length < 1) {
                "Indica el tipo de dispositivo."
            } else {
                null
            }

        val errorSistema =
            if (uiState.sistemaOperativo.trim().length > 80) {
                "Usa hasta 80 caracteres."
            } else if (uiState.sistemaOperativo.trim().length < 1) {
                "Indica el sistema operativo."
            } else {
                null
            }

        val esValido = errorNombre == null &&
                errorTipo == null &&
                errorSistema == null

        uiState = uiState.copy(
            nombreError = errorNombre,
            tipoError = errorTipo,
            sistemaError = errorSistema,
            validado = esValido
        )

        return esValido
    }

    fun guardarEnBackend(
        perfilId: Long,
        alExito: () -> Unit
    ) {
        if (uiState.cargando || !validarFormulario()) return
        if (uiState.dispositivoId != null && perfilGuardado == perfilId) {
            alExito()
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(
                cargando = true,
                errorServidor = null
            )

            val dispositivo = try {
                repository.crearDispositivo(
                    perfilId = perfilId,
                    nombre = uiState.nombre.trim(),
                    tipo = uiState.tipo.trim(),
                    sistemaOperativo = uiState.sistemaOperativo.trim()
                )

            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                uiState = uiState.copy(cargando = false, errorServidor = mensajeRegistro(e.code()))
                return@launch
            } catch (e: IOException) {
                uiState = uiState.copy(
                    cargando = false,
                    errorServidor =
                        "No se pudo guardar el dispositivo. Revisa la conexión e inténtalo de nuevo."
                )
                return@launch
            }
            perfilGuardado = perfilId
            uiState = uiState.copy(cargando = false, dispositivoId = dispositivo.id)
            alExito()
        }
    }
}