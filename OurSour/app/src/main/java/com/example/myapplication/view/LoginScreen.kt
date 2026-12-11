package com.example.myapplication.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.theme.OurSourTextoSuave
import com.example.myapplication.view.components.CirculoIcono
import com.example.myapplication.view.components.Kikuri
import com.example.myapplication.viewmodel.LoginViewModel
import androidx.compose.material3.OutlinedButton
@Composable
fun LoginScreen(
    onLoginSuccess: (Boolean) -> Unit,
    onRegistroClick: () -> Unit,
    loginViewModel: LoginViewModel = viewModel()
) {
    var verPass by remember { mutableStateOf(false) }
    var mostrarAyuda by remember { mutableStateOf(false) }

    val colores = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        focusedBorderColor = MaterialTheme.colorScheme.primary
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 32.dp, vertical = 16.dp)
    ) {
        Kikuri(Modifier.height(190.dp))
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Our Sour",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Tu próxima mezcla comienza aquí",
            style = MaterialTheme.typography.bodyLarge,
            color = OurSourTextoSuave
        )
        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = loginViewModel.mail,
            onValueChange = { loginViewModel.cambiarMail(it) },
            placeholder = { Text("Correo electrónico") },
            leadingIcon = { CirculoIcono(Icons.Filled.Email, tamano = 36.dp) },
            singleLine = true,
            shape = RoundedCornerShape(50),
            colors = colores,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = loginViewModel.pass,
            onValueChange = { loginViewModel.cambiarPass(it) },
            placeholder = { Text("Contraseña") },
            leadingIcon = { CirculoIcono(Icons.Filled.Lock, tamano = 36.dp) },
            trailingIcon = {
                IconButton(onClick = { verPass = !verPass }) {
                    Icon(
                        imageVector = if (verPass) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = if (verPass) "Ocultar contraseña" else "Mostrar contraseña",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(50),
            colors = colores,
            visualTransformation = if (verPass) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        loginViewModel.error?.let { mensaje ->
            Text(
                text = mensaje,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = { loginViewModel.iniciarSesion(onLoginSuccess) },
            enabled = !loginViewModel.cargando,
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("Ingresar", style = MaterialTheme.typography.titleMedium)
        }

        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = onRegistroClick,
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("Crear cuenta", style = MaterialTheme.typography.titleMedium)
        }

        TextButton(onClick = { mostrarAyuda = !mostrarAyuda }) {
            Text("¿Olvidaste tu contraseña?", color = MaterialTheme.colorScheme.primary)
        }
        if (mostrarAyuda) {
            // TEMPORAL: la recuperación de contraseña depende del backend
            Text(
                "La recuperación de contraseña estará disponible pronto.",
                style = MaterialTheme.typography.bodySmall,
                color = OurSourTextoSuave
            )
        }

    }
}
