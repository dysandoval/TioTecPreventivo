package com.example.tiotecpreventivo.data.remote.backend

import androidx.compose.runtime.mutableStateOf

object SesionActiva {
    private val sesion = mutableStateOf<Sesion?>(null)
    val actual: Sesion? get() = sesion.value
    private val vencida = mutableStateOf(false)
    val caduco: Boolean get() = vencida.value

    @Synchronized
    fun abrir(valor: Sesion) {
        sesion.value = valor.copy(codigoRecuperacion = null)
        vencida.value = false
    }

    @Synchronized
    fun actualizar(cuenta: Cuenta, token: String) {
        sesion.value?.takeIf { it.token == token }?.let {
            sesion.value = it.copy(cuenta = cuenta)
        }
    }

    @Synchronized
    fun cerrar(token: String, porCaducidad: Boolean = false) {
        if (sesion.value?.token == token) {
            sesion.value = null
            vencida.value = porCaducidad
        }
    }
}
