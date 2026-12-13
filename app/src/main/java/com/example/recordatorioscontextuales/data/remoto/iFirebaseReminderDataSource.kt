package com.example.recordatorioscontextuales.data.remoto

interface IFirebaseReminderDataSource {

    suspend fun obtenerTodos(): List<RecordatorioDto>

    suspend fun guardar(recordatorio: RecordatorioDto)

    suspend fun eliminar(id: Int)
}
