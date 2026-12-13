package com.example.recordatorioscontextuales.data

import android.content.Context
import com.example.recordatorioscontextuales.Recordatorio
import com.example.recordatorioscontextuales.ReminderData
import com.example.recordatorioscontextuales.data.local.AppDatabase
import com.example.recordatorioscontextuales.data.local.toDomain
import com.example.recordatorioscontextuales.data.local.toEntity
import com.example.recordatorioscontextuales.data.remoto.FirebaseReminderRemoteDataSource
import com.example.recordatorioscontextuales.data.remoto.FirebaseServices
import com.example.recordatorioscontextuales.data.remoto.IFirebaseReminderDataSource
import com.example.recordatorioscontextuales.data.remoto.IReminderRemoteDataSource
import com.example.recordatorioscontextuales.data.remoto.ReminderApiService
import com.example.recordatorioscontextuales.data.remoto.RetrofitClient
import com.example.recordatorioscontextuales.data.remoto.RetrofitReminderRemoteDataSource
import com.example.recordatorioscontextuales.data.remoto.toDomain
import com.example.recordatorioscontextuales.data.remoto.toDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

object ReminderRepository : IReminderRepository {

    private lateinit var database: AppDatabase

    private var servicioRemoto: IReminderRemoteDataSource? = null
    private var firebaseRemoteDataSource: IFirebaseReminderDataSource? = null

    private var simularError = false

    fun inicializar(context: Context) {
        database = AppDatabase.getDatabase(context)

        val api = RetrofitClient.retrofit
            .create(ReminderApiService::class.java)

        servicioRemoto = RetrofitReminderRemoteDataSource(api)

        firebaseRemoteDataSource = FirebaseReminderRemoteDataSource(
            auth = FirebaseServices.auth,
            firestore = FirebaseServices.firestore
        )
    }

    private fun dao() = database.recordatorioDao()

    private fun obtenerUid(): String {
        return FirebaseServices.auth.currentUser?.uid
            ?: throw Exception("Debés iniciar sesión para acceder a tus recordatorios.")
    }

    override fun observarRecordatorios(): Flow<List<Recordatorio>> {
        val uid = FirebaseServices.auth.currentUser?.uid
            ?: return flowOf(emptyList())

        return dao().obtenerTodos(uid).map { lista ->
            lista.map { it.toDomain() }
        }
    }

    override fun observarPorEstado(
        estado: String
    ): Flow<List<Recordatorio>> {
        val valUid = FirebaseServices.auth.currentUser?.uid
            ?: return flowOf(emptyList())

        return dao().obtenerPorEstado(estado, valUid).map { lista ->
            lista.map { it.toDomain() }
        }
    }

    override fun obtenerPorId(id: Int): Flow<Recordatorio?> {
        val uid = FirebaseServices.auth.currentUser?.uid
            ?: return flowOf(null)

        return dao().obtenerPorId(id, uid).map {
            it?.toDomain()
        }
    }

    override suspend fun guardarRecordatorio(
        recordatorio: Recordatorio
    ) {
        val uid = obtenerUid()

        if (simularError) {
            throw Exception("No se pudo guardar el recordatorio.")
        }

        dao().insertar(
            recordatorio.copy(sincronizado = false)
                .toEntity()
                .copy(usuarioUid = uid, eliminado = false)
        )
    }

    override suspend fun actualizarRecordatorio(
        recordatorio: Recordatorio
    ) {
        val uid = obtenerUid()

        dao().insertar(
            recordatorio.copy(sincronizado = false)
                .toEntity()
                .copy(usuarioUid = uid, eliminado = false)
        )
    }

    override suspend fun eliminarRecordatorio(
        recordatorio: Recordatorio
    ) {
        val uid = obtenerUid()
        dao().marcarEliminado(recordatorio.id, uid)
    }

    override suspend fun obtenerProximoId(): Int {
        val uid = obtenerUid()
        return (dao().obtenerMaximoId(uid) ?: 0) + 1
    }

    override fun activarErrorSimulado(activar: Boolean) {
        simularError = activar
    }

    override suspend fun vaciarRecordatorios() {
        dao().eliminarTodos(obtenerUid())
    }

    override suspend fun restaurarRecordatorios() {
        val uid = obtenerUid()

        simularError = false
        dao().eliminarTodos(uid)

        val iniciales = ReminderData.recordatorios.map {
            it.toEntity().copy(
                usuarioUid = uid,
                sincronizado = false,
                eliminado = false
            )
        }

        dao().insertarTodos(iniciales)
    }

    override suspend fun obtenerRecordatoriosCloud(): List<Recordatorio> {
        val remoto = firebaseRemoteDataSource
            ?: throw Exception("Firebase no está inicializado.")

        return remoto.obtenerTodos().map { it.toDomain() }
    }

    override suspend fun guardarRecordatorioCloud(
        recordatorio: Recordatorio
    ) {
        val remoto = firebaseRemoteDataSource
            ?: throw Exception("Firebase no está inicializado.")

        remoto.guardar(recordatorio.toDto())
    }

    override suspend fun eliminarRecordatorioCloud(id: Int) {
        val remoto = firebaseRemoteDataSource
            ?: throw Exception("Firebase no está inicializado.")

        remoto.eliminar(id)
    }

    override suspend fun sincronizarPendientes(): Boolean {
        val uid = obtenerUid()
        dao().asignarRegistrosAnteriores(uid)

        val remoto = firebaseRemoteDataSource
            ?: throw Exception("Firebase no está inicializado.")

        // Recuperar registros locales pendientes.
        val pendientes = dao().obtenerPendientes(uid)

        // Subir cambios y procesar eliminaciones.
        for (entidad in pendientes) {
            if (entidad.eliminado) {
                remoto.eliminar(entidad.id)
                dao().eliminarDefinitivamente(entidad.id, uid)
            } else {
                remoto.guardar(entidad.toDomain().toDto())
                dao().marcarSincronizado(entidad.id, uid)
            }
        }

        // Descargar registros almacenados en Firestore.
        val registrosCloud = remoto.obtenerTodos()

        for (dto in registrosCloud) {
            val local = dao().obtenerPorIdUnaVez(dto.id, uid)

            // No sobrescribir cambios locales pendientes.
            if (local == null || local.sincronizado) {
                val entidad = dto.toDomain().toEntity().copy(
                    usuarioUid = uid,
                    sincronizado = true,
                    eliminado = false
                )
                dao().insertar(entidad)
            }
        }

        return true
    }
}