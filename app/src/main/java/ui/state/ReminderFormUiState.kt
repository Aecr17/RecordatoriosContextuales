package ui.state


import com.example.recordatorioscontextuales.Categoria
import com.example.recordatorioscontextuales.Prioridad

data class ReminderFormUiState(
    val titulo: String = "",
    val descripcion: String = "",
    val categoria: Categoria? = null,
    val prioridad: Prioridad? = null,

    val errorTitulo: String? = null,
    val errorDescripcion: String? = null,
    val errorCategoria: String? = null,
    val errorPrioridad: String? = null,

    val enviando: Boolean = false,
    val guardadoExitosamente: Boolean = false,
    val errorGeneral: String? = null
) {
    val esValido: Boolean
        get() = titulo.trim().length >= 4 &&
                descripcion.length <= 200 &&
                categoria != null &&
                categoria in Categoria.opciones &&
                prioridad != null &&
                prioridad in Prioridad.opciones
}