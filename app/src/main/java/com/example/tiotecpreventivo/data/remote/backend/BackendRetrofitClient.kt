package com.example.tiotecpreventivo.data.remote.backend

import com.example.tiotecpreventivo.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object BackendRetrofitClient {
    val perfiles: PerfilApiService by lazy { retrofit.create(PerfilApiService::class.java) }

    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.BACKEND_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}
