package com.upb.pokeapi.ui.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.upb.pokeapi.data.FavoritosRepository
import com.upb.pokeapi.data.PokemonRepository
import com.upb.pokeapi.data.local.PokemonDatabase
import com.upb.pokeapi.model.PokemonDetalle
import com.upb.pokeapi.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PokemonDetailUiState(
    val detalle: PokemonDetalle? = null,
    val cargando: Boolean = true,
    val error: String? = null,
    val esFavorito: Boolean = false                    // <- NUEVO
)

class PokemonDetailViewModel(
    application: Application,                          // <- primero Application...
    savedStateHandle: SavedStateHandle                 // <- ...despues SavedStateHandle
) : AndroidViewModel(application) {

    private val baseDeDatos = PokemonDatabase.obtener(application)
    private val repositorio = PokemonRepository(baseDeDatos.pokemonCacheDao(), baseDeDatos.pokemonDetalleDao())
    private val favoritosRepositorio = FavoritosRepository(baseDeDatos.favoritoDao())

    private val nombre: String = checkNotNull(savedStateHandle.get<String>(ARG_NOMBRE))

    private val _estadoApi = MutableStateFlow(PokemonDetailUiState())

    val uiState: StateFlow<PokemonDetailUiState> = combine(
        _estadoApi,
        favoritosRepositorio.observarIds()
    ) { estadoApi, ids ->
        val id = estadoApi.detalle?.id
        estadoApi.copy(esFavorito = id != null && id in ids)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PokemonDetailUiState()
    )

    init { cargar() }

    fun cargar() {
        _estadoApi.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            when (val resultado = repositorio.obtenerPokemon(nombre)) {
                is Resultado.Exito -> _estadoApi.update { it.copy(detalle = resultado.datos, cargando = false) }
                is Resultado.Error -> _estadoApi.update { it.copy(cargando = false, error = resultado.mensaje) }
            }
        }
    }

    fun alternarFavorito() {
        val estado = uiState.value
        val detalle = estado.detalle ?: return
        viewModelScope.launch {
            if (estado.esFavorito) favoritosRepositorio.quitar(detalle.id)
            else favoritosRepositorio.agregar(detalle.aResumen())
        }
    }

    companion object { const val ARG_NOMBRE = "nombre" }
}
