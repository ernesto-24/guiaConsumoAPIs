package com.upb.pokeapi.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PokemonCacheDao {

    // La API entrega los pokemones por id ascendente: ordenar por id conserva ese orden.
    @Query("SELECT * FROM pokemon_cache ORDER BY id ASC")
    fun observarTodos(): Flow<List<PokemonCacheEntity>>

    // Cuantos hay guardados: tambien es el "offset" de la siguiente pagina de la API.
    @Query("SELECT COUNT(*) FROM pokemon_cache")
    suspend fun contar(): Int

    // Una sola llamada = una sola transaccion: la pagina se guarda completa o no se guarda.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(pokemones: List<PokemonCacheEntity>)
}
