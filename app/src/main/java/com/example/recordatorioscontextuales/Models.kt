package com.example.recordatorioscontextuales

import java.time.LocalDateTime

// Posibles Categorías de un recordatorio
sealed class Categoria(val etiqueta: String) {
    object Personal : Categoria(etiqueta = "Personal")
    object Trabajo : Categoria(etiqueta = "Trabajo")
    object Salud : Categoria(etiqueta = "Salud")
    object Estudios : Categoria(etiqueta = "Estudios")

    companion object {
        val opciones: List<Categoria>
            get() = listOf(Personal, Trabajo, Salud, Estudios)
    }
}

// Prioridades Disponibles
sealed class Prioridad(val etiqueta: String, val nivel: Int) {
    object Baja : Prioridad(etiqueta = "Baja", nivel = 1)
    object Media : Prioridad(etiqueta = "Media", nivel = 2)
    object Alta : Prioridad(etiqueta = "Alta", nivel = 3)

    companion object {
        val opciones: List<Prioridad>
            get() = listOf(Baja, Media, Alta)
    }
}

// Estados de un recordatorio
sealed class EstadoRecordatorio(val etiqueta: String) {
    object Pendiente : EstadoRecordatorio(etiqueta = "Pendiente")
    object EnCurso : EstadoRecordatorio(etiqueta = "En Curso")
    object Completado : EstadoRecordatorio(etiqueta = "Completado")
}

// Estados generales de la aplicación
sealed class EstadoAplicacion {
    object Cargando : EstadoAplicacion()
    object Lista : EstadoAplicacion()
    data class Error(val mensaje: String) : EstadoAplicacion()
}

// Ubicación Opcional
data class Ubicacion(
    val latitud: Double,
    val longitud: Double,
    val descripcion: String? = null
)

// Modelo Principal
data class Recordatorio(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val categoria: Categoria,
    val prioridad: Prioridad,
    val estado: EstadoRecordatorio,
    val fechaVencimiento: LocalDateTime? = null,
    val ubicacion: Ubicacion? = null,
    val aviso: LocalDateTime? = null,
    val sincronizado: Boolean = false
)