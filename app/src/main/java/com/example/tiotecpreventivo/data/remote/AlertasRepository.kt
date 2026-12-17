package com.example.tiotecpreventivo.data.remote

class AlertasRepository(private val api: CisaApiService = CisaRetrofitClient.api) {

    suspend fun obtenerAlertas(): List<KevVulnerability> {
        return api
            .obtenerCatalogo()
            .vulnerabilities
            .sortedByDescending { it.fechaAgregada }
            .take(10)
    }
}