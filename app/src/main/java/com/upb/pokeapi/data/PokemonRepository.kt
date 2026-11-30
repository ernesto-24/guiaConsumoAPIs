package com.upb.pokeapi.data

import com.upb.pokeapi.data.remote.PokeApiService
import com.upb.pokeapi.data.remote.RetrofitClient
import com.upb.pokeapi.model.PokemonDetalle
import com.upb.pokeapi.model.PokemonResumen
import com.upb.pokeapi.util.Resultado
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

class PokemonRepository(private val api: PokeApiService = RetrofitClient.api) {

    suspend fun obtenerPokemones(limite: Int, desplazamiento: Int): Resultado<List<PokemonResumen>> =
        llamarApi { api.obtenerPokemones(limite, desplazamiento).results.map { it.aResumen() } }

    suspend fun obtenerPokemon(nombre: String): Resultado<PokemonDetalle> =
        llamarApi { api.obtenerPokemon(nombre).aDetalle() }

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
