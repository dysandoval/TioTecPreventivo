package com.example.tiotecpreventivo.data.remote.backend

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

data class PerfilRequest(val nombre: String, val nivelExperiencia: String)

data class PerfilResponse(val id: Long, val nombre: String, val nivelExperiencia: String)

interface PerfilApiService {
    @POST("perfiles")
    suspend fun crearPerfil(@Body perfil: PerfilRequest): PerfilResponse

    @GET("perfiles")
    suspend fun listarPerfiles(): List<PerfilResponse>
}
