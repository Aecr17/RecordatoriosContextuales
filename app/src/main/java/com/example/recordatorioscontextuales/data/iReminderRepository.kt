package com.example.recordatorioscontextuales.data

import com.example.recordatorioscontextuales.Recordatorio
import kotlinx.coroutines.flow.Flow

interface IReminderRepository {

    fun observarRecordatorios(): Flow<List<Recordatorio>>

    fun observarPorEstado(estado: String): Flow<List<Recordatorio>>

    fun obtenerPorId(id: Int): Flow<Recordatorio?>

    suspend fun guardarRecordatorio(recordatorio: Recordatorio)

    suspend fun actualizarRecordatorio(recordatorio: Recordatorio)

    suspend fun eliminarRecordatorio(recordatorio: Recordatorio)

    suspend fun obtenerProximoId(): Int

    fun activarErrorSimulado(activar: Boolean)

    suspend fun vaciarRecordatorios()

    suspend fun restaurarRecordatorios()

    suspend fun sincronizarPendientes(): Boolean

    suspend fun obtenerRecordatoriosCloud(): List<Recordatorio>

    suspend fun guardarRecordatorioCloud(
        recordatorio: Recordatorio
    )

    suspend fun eliminarRecordatorioCloud(id: Int)


}