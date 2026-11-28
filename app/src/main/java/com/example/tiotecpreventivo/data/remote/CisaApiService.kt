package com.example.tiotecpreventivo.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object CisaRetrofitClient {

    private const val BASE_URL =
        "https://www.cisa.gov/sites/default/files/feeds/"

    val api: CisaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CisaApiService::class.java)
    }
}