package com.upb.pokeapi.ui.nota

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.upb.pokeapi.data.FavoritosRepository
import com.upb.pokeapi.data.local.PokemonDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Ejercicio 4: pantalla para editar la nota de un favorito.
data class NotaUiState(
    val nombre: String = "",
    val texto: String = "",
    val cargando: Boolean = true,
    val guardado: Boolean = false      // true -> la pantalla vuelve atras
)

class NotaViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val favoritosRepositorio =
        FavoritosRepository(PokemonDatabase.obtener(application).favoritoDao())

    private val id: Int = checkNotNull(savedStateHandle.get<Int>(ARG_ID))

    private val _uiState = MutableStateFlow(NotaUiState())
    val uiState: StateFlow<NotaUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val favorito = favoritosRepositorio.obtener(id)
            _uiState.update {
                it.copy(
                    nombre = favorito?.pokemon?.nombre.orEmpty(),
                    texto = favorito?.nota.orEmpty(),
                    cargando = false
                )
            }
        }
    }

    fun cambiarTexto(texto: String) {
        _uiState.update { it.copy(texto = texto) }
    }

    fun guardar() {
        viewModelScope.launch {
            favoritosRepositorio.guardarNota(id, _uiState.value.texto)
            _uiState.update { it.copy(guardado = true) }
        }
    }

    companion object { const val ARG_ID = "id" }
}
