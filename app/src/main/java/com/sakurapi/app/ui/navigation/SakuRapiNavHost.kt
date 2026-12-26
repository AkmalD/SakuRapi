package com.sakurapi.app.ui.navigation

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sakurapi.app.R
import com.sakurapi.app.ui.components.BottomNavTab
import com.sakurapi.app.ui.components.ContextualTopBar
import com.sakurapi.app.ui.components.EmptyStateCard
import com.sakurapi.app.ui.components.SakuRapiBottomBar
import com.sakurapi.app.ui.components.SakuRapiTopBar
import com.sakurapi.app.ui.theme.SakuRapiMotion
import com.sakurapi.app.ui.theme.SakuRapiThemeTokens
import com.sakurapi.app.util.DateFormatter
import java.time.YearMonth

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
            Scaffold(
                containerColor = MaterialTheme.colorScheme.surface,
                topBar = {
                    SakuRapiTopBar(
                        title = "SakuRapi",
                        subtitle = DateFormatter.formatFullMonthYear(YearMonth.now()),
                        iconRes = R.drawable.ic_savings,
                        isDarkMode = isDarkMode,
                        onToggleTheme = onToggleTheme,
                    )
                },
                bottomBar = {
                    SakuRapiBottomBar(
                        currentTab = BottomNavTab.BERANDA,
                        onSelectTab = navigateToTab,
                        onCatatClick = {
                            navController.navigate(Screen.CatatTransaksi.createRoute())
                        },
                    )
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(SakuRapiThemeTokens.spacing.pageMargin),
                    contentAlignment = Alignment.Center,
                ) {
                    EmptyStateCard(
                        title = "Beranda SakuRapi",
                        subtitle = "Design system & navigasi siap. Konten Beranda akan dihubungkan pada Fase 5.",
                        iconRes = R.drawable.ic_savings,
                    )
                }
            }
        }

        composable(
            route = Screen.CatatTransaksi.route,
            arguments = listOf(
                navArgument(Screen.CatatTransaksi.ARG_TX_ID) {
                    type = NavType.LongType
                    defaultValue = Screen.CatatTransaksi.NO_TX_ID
                }
            ),
        ) { backStackEntry ->
            val txId = backStackEntry.arguments?.getLong(Screen.CatatTransaksi.ARG_TX_ID)
                ?.takeIf { it > 0L }

            Scaffold(
                containerColor = MaterialTheme.colorScheme.surface,
                topBar = {
                    ContextualTopBar(
                        title = if (txId != null) "Edit Transaksi" else "Catat Transaksi",
                        isDarkMode = isDarkMode,
                        onBackClick = { navController.popBackStack() },
                        onToggleTheme = onToggleTheme,
                    )
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(SakuRapiThemeTokens.spacing.pageMargin),
                    contentAlignment = Alignment.Center,
                ) {
                    EmptyStateCard(
                        title = if (txId != null) "Edit Transaksi #$txId" else "Catat Transaksi",
                        subtitle = "Form pencatatan transaksi akan dibangun pada Fase 6.",
                        iconRes = R.drawable.ic_add,
                    )
                }
            }
        }

        composable(route = Screen.Laporan.route) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.surface,
                topBar = {
                    SakuRapiTopBar(
                        title = "Laporan",
                        subtitle = "Bulanan • ${DateFormatter.formatShortMonthYear(YearMonth.now())}",
                        iconRes = R.drawable.ic_bar_chart,
                        isDarkMode = isDarkMode,
                        onToggleTheme = onToggleTheme,
                    )
                },
                bottomBar = {
                    SakuRapiBottomBar(
                        currentTab = BottomNavTab.LAPORAN,
                        onSelectTab = navigateToTab,
                        onCatatClick = {
                            navController.navigate(Screen.CatatTransaksi.createRoute())
                        },
                    )
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(SakuRapiThemeTokens.spacing.pageMargin),
                    contentAlignment = Alignment.Center,
                ) {
                    EmptyStateCard(
                        title = "Laporan & Ekspor",
                        subtitle = "Filter periode, tabel laporan, dan ekspor PDF/XLSX akan dibangun pada Fase 7 & 8.",
                        iconRes = R.drawable.ic_bar_chart,
                    )
                }
            }
        }
    }
}
