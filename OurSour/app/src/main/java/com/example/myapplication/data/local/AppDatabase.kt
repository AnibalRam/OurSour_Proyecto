package com.example.myapplication.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.myapplication.data.PasswordHasher
import com.example.myapplication.data.Roles
import com.example.myapplication.data.Usuario
import com.example.myapplication.data.UsuarioDao

@Database(
    entities = [
        InventarioEntity::class,
        FavoritoEntity::class,
        EscaneoEntity::class,
        Usuario::class,
        IngredienteEntity::class,
        RecetaEntity::class,
        RecetaIngredienteEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun inventarioDao(): InventarioDao
    abstract fun favoritoDao(): FavoritoDao
    abstract fun escaneoDao(): EscaneoDao
    abstract fun usuarioDao(): UsuarioDao
    abstract fun ingredienteDao(): IngredienteDao
    abstract fun recetaDao(): RecetaDao

    companion object {
        @Volatile
        private var instancia: AppDatabase? = null

        // Versión 2 -> 3: agrega la columna "nombre" a usuarios
        private val MIGRACION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE usuarios ADD COLUMN nombre TEXT NOT NULL DEFAULT ''")
                db.execSQL("UPDATE usuarios SET nombre = 'Admin' WHERE mail = 'admin'")
            }
        }

        // Versión 3 -> 4: agrega la columna "rol" y marca a admin como administrador
        private val MIGRACION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE usuarios ADD COLUMN rol TEXT NOT NULL DEFAULT 'usuario'")
                db.execSQL("UPDATE usuarios SET rol = 'admin' WHERE mail = 'admin'")
            }
        }

        // Versión 4 -> 5: tablas de ingredientes y recetas, cargadas con la semilla
        private val MIGRACION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `ingredientes` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`nombre` TEXT NOT NULL, `categoria` TEXT NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `recetas` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`titulo` TEXT NOT NULL, `categoria` TEXT NOT NULL, " +
                            "`descripcion` TEXT NOT NULL, `pasos` TEXT NOT NULL, " +
                            "`tiempoMin` INTEGER NOT NULL, `dificultad` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `receta_ingredientes` (" +
                            "`recetaId` INTEGER NOT NULL, `ingredienteId` INTEGER NOT NULL, " +
                            "`cantidad` TEXT NOT NULL, " +
                            "PRIMARY KEY(`recetaId`, `ingredienteId`), " +
                            "FOREIGN KEY(`recetaId`) REFERENCES `recetas`(`id`) " +
                            "ON UPDATE NO ACTION ON DELETE CASCADE, " +
                            "FOREIGN KEY(`ingredienteId`) REFERENCES `ingredientes`(`id`) " +
                            "ON UPDATE NO ACTION ON DELETE RESTRICT)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_receta_ingredientes_ingredienteId` " +
                            "ON `receta_ingredientes` (`ingredienteId`)"
                )
                CatalogoSemilla.sembrar(db)
            }
        }

        // Singleton: una sola base de datos para toda la app
        fun obtener(context: Context): AppDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "oursour.db"
                )
                    .addMigrations(MIGRACION_2_3, MIGRACION_3_4, MIGRACION_4_5)
                    .fallbackToDestructiveMigration()
                    .addCallback(object : Callback() {
                        // Solo la primera vez que se crea la base
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            db.execSQL("INSERT INTO inventario (ingredienteId) VALUES (1), (6), (13)")
                            db.execSQL(
                                "INSERT INTO usuarios (mail, passHash, nombre, rol) VALUES (?, ?, ?, ?)",
                                arrayOf<Any?>("admin", PasswordHasher.hash("123"), "Admin", Roles.ADMIN)
                            )
                            CatalogoSemilla.sembrar(db)
                        }
                    })
                    .build()
                    .also { instancia = it }
            }
    }
}