package com.example.recordatorioscontextuales.ui.state

import com.example.recordatorioscontextuales.Recordatorio

sealed interface ReminderListUiState {

    data object Cargando : ReminderListUiState

    data object Vacio : ReminderListUiState

    data class ConDatos(
        val recordatorios: List<Recordatorio>
    ) : ReminderListUiState

    data class Error(
        val mensaje: String
    ) : ReminderListUiState
}