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
) {
    fun aResumen(): PokemonResumen = PokemonResumen(id = id, nombre = nombre, imagenUrl = imagenUrl)
}

data class Estadistica(
    val nombre: String,
    val valor: Int
)

/** Ejercicio 4: un favorito con la nota que escribio el usuario (puede no tener). */
data class Favorito(
    val pokemon: PokemonResumen,
    val nota: String?
)
