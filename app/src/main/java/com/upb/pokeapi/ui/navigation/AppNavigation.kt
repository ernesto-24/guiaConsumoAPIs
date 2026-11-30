package com.upb.pokeapi.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.upb.pokeapi.ui.detail.PokemonDetailScreen
import com.upb.pokeapi.ui.detail.PokemonDetailViewModel
import com.upb.pokeapi.ui.favoritos.FavoritosScreen
import com.upb.pokeapi.ui.list.PokemonListScreen

private const val RUTA_LISTA = "lista"
private const val RUTA_DETALLE = "detalle"
private const val RUTA_FAVORITOS = "favoritos"

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = RUTA_LISTA) {
        composable(RUTA_LISTA) {
            PokemonListScreen(
                onPokemonClick = { nombre -> navController.navigate("$RUTA_DETALLE/$nombre") },
                onVerFavoritos = { navController.navigate(RUTA_FAVORITOS) }
            )
        }
        composable(RUTA_FAVORITOS) {
            FavoritosScreen(
                onVolver = { navController.popBackStack() },
                onPokemonClick = { nombre -> navController.navigate("$RUTA_DETALLE/$nombre") }
            )
        }
        // El {nombre} de la ruta llega al SavedStateHandle del PokemonDetailViewModel.
        composable(
            route = "$RUTA_DETALLE/{${PokemonDetailViewModel.ARG_NOMBRE}}",
            arguments = listOf(navArgument(PokemonDetailViewModel.ARG_NOMBRE) { type = NavType.StringType })
        ) {
            PokemonDetailScreen(onVolver = { navController.popBackStack() })
        }
    }
}
