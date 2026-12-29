package com.example.contactapp.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.contactapp.viewmodel.ContactViewModel

object Routes {
    const val MAIN = "main"
    const val ADD = "add"
    const val DETAIL = "detail/{id}"
    const val EDIT = "edit/{id}"

    fun detail(id: Int) = "detail/$id"
    fun edit(id: Int) = "edit/$id"
}

@Composable
fun AppNavigation(
    viewModel: ContactViewModel,
    darkTheme: Boolean,
    onToggleDarkTheme: () -> Unit
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.MAIN
    ) {
        composable(Routes.MAIN) {
            MainScreen(
                viewModel = viewModel,
                darkTheme = darkTheme,
                onToggleDarkTheme = onToggleDarkTheme,
                onContactClick = { id ->
                    navController.navigate(Routes.detail(id)) {
                        launchSingleTop = true
                    }
                },
                onAddClick = {
                    navController.navigate(Routes.ADD) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Routes.ADD) {
            AddContactScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val contactId = backStackEntry.arguments?.getInt("id") ?: return@composable
            DetailScreen(
                contactId = contactId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onEditClick = { id ->
                    navController.navigate(Routes.edit(id)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = Routes.EDIT,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val contactId = backStackEntry.arguments?.getInt("id") ?: return@composable
            EditContactScreen(
                contactId = contactId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
