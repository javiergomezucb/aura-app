package com.programovil.aura.di

import com.programovil.aura.auth.di.authModule
import com.programovil.aura.habit.di.habitModule
import com.programovil.aura.notification.di.notificationModule
import com.programovil.aura.shared.FeatureFlagManager
import com.programovil.aura.shared.RemoteConfigService
import com.programovil.aura.shared.di.sharedModule
import com.programovil.aura.todo.di.todoModule
import org.koin.dsl.module

// Importamos el módulo de Android dinámicamente o lo pasamos como parámetro
fun getModules(remoteConfigService: RemoteConfigService, additionalModules: List<org.koin.core.module.Module> = emptyList()) = listOf(
    authModule,
    todoModule,
    habitModule,
    notificationModule,
    sharedModule,
    module {
        single<RemoteConfigService> { remoteConfigService }
        single { FeatureFlagManager(get()) }
    }
) + additionalModules
