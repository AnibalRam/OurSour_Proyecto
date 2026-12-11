package com.example.myapplication.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface InventarioDao {
    // Flow: Room vuelve a emitir la lista cada vez que la tabla cambia
    @Query("SELECT ingredienteId FROM inventario")
    fun observar(): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun agregar(item: InventarioEntity)

    @Query("DELETE FROM inventario WHERE ingredienteId = :ingredienteId")
    suspend fun quitar(ingredienteId: Int)
}

@Dao
interface FavoritoDao {
    @Query("SELECT recetaId FROM favoritos")
    fun observar(): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun agregar(item: FavoritoEntity)

    @Query("DELETE FROM favoritos WHERE recetaId = :recetaId")
    suspend fun quitar(recetaId: Int)
}

@Dao
interface EscaneoDao {
    @Query("SELECT * FROM escaneos ORDER BY fecha DESC LIMIT 10")
    fun ultimos(): Flow<List<EscaneoEntity>>

    @Insert
    suspend fun insertar(escaneo: EscaneoEntity)
}
