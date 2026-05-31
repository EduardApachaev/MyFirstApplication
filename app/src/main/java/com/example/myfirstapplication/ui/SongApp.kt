package com.example.myfirstapplication.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myfirstapplication.R
import com.example.myfirstapplication.analytics.AppEventLogger
import com.example.myfirstapplication.data.AppPreferences
import com.example.myfirstapplication.di.AppComponent
import com.example.myfirstapplication.domain.model.Song
import com.example.myfirstapplication.presentation.SongDetailViewModel
import com.example.myfirstapplication.presentation.SongSearchViewModel

@Composable
fun SongApp(
    appComponent: AppComponent
) {
    val viewModel: SongSearchViewModel = viewModel(
        factory = remember(appComponent) {
            appComponent.viewModelFactory()
        }
    )
    val appPreferences: AppPreferences = remember(appComponent) {
        appComponent.appPreferences()
    }
    val eventLogger: AppEventLogger = remember(appComponent) {
        appComponent.eventLogger()
    }
    val detailComponentFactory = remember(appComponent) {
        appComponent.songDetailComponentFactory()
    }
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()
    val backStackEntry by navController.currentBackStackEntryAsState()
    var previousScreen by remember { mutableStateOf<String?>(null) }
    var showAppInfo by rememberSaveable { mutableStateOf(!appPreferences.isAppInfoAccepted()) }

    LaunchedEffect(backStackEntry) {
        val screenName = backStackEntry?.toScreenName() ?: return@LaunchedEffect
        if (screenName != previousScreen) {
            eventLogger.logScreenTransition(previousScreen, screenName)
            previousScreen = screenName
        }
    }

    LaunchedEffect(showAppInfo) {
        if (showAppInfo) {
            eventLogger.logAppInfoShown()
        }
    }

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
                    viewModel.selectSong(song)
                    navController.navigate(Routes.detail(song.id))
                },
                onSnackbarShown = viewModel::clearSnackbar
            )
        }
        composable(
            route = "${Routes.Detail}/{songId}",
            arguments = listOf(navArgument("songId") { type = NavType.LongType })
        ) { entry ->
            val songId = entry.arguments?.getLong(ARG_SONG_ID) ?: return@composable
            val detailComponent = remember(songId) {
                detailComponentFactory.create(songId)
            }
            val detailViewModel: SongDetailViewModel = viewModel(
                key = "songDetail:$songId",
                factory = remember(detailComponent) {
                    detailComponent.viewModelFactory()
                }
            )
            val detailUiState by detailViewModel.uiState.collectAsState()
            SongDetailScreen(
                song = detailUiState.song,
                isLoading = false,
                onBack = navController::popBackStack
            )
        }
    }

    if (showAppInfo) {
        AppInfoDialog(
            onAccept = {
                appPreferences.markAppInfoAccepted()
                eventLogger.logAppInfoAccepted()
                showAppInfo = false
            }
        )
    }
}

private object Routes {
    const val Search = "search"
    const val Detail = "detail"

    fun detail(songId: Long): String = "$Detail/$songId"
}

private const val ARG_SONG_ID = "songId"

private fun androidx.navigation.NavBackStackEntry.toScreenName(): String {
    return when (destination.route) {
        Routes.Search -> Routes.Search
        "${Routes.Detail}/{$ARG_SONG_ID}" -> "${Routes.Detail}:${arguments?.getLong(ARG_SONG_ID)}"
        else -> destination.route.orEmpty()
    }
}

@Composable
private fun AppInfoDialog(onAccept: () -> Unit) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text(text = TextResource(R.string.app_info_title)) },
        text = { Text(text = TextResource(R.string.app_info_message)) },
        confirmButton = {

            TextButton(onClick = onAccept) {
                Text(text = TextResource(R.string.app_info_accept_button))
            }
        }
    )
}

@Composable
private fun TextResource(id: Int): String {
    return androidx.compose.ui.res.stringResource(id)
}
