package com.example.myfirstapplication.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myfirstapplication.presentation.SongSearchViewModel

@Composable
fun SongApp(
    viewModel: SongSearchViewModel = viewModel(factory = SongSearchViewModel.Factory)
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Routes.Search
    ) {
        composable(Routes.Search) {
            SongSearchScreen(
                uiState = uiState,
                onQueryChange = viewModel::onQueryChange,
                onSearch = viewModel::search,
                onSongClick = { song ->
                    navController.navigate("${Routes.Detail}/${song.id}")
                },
                onSnackbarShown = viewModel::clearSnackbar
            )
        }
        composable(
            route = "${Routes.Detail}/{songId}",
            arguments = listOf(navArgument("songId") { type = NavType.LongType })
        ) { entry ->
            val songId = entry.arguments?.getLong("songId")
            SongDetailScreen(
                song = uiState.songs.firstOrNull { it.id == songId },
                isLoading = uiState.isLoading,
                onBack = navController::popBackStack
            )
        }
    }
}

private object Routes {
    const val Search = "search"
    const val Detail = "detail"
}
