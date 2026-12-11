package com.example.recordatorioscontextuales.data.remoto


import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

interface ReminderApiService {

    @GET("recordatorios")
    suspend fun obtenerTodos(): Response<List<RecordatorioDto>>

    @PUT("recordatorios/{id}")
    suspend fun guardar(
        @Path("id") id: Int,
        @Body recordatorio: RecordatorioDto
    ): Response<RecordatorioDto>

    @DELETE("recordatorios/{id}")
    suspend fun eliminar(
        @Path("id") id: Int
    ): Response<Unit>
}