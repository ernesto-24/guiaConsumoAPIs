package com.upb.pokeapi.ui.favoritos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.upb.pokeapi.data.FavoritosRepository
import com.upb.pokeapi.data.local.PokemonDatabase
import com.upb.pokeapi.model.Favorito
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FavoritosUiState(
    val favoritos: List<Favorito> = emptyList(),
    val cargando: Boolean = true,
    val ordenadoPorNombre: Boolean = false          // Ejercicio 2
)

class FavoritosViewModel(application: Application) : AndroidViewModel(application) {

    private val favoritosRepositorio =
        FavoritosRepository(PokemonDatabase.obtener(application).favoritoDao())

    // Ejercicio 2: el orden elegido. Al cambiarlo, flatMapLatest deja la consulta
    // anterior y se suscribe a la nueva.
    private val _porNombre = MutableStateFlow(false)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<FavoritosUiState> = _porNombre
        .flatMapLatest { porNombre ->
            favoritosRepositorio.observarFavoritos(porNombre).map { lista ->
                FavoritosUiState(favoritos = lista, cargando = false, ordenadoPorNombre = porNombre)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FavoritosUiState()
        )

    fun alternarOrden() {
        _porNombre.update { !it }
    }

    fun quitar(favorito: Favorito) {
        viewModelScope.launch { favoritosRepositorio.quitar(favorito.pokemon.id) }
    }
}
