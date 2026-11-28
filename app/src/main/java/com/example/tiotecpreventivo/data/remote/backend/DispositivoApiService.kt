package com.example.tiotecpreventivo.data.remote.backend

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface DispositivoApiService {

    @POST("dispositivos")
    suspend fun crearDispositivo(
        @Body dispositivo: DispositivoRequest
    ): DispositivoResponse

    @GET("dispositivos")
    suspend fun listarDispositivos(): List<DispositivoResponse>

    @GET("dispositivos/perfil/{perfilId}")
    suspend fun listarPorPerfil(
        @Path("perfilId") perfilId: Long
    ): List<DispositivoResponse>
}