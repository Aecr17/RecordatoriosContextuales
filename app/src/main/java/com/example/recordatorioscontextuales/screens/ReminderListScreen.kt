package com.example.recordatorioscontextuales.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.recordatorioscontextuales.EstadoRecordatorio
import com.example.recordatorioscontextuales.RecordatorioCard
import com.example.recordatorioscontextuales.ResumenCard
import com.example.recordatorioscontextuales.ui.state.ReminderListUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderListScreen(
    uiState: ReminderListUiState,
    onCreateClick: () -> Unit,
    onReminderClick: (Int) -> Unit,
    onRetry: () -> Unit,
    onSimularVacio: () -> Unit,
    onSimularError: () -> Unit,
    onRestaurarDatos: () -> Unit,
    sincronizando: Boolean = false,
    mensajeSincronizacion: String? = null,
    onSettingsClick: () -> Unit = {},
    onSyncClick: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Mis recordatorios")
                },
                actions = {
                    TextButton(onClick = onSettingsClick) {
                        Text("Configuración")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateClick) {
                Text(
                    text = "+",
                    fontSize = 24.sp
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Organizá tus tareas del día",
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Pruebas de estados",
                style = MaterialTheme.typography.labelMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TextButton(onClick = onSimularVacio) {
                    Text("Vacío")
                }

                TextButton(onClick = onSimularError) {
                    Text("Error")
                }

                TextButton(onClick = onRestaurarDatos) {
                    Text("Restaurar")
                }
            }

            Button(
                onClick = onSyncClick,
                enabled = !sincronizando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (sincronizando) {
                    CircularProgressIndicator(
                        modifier = Modifier.height(18.dp),
                        strokeWidth = 2.dp
                    )
                    Text("  Sincronizando...")
                } else {
                    Text("Sincronizar ahora")
                }
            }

            if (mensajeSincronizacion != null) {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = mensajeSincronizacion,
                    color = if (
                        mensajeSincronizacion.contains("completada", ignoreCase = true)
                    ) {
                        MaterialTheme.colorScheme.primary
                    } else if (sincronizando) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Lista de tareas",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            when (uiState) {
                is ReminderListUiState.Cargando -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is ReminderListUiState.Vacio -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("No tenés recordatorios todavía.")

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(onClick = onCreateClick) {
                            Text("Crear recordatorio")
                        }
                    }
                }

                is ReminderListUiState.ConDatos -> {
                    val recordatorios = uiState.recordatorios

                    val pendientes = recordatorios.count {
                        it.estado == EstadoRecordatorio.Pendiente
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ResumenCard(
                            titulo = "Total",
                            cantidad = recordatorios.size.toString(),
                            modifier = Modifier.weight(1f)
                        )

                        ResumenCard(
                            titulo = "Pendientes",
                            cantidad = pendientes.toString(),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(bottom = 80.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = recordatorios,
                            key = { it.id }
                        ) { recordatorio ->
                            RecordatorioCard(
                                recordatorio = recordatorio,
                                onClick = {
                                    onReminderClick(recordatorio.id)
                                }
                            )
                        }
                    }
                }

                is ReminderListUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = uiState.mensaje,
                            color = MaterialTheme.colorScheme.error
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(onClick = onRetry) {
                            Text("Reintentar")
                        }
                    }
                }
            }
        }
    }
}