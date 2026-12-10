package com.example.recordatorioscontextuales.data

import com.example.recordatorioscontextuales.Recordatorio

interface IReminderRepository {

    suspend fun obtenerRecordatorios(): List<Recordatorio>

    suspend fun guardarRecordatorio(recordatorio: Recordatorio)

    fun obtenerProximoId(): Int

    fun activarErrorSimulado(activar: Boolean)

    fun vaciarRecordatorios()

    fun restaurarRecordatorios()
}