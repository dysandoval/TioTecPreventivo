package com.example.tiotecpreventivo.data.remote.backend

class EvaluacionRemoteRepository(
    private val api: EvaluacionApiService = BackendRetrofitClient.retrofit.create(EvaluacionApiService::class.java)
) {
    suspend fun crearEvaluacion(
        perfilId: Long,
        dispositivoId: Long,
        respuestasSeguras: Int,
        recomendaciones: String
    ): EvaluacionResponse {
        return api.crearEvaluacion(
            EvaluacionRequest(
                perfilId = perfilId,
                dispositivoId = dispositivoId,
                respuestasSeguras = respuestasSeguras,
                recomendaciones = recomendaciones
            )
        )
    }

    suspend fun actualizar(id: Long, datos: EvaluacionRequest) = api.actualizar(id, datos)

    suspend fun eliminar(id: Long) = api.eliminar(id)

    suspend fun listarPorPerfil(
        perfilId: Long
    ): List<EvaluacionResponse> {
        return api.listarPorPerfil(perfilId)
    }
}