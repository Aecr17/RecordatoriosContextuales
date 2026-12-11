package com.example.recordatorioscontextuales.data.remoto

interface IReminderRemoteDataSource {

    suspend fun sincronizar(
        recordatorio: RecordatorioDto
    ): RecordatorioDto

    suspend fun eliminar(id: Int)
}