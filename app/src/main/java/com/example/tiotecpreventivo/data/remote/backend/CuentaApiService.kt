package com.example.tiotecpreventivo.data.remote.backend

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT

enum class Rol(val etiqueta: String) {
    PARTICIPANTE("Participante"), ASESOR("Asesor"), AUDITOR("Auditor"), ADMINISTRADOR("Administrador");

    fun puedeCrear() = this != AUDITOR

    fun puedeEditar(esPropio: Boolean) =
        this == ADMINISTRADOR || this == ASESOR || (this == PARTICIPANTE && esPropio)

    fun puedeEliminar(esPropio: Boolean) =
        this == ADMINISTRADOR || (this == PARTICIPANTE && esPropio)
}

data class Cuenta(val id: Long, val nombre: String, val usuario: String, val rol: Rol, val espacioLocal: String)
data class Sesion(val token: String, val cuenta: Cuenta, val codigoRecuperacion: String?)
data class RegistroCuenta(val usuario: String, val nombre: String, val clave: String)
data class EntradaCuenta(val usuario: String, val clave: String)
data class RecuperarCuenta(val usuario: String, val codigo: String, val clave: String)
data class CodigoRecuperacion(val codigoRecuperacion: String)
data class EditarCuenta(val nombre: String)

interface CuentaApiService {
    @POST("cuentas/registro")
    suspend fun registrar(@Body datos: RegistroCuenta): Sesion

    @POST("cuentas/sesion")
    suspend fun entrar(@Body datos: EntradaCuenta): Sesion

    @DELETE("cuentas/sesion")
    suspend fun salir(@Header("Authorization") token: String)

    @POST("cuentas/recuperacion")
    suspend fun recuperar(@Body datos: RecuperarCuenta): CodigoRecuperacion

    @PUT("cuentas/me")
    suspend fun editar(@Body datos: EditarCuenta, @Header("Authorization") token: String): Cuenta
}
