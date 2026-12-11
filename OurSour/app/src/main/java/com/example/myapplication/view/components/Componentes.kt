package com.example.myapplication.view.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiFoodBeverage
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.R
import com.example.myapplication.model.CategoriaReceta
import com.example.myapplication.ui.theme.OurSourLemon
import com.example.myapplication.ui.theme.OurSourLemonDark
import com.example.myapplication.ui.theme.OurSourMint
import com.example.myapplication.ui.theme.OurSourOk
import com.example.myapplication.ui.theme.OurSourTextoSuave

/** Encabezado de pantalla: título + subtítulo a la izquierda y a Kikuri a la derecha. */
@Composable
fun Encabezado(
    titulo: String,
    subtitulo: String? = null,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxWidth().height(140.dp)) {
        Column(
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 20.dp, end = 150.dp)
        ) {
            Text(
                titulo,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            if (subtitulo != null) {
                Text(
                    subtitulo,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OurSourTextoSuave
                )
            }
        }
        Kikuri(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp)
                .height(110.dp)
        )
    }
}

@Composable
fun Kikuri(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.kikuri),
        contentDescription = "Kikuri, la mascota de Our Sour",
        contentScale = ContentScale.Fit,
        modifier = modifier
    )
}

@Composable
fun BarraBusqueda(
    valor: String,
    onCambio: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        placeholder = { Text(placeholder, color = OurSourTextoSuave) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(50),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedBorderColor = MaterialTheme.colorScheme.primary
        ),
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp)
    )
}

/** Ícono del sabor de un producto, siempre del mismo tamaño (carrito, lista y confirmación). */
@Composable
fun IconoProducto(@DrawableRes icono: Int, nombre: String, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(icono),
        contentDescription = nombre,
        modifier = modifier.size(48.dp)
    )
}

/** Mensaje de error con botón para volver a intentar (por ejemplo, backend apagado). */
@Composable
fun AvisoError(mensaje: String, onReintentar: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
    ) {
        Text(
            mensaje,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onReintentar) { Text("Reintentar") }
    }
}

/** Fila de chips (pastillas) con selección única. */
@Composable
fun ChipsFiltro(opciones: List<String>, seleccion: Int, onSeleccion: (Int) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        opciones.forEachIndexed { i, texto ->
            FilterChip(
                selected = seleccion == i,
                onClick = { onSeleccion(i) },
                label = { Text(texto, fontSize = 15.sp, modifier = Modifier.padding(vertical = 6.dp)) },
                shape = RoundedCornerShape(50),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Color.Transparent,
                    labelColor = MaterialTheme.colorScheme.primary,
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = Color.White
                )
            )
        }
    }
}

/** Ícono dentro de un círculo de color suave (estilo de los mockups). */
@Composable
fun CirculoIcono(
    icono: ImageVector,
    modifier: Modifier = Modifier,
    tamano: Dp = 44.dp,
    fondo: Color = OurSourMint,
    tinte: Color = MaterialTheme.colorScheme.primary
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(tamano).clip(CircleShape).background(fondo)
    ) {
        Icon(icono, contentDescription = null, tint = tinte, modifier = Modifier.size(tamano * 0.55f))
    }
}

fun iconoCategoria(categoria: CategoriaReceta): ImageVector = when (categoria) {
    CategoriaReceta.SOUR -> Icons.Filled.LocalBar
    CategoriaReceta.LONG_DRINK -> Icons.Filled.LocalDrink
    CategoriaReceta.MOCKTAIL -> Icons.Filled.EmojiFoodBeverage
}

/**
 * Marcador de posición para la foto de una receta o producto.
 * Cuando existan las imágenes reales, se reemplaza el contenido de este composable por un Image.
 */
@Composable
fun FotoPlaceholder(
    categoria: CategoriaReceta?,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    /** Nombre del archivo de la foto en res/drawable (ej. "receta_1"). Si no existe, se ve el degradé. */
    foto: String? = null,
    /** Imagen del producto (ej. R.drawable.ic_limon): se muestra centrada sobre el degradé si no hay foto. */
    @DrawableRes imagen: Int? = null,
    descripcion: String? = null
) {
    val contexto = LocalContext.current
    val fotoId = remember(foto) {
        foto?.let { contexto.resources.getIdentifier(it, "drawable", contexto.packageName) }
            ?.takeIf { it != 0 }
    }
    val (arriba, abajo) = when (categoria) {
        CategoriaReceta.SOUR -> Color(0xFFFFEFB8) to OurSourLemon
        CategoriaReceta.LONG_DRINK -> Color(0xFFD5EEE2) to Color(0xFF8FCDB3)
        CategoriaReceta.MOCKTAIL -> Color(0xFFFFDACD) to Color(0xFFEE9A86)
        null -> Color(0xFFE6F2EC) to Color(0xFFB8DCCB)
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.background(Brush.verticalGradient(listOf(arriba, abajo)))
    ) {
        if (fotoId != null) {
            Image(
                painter = painterResource(fotoId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else if (imagen != null) {
            Image(
                painter = painterResource(imagen),
                contentDescription = descripcion,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(80.dp)
            )
        } else {
            Icon(
                imageVector = icono ?: categoria?.let { iconoCategoria(it) } ?: Icons.Filled.LocalBar,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(44.dp)
            )
        }
    }
}

/** "100% disponible" (verde), "75% disponible" (amarillo), "0% disponible" (gris). */
@Composable
fun Disponibilidad(porcentaje: Int, modifier: Modifier = Modifier) {
    val (icono, color) = when {
        porcentaje >= 100 -> Icons.Filled.CheckCircle to OurSourOk
        porcentaje > 0 -> Icons.Filled.PieChart to OurSourLemonDark
        else -> Icons.Filled.RadioButtonUnchecked to OurSourTextoSuave
    }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        Icon(icono, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        Text(
            "  $porcentaje% disponible",
            color = color,
            style = MaterialTheme.typography.bodyMedium,
            fontSize = 15.sp
        )
    }
}
