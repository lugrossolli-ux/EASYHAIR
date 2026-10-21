package com.example.myapp1.ui.screen

import com.example.myapp1.ui.components.Footer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.myapp1.viewmodel.LoginViewModel

@Composable
fun LoginScreen(
    onLoginSuccess: (String) -> Unit,
    onNavigateToRegister: () -> Unit,
    viewModel: LoginViewModel = viewModel()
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
            modifier = Modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "EasyHair",
                fontSize = 40.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF2B2B2B),
                letterSpacing = 3.sp
            )
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .width(60.dp)
                    .height(2.dp)
                    .background(Color(0xFFC9A24D))
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "PELUQUERÍA Y ESTÉTICA",
                fontSize = 12.sp,
                color = Color.Gray,
                letterSpacing = 3.sp
            )
            Spacer(Modifier.height(48.dp))

            Text(
                text = "Iniciar sesión",
                fontSize = 22.sp,
                color = Color(0xFF2B2B2B)
            )
            Spacer(Modifier.height(20.dp))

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
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = state.password,
                onValueChange = { viewModel.onPasswordChanged(it) },
                label = { Text("Contraseña") },
                singleLine = true,
                isError = state.passwordError != null,
                leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                // ícono de alerta solo cuando el campo tiene error
                trailingIcon = { if (state.passwordError != null) Icon(Icons.Filled.Warning, contentDescription = "Error") },
                supportingText = { state.passwordError?.let { Text(it) } },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))

            // error general: correo o contraseña incorrectos
            if (viewModel.errorMensaje != null) {
                Text(
                    text = viewModel.errorMensaje!!,
                    color = Color.Red,
                    fontSize = 14.sp
                )
                Spacer(Modifier.height(8.dp))
            }

            Button(
                onClick = {
                    viewModel.onLoginClick(context){ rol ->
                        Toast.makeText(context, "¡Bienvenido de nuevo!", Toast.LENGTH_SHORT).show()
                        onLoginSuccess(rol)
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
                    text = "ENTRAR",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            }

            Spacer(Modifier.height(12.dp))
            TextButton(onClick = onNavigateToRegister) {
                Text(
                    text = "¿No tienes cuenta? Regístrate",
                    color = Color(0xFF9B1D8F),
                    fontWeight = FontWeight.Bold
                )
            }
            // pie de página reutilizable (ui/components/Footer.kt)
            Spacer(Modifier.height(24.dp))
            Footer()
        }
    }
}
