package com.senal.tv.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.senal.tv.data.remote.TokenManager
import com.senal.tv.domain.model.MediaType
import com.senal.tv.ui.favorites.FavoritesScreen
import com.senal.tv.ui.home.HomeScreen
import com.senal.tv.ui.live.LiveTvScreen
import com.senal.tv.ui.login.LoginScreen
import com.senal.tv.ui.movies.MovieDetailScreen
import com.senal.tv.ui.movies.MoviesScreen
import com.senal.tv.ui.player.PlayerScreen
import com.senal.tv.ui.search.SearchScreen
import com.senal.tv.ui.series.SeriesDetailScreen
import com.senal.tv.ui.series.SeriesScreen
import com.senal.tv.ui.settings.SettingsScreen

@Composable
fun SenalNavGraph(
    navController: NavHostController,
    tokenManager: TokenManager,
) {
    val startDestination = if (tokenManager.isLoggedIn()) Routes.HOME else Routes.LOGIN

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                onNavigateLive = { navController.navigate(Routes.LIVE) },
                onNavigateMovies = { navController.navigate(Routes.MOVIES) },
                onNavigateSeries = { navController.navigate(Routes.SERIES) },
                onNavigateFavorites = { navController.navigate(Routes.FAVORITES) },
                onNavigateSearch = { navController.navigate(Routes.SEARCH) },
                onNavigateSettings = { navController.navigate(Routes.SETTINGS) },
                onOpenMovie = { navController.navigate(Routes.movieDetail(it)) },
                onOpenSeries = { navController.navigate(Routes.seriesDetail(it)) },
                onPlay = { type, id, title ->
                    navController.navigate(Routes.player(type.apiValue, id, title))
                },
            )
        }

        composable(Routes.LIVE) {
            LiveTvScreen(
                onBack = { navController.popBackStack() },
                onPlayChannel = { id, title ->
                    navController.navigate(Routes.player(MediaType.LIVE.apiValue, id, title))
                },
            )
        }

        composable(Routes.MOVIES) {
            MoviesScreen(
                onBack = { navController.popBackStack() },
                onOpenMovie = { navController.navigate(Routes.movieDetail(it)) },
            )
        }

        composable(
            route = Routes.MOVIE_DETAIL,
            arguments = listOf(navArgument("movieId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val movieId = backStackEntry.arguments?.getString("movieId").orEmpty()
            MovieDetailScreen(
                movieId = movieId,
                onBack = { navController.popBackStack() },
                onPlay = { id, title -> navController.navigate(Routes.player(MediaType.MOVIE.apiValue, id, title)) },
            )
        }

        composable(Routes.SERIES) {
            SeriesScreen(
                onBack = { navController.popBackStack() },
                onOpenSeries = { navController.navigate(Routes.seriesDetail(it)) },
            )
        }

        composable(
            route = Routes.SERIES_DETAIL,
            arguments = listOf(navArgument("seriesId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val seriesId = backStackEntry.arguments?.getString("seriesId").orEmpty()
            SeriesDetailScreen(
                seriesId = seriesId,
                onBack = { navController.popBackStack() },
                onPlayEpisode = { id, title ->
                    navController.navigate(Routes.player(MediaType.EPISODE.apiValue, id, title))
                },
            )
        }

        composable(Routes.SEARCH) {
            SearchScreen(
                onBack = { navController.popBackStack() },
                onOpenMovie = { navController.navigate(Routes.movieDetail(it)) },
                onOpenSeries = { navController.navigate(Routes.seriesDetail(it)) },
                onPlayChannel = { id, title ->
                    navController.navigate(Routes.player(MediaType.LIVE.apiValue, id, title))
                },
            )
        }

        composable(Routes.FAVORITES) {
            FavoritesScreen(
                onBack = { navController.popBackStack() },
                onOpenMovie = { navController.navigate(Routes.movieDetail(it)) },
                onOpenSeries = { navController.navigate(Routes.seriesDetail(it)) },
                onPlayChannel = { id, title ->
                    navController.navigate(Routes.player(MediaType.LIVE.apiValue, id, title))
                },
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }

        composable(
            route = Routes.PLAYER,
            arguments = listOf(
                navArgument("mediaType") { type = NavType.StringType },
                navArgument("mediaId") { type = NavType.StringType },
                navArgument("title") {
                    type = NavType.StringType
                    defaultValue = ""
                },
            ),
        ) { backStackEntry ->
            val mediaType = MediaType.fromApiValue(backStackEntry.arguments?.getString("mediaType").orEmpty())
            val mediaId = backStackEntry.arguments?.getString("mediaId").orEmpty()
            val title = backStackEntry.arguments?.getString("title").orEmpty()
            PlayerScreen(
                mediaType = mediaType,
                mediaId = mediaId,
                title = title,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
