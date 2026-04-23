package com.programovil.aura.di

import com.programovil.aura.shared.data.repository.AndroidConfigRepositoryImpl
import com.programovil.aura.shared.domain.repository.ConfigRepository
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.android.ext.koin.androidContext

val androidSharedModule = module {
    single { AndroidConfigRepositoryImpl(androidContext(), get(), get()) }.bind<ConfigRepository>()
}