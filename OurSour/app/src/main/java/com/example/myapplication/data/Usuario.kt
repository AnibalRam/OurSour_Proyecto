package com.example.myapplication.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

object Roles {
    const val ADMIN = "admin"
    const val USUARIO = "usuario"
}

@Entity(tableName = "usuarios", indices = [Index(value = ["mail"], unique = true)])
data class Usuario(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val mail: String,
    val passHash: String,
    @ColumnInfo(defaultValue = "''") val nombre: String = "",
    @ColumnInfo(defaultValue = "'usuario'") val rol: String = Roles.USUARIO
)