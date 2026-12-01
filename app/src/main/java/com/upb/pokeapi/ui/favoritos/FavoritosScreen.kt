package com.upb.pokeapi.ui.favoritos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.upb.pokeapi.ui.components.PokemonCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritosScreen(
    onVolver: () -> Unit,
    onPokemonClick: (String) -> Unit,
    onEditarNota: (Int) -> Unit,                    // Ejercicio 4
    viewModel: FavoritosViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Favoritos") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    // Ejercicio 2: alterna entre ordenar por fecha y por nombre.
                    TextButton(onClick = viewModel::alternarOrden) {
                        Text(
                            text = if (uiState.ordenadoPorNombre) "Por fecha" else "Por nombre",
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { relleno ->
        val modifier = Modifier.fillMaxSize().padding(relleno)
        when {
            // Cargando: Room todavia no emitio la primera lista.
            uiState.cargando ->
                Box(modifier, contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            // Vacio: no hay ningun favorito guardado.
            uiState.favoritos.isEmpty() ->
                Box(modifier, contentAlignment = Alignment.Center) {
                    Text("Aún no tienes favoritos")
                }
            // Con datos: misma cuadricula que la lista.
            else -> LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = modifier,
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.favoritos, key = { it.pokemon.id }) { favorito ->
                    Column {
                        PokemonCard(
                            pokemon = favorito.pokemon,
                            esFavorito = true,
                            onClick = { onPokemonClick(favorito.pokemon.nombre) },
                            onFavoritoClick = { viewModel.quitar(favorito) }
                        )
                        // Ejercicio 4: la nota (si hay) y el boton para editarla.
                        favorito.nota?.let { nota ->
                            Text(
                                text = nota,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        TextButton(onClick = { onEditarNota(favorito.pokemon.id) }) {
                            Text(if (favorito.nota == null) "Agregar nota" else "Editar nota")
                        }
                    }
                }
            }
        }
    }
}
