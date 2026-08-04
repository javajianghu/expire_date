package com.mavis.expired.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.mavis.expired.ui.add.AddScreen
import com.mavis.expired.ui.detail.DetailScreen
import com.mavis.expired.ui.history.HistoryScreen
import com.mavis.expired.ui.home.HomeScreen
import com.mavis.expired.ui.permission.PermissionOnboardScreen

object Routes {
    const val HOME = "home"
    const val ADD = "add"
    const val DETAIL = "detail/{id}"
    const val HISTORY = "history"
    const val PERMISSION = "permission"

    fun detail(id: Long) = "detail/$id"
}

@Composable
fun ExpiredNavGraph(navController: NavHostController) {
    // 永远从首页进；首次启动的权限引导由 HomeScreen 用 LaunchedEffect 触发
    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.PERMISSION) {
            PermissionOnboardScreen(
                onDone = { navController.popBackStack() },
                onSkip = { navController.popBackStack() }
            )
        }
        composable(Routes.HOME) {
            HomeScreen(
                onAdd = { navController.navigate(Routes.ADD) },
                onItemClick = { id -> navController.navigate(Routes.detail(id)) },
                onOpenHistory = { navController.navigate(Routes.HISTORY) },
                onOpenPermission = { navController.navigate(Routes.PERMISSION) }
            )
        }
        composable(Routes.ADD) {
            AddScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: return@composable
            DetailScreen(
                itemId = id,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.HISTORY) {
            HistoryScreen(onBack = { navController.popBackStack() })
        }
    }
}
