package com.example.recordatorioscontextuales.data.preferences

enum class AppTheme {
    CLARO,
    OSCURO
}

enum class OrdenRecordatorios {
    FECHA,
    PRIORIDAD
}

data class AppPreferences(
    val tema: AppTheme = AppTheme.CLARO,
    val mostrarCompletados: Boolean = true,
    val orden: OrdenRecordatorios = OrdenRecordatorios.FECHA,
    val sincronizacionAutomatica: Boolean = true
)