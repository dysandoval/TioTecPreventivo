package com.example.tiotecpreventivo.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiotecpreventivo.data.remote.backend.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

enum class TipoRegistro(val etiqueta: String) {
    PERFIL("perfil"), DISPOSITIVO("dispositivo"), EVALUACION("evaluación")
}

data class RegistroObjetivo(val tipo: TipoRegistro, val id: Long)
data class EditorRegistro(
    val objetivo: RegistroObjetivo,
    val nombre: String,
    val detalle: String,
    val sistema: String = "",
    val errores: List<String?> = listOf(null, null, null)
)

data class RegistrosUiState(
    val perfiles: List<PerfilResponse> = emptyList(),
    val seleccionado: PerfilResponse? = null,
    val dispositivos: List<DispositivoResponse> = emptyList(),
    val evaluaciones: List<EvaluacionResponse> = emptyList(),
    val editor: EditorRegistro? = null,
    val confirmar: RegistroObjetivo? = null,
    val cargando: Boolean = false,
    val error: String? = null
)

class RegistrosViewModel(
    private val perfiles: PerfilApiService = BackendRetrofitClient.perfiles,
    private val dispositivos: DispositivoRemoteRepository = DispositivoRemoteRepository(),
    private val evaluaciones: EvaluacionRemoteRepository = EvaluacionRemoteRepository()
) : ViewModel() {

    var uiState by mutableStateOf(RegistrosUiState())
        private set

    init {
        cargarPerfiles()
    }

    fun cargarPerfiles() {
        operar { resumen() }
    }

    fun cargarPerfil(perfil: PerfilResponse) {
        operar { detalle(perfil) }
    }

    fun recargar() {
        val perfil = uiState.seleccionado
        if (perfil == null) cargarPerfiles() else cargarPerfil(perfil)
    }

    fun editarPerfil(perfil: PerfilResponse) {
        uiState = uiState.copy(editor = EditorRegistro(
            RegistroObjetivo(TipoRegistro.PERFIL, perfil.id), perfil.nombre, perfil.nivelExperiencia
        ), error = null)
    }

    fun editarDispositivo(equipo: DispositivoResponse?) {
        uiState = uiState.copy(editor = EditorRegistro(
            RegistroObjetivo(TipoRegistro.DISPOSITIVO, equipo?.id ?: 0),
            equipo?.nombre.orEmpty(), equipo?.tipo.orEmpty(), equipo?.sistemaOperativo.orEmpty()
        ), error = null)
    }

    fun editarCampo(indice: Int, valor: String) {
        val editor = uiState.editor ?: return
        val errores = editor.errores.toMutableList().apply { this[indice] = null }
        val datos = when (indice) {
            0 -> editor.copy(nombre = valor, errores = errores)
            1 -> editor.copy(detalle = valor, errores = errores)
            else -> editor.copy(sistema = valor, errores = errores)
        }
        uiState = uiState.copy(editor = datos, error = null)
    }

    fun solicitarEliminar(objetivo: RegistroObjetivo) {
        uiState = uiState.copy(confirmar = objetivo, error = null)
    }

    fun cancelar() {
        if (!uiState.cargando) uiState = uiState.copy(editor = null, confirmar = null, error = null)
    }

    fun guardarEdicion() {
        val editor = uiState.editor ?: return
        val perfil = uiState.seleccionado ?: return
        val errores = erroresRegistro(editor)
        if (errores.any { it != null }) {
            uiState = uiState.copy(editor = editor.copy(errores = errores))
            return
        }
        operar {
            val nombre = editor.nombre.trim()
            val valor = editor.detalle.trim()
            when (editor.objetivo.tipo) {
                TipoRegistro.PERFIL -> {
                    val actualizado = perfiles.actualizarPerfil(perfil.id, PerfilRequest(nombre, valor))
                    uiState = uiState.copy(editor = null, seleccionado = actualizado)
                    detalle(actualizado)
                }
                TipoRegistro.DISPOSITIVO -> {
                    val datos = DispositivoRequest(perfil.id, nombre, valor, editor.sistema.trim())
                    if (editor.objetivo.id == 0L) {
                        dispositivos.crearDispositivo(datos.perfilId, datos.nombre, datos.tipo, datos.sistemaOperativo)
                    } else {
                        dispositivos.actualizar(editor.objetivo.id, datos)
                    }
                    uiState = uiState.copy(editor = null)
                    detalle(perfil)
                }
                TipoRegistro.EVALUACION -> error("La evaluación se edita con el cuestionario.")
            }
        }
    }

    fun eliminar() {
        val objetivo = uiState.confirmar ?: return
        val perfil = uiState.seleccionado ?: return
        operar {
            when (objetivo.tipo) {
                TipoRegistro.PERFIL -> perfiles.eliminarPerfil(objetivo.id)
                TipoRegistro.DISPOSITIVO -> dispositivos.eliminar(objetivo.id)
                TipoRegistro.EVALUACION -> evaluaciones.eliminar(objetivo.id)
            }
            uiState = uiState.copy(confirmar = null)
            if (objetivo.tipo == TipoRegistro.PERFIL) resumen() else detalle(perfil)
        }
    }

    private suspend fun resumen() = RegistrosUiState(
        perfiles = perfiles.listarPerfiles().sortedByDescending { it.id }
    )

    private suspend fun detalle(perfil: PerfilResponse): RegistrosUiState = coroutineScope {
        val equipos = async { dispositivos.listarPorPerfil(perfil.id) }
        val resultados = async { evaluaciones.listarPorPerfil(perfil.id) }
        RegistrosUiState(
            perfiles = uiState.perfiles,
            seleccionado = perfil,
            dispositivos = equipos.await().sortedByDescending { it.id },
            evaluaciones = resultados.await().sortedByDescending { it.id }
        )
    }

    private fun operar(accion: suspend () -> RegistrosUiState) {
        if (uiState.cargando) return
        uiState = uiState.copy(cargando = true, error = null)
        viewModelScope.launch {
            try {
                uiState = accion()
            } catch (error: CancellationException) {
                throw error
            } catch (error: IOException) {
                uiState = uiState.copy(cargando = false, error = "Conexión interrumpida. Revisa el servicio y actualiza los registros.")
            } catch (error: HttpException) {
                uiState = uiState.copy(cargando = false, error = mensajeRegistro(error.code()))
            }
        }
    }
}

fun erroresRegistro(editor: EditorRegistro): List<String?> {
    val nombre = "Ingresa entre 3 y 80 caracteres.".takeUnless { editor.nombre.trim().length in 3..80 }
    val detalle = "Completa el campo con hasta 80 caracteres.".takeUnless { editor.detalle.trim().length in 1..80 }
    val sistema = "Indica el sistema operativo con hasta 80 caracteres.".takeUnless {
        editor.objetivo.tipo == TipoRegistro.PERFIL || editor.sistema.trim().length in 1..80
    }
    return listOf(nombre, detalle, sistema)
}

fun mensajeRegistro(codigo: Int): String = when (codigo) {
    400 -> "Revisa los datos ingresados."
    401 -> "Tu sesión ha caducado."
    403 -> "Tu rol no permite esta operación."
    404 -> "El registro ya no está disponible."
    409 -> "Elimina primero las evaluaciones y luego los dispositivos asociados."
    else -> "El servidor no pudo completar la operación."
}
