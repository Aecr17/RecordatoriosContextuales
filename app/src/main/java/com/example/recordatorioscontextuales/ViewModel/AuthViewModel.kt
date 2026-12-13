package com.example.recordatorioscontextuales.ViewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.recordatorioscontextuales.data.remoto.FirebaseServices

class AuthViewModel : ViewModel() {

    var cargando by mutableStateOf(false)
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    private val auth = FirebaseServices.auth

    fun limpiarError() {
        mensajeError = null
    }

    fun registrar(email: String, password: String) {
        if (email.isBlank() || password.length < 6) {
            mensajeError = "Ingresá un correo y una contraseña de al menos 6 caracteres."
            return
        }

        cargando = true
        mensajeError = null

        auth.createUserWithEmailAndPassword(
            email.trim(),
            password
        ).addOnCompleteListener { tarea ->
            cargando = false

            if (!tarea.isSuccessful) {
                mensajeError = traducirError(tarea.exception)
            }
        }
    }

    fun iniciarSesion(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            mensajeError = "Completá el correo y la contraseña."
            return
        }

        cargando = true
        mensajeError = null

        auth.signInWithEmailAndPassword(
            email.trim(),
            password
        ).addOnCompleteListener { tarea ->
            cargando = false

            if (!tarea.isSuccessful) {
                mensajeError = traducirError(tarea.exception)
            }
        }
    }

    private fun traducirError(error: Exception?): String {
        return when {
            error?.message?.contains(
                "email address is already in use",
                ignoreCase = true
            ) == true -> "Ese correo ya está registrado."

            error?.message?.contains(
                "password is invalid",
                ignoreCase = true
            ) == true -> "La contraseña es incorrecta."

            error?.message?.contains(
                "no user record",
                ignoreCase = true
            ) == true -> "No existe una cuenta con ese correo."

            else -> error?.localizedMessage
                ?: "No se pudo completar la operación. Verificá tus datos y la conexión."
        }
    }
}