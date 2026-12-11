package com.example.myapplication.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.myapplication.model.CategoriaIngrediente
import com.example.myapplication.model.CategoriaReceta

@Entity(tableName = "ingredientes")
data class IngredienteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val categoria: CategoriaIngrediente
)

@Entity(tableName = "recetas")
data class RecetaEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titulo: String,
    val categoria: CategoriaReceta,
    val descripcion: String,
    /** Pasos separados por salto de línea. */
    val pasos: String,
    val tiempoMin: Int,
    val dificultad: Int
)

@Entity(
    tableName = "receta_ingredientes",
    primaryKeys = ["recetaId", "ingredienteId"],
    foreignKeys = [
        ForeignKey(
            entity = RecetaEntity::class,
            parentColumns = ["id"],
            childColumns = ["recetaId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = IngredienteEntity::class,
            parentColumns = ["id"],
            childColumns = ["ingredienteId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("ingredienteId")]
)
data class RecetaIngredienteEntity(
    val recetaId: Int,
    val ingredienteId: Int,
    val cantidad: String
)