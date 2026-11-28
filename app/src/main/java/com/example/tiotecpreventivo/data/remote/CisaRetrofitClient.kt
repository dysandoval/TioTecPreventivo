package com.example.tiotecpreventivo.data.remote

import retrofit2.http.GET

interface CisaApiService {

    @GET("known_exploited_vulnerabilities.json")
    suspend fun obtenerCatalogo(): KevCatalogResponse
}