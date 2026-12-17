package com.example.tiotecpreventivo.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.tiotecpreventivo.data.remote.backend.SesionActiva
import com.example.tiotecpreventivo.ui.screens.*
import com.example.tiotecpreventivo.viewmodel.*
import java.util.UUID

@Composable
fun AppNavigation() {
    val cuenta: CuentaViewModel = viewModel()
    val sesion = SesionActiva.actual
    if (sesion == null) {
        LaunchedEffect(cuenta.uiState.formulario) {
            if (cuenta.uiState.formulario == FormularioCuenta.EDICION) cuenta.mostrar(FormularioCuenta.ENTRADA)
        }
        val nav = rememberNavController()
        NavHost(nav, startDestination = "cuenta") {
            composable("cuenta") {
                CuentaScreen(cuenta, onAlertas = { nav.navigate("alertas") })
            }
            composable("alertas") {
                AlertasScreen(onVolver = { nav.popBackStack() })
            }
        }
    } else {
        key(sesion.token) {
            NavegacionPreventiva(cuenta)
        }
    }
}

@Composable
private fun NavegacionPreventiva(cuenta: CuentaViewModel) {
    val nav = rememberNavController()
    val identidad = SesionActiva.actual?.cuenta ?: return
    val clave = remember { UUID.randomUUID().toString() }
    val perfil: PerfilViewModel = viewModel(key = "perfil-$clave")
    val dispositivo: DispositivoViewModel = viewModel(key = "dispositivo-$clave")
    val evaluacion: EvaluacionViewModel = viewModel(key = "evaluacion-$clave")
    val flujo: FlujoViewModel = viewModel(key = "flujo-$clave")

    NavHost(
        nav, startDestination = "inicio",
        enterTransition = { fadeIn() }, exitTransition = { fadeOut() }
    ) {
        composable("inicio") {
            InicioScreen(
                cuenta = identidad,
                onComenzar = {
                    perfil.reiniciar()
                    dispositivo.reiniciar()
                    evaluacion.reiniciar()
                    flujo.limpiarEdicion()
                    nav.navigate("perfil")
                },
                onAbrirRegistros = { nav.navigate("registros") },
                onAbrirAlertas = { nav.navigate("alertas") },
                onAbrirHistorial = { nav.navigate("historial") },
                onEditarCuenta = {
                    cuenta.mostrar(FormularioCuenta.EDICION)
                    nav.navigate("mi-perfil")
                },
                onSalir = cuenta::salir
            )
        }
        composable("mi-perfil") {
            CuentaScreen(cuenta, onVolver = { nav.popBackStack() })
        }
        composable("registros") { entrada ->
            val registros: RegistrosViewModel = viewModel()
            val actualizar = entrada.savedStateHandle.getStateFlow("actualizar", false).collectAsState().value
            LaunchedEffect(actualizar) {
                if (actualizar) {
                    registros.recargar()
                    entrada.savedStateHandle["actualizar"] = false
                }
            }
            RegistrosScreen(
                cuenta = identidad, viewModel = registros,
                onVolver = { nav.popBackStack() },
                onEvaluar = { perfilId, equipoId, evaluacionId ->
                    flujo.editar(perfilId, equipoId)
                    evaluacion.reiniciar(evaluacionId)
                    nav.navigate("evaluacion")
                }
            )
        }
        composable("alertas") {
            AlertasScreen(onVolver = { nav.popBackStack() })
        }
        composable("perfil") {
            PerfilScreen(perfil, onContinuar = { nav.navigate("dispositivo") })
        }
        composable("dispositivo") {
            val perfilId = perfil.uiState.perfilId
            if (perfilId == null) {
                VolverAInicio(nav)
            } else {
                DispositivoScreen(dispositivo, perfilId, onContinuar = { nav.navigate("evaluacion") })
            }
        }
        composable("evaluacion") {
            val perfilId = flujo.edicion?.first ?: perfil.uiState.perfilId
            val dispositivoId = flujo.edicion?.second ?: dispositivo.uiState.dispositivoId
            if (perfilId == null || dispositivoId == null) {
                VolverAInicio(nav)
            } else {
                EvaluacionScreen(evaluacion, perfilId, dispositivoId, onFinalizar = {
                    if (flujo.edicion != null) nav.getBackStackEntry("registros").savedStateHandle["actualizar"] = true
                    nav.navigate("resultado") {
                        if (flujo.edicion == null) popUpTo("inicio")
                        else popUpTo("registros")
                    }
                })
            }
        }
        composable("resultado") {
            if (evaluacion.uiState.evaluacionId == null) {
                VolverAInicio(nav)
            } else {
                ResultadoScreen(
                    viewModel = evaluacion,
                    onAbrirChecklist = { nav.navigate("checklist") },
                    onAbrirHistorial = { nav.navigate("historial") },
                    onVolverAlInicio = {
                        if (flujo.edicion == null) nav.popBackStack("inicio", false)
                        else {
                            nav.popBackStack()
                        }
                    }
                )
            }
        }
        composable("checklist") {
            if (evaluacion.uiState.evaluacionId == null) VolverAInicio(nav)
            else ChecklistScreen(evaluacion, onVolver = { nav.popBackStack() })
        }
        composable("historial") {
            HistorialScreen(onVolver = { nav.popBackStack() })
        }
    }
}

@Composable
private fun VolverAInicio(nav: NavHostController) {
    LaunchedEffect(nav) { nav.popBackStack("inicio", inclusive = false) }
}
