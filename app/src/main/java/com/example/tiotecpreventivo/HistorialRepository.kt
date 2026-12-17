package com.example.tiotecpreventivo.data.local

class HistorialRepository(
    private val dao: HistorialEvaluacionDao,
    private val espacio: String
) {
    fun obtenerHistorial() = dao.obtenerTodo(espacio)

    suspend fun guardar(evaluacion: HistorialEvaluacionEntity) {
        dao.insertar(evaluacion.copy(espacioLocal = espacio))
    }

    suspend fun cambiarAvance(id: Long, cambio: Int) = dao.cambiarAvance(id, espacio, cambio)

    suspend fun eliminar(id: Long) = dao.eliminar(id, espacio)
}
