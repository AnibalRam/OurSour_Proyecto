package com.example.myapplication.view

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CenterFocusWeak
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.style.TextDecoration
import com.example.myapplication.view.components.CirculoIcono
import com.example.myapplication.view.components.Encabezado
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.myapplication.viewmodel.AppViewModel
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

// Lectura de QR: CameraX muestra la cámara y ML Kit detecta el código.
@Composable
fun EscanerQrScreen(appVm: AppViewModel) {
    val context = LocalContext.current

    var tienePermiso by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val pedirPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido -> tienePermiso = concedido }

    LaunchedEffect(Unit) {
        if (!tienePermiso) pedirPermiso.launch(Manifest.permission.CAMERA)
    }

    var ingresoManual by remember { mutableStateOf(false) }
    var codigoManual by remember { mutableStateOf("") }

    val formatoFecha = remember { SimpleDateFormat("dd/MM HH:mm", Locale("es", "CL")) }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.verticalScroll(rememberScrollState()).padding(bottom = 12.dp)
    ) {
        Encabezado("Escanear QR", "Escanea el código de tu producto Our Sour")

        // Marco de la cámara con esquinas y línea de escaneo
        Box(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .height(280.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF2B4A41), Color(0xFF14352D))))
        ) {
            if (tienePermiso) {
                VistaCamara(onQr = { appVm.procesarQr(it) }, modifier = Modifier.fillMaxSize())
            } else {
                Icon(
                    Icons.Filled.QrCodeScanner,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.align(Alignment.Center).size(96.dp)
                )
            }
            MarcoEscaneo(animar = tienePermiso)
        }

        // Instrucción
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            CirculoIcono(Icons.Filled.CenterFocusWeak, tamano = 44.dp)
            Text("  Apunta la cámara al código QR", style = MaterialTheme.typography.bodyLarge)
        }

        if (!tienePermiso) {
            Button(
                onClick = { pedirPermiso.launch(Manifest.permission.CAMERA) },
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(52.dp)
            ) {
                Icon(Icons.Filled.PhotoCamera, contentDescription = null)
                Text("  Permitir acceso a la cámara", style = MaterialTheme.typography.titleMedium)
            }
        }

        TextButton(onClick = { ingresoManual = true }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text(
                "Ingresar código manualmente",
                color = MaterialTheme.colorScheme.primary,
                textDecoration = TextDecoration.Underline
            )
        }

        appVm.mensajeQr?.let { mensaje ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            ) {
                Text(mensaje, modifier = Modifier.padding(12.dp), color = MaterialTheme.colorScheme.primary)
            }
        }

        // Banner informativo
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f))
                .padding(12.dp)
        ) {
            CirculoIcono(Icons.Filled.LocalBar, tamano = 48.dp, fondo = Color.White)
            Text(
                "  Descubre recetas y agrega ingredientes a tu inventario",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (appVm.escaneos.isNotEmpty()) {
            Text(
                "Últimos escaneos",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            appVm.escaneos.take(5).forEach { escaneo ->
                val estado = if (escaneo.reconocido) "✔" else "✖"
                Text(
                    "$estado ${formatoFecha.format(Date(escaneo.fecha))} · ${escaneo.contenido}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }

    if (ingresoManual) {
        AlertDialog(
            onDismissRequest = { ingresoManual = false },
            title = { Text("Ingresar código") },
            text = {
                OutlinedTextField(
                    value = codigoManual,
                    onValueChange = { codigoManual = it },
                    placeholder = { Text("oursour:producto:1") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    enabled = codigoManual.isNotBlank(),
                    onClick = {
                        appVm.procesarQr(codigoManual.trim())
                        codigoManual = ""
                        ingresoManual = false
                    }
                ) { Text("Agregar") }
            },
            dismissButton = { TextButton(onClick = { ingresoManual = false }) { Text("Cancelar") } }
        )
    }
}

/** Esquinas verdes del visor y línea de escaneo animada. */
@Composable
private fun MarcoEscaneo(animar: Boolean) {
    val transicion = rememberInfiniteTransition(label = "escaneo")
    val avance by transicion.animateFloat(
        initialValue = 0.12f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Reverse),
        label = "linea"
    )
    Canvas(Modifier.fillMaxSize()) {
        val color = Color(0xFF2E8B6F)
        val grosor = 6.dp.toPx()
        val margen = 18.dp.toPx()
        val largo = 38.dp.toPx()
        val w = size.width
        val h = size.height
        fun l(x1: Float, y1: Float, x2: Float, y2: Float) =
            drawLine(color, Offset(x1, y1), Offset(x2, y2), grosor, StrokeCap.Round)
        // arriba-izquierda
        l(margen, margen, margen + largo, margen); l(margen, margen, margen, margen + largo)
        // arriba-derecha
        l(w - margen, margen, w - margen - largo, margen); l(w - margen, margen, w - margen, margen + largo)
        // abajo-izquierda
        l(margen, h - margen, margen + largo, h - margen); l(margen, h - margen, margen, h - margen - largo)
        // abajo-derecha
        l(w - margen, h - margen, w - margen - largo, h - margen); l(w - margen, h - margen, w - margen, h - margen - largo)
        if (animar) {
            val y = h * avance
            drawLine(Color(0xFF7FD1B9), Offset(margen * 2, y), Offset(w - margen * 2, y), 2.dp.toPx())
        }
    }
}

@androidx.annotation.OptIn(ExperimentalGetImage::class)
@Composable
private fun VistaCamara(onQr: (String) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val onQrActual by rememberUpdatedState(onQr)

    val executor = remember { Executors.newSingleThreadExecutor() }
    val scanner = remember {
        BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE) // solo QR
                .build()
        )
    }
    DisposableEffect(Unit) {
        onDispose {
            scanner.close()
            executor.shutdown()
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val proveedor = ProcessCameraProvider.getInstance(ctx)
            proveedor.addListener({
                val cameraProvider = proveedor.get()

                // 1) Vista previa de la cámara
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                // 2) Análisis de cada fotograma con ML Kit
                val analisis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                analisis.setAnalyzer(executor) { imageProxy ->
                    val media = imageProxy.image
                    if (media == null) {
                        imageProxy.close()
                        return@setAnalyzer
                    }
                    val imagen = InputImage.fromMediaImage(media, imageProxy.imageInfo.rotationDegrees)
                    scanner.process(imagen)
                        .addOnSuccessListener { codigos ->
                            codigos.firstOrNull()?.rawValue?.let { onQrActual(it) }
                        }
                        .addOnCompleteListener { imageProxy.close() }
                }

                // 3) Enlazar la cámara al ciclo de vida de la pantalla
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    analisis
                )
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        }
    )
}
