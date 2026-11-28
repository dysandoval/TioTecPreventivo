package com.example.tiotecpreventivo.data.remote.backend

class EvaluacionRemoteRepository {

    private val api = BackendRetrofitClient.retrofit
        .create(EvaluacionApiService::class.java)

    suspend fun crearEvaluacion(
        perfilId: Long,
        dispositivoId: Long,
        nivelRiesgo: String,
        respuestasSeguras: Int,
        recomendaciones: String
    ): EvaluacionResponse {
        return api.crearEvaluacion(
            EvaluacionRequest(
                perfilId = perfilId,
                dispositivoId = dispositivoId,
                nivelRiesgo = nivelRiesgo,
                respuestasSeguras = respuestasSeguras,
                recomendaciones = recomendaciones
            )
        )
    }

    suspend fun listarPorPerfil(
        perfilId: Long
    ): List<EvaluacionResponse> {
        return api.listarPorPerfil(perfilId)
    }
}