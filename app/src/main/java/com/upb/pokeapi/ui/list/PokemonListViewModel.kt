package com.upb.pokeapi.ui.list

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.upb.pokeapi.data.FavoritosRepository
import com.upb.pokeapi.data.PokemonRepository
import com.upb.pokeapi.data.local.PokemonDatabase
import com.upb.pokeapi.model.PokemonResumen
import com.upb.pokeapi.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PokemonListUiState(
    val pokemones: List<PokemonResumen> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null,
    val hayMas: Boolean = true,
    val favoritosIds: Set<Int> = emptySet()
)

// Lo unico que el ViewModel maneja por su cuenta: el estado de la conexion con la API.
private data class EstadoRed(
    val cargando: Boolean = true,
    val error: String? = null,
    val hayMas: Boolean = true
)

class PokemonListViewModel(application: Application) : AndroidViewModel(application) {

    private val baseDeDatos = PokemonDatabase.obtener(application)
    private val repositorio = PokemonRepository(baseDeDatos.pokemonCacheDao(), baseDeDatos.pokemonDetalleDao())
    private val favoritosRepositorio = FavoritosRepository(baseDeDatos.favoritoDao())

    private val _estadoRed = MutableStateFlow(EstadoRed())

    val uiState: StateFlow<PokemonListUiState> = combine(
        repositorio.observarPokemones(),          // 1. la lista guardada en Room
        _estadoRed,                               // 2. cargando / error / hay mas
        favoritosRepositorio.observarIds()        // 3. los favoritos
    ) { pokemones, red, favoritosIds ->
        PokemonListUiState(
            pokemones = pokemones,
            cargando = red.cargando,
            error = red.error,
            hayMas = red.hayMas,
            favoritosIds = favoritosIds
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PokemonListUiState(cargando = true)
    )

    init {
        viewModelScope.launch {
            if (repositorio.hayPokemonesGuardados()) {
                // Ya hay datos: se muestran al instante y NO se llama a la API.
                _estadoRed.update { it.copy(cargando = false) }
            } else {
                // Primera vez (cache vacia): hay que descargar la primera pagina.
                pedirSiguientePagina()
            }
        }
    }

    fun cargarMas() {
        val red = _estadoRed.value
        if (red.cargando || !red.hayMas) return

        _estadoRed.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch { pedirSiguientePagina() }
    }

    // Ejercicio 3: vuelve a descargar la primera pagina y reemplaza lo guardado.
    // Si falla la red, la cache NO se toca y solo se muestra el error.
    fun actualizar() {
        if (_estadoRed.value.cargando) return

        _estadoRed.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            when (val resultado = repositorio.actualizarCache(TAMANO_PAGINA)) {
                is Resultado.Exito -> _estadoRed.update {
                    it.copy(cargando = false, error = null, hayMas = resultado.datos == TAMANO_PAGINA)
                }
                is Resultado.Error -> _estadoRed.update {
                    it.copy(cargando = false, error = resultado.mensaje)
                }
            }
        }
    }

    private suspend fun pedirSiguientePagina() {
        // El resultado NO trae la lista: el repositorio la guarda en Room y Room la emite sola.
        when (val resultado = repositorio.cargarSiguientePagina(TAMANO_PAGINA)) {
            is Resultado.Exito -> _estadoRed.update {
                it.copy(cargando = false, error = null, hayMas = resultado.datos == TAMANO_PAGINA)
            }
            is Resultado.Error -> _estadoRed.update {
                it.copy(cargando = false, error = resultado.mensaje)
            }
        }
    }

    // Si ya era favorito lo quita; si no, lo guarda. Room avisa y el corazon cambia solo.
    fun alternarFavorito(pokemon: PokemonResumen) {
        val esFavorito = pokemon.id in uiState.value.favoritosIds
        viewModelScope.launch {
            if (esFavorito) favoritosRepositorio.quitar(pokemon.id)
            else favoritosRepositorio.agregar(pokemon)
        }
    }

    private companion object { const val TAMANO_PAGINA = 20 }
}
