package com.example.myapp1.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapp1.data.TokenDataStore
import com.example.myapp1.viewmodel.PerfilViewModel

@Composable
fun PerfilScreen(
    usuarioId: Int,
    onLoggedOut: () -> Unit,
    onComoLlegar: () -> Unit,
    perfilViewModel: PerfilViewModel = viewModel()
) {
    val state = perfilViewModel.uiState
    val context = LocalContext.current
    val roles by TokenDataStore.getRoles(context).collectAsState(initial = emptyList())

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Mi perfil", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text("Rol: ${roles.joinToString(", ")}", color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(24.dp))

        // cargar datos desde la BD
        OutlinedButton(
            onClick = { perfilViewModel.cargarUsuario(context, usuarioId) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ver mis datos")
        }
        Spacer(Modifier.height(16.dp))

        Text("Correo: ${state.email}")
        Spacer(Modifier.height(12.dp))

        // nombre
        OutlinedTextField(
            value = state.nombre,
            onValueChange = { perfilViewModel.onNombreChanged(it) },
            label = { Text("Nombre") },
            singleLine = true,
            isError = state.nombreError != null,
            modifier = Modifier.fillMaxWidth()
        )
        if (state.nombreError != null) {
            Text(state.nombreError, color = Color.Red)
        }
        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                perfilViewModel.onGuardarClick(context, usuarioId) {
                    Toast.makeText(context, "Datos guardados", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar cambios")
        }
        Spacer(Modifier.height(16.dp))

        // acceso a la pantalla "Cómo llegar"
        Button(
            onClick = onComoLlegar,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cómo llegar")
        }
        Spacer(Modifier.height(32.dp))

        OutlinedButton(
            onClick = {
                perfilViewModel.logout(context) { onLoggedOut() }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cerrar sesión")
        }
    }
}