package com.example.recordatorioscontextuales.data.preferences


import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore by preferencesDataStore(
    name = "app_preferences"
)

class PreferencesDataStore(
    private val context: Context
) {

    private object Keys {
        val TEMA = stringPreferencesKey("tema")
        val MOSTRAR_COMPLETADOS =
            booleanPreferencesKey("mostrar_completados")
        val ORDEN = stringPreferencesKey("orden")
        val SINCRONIZACION_AUTOMATICA =
            booleanPreferencesKey("sincronizacion_automatica")
    }

    val preferencias: Flow<AppPreferences> =
        context.dataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .map { preferences ->

                val tema = when (preferences[Keys.TEMA]) {
                    "OSCURO" -> AppTheme.OSCURO
                    "CLARO" -> AppTheme.CLARO
                    else -> AppTheme.CLARO
                }

                val orden = when (preferences[Keys.ORDEN]) {
                    "PRIORIDAD" -> OrdenRecordatorios.PRIORIDAD
                    "FECHA" -> OrdenRecordatorios.FECHA
                    else -> OrdenRecordatorios.FECHA
                }

                AppPreferences(
                    tema = tema,
                    mostrarCompletados =
                        preferences[Keys.MOSTRAR_COMPLETADOS] ?: true,
                    orden = orden,
                    sincronizacionAutomatica =
                        preferences[Keys.SINCRONIZACION_AUTOMATICA] ?: true
                )
            }

    suspend fun guardarTema(tema: AppTheme) {
        context.dataStore.edit { preferences ->
            preferences[Keys.TEMA] = tema.name
        }
    }

    suspend fun guardarMostrarCompletados(mostrar: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[Keys.MOSTRAR_COMPLETADOS] = mostrar
        }
    }

    suspend fun guardarOrden(orden: OrdenRecordatorios) {
        context.dataStore.edit { preferences ->
            preferences[Keys.ORDEN] = orden.name
        }
    }

    suspend fun guardarSincronizacionAutomatica(activar: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[Keys.SINCRONIZACION_AUTOMATICA] = activar
        }
    }
}