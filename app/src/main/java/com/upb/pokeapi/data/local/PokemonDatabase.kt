package com.upb.pokeapi.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [FavoritoEntity::class, PokemonCacheEntity::class, PokemonDetalleEntity::class],
    version = 4,
    exportSchema = false
)
abstract class PokemonDatabase : RoomDatabase() {

    abstract fun favoritoDao(): FavoritoDao
    abstract fun pokemonCacheDao(): PokemonCacheDao
    abstract fun pokemonDetalleDao(): PokemonDetalleDao

    companion object {
        @Volatile
        private var instancia: PokemonDatabase? = null

        private val MIGRACION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `pokemon_cache` (" +
                        "`id` INTEGER NOT NULL, " +
                        "`nombre` TEXT NOT NULL, " +
                        "`imagenUrl` TEXT NOT NULL, " +
                        "PRIMARY KEY(`id`))"
                )
            }
        }

        // Ejercicio 4: nueva columna "nota" en favoritos (los favoritos existentes se conservan).
        private val MIGRACION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE favoritos ADD COLUMN nota TEXT")
            }
        }

        // Ejercicio 5: nueva tabla para guardar el detalle.
        private val MIGRACION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `pokemon_detalle` (" +
                        "`id` INTEGER NOT NULL, " +
                        "`nombre` TEXT NOT NULL, " +
                        "`imagenUrl` TEXT NOT NULL, " +
                        "`alturaMetros` REAL NOT NULL, " +
                        "`pesoKg` REAL NOT NULL, " +
                        "`tipos` TEXT NOT NULL, " +
                        "`estadisticas` TEXT NOT NULL, " +
                        "PRIMARY KEY(`id`))"
                )
            }
        }

        // Singleton: una sola instancia de la base de datos en toda la app.
        fun obtener(context: Context): PokemonDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    PokemonDatabase::class.java,
                    "pokedex.db"
                )
                    .addMigrations(MIGRACION_1_2, MIGRACION_2_3, MIGRACION_3_4)
                    .build()
                    .also { instancia = it }
            }
    }
}
