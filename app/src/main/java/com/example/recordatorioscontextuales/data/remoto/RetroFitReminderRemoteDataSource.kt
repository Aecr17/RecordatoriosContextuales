package com.example.recordatorioscontextuales.data.remoto

import java.io.IOException
import java.net.SocketTimeoutException

class RemoteHttpException(
    val statusCode: Int
) : Exception("Error HTTP: $statusCode")

class RemoteTimeoutException :
    Exception("Se agotó el tiempo de espera.")

class RemoteConnectionException :
    Exception("No hay conexión con el servidor.")

class RetrofitReminderRemoteDataSource(
    private val api: ReminderApiService
) : IReminderRemoteDataSource {

    override suspend fun sincronizar(
        recordatorio: RecordatorioDto
    ): RecordatorioDto {
        try {
            val response = api.guardar(
                recordatorio.id,
                recordatorio
            )

            if (response.isSuccessful) {
                return response.body()
                    ?: throw Exception("Respuesta vacía del servidor.")
            }

            throw RemoteHttpException(response.code())

        } catch (e: SocketTimeoutException) {
            throw RemoteTimeoutException()
        } catch (e: IOException) {
            throw RemoteConnectionException()
        }
    }

    override suspend fun eliminar(id: Int) {
        try {
            val response = api.eliminar(id)
            if (!response.isSuccessful) {
                throw RemoteHttpException(response.code())
            }
        } catch (e: SocketTimeoutException) {
            throw RemoteTimeoutException()
        } catch (e: IOException) {
            throw RemoteConnectionException()
        }
    }
}