package com.example.recordatorioscontextuales.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.recordatorioscontextuales.data.remoto.FirebaseServices
import com.google.firebase.auth.FirebaseAuth

@Composable
fun AuthGate(
    contenido: @Composable () -> Unit
) {
    val auth = FirebaseServices.auth

    var usuarioAutenticado by remember {
        mutableStateOf(auth.currentUser != null)
    }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            usuarioAutenticado = firebaseAuth.currentUser != null
        }

        auth.addAuthStateListener(listener)

        onDispose {
            auth.removeAuthStateListener(listener)
        }
    }

    if (usuarioAutenticado) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = {
                        auth.signOut()
                    }
                ) {
                    Text("Cerrar sesión")
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                contenido()
            }
        }
    } else {
        AuthScreen()
    }
}