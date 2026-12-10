package components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import com.example.recordatorioscontextuales.Categoria
import com.example.recordatorioscontextuales.Prioridad

@Composable
fun CampoTitulo(
    value: String,
    onValueChange: (String) -> Unit,
    errorMessage: String? = null,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text("Título") },
        placeholder = { Text("Ej. Entregar informe") },
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (errorMessage != null) {
                    Modifier.semantics {
                        error(errorMessage)
                    }
                } else {
                    Modifier
                }
            ),
        singleLine = true,
        isError = errorMessage != null,
        supportingText = {
            if (errorMessage != null) {
                Text(errorMessage)
            }
        }
    )
}

@Composable
fun CampoDescripcion(
    value: String,
    onValueChange: (String) -> Unit,
    errorMessage: String? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text("Descripción") },
            placeholder = { Text("Describí el recordatorio") },
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (errorMessage != null) {
                        Modifier.semantics {
                            error(errorMessage)
                        }
                    } else {
                        Modifier
                    }
                ),
            minLines = 3,
            isError = errorMessage != null,
            supportingText = {
                Text(errorMessage ?: "${value.length}/200 caracteres")
            }
        )
    }
}


@Composable
fun SelectorCategoria(
    categoria: Categoria?,
    onCategoriaChange: (Categoria) -> Unit,
    errorMessage: String? = null,
    modifier: Modifier = Modifier
) {
    var expandido by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        Text("Categoría")

        TextButton(onClick = { expandido = true }) {
            Text(categoria?.etiqueta ?: "Seleccionar categoría")
        }

        DropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false }
        ) {
            Categoria.opciones.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(opcion.etiqueta) },
                    onClick = {
                        onCategoriaChange(opcion)
                        expandido = false
                    }
                )
            }
        }

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                modifier = Modifier.semantics {
                    error(errorMessage)
                }
            )
        }
    }
}

@Composable
fun SelectorPrioridad(
    prioridad: Prioridad?,
    onPrioridadChange: (Prioridad) -> Unit,
    errorMessage: String? = null,
    modifier: Modifier = Modifier
) {
    var expandido by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        Text("Prioridad")

        TextButton(onClick = { expandido = true }) {
            Text(prioridad?.etiqueta ?: "Seleccionar prioridad")
        }

        DropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false }
        ) {
            Prioridad.opciones.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(opcion.etiqueta) },
                    onClick = {
                        onPrioridadChange(opcion)
                        expandido = false
                    }
                )
            }
        }

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                modifier = Modifier.semantics {
                    error(errorMessage)
                }
            )
        }
    }
}