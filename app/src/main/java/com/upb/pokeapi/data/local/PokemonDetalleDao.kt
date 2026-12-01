package com.upb.pokeapi.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PokemonDetalleDao {

    // La pantalla de detalle recibe el nombre por la ruta: se busca por nombre.
    @Query("SELECT * FROM pokemon_detalle WHERE nombre = :nombre LIMIT 1")
    suspend fun obtenerPorNombre(nombre: String): PokemonDetalleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(detalle: PokemonDetalleEntity)
}
