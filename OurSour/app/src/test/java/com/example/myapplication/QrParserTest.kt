package com.example.myapplication

import com.example.myapplication.util.productoDesdeQr
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QrParserTest {
    @Test
    fun qrValidoDevuelveProducto() {
        assertEquals("Our Sour Limón", productoDesdeQr("oursour:producto:1")?.nombre)
    }

    @Test
    fun qrConOtroFormatoDevuelveNull() {
        assertNull(productoDesdeQr("https://ejemplo.cl"))
    }

    @Test
    fun qrConProductoInexistenteDevuelveNull() {
        assertNull(productoDesdeQr("oursour:producto:99"))
    }
}
