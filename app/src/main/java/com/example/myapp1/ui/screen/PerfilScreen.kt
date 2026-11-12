package com.example.myapp1.ui.screen

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.myapp1.ui.theme.Paleta
import com.example.myapp1.ui.components.Footer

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
    //carga el nombre y el correo al entrar a la pantalla
    LaunchedEffect(usuarioId) {
        perfilViewModel.cargarUsuario(context, usuarioId)
    }

    // false = ver perfil / true = editar perfil
    var editando by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // círculo con la inicial del nombre
        val inicial = state.nombre.firstOrNull()?.uppercase() ?: "?"
        Box(
            modifier = Modifier
                .size(90.dp)
                .background(Paleta.Morado, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(inicial, color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))

        // nombre y correo
        Text(state.nombre, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Paleta.Texto)
        Text(state.email, color = Color.Gray)
        Spacer(Modifier.height(8.dp))

        // rol como etiqueta
        val rolTexto = if ("STAFF" in roles) "Trabajador/a" else "Cliente"
        Box(
            modifier = Modifier
                .background(Paleta.MoradoSuave, RoundedCornerShape(50))
                .padding(horizontal = 14.dp, vertical = 4.dp)
        ) {
            Text(rolTexto, color = Paleta.Morado, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        Spacer(Modifier.height(24.dp))

        // ---------- ver perfil ----------
        // AnimatedVisibility hace que cada parte aparezca y desaparezca con una transición
        AnimatedVisibility(visible = !editando) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Button(
                    onClick = { editando = true },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Paleta.Morado)
                ) {
                    Text("Editar perfil")
                }
                Spacer(Modifier.height(16.dp))

                // acceso a la pantalla "Cómo llegar"
                Button(
                    onClick = onComoLlegar,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Paleta.Dorado)
                ) {
                    Text("Cómo llegar")
                }
                Spacer(Modifier.height(32.dp))

                OutlinedButton(
                    onClick = {
                        perfilViewModel.logout(context) { onLoggedOut() }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Paleta.Morado)
                ) {
                    Text("Cerrar sesión")
                }
            }
        }

        // ---------- editar perfil ----------
        AnimatedVisibility(visible = editando) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Editar perfil", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Paleta.Texto)
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = state.nombre,
                    onValueChange = { perfilViewModel.onNombreChanged(it) },
                    label = { Text("Nombre") },
                    singleLine = true,
                    isError = state.nombreError != null,
                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                    // ícono de alerta solo cuando el campo tiene error
                    trailingIcon = { if (state.nombreError != null) Icon(Icons.Filled.Warning, contentDescription = "Error") },
                    supportingText = { state.nombreError?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = state.email,
                    onValueChange = { perfilViewModel.onEmailChanged(it) },
                    label = { Text("Correo") },
                    singleLine = true,
                    isError = state.emailError != null,
                    leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                    // ícono de alerta solo cuando el campo tiene error
                    trailingIcon = { if (state.emailError != null) Icon(Icons.Filled.Warning, contentDescription = "Error") },
                    supportingText = { state.emailError?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = state.password,
                    onValueChange = { perfilViewModel.onPasswordChanged(it) },
                    label = { Text("Nueva contraseña (opcional)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    isError = state.passwordError != null,
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                    // ícono de alerta solo cuando el campo tiene error
                    trailingIcon = { if (state.passwordError != null) Icon(Icons.Filled.Warning, contentDescription = "Error") },
                    supportingText = { state.passwordError?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = state.confirmar,
                    onValueChange = { perfilViewModel.onConfirmarChanged(it) },
                    label = { Text("Repetir contraseña") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    isError = state.confirmarError != null,
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                    // ícono de alerta solo cuando el campo tiene error
                    trailingIcon = { if (state.confirmarError != null) Icon(Icons.Filled.Warning, contentDescription = "Error") },
                    supportingText = { state.confirmarError?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth()
                )

                // error general (sin conexión, sesión vencida, etc.)
                perfilViewModel.errorMensaje?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
                }
                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = {
                        perfilViewModel.onGuardarClick(context, usuarioId) {
                            Toast.makeText(context, "Datos guardados", Toast.LENGTH_SHORT).show()
                            editando = false
                        }
                    },
                    enabled = !perfilViewModel.guardando,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Paleta.Morado)
                ) {
                    Text(if (perfilViewModel.guardando) "Guardando..." else "Guardar cambios")
                }
                Spacer(Modifier.height(12.dp))

                // cancelar: vuelve a cargar los datos guardados
                OutlinedButton(
                    onClick = {
                        perfilViewModel.cargarUsuario(context, usuarioId)
                        editando = false
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Paleta.Morado)
                ) {
                    Text("Cancelar")
                }
            }
        }

        // pie de página reutilizable (ui/components/Footer.kt)
        Spacer(Modifier.height(32.dp))
        Footer()
    }
}