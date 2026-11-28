package com.example.tiotecpreventivo.data.remote.backend

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface EvaluacionApiService {

    @POST("evaluaciones")
    suspend fun crearEvaluacion(
        @Body evaluacion: EvaluacionRequest
    ): EvaluacionResponse

    @GET("evaluaciones")
    suspend fun listarEvaluaciones(): List<EvaluacionResponse>

    @GET("evaluaciones/perfil/{perfilId}")
    suspend fun listarPorPerfil(
        @Path("perfilId") perfilId: Long
    ): List<EvaluacionResponse>

    @GET("evaluaciones/dispositivo/{dispositivoId}")
    suspend fun listarPorDispositivo(
        @Path("dispositivoId") dispositivoId: Long
    ): List<EvaluacionResponse>
}