package com.example.myapplication.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Ingredientes que el usuario dice tener en casa (tabla "inventario"). */
@Entity(tableName = "inventario")
data class InventarioEntity(
    @PrimaryKey val ingredienteId: Int
)

/** Recetas guardadas como favoritas (tabla "favoritos"). */
@Entity(tableName = "favoritos")
data class FavoritoEntity(
    @PrimaryKey val recetaId: Int
)

/** Historial de códigos QR leídos con la cámara (tabla "escaneos"). */
@Entity(tableName = "escaneos")
data class EscaneoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val contenido: String,
    val fecha: Long,
    val reconocido: Boolean
)
