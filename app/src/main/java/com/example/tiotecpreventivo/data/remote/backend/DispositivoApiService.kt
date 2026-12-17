package com.example.tiotecpreventivo.data.remote.backend

import retrofit2.http.DELETE
import retrofit2.http.PUT
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface DispositivoApiService {

    @POST("dispositivos")
    suspend fun crearDispositivo(
        @Body dispositivo: DispositivoRequest
    ): DispositivoResponse

    @PUT("dispositivos/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body datos: DispositivoRequest): DispositivoResponse

    @DELETE("dispositivos/{id}")
    suspend fun eliminar(@Path("id") id: Long)

    @GET("dispositivos/perfil/{perfilId}")
    suspend fun listarPorPerfil(
        @Path("perfilId") perfilId: Long
    ): List<DispositivoResponse>
}