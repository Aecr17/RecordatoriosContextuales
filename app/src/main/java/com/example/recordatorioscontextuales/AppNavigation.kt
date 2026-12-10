package com.example.recordatorioscontextuales

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.recordatorioscontextuales.ViewModel.ReminderFormViewModel
import com.example.recordatorioscontextuales.ViewModel.ReminderListViewModel
import com.example.recordatorioscontextuales.screens.ReminderDetailScreen
import com.example.recordatorioscontextuales.screens.ReminderFormScreen
import com.example.recordatorioscontextuales.screens.ReminderListScreen
import ui.state.ReminderListUiState

@Composable
fun AppNavigation() {

    val navController = rememberNavController()
    val listViewModel: ReminderListViewModel = viewModel()
    val listUiState = listViewModel.uiState.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = "listado"
    ) {

        // PANTALLA DE LISTADO
        composable("listado") {
            ReminderListScreen(
                uiState = listUiState.value,
                onCreateClick = {
                    navController.navigate("crear")
                },
                onReminderClick = { id ->
                    navController.navigate("detalle/$id")
                },
                onRetry = {
                    listViewModel.reintentar()
                },
                onSimularVacio = {
                    listViewModel.simularEstadoVacio()
                },
                onSimularError = {
                    listViewModel.simularEstadoError()
                },
                onRestaurarDatos = {
                    listViewModel.restaurarDatos()
                }
            )
        }

        // PANTALLA DE CREACIÓN
        composable("crear") {

            val formViewModel: ReminderFormViewModel = viewModel()
            val formUiState = formViewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(formUiState.value.guardadoExitosamente) {
                if (formUiState.value.guardadoExitosamente) {
                    listViewModel.cargarRecordatorios()
                    navController.popBackStack()
                }
            }

            ReminderFormScreen(
                uiState = formUiState.value,
                onTituloChange = { valor ->
                    formViewModel.onTituloChange(valor)
                },
                onDescripcionChange = { valor ->
                    formViewModel.onDescripcionChange(valor)
                },
                onCategoriaChange = { categoria ->
                    formViewModel.onCategoriaChange(categoria)
                },
                onPrioridadChange = { prioridad ->
                    formViewModel.onPrioridadChange(prioridad)
                },
                onGuardar = {
                    formViewModel.guardarRecordatorio()
                },
                onCancelar = {
                    navController.popBackStack()
                }
            )
        }

        // PANTALLA DE DETALLE
        composable(
            route = "detalle/{id}",
            arguments = listOf(
                navArgument("id") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val id = backStackEntry.arguments?.getInt("id") ?: -1

            val recordatorios = when (val estado = listUiState.value) {
                is ReminderListUiState.ConDatos -> estado.recordatorios
                else -> emptyList()
            }

            val recordatorio = recordatorios.firstOrNull {
                it.id == id
            }

            if (recordatorio != null) {
                ReminderDetailScreen(
                    recordatorio = recordatorio,
                    onVolver = {
                        navController.popBackStack()
                    }
                )
            } else {
                Text("No se encontró el recordatorio.")
            }
        }
    }
}