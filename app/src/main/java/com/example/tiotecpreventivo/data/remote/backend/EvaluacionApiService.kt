package com.example.tiotecpreventivo.data.remote.backend

import retrofit2.http.DELETE
import retrofit2.http.PUT
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface EvaluacionApiService {

    @POST("evaluaciones")
    suspend fun crearEvaluacion(
        @Body evaluacion: EvaluacionRequest
    ): EvaluacionResponse

    @PUT("evaluaciones/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body datos: EvaluacionRequest): EvaluacionResponse

    @DELETE("evaluaciones/{id}")
    suspend fun eliminar(@Path("id") id: Long)

    @GET("evaluaciones/perfil/{perfilId}")
    suspend fun listarPorPerfil(
        @Path("perfilId") perfilId: Long
    ): List<EvaluacionResponse>

}