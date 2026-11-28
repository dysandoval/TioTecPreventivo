package com.example.tiotecpreventivo.data.remote.backend

data class DispositivoRequest(
    val perfilId: Long,
    val nombre: String,
    val tipo: String,
    val sistemaOperativo: String
)

data class DispositivoResponse(
    val id: Long,
    val perfilId: Long,
    val nombre: String,
    val tipo: String,
    val sistemaOperativo: String
)