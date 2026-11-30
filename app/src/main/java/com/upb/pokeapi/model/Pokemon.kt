package com.upb.pokeapi.model

/** Modelo del dominio: lo que la app entiende (no la forma de la API). */
data class PokemonResumen(
    val id: Int,
    val nombre: String,
    val imagenUrl: String
)

data class PokemonDetalle(
    val id: Int,
    val nombre: String,
    val imagenUrl: String,
    val alturaMetros: Double,
    val pesoKg: Double,
    val tipos: List<String>,
    val estadisticas: List<Estadistica>
)

data class Estadistica(
    val nombre: String,
    val valor: Int
)
