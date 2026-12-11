package com.example.myapplication.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiFoodBeverage
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.DatosFicticios
import com.example.myapplication.data.MotorRecetas
import com.example.myapplication.ui.theme.OurSourLemonDark
import com.example.myapplication.ui.theme.OurSourOk
import com.example.myapplication.ui.theme.OurSourTextoSuave
import com.example.myapplication.view.components.CirculoIcono
import com.example.myapplication.view.components.FotoPlaceholder
import com.example.myapplication.view.components.Kikuri
import com.example.myapplication.view.components.iconoCategoria
import com.example.myapplication.viewmodel.AppViewModel

@Composable
fun RecetaScreen(id: Int, appVm: AppViewModel, onBack: () -> Unit, onComprar: () -> Unit) {
    if (!appVm.catalogoListo) return
    val receta = appVm.recetaPorId(id)

    if (receta == null) {
        Column(Modifier.fillMaxSize().statusBarsPadding().padding(16.dp)) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver") }
            Text("Receta no encontrada")
        }
        return
    }

    val esFavorita = receta.id in appVm.favoritos
    val faltantes = MotorRecetas.faltantes(receta, appVm.inventario, appVm.ingredientes)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        // Foto de cabecera con botones volver / favorito
        Box(Modifier.fillMaxWidth().height(270.dp)) {
            FotoPlaceholder(receta.categoria, Modifier.fillMaxSize(), foto = "receta_${receta.id}")
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver") }
                IconButton(
                    onClick = { appVm.toggleFavorito(receta.id) },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = Color.White,
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = if (esFavorita) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (esFavorita) "Quitar de favoritos" else "Guardar en favoritos"
                    )
                }
            }
        }

        // Hoja redondeada que sube sobre la foto, con Kikuri asomando
        Box(Modifier.offset(y = (-28).dp)) {
            Surface(
                color = MaterialTheme.colorScheme.background,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(horizontal = 16.dp).padding(top = 20.dp, bottom = 40.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(end = 120.dp)
                    ) {
                        Text(receta.titulo, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CirculoIcono(iconoCategoria(receta.categoria), tamano = 32.dp)
                            Text("  " + receta.categoria.etiquetaSingular, color = OurSourTextoSuave)
                            Box(
                                Modifier.padding(horizontal = 10.dp).width(1.dp).height(24.dp)
                                    .background(MaterialTheme.colorScheme.outline)
                            )
                            CirculoIcono(Icons.Filled.Schedule, tamano = 32.dp)
                            Text("  ${receta.tiempoMin} min", color = OurSourTextoSuave)
                        }
                        Text(receta.descripcion, style = MaterialTheme.typography.bodyMedium, color = OurSourTextoSuave)
                    }

                    // Ingredientes + Preparación
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)
                    ) {
                        TarjetaBlanca(Modifier.weight(1f).fillMaxHeight()) {
                            TituloSeccion(Icons.Filled.ShoppingBasket, "Ingredientes")
                            receta.ingredientes.forEach { item ->
                                val ingrediente = appVm.ingredientePorId(item.ingredienteId)
                                val loTiene = item.ingredienteId in appVm.inventario
                                val nombre = ingrediente?.nombre ?: "Ingrediente ${item.ingredienteId}"
                                val alGusto = item.cantidad.equals("A gusto", ignoreCase = true)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        if (loTiene) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                                        contentDescription = if (loTiene) "Lo tienes" else "Te falta",
                                        tint = if (loTiene) OurSourOk else MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        if (alGusto) "  $nombre al gusto" else "  $nombre",
                                        fontSize = 13.sp,
                                        lineHeight = 16.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (!alGusto) {
                                        Text(item.cantidad, fontSize = 12.sp, color = OurSourTextoSuave)
                                    }
                                }
                            }
                        }
                        TarjetaBlanca(Modifier.weight(1f).fillMaxHeight()) {
                            TituloSeccion(Icons.Filled.EmojiFoodBeverage, "Preparación")
                            receta.pasos.forEachIndexed { i, paso ->
                                if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                                Row {
                                    Text(
                                        "${i + 1}.",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontSize = 13.sp
                                    )
                                    Text("  $paso", fontSize = 13.sp, lineHeight = 17.sp)
                                }
                            }
                        }
                    }

                    // Dificultad
                    val (etiquetaDif, colorDif) = when (receta.dificultad) {
                        1 -> "Fácil" to OurSourOk
                        3 -> "Difícil" to MaterialTheme.colorScheme.tertiary
                        else -> "Media" to OurSourLemonDark
                    }
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            CirculoIcono(Icons.Filled.BarChart, tamano = 42.dp)
                            Text(
                                "  Dificultad: ",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(etiquetaDif, style = MaterialTheme.typography.titleMedium, color = colorDif)
                            Spacer(Modifier.weight(1f))
                            repeat(3) { n ->
                                Box(
                                    Modifier
                                        .padding(start = 8.dp)
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(if (n < receta.dificultad) colorDif else MaterialTheme.colorScheme.outline)
                                )
                            }
                        }
                    }

                    // Qué te falta
                    Text(
                        text = if (faltantes.isEmpty()) "¡Tienes todos los ingredientes para prepararla!"
                        else "Te faltan: " + faltantes.joinToString { it.nombre },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (faltantes.isEmpty()) OurSourOk else OurSourTextoSuave
                    )

                    // Compra
                    Button(
                        onClick = onComprar,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth().height(60.dp)
                    ) {
                        CirculoIcono(
                            Icons.Filled.Inventory2, tamano = 40.dp,
                            fondo = MaterialTheme.colorScheme.primaryContainer
                        )
                        Text(
                            "Compra aquí tu producto Our Sour",
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 15.sp,
                            modifier = Modifier.weight(1f).padding(start = 10.dp)
                        )
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                    }
                }
            }
            Kikuri(
                Modifier.align(Alignment.TopEnd).offset(x = (-12).dp, y = (-66).dp).height(104.dp)
            )
        }
    }
}

@Composable
private fun TarjetaBlanca(modifier: Modifier, contenido: @Composable () -> Unit) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = modifier
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(12.dp)) {
            contenido()
        }
    }
}

@Composable
private fun TituloSeccion(icono: androidx.compose.ui.graphics.vector.ImageVector, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        CirculoIcono(icono, tamano = 34.dp)
        Text("  $texto", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
    }
}
