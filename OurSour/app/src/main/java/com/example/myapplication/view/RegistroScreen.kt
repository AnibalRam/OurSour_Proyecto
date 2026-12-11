package com.example.myapplication.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.theme.OurSourTextoSuave
import com.example.myapplication.view.components.CirculoIcono
import com.example.myapplication.viewmodel.RegistroViewModel

@Composable
fun RegistroScreen(
    onRegistroExitoso: () -> Unit,
    onVolver: () -> Unit,
    registroViewModel: RegistroViewModel = viewModel()
) {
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
            .padding(horizontal = 32.dp, vertical = 48.dp)
    ) {
        Text(
            text = "Crear cuenta",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Regístrate para empezar a mezclar",
            style = MaterialTheme.typography.bodyLarge,
            color = OurSourTextoSuave
        )
        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = registroViewModel.nombre,
            onValueChange = { registroViewModel.cambiarNombre(it) },
            placeholder = { Text("Nombre") },
            leadingIcon = { CirculoIcono(Icons.Filled.Person, tamano = 36.dp) },
            singleLine = true,
            shape = RoundedCornerShape(50),
            colors = colores,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = registroViewModel.mail,
            onValueChange = { registroViewModel.cambiarMail(it) },
            placeholder = { Text("Correo electrónico") },
            leadingIcon = { CirculoIcono(Icons.Filled.Email, tamano = 36.dp) },
            singleLine = true,
            shape = RoundedCornerShape(50),
            colors = colores,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = registroViewModel.pass,
            onValueChange = { registroViewModel.cambiarPass(it) },
            placeholder = { Text("Contraseña") },
            leadingIcon = { CirculoIcono(Icons.Filled.Lock, tamano = 36.dp) },
            singleLine = true,
            shape = RoundedCornerShape(50),
            colors = colores,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = registroViewModel.confirmar,
            onValueChange = { registroViewModel.cambiarConfirmar(it) },
            placeholder = { Text("Repetir contraseña") },
            leadingIcon = { CirculoIcono(Icons.Filled.Lock, tamano = 36.dp) },
            singleLine = true,
            shape = RoundedCornerShape(50),
            colors = colores,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        registroViewModel.error?.let { mensaje ->
            Text(
                text = mensaje,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = { registroViewModel.registrar(onRegistroExitoso) },
            enabled = !registroViewModel.cargando,
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("Registrarme", style = MaterialTheme.typography.titleMedium)
        }

        TextButton(onClick = onVolver) {
            Text("Volver al login", color = MaterialTheme.colorScheme.primary)
        }
    }
}