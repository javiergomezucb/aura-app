package com.programovil.aura

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.programovil.aura.auth.presentation.AuthViewModel
import com.programovil.aura.navigation.AppNavHost
import com.programovil.aura.navigation.NavRoute
import com.programovil.aura.shared.FeatureFlag
import com.programovil.aura.shared.FeatureFlagManager
import com.programovil.aura.todo.presentation.viewmodel.TodoViewModel
import com.calyrsoft.designsystem.theme.DsTheme
import com.calyrsoft.designsystem.theme.ThemeMode
import com.calyrsoft.designsystem.theme.AppTheme
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
@Preview
fun App(
    onSignInClick: () -> Unit = {}
) {
    // 1. Estado centralizado para el modo de tema
    var currentThemeMode by remember { mutableStateOf(ThemeMode.PURPLE) }

    // 2. Aplicamos el DsTheme a toda la aplicación
    DsTheme(mode = currentThemeMode) {
        val authViewModel: AuthViewModel = koinViewModel()
        val authState by authViewModel.authState.collectAsState()

        val forceSkipLogin = true 

        if (forceSkipLogin) {
            AuthenticatedApp(
                currentThemeMode = currentThemeMode,
                onThemeChange = { currentThemeMode = it },
                onSignOut = { authViewModel.signOut() }
            )
        } else {
            when (val state = authState) {
                is AuthViewModel.AuthState.Loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = AppTheme.colors.primary)
                    }
                }
                is AuthViewModel.AuthState.SignedIn -> {
                    AuthenticatedApp(
                        currentThemeMode = currentThemeMode,
                        onThemeChange = { currentThemeMode = it },
                        onSignOut = { authViewModel.signOut() }
                    )
                }
                is AuthViewModel.AuthState.SignedOut,
                is AuthViewModel.AuthState.Error -> {
                    SignInScreen(
                        errorMessage = if (state is AuthViewModel.AuthState.Error) state.message else null,
                        onSignInClick = onSignInClick
                    )
                }
            }
        }
    }
}

@Composable
fun AuthenticatedApp(
    currentThemeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    onSignOut: () -> Unit
) {
    val navController = rememberNavController()
    val todoViewModel: TodoViewModel = koinViewModel()
    val featureFlagManager: FeatureFlagManager = koinInject()
    val featureFlags by featureFlagManager.flags.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    LaunchedEffect(Unit) {
        featureFlagManager.initialize()
    }

    val showTodos by remember(featureFlags) {
        mutableStateOf(featureFlags[FeatureFlag.TODOS_ENABLED] ?: true)
    }
    val showHabits by remember(featureFlags) {
        mutableStateOf(featureFlags[FeatureFlag.HABITS_ENABLED] ?: true)
    }

    // Determinamos si estamos en la pantalla de Inicio
    val isInicio = currentDestination?.hierarchy?.any { it.hasRoute<NavRoute.Inicio>() } == true

    Scaffold(
        containerColor = AppTheme.colors.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            // Ocultamos la barra de navegación en la pantalla de Inicio
            if (!isInicio) {
                NavigationBar(
                    containerColor = AppTheme.colors.surface,
                    contentColor = AppTheme.colors.primary
                ) {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Inicio") },
                        selected = isInicio,
                        onClick = {
                            navController.navigate(NavRoute.Inicio) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                    if (showTodos) {
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.Checklist, contentDescription = "Todos") },
                            label = { Text("Todos") },
                            selected = currentDestination?.hierarchy?.any { it.hasRoute<NavRoute.Todo>() } == true,
                            onClick = {
                                navController.navigate(NavRoute.Todo) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                    if (showHabits) {
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.DateRange, contentDescription = "Habits") },
                            label = { Text("Habits") },
                            selected = currentDestination?.hierarchy?.any { it.hasRoute<NavRoute.Habit>() } == true,
                            onClick = {
                                navController.navigate(NavRoute.Habit) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.List, contentDescription = "Logs") },
                        label = { Text("Logs") },
                        selected = currentDestination?.hierarchy?.any { it.hasRoute<NavRoute.Logs>() } == true,
                        onClick = {
                            navController.navigate(NavRoute.Logs) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { padding ->
        // Si es Inicio, eliminamos el padding para el gradiente full screen
        Box(Modifier.padding(if (isInicio) WindowInsets(0,0,0,0).asPaddingValues() else padding)) {
            AppNavHost(
                navController = navController,
                todoViewModel = todoViewModel,
                currentThemeMode = currentThemeMode,
                onThemeChange = onThemeChange,
                onSignOut = onSignOut
            )
        }
    }
}

@Composable
fun SignInScreen(
    errorMessage: String?,
    onSignInClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "Aura",
            style = AppTheme.typography.headlineLarge,
            color = AppTheme.colors.textPrimary
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Sign in to sync your todos",
            style = AppTheme.typography.bodyMedium,
            color = AppTheme.colors.textPrimary.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onSignInClick,
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = AppTheme.colors.primary
            )
        ) {
            Text("Sign in with Google")
        }
        errorMessage?.let {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                it,
                color = androidx.compose.material3.MaterialTheme.colorScheme.error,
                style = AppTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
        }
    }
}
