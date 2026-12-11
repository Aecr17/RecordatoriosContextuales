package com.example.recordatorioscontextuales.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.recordatorioscontextuales.data.preferences.AppPreferences
import com.example.recordatorioscontextuales.data.preferences.AppTheme
import com.example.recordatorioscontextuales.data.preferences.OrdenRecordatorios

@Composable
fun PreferencesScreen(
    preferencias: AppPreferences,
    onTemaChange: (AppTheme) -> Unit,
    onMostrarCompletadosChange: (Boolean) -> Unit,
    onOrdenChange: (OrdenRecordatorios) -> Unit,
    onSincronizacionAutomaticaChange: (Boolean) -> Unit,
    onVolver: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Configuración",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Tema visual")

        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = preferencias.tema == AppTheme.CLARO,
                onClick = { onTemaChange(AppTheme.CLARO) }
            )
            Text("Claro")

            RadioButton(
                selected = preferencias.tema == AppTheme.OSCURO,
                onClick = { onTemaChange(AppTheme.OSCURO) }
            )
            Text("Oscuro")
        }
        HorizontalDivider()

        Text("Mostrar recordatorios completados")

        Switch(
            checked = preferencias.mostrarCompletados,
            onCheckedChange = onMostrarCompletadosChange
        )

        HorizontalDivider()

        Text("Ordenar recordatorios")

        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = preferencias.orden == OrdenRecordatorios.FECHA,
                    onClick = { onOrdenChange(OrdenRecordatorios.FECHA) }
                )
                Text("Por fecha")
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = preferencias.orden == OrdenRecordatorios.PRIORIDAD,
                    onClick = { onOrdenChange(OrdenRecordatorios.PRIORIDAD) }
                )
                Text("Por prioridad")
            }
        }

        HorizontalDivider()

        Text("Sincronización automática")

        Switch(
            checked = preferencias.sincronizacionAutomatica,
            onCheckedChange = onSincronizacionAutomaticaChange
        )

        Button(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}
