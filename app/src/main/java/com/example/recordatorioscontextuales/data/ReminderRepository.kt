package com.example.recordatorioscontextuales.data

import android.content.Context
import com.example.recordatorioscontextuales.Recordatorio
import com.example.recordatorioscontextuales.ReminderData
import com.example.recordatorioscontextuales.data.local.AppDatabase
import com.example.recordatorioscontextuales.data.local.toDomain
import com.example.recordatorioscontextuales.data.local.toEntity
import com.example.recordatorioscontextuales.data.remoto.IReminderRemoteDataSource
import com.example.recordatorioscontextuales.data.remoto.ReminderApiService
import com.example.recordatorioscontextuales.data.remoto.RetrofitClient
import com.example.recordatorioscontextuales.data.remoto.RetrofitReminderRemoteDataSource
import com.example.recordatorioscontextuales.data.remoto.toDomain
import com.example.recordatorioscontextuales.data.remoto.toDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

object ReminderRepository : IReminderRepository {

    private lateinit var database: AppDatabase

    private var simularError = false

    private var servicioRemoto: IReminderRemoteDataSource? = null

    fun inicializar(context: Context) {
        database = AppDatabase.getDatabase(context)

        val api = RetrofitClient.retrofit
            .create(ReminderApiService::class.java)

        servicioRemoto = RetrofitReminderRemoteDataSource(api)
    }

    fun configurarServicioRemoto(
        servicio: IReminderRemoteDataSource
    ) {
        servicioRemoto = servicio
    }

    private fun dao() = database.recordatorioDao()

    override fun observarRecordatorios(): Flow<List<Recordatorio>> {
        return dao().obtenerTodos().map { lista ->
            lista.map { it.toDomain() }
        }
    }

    override fun observarPorEstado(
        estado: String
    ): Flow<List<Recordatorio>> {
        return dao().obtenerPorEstado(estado).map { lista ->
            lista.map { it.toDomain() }
        }
    }

    override fun obtenerPorId(id: Int): Flow<Recordatorio?> {
        return dao().obtenerPorId(id).map { it?.toDomain() }
    }

    override suspend fun guardarRecordatorio(
        recordatorio: Recordatorio
    ) {
        if (simularError) {
            throw Exception("No se pudo guardar el recordatorio.")
        }

        dao().insertar(
            recordatorio.copy(sincronizado = false).toEntity()
        )
    }

    override suspend fun actualizarRecordatorio(
        recordatorio: Recordatorio
    ) {
        dao().actualizar(
            recordatorio.copy(sincronizado = false).toEntity()
        )
    }

    override suspend fun eliminarRecordatorio(
        recordatorio: Recordatorio
    ) {
        dao().eliminar(recordatorio.toEntity())
    }

    override suspend fun obtenerProximoId(): Int {
        return (dao().obtenerTodos().first().maxOfOrNull { it.id } ?: 0) + 1
    }

    override fun activarErrorSimulado(activar: Boolean) {
        simularError = activar
    }

    override suspend fun vaciarRecordatorios() {
        dao().eliminarTodos()
    }

    override suspend fun restaurarRecordatorios() {
        simularError = false

        dao().eliminarTodos()

        val recordatoriosIniciales = ReminderData.recordatorios.map {
            it.toEntity()
        }

        dao().insertarTodos(recordatoriosIniciales)
    }

    override suspend fun sincronizarPendientes(): Boolean {
        val remoto = servicioRemoto
            ?: throw Exception("El servicio remoto no está disponible.")

        val pendientes = dao().obtenerPendientes().first()

        if (pendientes.isEmpty()) {
            return true
        }

        pendientes.forEach { entidad ->
            val recordatorio = entidad.toDomain()

            val respuesta = remoto.sincronizar(recordatorio.toDto())

            val recordatorioActualizado = respuesta.toDomain().copy(
                sincronizado = true
            )

            dao().insertar(recordatorioActualizado.toEntity())
        }

        return true
    }
}