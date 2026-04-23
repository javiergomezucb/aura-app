package com.programovil.aura.shared.di

import com.programovil.aura.habit.data.local.HabitDatabase
import com.programovil.aura.shared.FirebaseManager
import com.programovil.aura.shared.data.repository.AppEventRepositoryImpl
import com.programovil.aura.shared.domain.repository.AppEventRepository
import com.programovil.aura.shared.presentation.AppEventViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val sharedModule = module {
    single { get<HabitDatabase>().appEventDao() }
    single { get<HabitDatabase>().configDao() }
    single { FirebaseManager() }
    single { AppEventRepositoryImpl(get(), get()) }.bind<AppEventRepository>()
    viewModelOf(::AppEventViewModel)
}