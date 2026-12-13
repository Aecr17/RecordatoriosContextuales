package com.example.recordatorioscontextuales.data.local

import androidx.room.Entity

@Entity(
    tableName = "recordatorios",
    primaryKeys = ["id", "usuarioUid"]
)
data class RecordatorioEntity(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val categoria: String,
    val prioridad: String,
    val estado: String,
    val fechaVencimiento: String?,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val descripcionUbicacion: String? = null,
    val aviso: String? = null,
    val sincronizado: Boolean = false,
    val usuarioUid: String = "",
    val eliminado: Boolean = false
)