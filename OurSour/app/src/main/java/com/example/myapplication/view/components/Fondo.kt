package com.example.myapplication.view.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.myapplication.ui.theme.OurSourFondo
import com.example.myapplication.ui.theme.OurSourLemon
import com.example.myapplication.ui.theme.OurSourMint
import kotlin.math.cos
import kotlin.math.sin

private val VerdeLima = Color(0xFF8BC34A)
private val VerdeHoja = Color(0xFF3FAE6A)

/**
 * Fondo de la app: crema con degradé menta, rodajas de limón y de lima, y hojitas verdes.
 * Se dibuja con Canvas (sin imágenes), así no pesa nada y se adapta a cualquier pantalla.
 */
@Composable
fun FondoOurSour(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(OurSourFondo)
        // Menta arriba y un toque abajo
        drawRect(
            Brush.verticalGradient(
                colors = listOf(OurSourMint.copy(alpha = 0.75f), Color.Transparent),
                endY = h * 0.45f
            )
        )
        drawRect(
            Brush.verticalGradient(
                colors = listOf(Color.Transparent, OurSourMint.copy(alpha = 0.5f)),
                startY = h * 0.7f,
                endY = h
            )
        )

        // Limones (amarillo)
        rodaja(Offset(w * 0.93f, h * 0.13f), w * 0.20f, 0.14f, OurSourLemon)
        rodaja(Offset(w * 0.02f, h * 0.60f), w * 0.28f, 0.11f, OurSourLemon)
        rodaja(Offset(w * 0.90f, h * 0.86f), w * 0.19f, 0.11f, OurSourLemon)

        // Limas (verde)
        rodaja(Offset(w * 0.04f, h * 0.14f), w * 0.15f, 0.18f, VerdeLima)
        rodaja(Offset(w * 0.99f, h * 0.48f), w * 0.17f, 0.16f, VerdeLima)
        rodaja(Offset(w * 0.12f, h * 0.93f), w * 0.17f, 0.17f, VerdeLima)

        // Hojitas junto a las rodajas
        hoja(Offset(w * 0.70f, h * 0.07f), w * 0.15f, 200f, 0.22f)
        hoja(Offset(w * 0.19f, h * 0.20f), w * 0.12f, 35f, 0.20f)
        hoja(Offset(w * 0.17f, h * 0.55f), w * 0.14f, -25f, 0.20f)
        hoja(Offset(w * 0.72f, h * 0.80f), w * 0.14f, 155f, 0.22f)
        hoja(Offset(w * 0.86f, h * 0.42f), w * 0.11f, 215f, 0.18f)
    }
}

private fun DrawScope.rodaja(centro: Offset, radio: Float, alfa: Float, color: Color) {
    drawCircle(color.copy(alpha = alfa * 0.5f), radio, centro)
    drawCircle(
        color.copy(alpha = alfa * 1.6f), radio, centro,
        style = Stroke(width = radio * 0.07f)
    )
    // 8 gajos
    repeat(8) { i ->
        val angulo = Math.toRadians(i * 45.0 + 22.5)
        drawLine(
            color = color.copy(alpha = alfa * 1.4f),
            start = centro,
            end = Offset(
                centro.x + (cos(angulo) * radio * 0.84f).toFloat(),
                centro.y + (sin(angulo) * radio * 0.84f).toFloat()
            ),
            strokeWidth = radio * 0.05f,
            cap = StrokeCap.Round
        )
    }
}

/** Hojita: dos curvas que se juntan en la punta, girada [angulo] grados. */
private fun DrawScope.hoja(base: Offset, largo: Float, angulo: Float, alfa: Float) {
    val contorno = Path().apply {
        moveTo(base.x, base.y)
        quadraticBezierTo(base.x + largo * 0.5f, base.y - largo * 0.42f, base.x + largo, base.y)
        quadraticBezierTo(base.x + largo * 0.5f, base.y + largo * 0.42f, base.x, base.y)
        close()
    }
    rotate(degrees = angulo, pivot = base) {
        drawPath(contorno, VerdeHoja.copy(alpha = alfa))
        // nervio central
        drawLine(
            color = VerdeHoja.copy(alpha = alfa * 1.6f),
            start = base,
            end = Offset(base.x + largo * 0.9f, base.y),
            strokeWidth = largo * 0.035f,
            cap = StrokeCap.Round
        )
    }
}
