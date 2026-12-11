package com.example.recordatorioscontextuales.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.recordatorioscontextuales.data.preferences.AppPreferences
import com.example.recordatorioscontextuales.data.preferences.AppTheme
import com.example.recordatorioscontextuales.data.preferences.OrdenRecordatorios
import com.example.recordatorioscontextuales.data.preferences.PreferencesDataStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PreferencesViewModel(application: Application) :
    AndroidViewModel(application) {

    private val preferencesDataStore =
        PreferencesDataStore(application.applicationContext)

    val preferencias = preferencesDataStore.preferencias.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        AppPreferences()
    )

    fun guardarTema(tema: AppTheme) {
        viewModelScope.launch {
            preferencesDataStore.guardarTema(tema)
        }
    }

    fun guardarMostrarCompletados(mostrar: Boolean) {
        viewModelScope.launch {
            preferencesDataStore.guardarMostrarCompletados(mostrar)
        }
    }

    fun guardarOrden(orden: OrdenRecordatorios) {
        viewModelScope.launch {
            preferencesDataStore.guardarOrden(orden)
        }
    }

    fun guardarSincronizacionAutomatica(activar: Boolean) {
        viewModelScope.launch {
            preferencesDataStore.guardarSincronizacionAutomatica(activar)
        }
    }
}