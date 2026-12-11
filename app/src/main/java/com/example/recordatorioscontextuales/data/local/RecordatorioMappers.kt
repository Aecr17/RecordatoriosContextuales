package com.example.recordatorioscontextuales.data.local

import com.example.recordatorioscontextuales.Categoria
import com.example.recordatorioscontextuales.EstadoRecordatorio
import com.example.recordatorioscontextuales.Prioridad
import com.example.recordatorioscontextuales.Recordatorio
import com.example.recordatorioscontextuales.Ubicacion
import java.time.LocalDateTime

fun Recordatorio.toEntity(): RecordatorioEntity {
    return RecordatorioEntity(
        id = id,
        titulo = titulo,
        descripcion = descripcion,
        categoria = categoria.etiqueta,
        prioridad = prioridad.etiqueta,
        estado = estado.etiqueta,
        fechaVencimiento = fechaVencimiento?.toString(),
        latitud = ubicacion?.latitud,
        longitud = ubicacion?.longitud,
        descripcionUbicacion = ubicacion?.descripcion,
        aviso = aviso?.toString(),
        sincronizado = sincronizado
    )
}

fun RecordatorioEntity.toDomain(): Recordatorio {

    val categoriaModelo = when (categoria) {
        Categoria.Trabajo.etiqueta -> Categoria.Trabajo
        Categoria.Salud.etiqueta -> Categoria.Salud
        Categoria.Estudios.etiqueta -> Categoria.Estudios
        else -> Categoria.Personal
    }

    val prioridadModelo = when (prioridad) {
        Prioridad.Media.etiqueta -> Prioridad.Media
        Prioridad.Alta.etiqueta -> Prioridad.Alta
        else -> Prioridad.Baja
    }

    val estadoModelo = when (estado) {
        EstadoRecordatorio.EnCurso.etiqueta -> EstadoRecordatorio.EnCurso
        EstadoRecordatorio.Completado.etiqueta -> EstadoRecordatorio.Completado
        else -> EstadoRecordatorio.Pendiente
    }

    val ubicacionModelo =
        if (latitud != null && longitud != null) {
            Ubicacion(
                latitud = latitud,
                longitud = longitud,
                descripcion = descripcionUbicacion
            )
        } else {
            null
        }

    return Recordatorio(
        id = id,
        titulo = titulo,
        descripcion = descripcion,
        categoria = categoriaModelo,
        prioridad = prioridadModelo,
        estado = estadoModelo,
        fechaVencimiento = fechaVencimiento?.let {
            runCatching { LocalDateTime.parse(it) }.getOrNull()
        },
        ubicacion = ubicacionModelo,
        aviso = aviso?.let {
            runCatching { LocalDateTime.parse(it) }.getOrNull()
        },
        sincronizado = sincronizado
    )
}
