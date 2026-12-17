package com.example.tiotecpreventivo.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HistorialEvaluacionDao {
    @Insert
    suspend fun insertar(evaluacion: HistorialEvaluacionEntity)

    @Query("SELECT * FROM historial_evaluaciones WHERE espacioLocal = :espacio ORDER BY id DESC")
    fun obtenerTodo(espacio: String): Flow<List<HistorialEvaluacionEntity>>

    @Query("""
        UPDATE historial_evaluaciones
        SET accionesCompletadas = MAX(0, MIN(accionesTotales, accionesCompletadas + :cambio))
        WHERE id = :id AND espacioLocal = :espacio
    """)
    suspend fun cambiarAvance(id: Long, espacio: String, cambio: Int): Int

    @Query("DELETE FROM historial_evaluaciones WHERE id = :id AND espacioLocal = :espacio")
    suspend fun eliminar(id: Long, espacio: String): Int
}
