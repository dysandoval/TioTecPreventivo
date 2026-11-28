package com.example.tiotecpreventivo.data.remote.backend

data class EvaluacionRequest(
    val perfilId: Long,
    val dispositivoId: Long,
    val nivelRiesgo: String,
    val respuestasSeguras: Int,
    val recomendaciones: String
)

data class EvaluacionResponse(
    val id: Long,
    val perfilId: Long,
    val dispositivoId: Long,
    val nivelRiesgo: String,
    val respuestasSeguras: Int,
    val recomendaciones: String
)