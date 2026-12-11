package com.example.myapplication.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.theme.OurSourTextoSuave

// Panel de administración: acceso al CRUD de recetas e ingredientes y al stock de productos
@Composable
fun AdminScreen(
    nombre: String,
    onRecetas: () -> Unit,
    onIngredientes: () -> Unit,
    onProductos: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 32.dp, vertical = 48.dp)
    ) {
        Text(
            text = "Panel de administración",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = if (nombre.isBlank()) "Bienvenido" else "Bienvenido, $nombre",
            style = MaterialTheme.typography.bodyLarge,
            color = OurSourTextoSuave
        )

        Button(
            onClick = onRecetas,
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth().height(60.dp)
        ) {
            Icon(Icons.Filled.LocalBar, contentDescription = null, modifier = Modifier.size(28.dp))
            Text("  Recetas", style = MaterialTheme.typography.titleLarge)
        }

        Button(
            onClick = onIngredientes,
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth().height(60.dp)
        ) {
            Icon(Icons.Filled.Inventory2, contentDescription = null, modifier = Modifier.size(28.dp))
            Text("  Ingredientes", style = MaterialTheme.typography.titleLarge)
        }

        Button(
            onClick = onProductos,
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth().height(60.dp)
        ) {
            Icon(Icons.Filled.Storefront, contentDescription = null, modifier = Modifier.size(28.dp))
            Text("  Productos", style = MaterialTheme.typography.titleLarge)
        }

        TextButton(onClick = onLogout) {
            Icon(
                Icons.AutoMirrored.Filled.Logout,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Text("  Cerrar sesión", color = MaterialTheme.colorScheme.primary)
        }
    }
}