package com.example.tiotecpreventivo.data.remote.backend

import com.example.tiotecpreventivo.BuildConfig
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object BackendRetrofitClient {
    val perfiles: PerfilApiService by lazy { retrofit.create(PerfilApiService::class.java) }
    private val clientePreventivo = OkHttpClient.Builder().addInterceptor { cadena ->
        val sesion = SesionActiva.actual
        val solicitud = cadena.request().newBuilder()
        sesion?.let { solicitud.header("Authorization", "Bearer ${it.token}") }
        val respuesta = cadena.proceed(solicitud.build())
        if (respuesta.code == 401 && sesion != null) SesionActiva.cerrar(sesion.token, true)
        respuesta
    }.build()

    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.BACKEND_BASE_URL)
            .client(clientePreventivo)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val cuentas: CuentaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.CUENTAS_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CuentaApiService::class.java)
    }
}
