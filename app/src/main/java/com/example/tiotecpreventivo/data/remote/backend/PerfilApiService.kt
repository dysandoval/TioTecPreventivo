package com.example.tiotecpreventivo.data.remote.backend

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.POST

data class PerfilRequest(val nombre: String, val nivelExperiencia: String)

data class PerfilResponse(val id: Long, val nombre: String, val nivelExperiencia: String, val cuentaId: Long?)

interface PerfilApiService {
    @POST("perfiles")
    suspend fun crearPerfil(@Body perfil: PerfilRequest): PerfilResponse

    @PUT("perfiles/{id}")
    suspend fun actualizarPerfil(@Path("id") id: Long, @Body datos: PerfilRequest): PerfilResponse

    @DELETE("perfiles/{id}")
    suspend fun eliminarPerfil(@Path("id") id: Long)

    @GET("perfiles")
    suspend fun listarPerfiles(): List<PerfilResponse>
}
