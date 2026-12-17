package com.example.tiotecpreventivo.data.remote.backend

class DispositivoRemoteRepository(
    private val api: DispositivoApiService = BackendRetrofitClient.retrofit.create(DispositivoApiService::class.java)
) {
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

    suspend fun actualizar(id: Long, datos: DispositivoRequest) = api.actualizar(id, datos)

    suspend fun eliminar(id: Long) = api.eliminar(id)

    suspend fun listarPorPerfil(
        perfilId: Long
    ): List<DispositivoResponse> {
        return api.listarPorPerfil(perfilId)
    }
}