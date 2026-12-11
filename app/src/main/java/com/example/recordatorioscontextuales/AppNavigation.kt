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
import com.example.recordatorioscontextuales.screens.PreferencesScreen
import com.example.recordatorioscontextuales.screens.ReminderDetailScreen
import com.example.recordatorioscontextuales.screens.ReminderFormScreen
import com.example.recordatorioscontextuales.screens.ReminderListScreen
import com.example.recordatorioscontextuales.ui.state.ReminderListUiState
import com.example.recordatorioscontextuales.viewmodel.PreferencesViewModel
import com.example.recordatorioscontextuales.viewmodel.ReminderListViewModel

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    val listViewModel: ReminderListViewModel = viewModel()

    val listUiState = listViewModel.uiState.collectAsStateWithLifecycle()
    val sincronizando = listViewModel.sincronizando.collectAsStateWithLifecycle()
    val mensajeSincronizacion = listViewModel.mensajeSincronizacion.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = "listado"
    ) {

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
                },
                sincronizando = sincronizando.value,
                mensajeSincronizacion = mensajeSincronizacion.value,
                onSettingsClick = {
                    navController.navigate("configuracion")
                },
                onSyncClick = {
                    listViewModel.sincronizarRecordatorios()
                }
            )
        }

        composable("configuracion") {

            val preferencesViewModel: PreferencesViewModel = viewModel()

            val preferencias =
                preferencesViewModel.preferencias.collectAsStateWithLifecycle()

            PreferencesScreen(
                preferencias = preferencias.value,
                onTemaChange = { tema ->
                    preferencesViewModel.guardarTema(tema)
                },
                onMostrarCompletadosChange = { mostrar ->
                    preferencesViewModel.guardarMostrarCompletados(mostrar)
                },
                onOrdenChange = { orden ->
                    preferencesViewModel.guardarOrden(orden)
                },
                onSincronizacionAutomaticaChange = { activar ->
                    preferencesViewModel.guardarSincronizacionAutomatica(activar)
                },
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        composable("crear") {
            val formViewModel: ReminderFormViewModel = viewModel()

            val formUiState =
                formViewModel.uiState.collectAsStateWithLifecycle()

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
                    },
                    onCambiarEstado = {
                        listViewModel.avanzarEstado(recordatorio)
                    },
                    onEliminar = {
                        listViewModel.eliminarRecordatorio(recordatorio)
                        navController.popBackStack()
                    }
                )
            } else {
                Text("No se encontró el recordatorio.")
            }
        }
    }
}