package com.example.recordatorioscontextuales.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.recordatorioscontextuales.EstadoRecordatorio
import com.example.recordatorioscontextuales.Recordatorio
import com.example.recordatorioscontextuales.data.IReminderRepository
import com.example.recordatorioscontextuales.data.ReminderRepository
import com.example.recordatorioscontextuales.data.preferences.AppPreferences
import com.example.recordatorioscontextuales.data.preferences.OrdenRecordatorios
import com.example.recordatorioscontextuales.data.preferences.PreferencesDataStore
import com.example.recordatorioscontextuales.data.remoto.RemoteConnectionException
import com.example.recordatorioscontextuales.data.remoto.RemoteHttpException
import com.example.recordatorioscontextuales.data.remoto.RemoteTimeoutException
import com.example.recordatorioscontextuales.ui.state.ReminderListUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ReminderListViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: IReminderRepository = ReminderRepository
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow<ReminderListUiState>(
        ReminderListUiState.Cargando
    )
    val uiState = _uiState.asStateFlow()

    private val _sincronizando = MutableStateFlow(false)
    val sincronizando = _sincronizando.asStateFlow()

    private val _mensajeSincronizacion = MutableStateFlow<String?>(null)
    val mensajeSincronizacion = _mensajeSincronizacion.asStateFlow()

    private var recordatoriosOriginales: List<Recordatorio> = emptyList()

    private var preferenciasActuales = AppPreferences()

    private val preferencesDataStore =
        PreferencesDataStore(application.applicationContext)

    init {

        // Observar preferencias
        viewModelScope.launch {
            preferencesDataStore.preferencias.collect { preferencias ->
                preferenciasActuales = preferencias
                aplicarPreferencias()

                if (preferencias.sincronizacionAutomatica) {
                    sincronizarRecordatorios()
                }
            }
        }

        // Observar cambios de Room
        viewModelScope.launch {
            try {
                repository.observarRecordatorios().collect { recordatorios ->
                    recordatoriosOriginales = recordatorios
                    aplicarPreferencias()

                    if (preferenciasActuales.sincronizacionAutomatica &&
                        recordatorios.any { !it.sincronizado }
                    ) {
                        sincronizarRecordatorios()
                    }
                }
            } catch (e: Exception) {
                _uiState.value = ReminderListUiState.Error(
                    e.message
                        ?: "Ocurrió un error al cargar los recordatorios."
                )
            }
        }
    }

    private fun aplicarPreferencias() {

        var recordatorios = recordatoriosOriginales

        if (!preferenciasActuales.mostrarCompletados) {
            recordatorios = recordatorios.filter {
                it.estado != EstadoRecordatorio.Completado
            }
        }

        recordatorios = when (preferenciasActuales.orden) {

            OrdenRecordatorios.FECHA -> {
                recordatorios.sortedWith(
                    compareBy<Recordatorio> {
                        it.fechaVencimiento == null
                    }.thenBy {
                        it.fechaVencimiento
                    }
                )
            }

            OrdenRecordatorios.PRIORIDAD -> {
                recordatorios.sortedByDescending {
                    it.prioridad.nivel
                }
            }
        }

        _uiState.value = if (recordatorios.isEmpty()) {
            ReminderListUiState.Vacio
        } else {
            ReminderListUiState.ConDatos(recordatorios)
        }
    }

    fun cargarRecordatorios() {
        // Room actualiza automáticamente el listado mediante Flow.
        aplicarPreferencias()
    }

    fun reintentar() {
        repository.activarErrorSimulado(false)
        aplicarPreferencias()
    }

    fun simularEstadoVacio() {
        viewModelScope.launch {
            repository.vaciarRecordatorios()
        }
    }

    fun simularEstadoError() {
        _uiState.value = ReminderListUiState.Error(
            "No se pudieron cargar los recordatorios."
        )
    }

    fun restaurarDatos() {
        viewModelScope.launch {
            repository.restaurarRecordatorios()
        }
    }

    fun avanzarEstado(recordatorio: Recordatorio) {

        val nuevoEstado = when (recordatorio.estado) {
            EstadoRecordatorio.Pendiente -> EstadoRecordatorio.EnCurso
            EstadoRecordatorio.EnCurso -> EstadoRecordatorio.Completado
            EstadoRecordatorio.Completado -> EstadoRecordatorio.Completado
        }

        viewModelScope.launch {
            try {
                repository.actualizarRecordatorio(
                    recordatorio.copy(estado = nuevoEstado)
                )
            } catch (e: Exception) {
                _uiState.value = ReminderListUiState.Error(
                    e.message ?: "No se pudo actualizar el recordatorio."
                )
            }
        }
    }

    fun eliminarRecordatorio(recordatorio: Recordatorio) {
        viewModelScope.launch {
            try {
                repository.eliminarRecordatorio(recordatorio)
            } catch (e: Exception) {
                _uiState.value = ReminderListUiState.Error(
                    e.message ?: "No se pudo eliminar el recordatorio."
                )
            }
        }
    }

    fun sincronizarRecordatorios() {
        viewModelScope.launch {

            _sincronizando.value = true
            _mensajeSincronizacion.value = "Sincronizando recordatorios..."

            try {
                repository.sincronizarPendientes()

                _mensajeSincronizacion.value =
                    "Sincronización completada."

            } catch (e: RemoteHttpException) {

                _mensajeSincronizacion.value =
                    "Error HTTP: código ${e.statusCode}. Los datos locales se conservaron."

            } catch (e: RemoteTimeoutException) {

                _mensajeSincronizacion.value =
                    "Tiempo de espera agotado. Los datos locales se conservaron."

            } catch (e: RemoteConnectionException) {

                _mensajeSincronizacion.value =
                    "Sin conexión con el servidor. Los datos locales se conservaron."

            } catch (e: Exception) {

                _mensajeSincronizacion.value =
                    e.message ?: "Error al sincronizar. Los datos locales se conservaron."

            } finally {
                _sincronizando.value = false
            }
        }
    }
}