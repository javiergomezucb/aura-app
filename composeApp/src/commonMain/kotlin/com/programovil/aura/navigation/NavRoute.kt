package com.programovil.aura.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed class NavRoute {
    @Serializable
    data object Inicio : NavRoute()

    @Serializable
    data object Todo : NavRoute()

    @Serializable
    data object NotificationSettings : NavRoute()

    @Serializable
    data class TodoDetail(val todoId: String) : NavRoute()

    @Serializable
    data object Habit : NavRoute()

    @Serializable
    data object Logs : NavRoute()

    @Serializable
    data object Enfoque : NavRoute()

    @Serializable
    data object Progreso : NavRoute()

    @Serializable
    data object Configuracion : NavRoute()

    @Serializable
    data object Tareas : NavRoute()
}