package com.upb.pokeapi.data

import com.upb.pokeapi.data.local.PokemonCacheDao
import com.upb.pokeapi.data.local.PokemonDetalleDao
import com.upb.pokeapi.data.remote.PokeApiService
import com.upb.pokeapi.data.remote.RetrofitClient
import com.upb.pokeapi.model.PokemonDetalle
import com.upb.pokeapi.model.PokemonResumen
import com.upb.pokeapi.util.Resultado
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import java.io.IOException

class PokemonRepository(
    private val cacheDao: PokemonCacheDao,
    private val detalleDao: PokemonDetalleDao,
    private val api: PokeApiService = RetrofitClient.api
) {

    // La lista que ve el usuario: lo que haya guardado en Room, con o sin internet.
    fun observarPokemones(): Flow<List<PokemonResumen>> =
        cacheDao.observarTodos().map { entidades -> entidades.map { it.aResumen() } }

    suspend fun hayPokemonesGuardados(): Boolean = cacheDao.contar() > 0

    // Pide la pagina que sigue a la API y la GUARDA en Room. No devuelve la lista:
    // Room la emite sola. Devuelve cuantos pokemones llegaron.
    suspend fun cargarSiguientePagina(limite: Int): Resultado<Int> = llamarApi {
        val desplazamiento = cacheDao.contar()    // lo ya guardado = punto de partida
        val nuevos = api.obtenerPokemones(limite, desplazamiento).results.map { it.aResumen() }
        cacheDao.insertarTodos(nuevos.map { it.aEntidadCache() })
        nuevos.size
    }

    // Ejercicio 3: primero la red; solo si llego bien se borra y se reemplaza la cache.
    // Si la llamada falla, se lanza la excepcion ANTES de tocar Room: lo guardado no se pierde.
    suspend fun actualizarCache(limite: Int): Resultado<Int> = llamarApi {
        val nuevos = api.obtenerPokemones(limite, 0).results.map { it.aResumen() }
        cacheDao.reemplazarTodos(nuevos.map { it.aEntidadCache() })
        nuevos.size
    }

    // Ejercicio 5: si el detalle ya esta guardado se devuelve sin llamar a la API;
    // si no, se descarga y se guarda para la proxima vez (con o sin internet).
    suspend fun obtenerPokemon(nombre: String): Resultado<PokemonDetalle> {
        detalleDao.obtenerPorNombre(nombre)?.let { return Resultado.Exito(it.aDetalle()) }
        return llamarApi {
            val detalle = api.obtenerPokemon(nombre).aDetalle()
            detalleDao.insertar(detalle.aEntidad())
            detalle
        }
    }

    // Ejecuta la llamada y traduce las excepciones a un Resultado que la pantalla entiende.
    private suspend fun <T> llamarApi(bloque: suspend () -> T): Resultado<T> =
        try {
            Resultado.Exito(bloque())
        } catch (e: CancellationException) {
            throw e // cancelar la corrutina no es un error
        } catch (e: HttpException) {
            Resultado.Error("El servidor respondió con un error (código ${e.code()}).")
        } catch (e: IOException) {
            Resultado.Error("No hay conexión a internet. Revisa tu red e inténtalo de nuevo.")
        } catch (e: Exception) {
            Resultado.Error("Ocurrió un error inesperado.")
        }
}
