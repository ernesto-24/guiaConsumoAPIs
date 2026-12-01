package com.upb.pokeapi.ui.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.upb.pokeapi.model.PokemonResumen
import com.upb.pokeapi.ui.components.MensajeDeError
import com.upb.pokeapi.ui.components.PokemonCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonListScreen(
    onPokemonClick: (String) -> Unit,
    onVerFavoritos: () -> Unit,
    viewModel: PokemonListViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Pokédex") },
                actions = {
                    // Ejercicio 3: descarga la primera pagina y reemplaza la cache.
                    IconButton(onClick = viewModel::actualizar) {
                        Icon(Icons.Default.Refresh, contentDescription = "Actualizar")
                    }
                    // Ejercicio 1: contador de favoritos sobre el corazon.
                    IconButton(onClick = onVerFavoritos) {
                        BadgedBox(
                            badge = {
                                if (uiState.favoritosIds.isNotEmpty()) {
                                    Badge { Text("${uiState.favoritosIds.size}") }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Favorite, contentDescription = "Ver favoritos")
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { relleno ->
        PokemonListContent(
            uiState = uiState,
            onPokemonClick = onPokemonClick,
            onCargarMas = viewModel::cargarMas,
            onFavoritoClick = viewModel::alternarFavorito,
            modifier = Modifier.padding(relleno)
        )
    }
}

@Composable
fun PokemonListContent(
    uiState: PokemonListUiState,
    onPokemonClick: (String) -> Unit,
    onCargarMas: () -> Unit,
    onFavoritoClick: (PokemonResumen) -> Unit,
    modifier: Modifier = Modifier
) {
    val error = uiState.error
    when {
        // Primera carga: todavia no hay nada que mostrar.
        uiState.pokemones.isEmpty() && uiState.cargando ->
            Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        // Fallo sin datos: error a pantalla completa.
        uiState.pokemones.isEmpty() && error != null ->
            Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                MensajeDeError(mensaje = error, onReintentar = onCargarMas)
            }
        else -> LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(uiState.pokemones, key = { it.id }) { pokemon ->
                PokemonCard(
                    pokemon = pokemon,
                    esFavorito = pokemon.id in uiState.favoritosIds,
                    onClick = { onPokemonClick(pokemon.nombre) },
                    onFavoritoClick = { onFavoritoClick(pokemon) }
                )
            }
            // Pie de la lista: ocupa las dos columnas.
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(Modifier.fillMaxWidth().padding(8.dp), contentAlignment = Alignment.Center) {
                    when {
                        uiState.cargando -> CircularProgressIndicator()
                        error != null -> MensajeDeError(mensaje = error, onReintentar = onCargarMas)
                        uiState.hayMas -> Button(onClick = onCargarMas) { Text("Cargar más") }
                    }
                }
            }
        }
    }
}
