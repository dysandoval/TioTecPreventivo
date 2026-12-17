package com.example.tiotecpreventivo.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiotecpreventivo.data.remote.backend.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

enum class FormularioCuenta { ENTRADA, REGISTRO, RECUPERACION, EDICION }
enum class CampoCuenta { USUARIO, NOMBRE, CLAVE, CODIGO }

data class CuentaUiState(
    val formulario: FormularioCuenta = FormularioCuenta.ENTRADA,
    val campos: Map<CampoCuenta, String> = emptyMap(),
    val errores: Map<CampoCuenta, String> = emptyMap(),
    val cargando: Boolean = false,
    val error: String? = null,
    val codigo: String? = null
)

class CuentaViewModel(
    private val api: CuentaApiService = BackendRetrofitClient.cuentas
) : ViewModel() {
    var uiState by mutableStateOf(CuentaUiState())
        private set
    private var sesionRegistrada: Sesion? = null

    fun mostrar(formulario: FormularioCuenta) {
        if (uiState.cargando) return
        val nombre = if (formulario == FormularioCuenta.EDICION) SesionActiva.actual?.cuenta?.nombre else null
        uiState = CuentaUiState(formulario, nombre?.let { mapOf(CampoCuenta.NOMBRE to it) }.orEmpty())
    }

    fun cambiar(campo: CampoCuenta, valor: String) {
        uiState = uiState.copy(campos = uiState.campos + (campo to valor), errores = uiState.errores - campo, error = null)
    }

    fun enviar(alEditar: () -> Unit = {}) {
        val estado = uiState
        if (estado.cargando) return
        val errores = validarCuenta(estado.formulario, estado.campos)
        if (errores.isNotEmpty()) {
            uiState = estado.copy(errores = errores)
            return
        }
        val usuario = estado.campos[CampoCuenta.USUARIO].orEmpty().trim()
        val nombre = estado.campos[CampoCuenta.NOMBRE].orEmpty().trim()
        val clave = estado.campos[CampoCuenta.CLAVE].orEmpty()
        val codigo = estado.campos[CampoCuenta.CODIGO].orEmpty().trim()
        uiState = estado.copy(cargando = true, error = null)
        viewModelScope.launch {
            try {
                when (estado.formulario) {
                    FormularioCuenta.ENTRADA -> {
                        val sesion = api.entrar(EntradaCuenta(usuario, clave))
                        uiState = CuentaUiState()
                        SesionActiva.abrir(sesion)
                    }
                    FormularioCuenta.REGISTRO -> {
                        val sesion = api.registrar(RegistroCuenta(usuario, nombre, clave))
                        sesionRegistrada = sesion
                        uiState = CuentaUiState(estado.formulario, codigo = sesion.codigoRecuperacion)
                    }
                    FormularioCuenta.RECUPERACION -> {
                        val nuevo = api.recuperar(RecuperarCuenta(usuario, codigo, clave))
                        uiState = CuentaUiState(estado.formulario, codigo = nuevo.codigoRecuperacion)
                    }
                    FormularioCuenta.EDICION -> {
                        val sesion = SesionActiva.actual
                        if (sesion != null) {
                            val cuenta = api.editar(EditarCuenta(nombre), "Bearer ${sesion.token}")
                            SesionActiva.actualizar(cuenta, sesion.token)
                        }
                        uiState = CuentaUiState()
                        alEditar()
                    }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: IOException) {
                uiState = estado.copy(error = "No se pudo conectar. Revisa los servicios y vuelve a intentar.")
            } catch (error: HttpException) {
                if (estado.formulario == FormularioCuenta.EDICION && error.code() == 401) {
                    SesionActiva.actual?.let { SesionActiva.cerrar(it.token, true) }
                    uiState = CuentaUiState()
                    return@launch
                }
                uiState = estado.copy(error = mensajeCuenta(error.code(), estado.formulario))
            }
        }
    }

    fun confirmarCodigo() {
        sesionRegistrada?.let(SesionActiva::abrir)
        sesionRegistrada = null
        uiState = CuentaUiState()
    }

    fun salir() {
        val sesion = SesionActiva.actual ?: return
        SesionActiva.cerrar(sesion.token)
        uiState = CuentaUiState()
        viewModelScope.launch {
            try {
                api.salir("Bearer ${sesion.token}")
            } catch (_: IOException) {
            } catch (_: HttpException) {
            }
        }
    }
}

fun camposCuenta(formulario: FormularioCuenta): List<CampoCuenta> = when (formulario) {
    FormularioCuenta.ENTRADA -> listOf(CampoCuenta.USUARIO, CampoCuenta.CLAVE)
    FormularioCuenta.REGISTRO -> listOf(CampoCuenta.NOMBRE, CampoCuenta.USUARIO, CampoCuenta.CLAVE)
    FormularioCuenta.RECUPERACION -> listOf(CampoCuenta.USUARIO, CampoCuenta.CODIGO, CampoCuenta.CLAVE)
    FormularioCuenta.EDICION -> listOf(CampoCuenta.NOMBRE)
}

fun validarCuenta(formulario: FormularioCuenta, valores: Map<CampoCuenta, String>): Map<CampoCuenta, String> =
    camposCuenta(formulario).mapNotNull { campo ->
        val valor = valores[campo].orEmpty()
        val error = when (campo) {
            CampoCuenta.USUARIO -> "Usa entre 3 y 30 letras, números, puntos, guiones o guiones bajos."
                .takeUnless { valor.trim().matches(Regex("[A-Za-z0-9._-]{3,30}")) }
            CampoCuenta.NOMBRE -> "Ingresa un nombre de 3 a 80 caracteres."
                .takeUnless { valor.trim().length in 3..80 && '\n' !in valor }
            CampoCuenta.CLAVE -> "Ingresa una contraseña de 8 a 72 caracteres."
                .takeUnless { valor.length in 8..72 }
            CampoCuenta.CODIGO -> "Ingresa los 32 caracteres del código de recuperación."
                .takeUnless { valor.trim().matches(Regex("[0-9A-Fa-f]{32}")) }
        }
        error?.let { campo to it }
    }.toMap()

fun mensajeCuenta(codigo: Int, formulario: FormularioCuenta): String = when (codigo) {
    400 -> "Revisa el formato de los campos."
    401 -> when (formulario) {
        FormularioCuenta.RECUPERACION -> "Usuario o código de recuperación incorrectos."
        FormularioCuenta.EDICION -> "Tu sesión ha caducado. Vuelve a iniciar sesión."
        else -> "Usuario o contraseña incorrectos."
    }
    409 -> "Ese usuario ya está registrado."
    else -> "El servicio de cuentas no pudo completar la operación. Inténtalo nuevamente."
}
