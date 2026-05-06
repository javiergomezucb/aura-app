package com.programovil.aura.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.programovil.aura.habit.presentation.screen.HabitScreen
import com.programovil.aura.inicio.presentation.screen.InicioScreen
import com.programovil.aura.inicio.presentation.screen.EnfoqueScreen
import com.programovil.aura.inicio.presentation.screen.ProgresoScreen
import com.programovil.aura.inicio.presentation.screen.ConfiguracionScreen
import com.programovil.aura.inicio.presentation.screen.TareasScreen
import com.programovil.aura.notification.presentation.screen.NotificationSettingsScreen
import com.programovil.aura.notification.presentation.viewmodel.NotificationViewModel
import com.programovil.aura.shared.presentation.AppEventViewModel
import com.programovil.aura.shared.presentation.AppEventsScreen
import com.programovil.aura.todo.presentation.screen.TodoScreen
import com.programovil.aura.todo.presentation.viewmodel.TodoViewModel
import com.calyrsoft.designsystem.theme.ThemeMode
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AppNavHost(
    navController: NavHostController,
    todoViewModel: TodoViewModel,
    currentThemeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    onSignOut: () -> Unit
) {
    NavHost(navController = navController, startDestination = NavRoute.Inicio) {
        composable<NavRoute.Inicio> {
            InicioScreen(
                onTasksClick = { navController.navigate(NavRoute.Tareas) },
                onEnfoqueClick = { navController.navigate(NavRoute.Enfoque) },
                onProgresoClick = { navController.navigate(NavRoute.Progreso) },
                onAjustesClick = { navController.navigate(NavRoute.Configuracion) }
            )
        }
        composable<NavRoute.Tareas> {
            TareasScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
        composable<NavRoute.Enfoque> {
            EnfoqueScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
        composable<NavRoute.Progreso> {
            ProgresoScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
        composable<NavRoute.Configuracion> {
            ConfiguracionScreen(
                currentThemeMode = currentThemeMode,
                onThemeChange = onThemeChange,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable<NavRoute.Todo> {
            TodoScreen(
                viewModel = todoViewModel,
                onSignOut = onSignOut
            )
        }
        composable<NavRoute.TodoDetail> { backStackEntry ->
            val todoDetail: NavRoute.TodoDetail = backStackEntry.toRoute()
            // TODO: Navigate to detail screen with todoDetail.todoId
        }
        composable<NavRoute.Habit> {
            HabitScreen(
                onSignOut = onSignOut
            )
        }
        composable<NavRoute.NotificationSettings> {
            val notificationViewModel: NotificationViewModel = koinInject()
            NotificationSettingsScreen(
                viewModel = notificationViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable<NavRoute.Logs> {
            val logsViewModel: AppEventViewModel = koinViewModel()
            AppEventsScreen(viewModel = logsViewModel)
        }
    }
}
