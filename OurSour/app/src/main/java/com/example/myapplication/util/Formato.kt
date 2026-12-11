package com.example.myapplication.util

import java.util.Locale

/** "2026-11-30T02:37:08.55" -> "30/11/2026 02:37". Si no se puede leer, devuelve el texto tal cual. */
fun formatoFecha(iso: String): String {
    val partes = iso.take(10).split("-")
    if (iso.length < 16 || partes.size != 3) return iso
    return "${partes[2]}/${partes[1]}/${partes[0]} ${iso.substring(11, 16)}"
}

/** 5990 -> "$5.990" */
fun formatoPesos(monto: Int): String =
    "$" + String.format(Locale.US, "%,d", monto).replace(',', '.')
