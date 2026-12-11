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

    @Query("SELECT * FROM recordatorios ORDER BY fechaVencimiento ASC")
    fun obtenerTodos(): Flow<List<RecordatorioEntity>>

    @Query("SELECT * FROM recordatorios WHERE id = :id")
    fun obtenerPorId(id: Int): Flow<RecordatorioEntity?>

    @Query("SELECT * FROM recordatorios WHERE estado = :estado")
    fun obtenerPorEstado(estado: String): Flow<List<RecordatorioEntity>>

    @Query("DELETE FROM recordatorios")
    suspend fun eliminarTodos()

    @Query("SELECT * FROM recordatorios WHERE sincronizado = 0")
    fun obtenerPendientes(): Flow<List<RecordatorioEntity>>

    @Query("UPDATE recordatorios SET sincronizado = :sincronizado WHERE id = :id")
    suspend fun actualizarEstadoSincronizacion(id: Int, sincronizado: Boolean)
}