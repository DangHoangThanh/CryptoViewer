package com.hoangthanh.cryptoviewer.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hoangthanh.cryptoviewer.ui.screens.CoinDetailScreen
import com.hoangthanh.cryptoviewer.ui.screens.CoinListScreen

object Routes {
    const val COIN_LIST   = "coin_list"
    const val COIN_DETAIL = "coin_detail/{coinId}"
    fun coinDetail(coinId: String) = "coin_detail/$coinId"
}

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.COIN_LIST
    ) {
        composable(
            route = Routes.COIN_LIST,
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    tween(300)
                )
            },
            popEnterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    tween(300)
                )
            }
        ) {
            CoinListScreen(
                onCoinClick = { coinId ->
                    navController.navigate(Routes.coinDetail(coinId))
                }
            )
        }

        composable(
            route = Routes.COIN_DETAIL,
            arguments = listOf(navArgument("coinId") { type = NavType.StringType }),
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    tween(300)
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    tween(300)
                )
            }
        ) {
            CoinDetailScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
