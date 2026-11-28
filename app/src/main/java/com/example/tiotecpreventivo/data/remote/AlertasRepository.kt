package com.example.tiotecpreventivo.data.remote

class AlertasRepository {

    suspend fun obtenerAlertas(): List<KevVulnerability> {
        return CisaRetrofitClient.api
            .obtenerCatalogo()
            .vulnerabilities
            .take(10)
    }
}