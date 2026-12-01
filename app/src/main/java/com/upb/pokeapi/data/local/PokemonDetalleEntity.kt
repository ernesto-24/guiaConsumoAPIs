package com.upb.pokeapi.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Ejercicio 5: el detalle guardado para abrirlo sin internet.
// Las listas se guardan como texto para no necesitar TypeConverters:
//   tipos        -> "grass,poison"
//   estadisticas -> "hp=45;attack=49;..."
@Entity(tableName = "pokemon_detalle")
data class PokemonDetalleEntity(
    @PrimaryKey val id: Int,
    val nombre: String,
    val imagenUrl: String,
    val alturaMetros: Double,
    val pesoKg: Double,
    val tipos: String,
    val estadisticas: String
)
