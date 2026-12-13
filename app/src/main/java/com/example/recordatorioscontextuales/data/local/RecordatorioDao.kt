package com.example.recordatorioscontextuales.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RecordatorioDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(recordatorio: RecordatorioEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(recordatorios: List<RecordatorioEntity>)

    @Update
    suspend fun actualizar(recordatorio: RecordatorioEntity)

    @Delete
    suspend fun eliminar(recordatorio: RecordatorioEntity)

    @Query("""
        SELECT * FROM recordatorios
        WHERE usuarioUid = :uid AND eliminado = 0
        ORDER BY fechaVencimiento ASC
    """)
    fun obtenerTodos(uid: String): Flow<List<RecordatorioEntity>>

    @Query("""
        SELECT * FROM recordatorios
        WHERE id = :id AND usuarioUid = :uid AND eliminado = 0
    """)
    fun obtenerPorId(id: Int, uid: String): Flow<RecordatorioEntity?>

    @Query("""
        SELECT * FROM recordatorios
        WHERE estado = :estado
        AND usuarioUid = :uid AND eliminado = 0
    """)
    fun obtenerPorEstado(
        estado: String,
        uid: String
    ): Flow<List<RecordatorioEntity>>

    @Query("""
        SELECT * FROM recordatorios
        WHERE usuarioUid = :uid AND sincronizado = 0
    """)
    suspend fun obtenerPendientes(uid: String): List<RecordatorioEntity>

    @Query("""
        SELECT * FROM recordatorios
        WHERE id = :id AND usuarioUid = :uid
    """)
    suspend fun obtenerPorIdUnaVez(
        id: Int,
        uid: String
    ): RecordatorioEntity?

    @Query("""
        UPDATE recordatorios
        SET sincronizado = 1
        WHERE id = :id AND usuarioUid = :uid
    """)
    suspend fun marcarSincronizado(id: Int, uid: String)

    @Query("""
        UPDATE recordatorios
        SET eliminado = 1, sincronizado = 0
        WHERE id = :id AND usuarioUid = :uid
    """)
    suspend fun marcarEliminado(id: Int, uid: String)

    @Query("""
        DELETE FROM recordatorios
        WHERE id = :id AND usuarioUid = :uid
    """)
    suspend fun eliminarDefinitivamente(id: Int, uid: String)

    @Query("""
        DELETE FROM recordatorios
        WHERE usuarioUid = :uid
    """)
    suspend fun eliminarTodos(uid: String)

    @Query("""
        SELECT MAX(id) FROM recordatorios
        WHERE usuarioUid = :uid
    """)
    suspend fun obtenerMaximoId(uid: String): Int?

    @Query("""
        UPDATE recordatorios
        SET usuarioUid = :uid
        WHERE usuarioUid = ''
    """)
    suspend fun asignarRegistrosAnteriores(uid: String)
}