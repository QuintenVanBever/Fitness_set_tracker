package com.gymtracker.ui.nav

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.gymtracker.ui.history.DayDetailScreen
import com.gymtracker.ui.history.HistoryScreen
import com.gymtracker.ui.home.HomeScreen
import com.gymtracker.ui.library.ExerciseEditScreen
import com.gymtracker.ui.library.LibraryScreen
import com.gymtracker.ui.logset.LogSetScreen
import com.gymtracker.ui.settings.SettingsScreen
import com.gymtracker.ui.templates.TemplateEditScreen
import com.gymtracker.ui.templates.TemplateRunnerScreen
import com.gymtracker.ui.templates.TemplatesScreen

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                onLogSet = { navController.navigate(Routes.LOG_SET) },
                onHistory = { navController.navigate(Routes.HISTORY) },
                onLibrary = { navController.navigate(Routes.LIBRARY) },
                onTemplates = { navController.navigate(Routes.TEMPLATES) },
                onSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }

        composable(Routes.LOG_SET) {
            LogSetScreen(
                onClose = { navController.popBackStack() }
            )
        }

        composable(Routes.HISTORY) {
            HistoryScreen(
                onBack = { navController.popBackStack() },
                onOpenDay = { date -> navController.navigate(Routes.dayDetail(date.toString())) }
            )
        }

        composable(
            Routes.DAY_DETAIL,
            arguments = listOf(navArgument("date") { type = NavType.StringType })
        ) { backStack ->
            DayDetailScreen(
                dateArg = backStack.arguments?.getString("date").orEmpty(),
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.LIBRARY) {
            LibraryScreen(
                onBack = { navController.popBackStack() },
                onAdd = { navController.navigate(Routes.exerciseEdit(null)) },
                onEdit = { id -> navController.navigate(Routes.exerciseEdit(id)) }
            )
        }

        composable(
            Routes.EXERCISE_EDIT,
            arguments = listOf(navArgument("id") { type = NavType.StringType; defaultValue = "" })
        ) { backStack ->
            val raw = backStack.arguments?.getString("id").orEmpty()
            ExerciseEditScreen(
                exerciseId = raw.ifBlank { null },
                onDone = { navController.popBackStack() }
            )
        }

        composable(Routes.TEMPLATES) {
            TemplatesScreen(
                onBack = { navController.popBackStack() },
                onAdd = { navController.navigate(Routes.templateEdit(null)) },
                onEdit = { id -> navController.navigate(Routes.templateEdit(id)) },
                onRun = { id -> navController.navigate(Routes.templateRunner(id)) }
            )
        }

        composable(
            Routes.TEMPLATE_EDIT,
            arguments = listOf(navArgument("id") { type = NavType.StringType; defaultValue = "" })
        ) { backStack ->
            val raw = backStack.arguments?.getString("id").orEmpty()
            TemplateEditScreen(
                templateId = raw.ifBlank { null },
                onDone = { navController.popBackStack() }
            )
        }

        composable(
            Routes.TEMPLATE_RUNNER,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { backStack ->
            TemplateRunnerScreen(
                templateId = backStack.arguments?.getString("id").orEmpty(),
                onDone = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
