package com.example.tiotecpreventivo.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.tiotecpreventivo.ui.screens.AlertasScreen
import com.example.tiotecpreventivo.ui.screens.RegistrosScreen
import com.example.tiotecpreventivo.ui.screens.ChecklistScreen
import com.example.tiotecpreventivo.ui.screens.DispositivoScreen
import com.example.tiotecpreventivo.ui.screens.EvaluacionScreen
import com.example.tiotecpreventivo.ui.screens.HistorialScreen
import com.example.tiotecpreventivo.ui.screens.InicioScreen
import com.example.tiotecpreventivo.ui.screens.PerfilScreen
import com.example.tiotecpreventivo.ui.screens.ResultadoScreen
import com.example.tiotecpreventivo.viewmodel.DispositivoViewModel
import com.example.tiotecpreventivo.viewmodel.EvaluacionViewModel
import com.example.tiotecpreventivo.viewmodel.PerfilViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val perfilViewModel: PerfilViewModel = viewModel()
    val dispositivoViewModel: DispositivoViewModel = viewModel()
    val evaluacionViewModel: EvaluacionViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = "inicio"
    ) {
        composable("inicio") {
            InicioScreen(
                onComenzar = {
                    perfilViewModel.reiniciar()
                    dispositivoViewModel.reiniciar()
                    evaluacionViewModel.reiniciar()
                    navController.navigate("perfil")
                },
                onAbrirRegistros = { navController.navigate("registros") },
                onAbrirAlertas = { navController.navigate("alertas") }
            )
        }

        composable("registros") {
            RegistrosScreen(onVolver = { navController.popBackStack() })
        }

        composable("alertas") {
            AlertasScreen(onVolver = { navController.popBackStack() })
        }

        composable("perfil") {
            PerfilScreen(
                viewModel = perfilViewModel,
                onContinuar = {
                    navController.navigate("dispositivo")
                }
            )
        }

        composable("dispositivo") {
            val perfilId = perfilViewModel.uiState.perfilId
            if (perfilId == null) {
                VolverAInicio(navController)
                return@composable
            }
            DispositivoScreen(
                viewModel = dispositivoViewModel,
                perfilId = perfilId,
                onContinuar = {
                    navController.navigate("evaluacion")
                }
            )
        }

        composable("evaluacion") {
            val perfilId = perfilViewModel.uiState.perfilId
            val dispositivoId = dispositivoViewModel.uiState.dispositivoId
            if (perfilId == null || dispositivoId == null) {
                VolverAInicio(navController)
                return@composable
            }
            EvaluacionScreen(
                viewModel = evaluacionViewModel,
                perfilId = perfilId,
                dispositivoId = dispositivoId,
                onFinalizar = {
                    navController.navigate("resultado") {
                        popUpTo("inicio")
                    }
                }
            )
        }

        composable("resultado") {
            if (evaluacionViewModel.uiState.evaluacionId == null) {
                VolverAInicio(navController)
                return@composable
            }
            ResultadoScreen(
                viewModel = evaluacionViewModel,
                onAbrirChecklist = {
                    navController.navigate("checklist")
                },
                onAbrirHistorial = {
                    navController.navigate("historial")
                },
                onVolverAlInicio = {
                    navController.navigate("inicio") {
                        popUpTo("inicio") {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable("checklist") {
            if (evaluacionViewModel.uiState.evaluacionId == null) {
                VolverAInicio(navController)
                return@composable
            }
            ChecklistScreen(
                viewModel = evaluacionViewModel,
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        composable("historial") {
            HistorialScreen(
                onVolver = {
                    navController.popBackStack()
                }
            )
        }
    }
}

@Composable
private fun VolverAInicio(navController: NavHostController) {
    LaunchedEffect(navController) {
        navController.navigate("inicio") {
            popUpTo("inicio")
            launchSingleTop = true
        }
    }
}