package com.example.tiotecpreventivo.viewmodel

import androidx.lifecycle.ViewModel

class FlujoViewModel : ViewModel() {
    var edicion: Pair<Long, Long>? = null
        private set

    fun editar(perfilId: Long, dispositivoId: Long) {
        edicion = perfilId to dispositivoId
    }

    fun limpiarEdicion() {
        edicion = null
    }
}
