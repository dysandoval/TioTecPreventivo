package com.example.tiotecpreventivo.data.remote.backend

class DispositivoRemoteRepository {

    private val api = BackendRetrofitClient.retrofit
        .create(DispositivoApiService::class.java)

    suspend fun crearDispositivo(
        perfilId: Long,
        nombre: String,
        tipo: String,
        sistemaOperativo: String
    ): DispositivoResponse {
        return api.crearDispositivo(
            DispositivoRequest(
                perfilId = perfilId,
                nombre = nombre,
                tipo = tipo,
                sistemaOperativo = sistemaOperativo
            )
        )
    }

    suspend fun listarPorPerfil(
        perfilId: Long
    ): List<DispositivoResponse> {
        return api.listarPorPerfil(perfilId)
    }
}