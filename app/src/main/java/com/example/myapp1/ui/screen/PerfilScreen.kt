package com.example.myapp1.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapp1.data.TokenDataStore
import com.example.myapp1.viewmodel.AuthViewModel

// Solo se muestra con sesión iniciada (la pestaña se oculta si no hay sesión).
@Composable
fun PerfilScreen(
    onLoggedOut: () -> Unit,
    authViewModel: AuthViewModel = viewModel()
) {
    val context = LocalContext.current
    val roles by TokenDataStore.getRoles(context).collectAsState(initial = emptyList())

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Mi perfil", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            "Rol: ${roles.joinToString(", ")}",
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(32.dp))
        OutlinedButton(
            onClick = {
                authViewModel.logout()
                onLoggedOut()
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Cerrar sesión") }
    }
}
