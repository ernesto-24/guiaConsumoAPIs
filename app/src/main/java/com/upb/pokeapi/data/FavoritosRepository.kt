package com.upb.pokeapi.data

import com.upb.pokeapi.data.local.FavoritoDao
import com.upb.pokeapi.model.Favorito
import com.upb.pokeapi.model.PokemonResumen
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoritosRepository(private val dao: FavoritoDao) {

    // Ejercicio 2: elige la consulta segun el orden pedido (fecha o nombre).
    fun observarFavoritos(porNombre: Boolean = false): Flow<List<Favorito>> {
        val consulta = if (porNombre) dao.observarFavoritosPorNombre() else dao.observarFavoritos()
        return consulta.map { entidades -> entidades.map { it.aFavorito() } }
    }

    fun observarIds(): Flow<Set<Int>> =
        dao.observarIdsFavoritos().map { ids -> ids.toSet() }

    suspend fun agregar(pokemon: PokemonResumen) = dao.insertar(pokemon.aEntidad())

    suspend fun quitar(id: Int) = dao.eliminarPorId(id)

    // Ejercicio 4
    suspend fun obtener(id: Int): Favorito? = dao.obtenerPorId(id)?.aFavorito()

    // Una nota vacia se guarda como null (= sin nota).
    suspend fun guardarNota(id: Int, nota: String) =
        dao.actualizarNota(id, nota.trim().ifBlank { null })
}
