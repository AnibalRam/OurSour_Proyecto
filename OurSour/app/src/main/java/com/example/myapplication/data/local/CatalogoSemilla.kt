package com.example.myapplication.data.local

import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.myapplication.data.DatosFicticios

object CatalogoSemilla {

    fun sembrar(db: SupportSQLiteDatabase) {
        DatosFicticios.ingredientes.forEach { i ->
            db.execSQL(
                "INSERT INTO ingredientes (id, nombre, categoria) VALUES (?, ?, ?)",
                arrayOf<Any?>(i.id, i.nombre, i.categoria.name)
            )
        }
        DatosFicticios.recetas.forEach { r ->
            db.execSQL(
                "INSERT INTO recetas (id, titulo, categoria, descripcion, pasos, tiempoMin, dificultad) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
                arrayOf<Any?>(
                    r.id, r.titulo, r.categoria.name, r.descripcion,
                    r.pasos.joinToString("\n"), r.tiempoMin, r.dificultad
                )
            )
            r.ingredientes.forEach { ri ->
                db.execSQL(
                    "INSERT INTO receta_ingredientes (recetaId, ingredienteId, cantidad) VALUES (?, ?, ?)",
                    arrayOf<Any?>(r.id, ri.ingredienteId, ri.cantidad)
                )
            }
        }
    }
}