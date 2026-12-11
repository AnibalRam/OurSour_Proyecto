package com.example.myapplication.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface IngredienteDao {
    // Flow: se vuelve a emitir cada vez que la tabla cambia
    @Query("SELECT * FROM ingredientes ORDER BY id")
    fun observar(): Flow<List<IngredienteEntity>>

    @Insert
    suspend fun insertar(ingrediente: IngredienteEntity): Long

    @Update
    suspend fun actualizar(ingrediente: IngredienteEntity)

    @Delete
    suspend fun eliminar(ingrediente: IngredienteEntity)

    // Cuántas recetas usan este ingrediente (para bloquear el borrado)
    @Query("SELECT COUNT(*) FROM receta_ingredientes WHERE ingredienteId = :id")
    suspend fun contarRecetasQueUsan(id: Int): Int
}

@Dao
interface RecetaDao {
    @Query("SELECT * FROM recetas ORDER BY id")
    fun observar(): Flow<List<RecetaEntity>>

    @Query("SELECT * FROM receta_ingredientes ORDER BY rowid")
    fun observarIngredientes(): Flow<List<RecetaIngredienteEntity>>

    @Query("SELECT * FROM recetas WHERE id = :id")
    suspend fun obtener(id: Int): RecetaEntity?

    @Query("SELECT * FROM receta_ingredientes WHERE recetaId = :recetaId ORDER BY rowid")
    suspend fun ingredientesDe(recetaId: Int): List<RecetaIngredienteEntity>

    @Insert
    suspend fun insertar(receta: RecetaEntity): Long

    @Update
    suspend fun actualizar(receta: RecetaEntity)

    @Query("DELETE FROM recetas WHERE id = :id")
    suspend fun eliminar(id: Int)

    @Insert
    suspend fun insertarIngredientes(items: List<RecetaIngredienteEntity>)

    @Query("DELETE FROM receta_ingredientes WHERE recetaId = :recetaId")
    suspend fun quitarIngredientes(recetaId: Int)
}