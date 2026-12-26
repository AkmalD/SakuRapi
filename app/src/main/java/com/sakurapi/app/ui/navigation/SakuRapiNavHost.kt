package com.sakurapi.app.ui.navigation

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sakurapi.app.ui.components.BottomNavTab
import com.sakurapi.app.ui.screens.beranda.BerandaRoute
import com.sakurapi.app.ui.screens.laporan.LaporanRoute
import com.sakurapi.app.ui.screens.transaksi.CatatTransaksiRoute
import com.sakurapi.app.ui.theme.SakuRapiMotion

private val SurfaceEnterEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
private val SurfaceExitEasing = CubicBezierEasing(0.3f, 0f, 1f, 1f)

@Composable
fun SakuRapiNavHost(
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val navigateToTab: (BottomNavTab) -> Unit = { tab ->
        val targetRoute = when (tab) {
            BottomNavTab.BERANDA -> Screen.Beranda.route
            BottomNavTab.LAPORAN -> Screen.Laporan.route
        }
        navController.navigate(targetRoute) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Beranda.route,
        modifier = modifier,
        enterTransition = {
            fadeIn(
                animationSpec = tween(
                    durationMillis = SakuRapiMotion.SurfaceEnterDurationMs,
                    easing = SurfaceEnterEasing,
                )
            )
        },
        exitTransition = {
            fadeOut(
                animationSpec = tween(
                    durationMillis = SakuRapiMotion.SurfaceExitDurationMs,
                    easing = SurfaceExitEasing,
                )
            )
        },
    ) {
        composable(route = Screen.Beranda.route) {
            BerandaRoute(
                isDarkMode = isDarkMode,
                onToggleTheme = onToggleTheme,
                onNavigateToTab = navigateToTab,
                onNavigateToCatat = { txId ->
                    navController.navigate(Screen.CatatTransaksi.createRoute(txId))
                },
                onNavigateToLaporan = {
                    navigateToTab(BottomNavTab.LAPORAN)
                },
            )
        }

        composable(
            route = Screen.CatatTransaksi.route,
            arguments = listOf(
                navArgument(Screen.CatatTransaksi.ARG_TX_ID) {
                    type = NavType.LongType
                    defaultValue = Screen.CatatTransaksi.NO_TX_ID
                }
            ),
        ) {
            CatatTransaksiRoute(
                isDarkMode = isDarkMode,
                onToggleTheme = onToggleTheme,
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable(route = Screen.Laporan.route) {
            LaporanRoute(
                isDarkMode = isDarkMode,
                onToggleTheme = onToggleTheme,
                onNavigateToTab = navigateToTab,
                onNavigateToCatat = { txId ->
                    navController.navigate(Screen.CatatTransaksi.createRoute(txId))
                },
            )
        }
    }
}
