package com.example.smartcalculator.ui

import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

object Routes {
    const val CALCULATOR = "calculator"
    const val HISTORY = "history"
    const val OPERATIONS = "operations"
    const val DETAIL = "detail/{id}"
    fun detail(id: Long) = "detail/$id"
}

/**
 * Navigation Compose: Calculator → History → Detail, và Calculator → Detail trực tiếp.
 * ViewModel được tạo ở MainActivity (cấp Activity) và truyền xuống mọi màn hình.
 */
@Composable
fun AppNavigation(vm: CalculatorViewModel) {
    val nav = rememberNavController()

    // Hiệu ứng chuyển màn hình: trượt + mờ dần (300ms)
    val spec = tween<androidx.compose.ui.unit.IntOffset>(320, easing = FastOutSlowInEasing)
    NavHost(
        navController = nav,
        startDestination = Routes.CALCULATOR,
        enterTransition = { slideIntoContainer(SlideDirection.Start, spec) + fadeIn(tween(320)) },
        exitTransition = { slideOutOfContainer(SlideDirection.Start, spec, targetOffset = { it / 4 }) + fadeOut(tween(220)) },
        popEnterTransition = { slideIntoContainer(SlideDirection.End, spec, initialOffset = { it / 4 }) + fadeIn(tween(320)) },
        popExitTransition = { slideOutOfContainer(SlideDirection.End, spec) + fadeOut(tween(220)) },
    ) {

        composable(Routes.CALCULATOR) {
            CalculatorScreen(
                vm = vm,
                onOpenHistory = { nav.go(Routes.HISTORY) },
                onOpenOperations = { nav.go(Routes.OPERATIONS) },
                onOpenDetail = { id -> nav.go(Routes.detail(id)) },
            )
        }

        composable(Routes.HISTORY) {
            HistoryScreen(
                vm = vm,
                onBack = { nav.back() },
                onOpenDetail = { id -> nav.go(Routes.detail(id)) },
            )
        }

        composable(Routes.OPERATIONS) {
            OperationsScreen(onBack = { nav.back() })
        }

        // Truyền ID thật của phép tính được chọn qua route "detail/{id}"
        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.LongType }),
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: -1L
            DetailScreen(
                vm = vm,
                id = id,
                onBack = { nav.back() },
                onDeleted = { nav.back() },
                onReuse = { item ->
                    vm.requestReuse(item)
                    // quay thẳng về Calculator (bỏ qua History nếu có)
                    nav.popBackStack(Routes.CALCULATOR, inclusive = false)
                },
            )
        }
    }
}

/** Chỉ điều hướng khi màn hình hiện tại đang hoạt động -> tránh bấm 2 lần mở 2 màn hình. */
private fun NavHostController.go(route: String) {
    if (currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) navigate(route)
}

/** Quay lại an toàn (bỏ qua khi đang chạy hiệu ứng chuyển màn hình). */
private fun NavHostController.back() {
    if (currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) popBackStack()
}
