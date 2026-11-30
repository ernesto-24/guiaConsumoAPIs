package com.upb.pokeapi.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upb.pokeapi.data.PokemonRepository
import com.upb.pokeapi.model.PokemonResumen
import com.upb.pokeapi.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PokemonListUiState(
    val pokemones: List<PokemonResumen> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null,
    val hayMas: Boolean = true
)

class PokemonListViewModel : ViewModel() {

    private val repositorio = PokemonRepository()

    private val _uiState = MutableStateFlow(PokemonListUiState())
    val uiState: StateFlow<PokemonListUiState> = _uiState.asStateFlow()

    init { cargarMas() }

    // Pide la pagina siguiente: el offset es la cantidad que ya tenemos. Tambien sirve como Reintentar.
    fun cargarMas() {
        val estadoActual = _uiState.value
        if (estadoActual.cargando || !estadoActual.hayMas) return

        _uiState.update { it.copy(cargando = true, error = null) }

        viewModelScope.launch {
            val resultado = repositorio.obtenerPokemones(
                limite = TAMANO_PAGINA,
                desplazamiento = estadoActual.pokemones.size
            )
            when (resultado) {
                is Resultado.Exito -> _uiState.update {
                    it.copy(
                        pokemones = it.pokemones + resultado.datos,
                        cargando = false,
                        hayMas = resultado.datos.size == TAMANO_PAGINA
                    )
                }
                is Resultado.Error -> _uiState.update {
                    it.copy(cargando = false, error = resultado.mensaje)
                }
            }
        }
    }

    private companion object { const val TAMANO_PAGINA = 20 }
}
