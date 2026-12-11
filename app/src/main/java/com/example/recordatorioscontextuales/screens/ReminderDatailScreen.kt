package com.example.recordatorioscontextuales.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.recordatorioscontextuales.EstadoRecordatorio
import com.example.recordatorioscontextuales.Recordatorio

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderDetailScreen(
    recordatorio: Recordatorio,
    onVolver: () -> Unit,
    onCambiarEstado: () -> Unit,
    onEliminar: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Detalle del recordatorio")
                },
                navigationIcon = {
                    TextButton(onClick = onVolver) {
                        Text("Volver")
                    }
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 3.dp
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = recordatorio.titulo,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "ID: ${recordatorio.id}"
                    )

                    Text(
                        text = "Descripción: ${recordatorio.descripcion.ifBlank { "Sin descripción" }}"
                    )

                    Text(
                        text = "Categoría: ${recordatorio.categoria.etiqueta}"
                    )

                    Text(
                        text = "Prioridad: ${recordatorio.prioridad.etiqueta}"
                    )

                    Text(
                        text = "Estado: ${recordatorio.estado.etiqueta}"
                    )

                    Text(
                        text = "Fecha de vencimiento: ${
                            recordatorio.fechaVencimiento?.toString()
                                ?.replace("T", " ") ?: "Sin fecha"
                        }"
                    )

                    Text(
                        text = "Aviso: ${
                            recordatorio.aviso?.toString()
                                ?.replace("T", " ") ?: "Sin aviso"
                        }"
                    )

                    Text(
                        text = "Ubicación: ${
                            recordatorio.ubicacion?.descripcion
                                ?: "Sin ubicación"
                        }"
                    )

                    recordatorio.ubicacion?.let { ubicacion ->
                        Text("Latitud: ${ubicacion.latitud}")
                        Text("Longitud: ${ubicacion.longitud}")
                    }

                    Text(
                        text = "Sincronizado: ${
                            if (recordatorio.sincronizado) "Sí" else "No"
                        }"
                    )
                }
            }

            if (recordatorio.estado != EstadoRecordatorio.Completado) {
                Button(
                    onClick = onCambiarEstado,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Avanzar estado")
                }
            }

            OutlinedButton(
                onClick = onEliminar,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Eliminar recordatorio")
            }
        }
    }
}