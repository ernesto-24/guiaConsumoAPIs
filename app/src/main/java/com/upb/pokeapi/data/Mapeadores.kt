package com.upb.pokeapi.data

import com.upb.pokeapi.data.local.FavoritoEntity
import com.upb.pokeapi.data.local.PokemonCacheEntity
import com.upb.pokeapi.data.local.PokemonDetalleEntity
import com.upb.pokeapi.data.remote.PokemonDetailDto
import com.upb.pokeapi.data.remote.PokemonItemDto
import com.upb.pokeapi.model.Estadistica
import com.upb.pokeapi.model.Favorito
import com.upb.pokeapi.model.PokemonDetalle
import com.upb.pokeapi.model.PokemonResumen

// Las imagenes oficiales estan en GitHub y se arman con el id del pokemon.
private fun urlImagen(id: Int): String =
    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png"

fun PokemonItemDto.aResumen(): PokemonResumen {
    val id = url.trimEnd('/').substringAfterLast('/').toInt()       // ".../pokemon/25/" -> 25
    return PokemonResumen(id = id, nombre = name, imagenUrl = urlImagen(id))
}

fun PokemonDetailDto.aDetalle(): PokemonDetalle =
    PokemonDetalle(
        id = id,
        nombre = name,
        imagenUrl = urlImagen(id),
        alturaMetros = height / 10.0,
        pesoKg = weight / 10.0,
        tipos = types.map { it.type.name },
        estadisticas = stats.map { Estadistica(nombre = it.stat.name, valor = it.baseStat) }
    )

fun FavoritoEntity.aResumen(): PokemonResumen =
    PokemonResumen(id = id, nombre = nombre, imagenUrl = imagenUrl)

fun PokemonResumen.aEntidad(): FavoritoEntity =
    FavoritoEntity(id = id, nombre = nombre, imagenUrl = imagenUrl)

fun PokemonCacheEntity.aResumen(): PokemonResumen =
    PokemonResumen(id = id, nombre = nombre, imagenUrl = imagenUrl)

fun PokemonResumen.aEntidadCache(): PokemonCacheEntity =
    PokemonCacheEntity(id = id, nombre = nombre, imagenUrl = imagenUrl)

// Ejercicio 4: favorito con su nota.
fun FavoritoEntity.aFavorito(): Favorito =
    Favorito(pokemon = aResumen(), nota = nota)

// Ejercicio 5: detalle <-> entidad. Las listas viajan como texto.
fun PokemonDetalle.aEntidad(): PokemonDetalleEntity =
    PokemonDetalleEntity(
        id = id,
        nombre = nombre,
        imagenUrl = imagenUrl,
        alturaMetros = alturaMetros,
        pesoKg = pesoKg,
        tipos = tipos.joinToString(","),
        estadisticas = estadisticas.joinToString(";") { "${it.nombre}=${it.valor}" }
    )

fun PokemonDetalleEntity.aDetalle(): PokemonDetalle =
    PokemonDetalle(
        id = id,
        nombre = nombre,
        imagenUrl = imagenUrl,
        alturaMetros = alturaMetros,
        pesoKg = pesoKg,
        tipos = tipos.split(",").filter { it.isNotBlank() },
        estadisticas = estadisticas.split(";").filter { it.isNotBlank() }.map { par ->
            val (nombre, valor) = par.split("=")
            Estadistica(nombre = nombre, valor = valor.toInt())
        }
    )
