package com.upb.pokeapi.data.remote

import com.google.gson.annotations.SerializedName

// GET https://pokeapi.co/api/v2/pokemon?limit=20&offset=0
data class PokemonListResponse(
    val count: Int,
    val next: String?,                         // puede ser null: por eso lleva "?"
    val results: List<PokemonItemDto>
)

data class PokemonItemDto(
    val name: String,
    val url: String
)

// GET https://pokeapi.co/api/v2/pokemon/{nombre} (solo los campos que usamos)
data class PokemonDetailDto(
    val id: Int,
    val name: String,
    val height: Int,                           // en decimetros
    val weight: Int,                           // en hectogramos
    val types: List<TipoSlotDto>,
    val stats: List<EstadisticaSlotDto>
)

data class TipoSlotDto(val type: NombreDto)

data class EstadisticaSlotDto(
    @SerializedName("base_stat") val baseStat: Int,
    val stat: NombreDto
)

data class NombreDto(val name: String)
