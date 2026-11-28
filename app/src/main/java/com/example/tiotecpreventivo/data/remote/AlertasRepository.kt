package com.example.tiotecpreventivo.data.remote

class AlertasRepository {

    suspend fun obtenerAlertas(): List<KevVulnerability> {
        return CisaRetrofitClient.api
            .obtenerCatalogo()
            .vulnerabilities
            .sortedByDescending { it.fechaAgregada }
            .take(10)
    }
}