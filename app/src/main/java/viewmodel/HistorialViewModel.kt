package com.example.tiotecpreventivo.viewmodel

import android.database.sqlite.SQLiteException
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.viewModelScope
import com.example.tiotecpreventivo.data.local.AppDatabase
import com.example.tiotecpreventivo.data.local.HistorialEvaluacionEntity
import com.example.tiotecpreventivo.data.local.HistorialRepository
import com.example.tiotecpreventivo.data.remote.backend.SesionActiva
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistorialViewModel(private val repository: HistorialRepository) : ViewModel() {
    companion object {
        val Factory = viewModelFactory {
            initializer {
                val aplicacion = checkNotNull(this[APPLICATION_KEY])
                val dao = AppDatabase.obtenerInstancia(aplicacion).historialEvaluacionDao()
                HistorialViewModel(HistorialRepository(dao, checkNotNull(SesionActiva.actual).cuenta.espacioLocal))
            }
        }
    }

    val historial = repository.obtenerHistorial().catch { causa ->
        if (causa !is SQLiteException) throw causa
        error = "No se pudo leer el historial local."
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    var guardando by mutableStateOf(false)
        private set
    var guardado by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun guardarEvaluacion(
        nivelRiesgo: String, respuestasSeguras: Int, recomendaciones: List<String>,
        accionesCompletadas: Int, accionesTotales: Int
    ) {
        if (guardado) return
        operar {
            repository.guardar(HistorialEvaluacionEntity(
                fecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date()),
                nivelRiesgo = nivelRiesgo,
                respuestasSeguras = respuestasSeguras,
                recomendaciones = recomendaciones.joinToString("\n"),
                accionesCompletadas = accionesCompletadas,
                accionesTotales = accionesTotales
            ))
            guardado = true
        }
    }

    fun cambiarAvance(id: Long, cambio: Int) {
        operar {
            if (repository.cambiarAvance(id, cambio) == 0) error = "La copia local ya no existe."
        }
    }

    fun eliminar(id: Long) {
        operar {
            if (repository.eliminar(id) == 0) error = "La copia local ya no existe."
        }
    }

    private fun operar(accion: suspend () -> Unit) {
        if (guardando) return
        guardando = true
        error = null
        viewModelScope.launch {
            try {
                accion()
            } catch (_: SQLiteException) {
                error = "No se pudo modificar el historial local."
            } finally {
                guardando = false
            }
        }
    }
}
