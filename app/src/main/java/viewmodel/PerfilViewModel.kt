package com.example.tiotecpreventivo.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiotecpreventivo.data.remote.backend.BackendRetrofitClient
import com.example.tiotecpreventivo.data.remote.backend.PerfilRequest
import com.example.tiotecpreventivo.data.remote.backend.PerfilApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class PerfilUiState(
    val nombre: String = "",
    val nivelExperiencia: String = "",
    val nombreError: String? = null,
    val nivelError: String? = null,
    val cargando: Boolean = false,
    val perfilId: Long? = null,
    val errorServidor: String? = null
)

class PerfilViewModel(private val api: PerfilApiService = BackendRetrofitClient.perfiles) : ViewModel() {

    var uiState by mutableStateOf(PerfilUiState())
        private set

    fun reiniciar() {
        uiState = PerfilUiState()
    }

    fun guardarEnBackend(alExito: () -> Unit) {
        if (uiState.cargando || !validarFormulario()) return
        if (uiState.perfilId != null) {
            alExito()
            return
        }

        val solicitud = PerfilRequest(uiState.nombre.trim(), uiState.nivelExperiencia.trim())
        uiState = uiState.copy(cargando = true, errorServidor = null)

        viewModelScope.launch {
            val perfil = try {
                api.crearPerfil(solicitud)
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                uiState = uiState.copy(cargando = false, errorServidor = mensajeRegistro(e.code()))
                return@launch
            } catch (e: IOException) {
                uiState = uiState.copy(
                    cargando = false,
                    errorServidor = "No se pudo guardar el perfil. Revisa la conexión e inténtalo de nuevo."
                )
                return@launch
            }
            uiState = uiState.copy(cargando = false, perfilId = perfil.id)
            alExito()
        }
    }

    fun cambiarNombre(valor: String) {
        uiState = uiState.copy(
            nombre = valor,
            nombreError = null,
            perfilId = null,
            errorServidor = null
        )
    }

    fun cambiarNivel(valor: String) {
        uiState = uiState.copy(
            nivelExperiencia = valor,
            nivelError = null,
            perfilId = null,
            errorServidor = null
        )
    }

    fun validarFormulario(): Boolean {
        val errorNombre =
            if (uiState.nombre.trim().length > 80) {
                "Usa hasta 80 caracteres."
            } else if (uiState.nombre.trim().length < 3) {
                "Ingresa un nombre ficticio de al menos 3 letras."
            } else {
                null
            }

        val errorNivel =
            if (uiState.nivelExperiencia.trim().length > 80) {
                "Usa hasta 80 caracteres."
            } else if (uiState.nivelExperiencia.trim().length < 1) {
                "Indica tu nivel de experiencia digital."
            } else {
                null
            }

        uiState = uiState.copy(
            nombreError = errorNombre,
            nivelError = errorNivel
        )

        return errorNombre == null && errorNivel == null
    }
}