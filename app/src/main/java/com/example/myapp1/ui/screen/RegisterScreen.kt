package com.example.myapp1.ui.screen

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapp1.ui.components.Footer
import com.example.myapp1.viewmodel.RegisterViewModel

@Composable
fun RegisterScreen(
    onRegistered: () -> Unit,
    viewModel: RegisterViewModel = viewModel()
) {
    val state = viewModel.uiState
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAF6F0)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // marca (más compacta que en el login para que quepan los 4 campos)
            Text(
                text = "EasyHair",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF2B2B2B),
                letterSpacing = 3.sp
            )
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .width(60.dp)
                    .height(2.dp)
                    .background(Color(0xFFC9A24D))
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "PELUQUERÍA Y ESTÉTICA",
                fontSize = 11.sp,
                color = Color.Gray,
                letterSpacing = 3.sp
            )
            Spacer(Modifier.height(28.dp))

            Text(
                text = "Crear cuenta",
                fontSize = 22.sp,
                color = Color(0xFF2B2B2B)
            )
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = state.nombre,
                onValueChange = { viewModel.onNombreChanged(it) },
                label = { Text("Nombre completo") },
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
                onValueChange = { viewModel.onEmailChanged(it) },
                label = { Text("Correo electrónico") },
                singleLine = true,
                isError = state.emailError != null,
                leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                // ícono de alerta solo cuando el campo tiene error
                trailingIcon = { if (state.emailError != null) Icon(Icons.Filled.Warning, contentDescription = "Error") },
                supportingText = { state.emailError?.let { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.contraseña,
                onValueChange = { viewModel.onContraseñaChanged(it) },
                label = { Text("Contraseña") },
                singleLine = true,
                isError = state.contraseñaError != null,
                leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                // ícono de alerta solo cuando el campo tiene error
                trailingIcon = { if (state.contraseñaError != null) Icon(Icons.Filled.Warning, contentDescription = "Error") },
                supportingText = { state.contraseñaError?.let { Text(it) } },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.confirmarcontraseña,
                onValueChange = { viewModel.onConfirmarContraseñaChanged(it) },
                label = { Text("Repetir contraseña") },
                singleLine = true,
                isError = state.confirmarError != null,
                leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                // ícono de alerta solo cuando el campo tiene error
                trailingIcon = { if (state.confirmarError != null) Icon(Icons.Filled.Warning, contentDescription = "Error") },
                supportingText = { state.confirmarError?.let { Text(it) } },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )

            viewModel.errorMensaje?.let {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    viewModel.onRegisterClick(context) {
                        Toast.makeText(
                            context,
                            "¡Registro exitoso! Inicia sesión.",
                            Toast.LENGTH_SHORT
                        ).show()
                        onRegistered()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF9B1D8F),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "REGISTRARSE",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            }
            // pie de página reutilizable (ui/components/Footer.kt)
            Spacer(Modifier.height(24.dp))
            Footer()
        }
    }
}