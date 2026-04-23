package com.programovil.aura

import android.app.Application
import androidx.lifecycle.ProcessLifecycleOwner
import com.programovil.aura.notification.NotificationHelper
import com.programovil.aura.shared.FirebaseConfig
import com.programovil.aura.shared.FirebaseRemoteConfigService
import com.programovil.aura.di.getModules
import com.programovil.aura.di.androidSharedModule
import com.programovil.aura.shared.AppLifecycleObserver
import com.programovil.aura.shared.domain.repository.AppEventRepository
import com.programovil.aura.shared.SyncConfigWorker
import com.programovil.aura.shared.domain.repository.ConfigRepository
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidLogger
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AndroidApp : Application() {

    override fun onCreate() {
        super.onCreate()
        FirebaseConfig.initialize(this)
        FirebaseConfig.messaging.subscribeToTopic("test-notifications")
            .addOnCompleteListener { }
        NotificationHelper.createNotificationChannels(this)

        val remoteConfigService = FirebaseRemoteConfigService(this)

        startKoin {
            androidLogger(Level.ERROR)
            androidContext(this@AndroidApp)
            modules(getModules(remoteConfigService, listOf(androidSharedModule)))
        }

        // 1. Registro de Observador de Ciclo de Vida
        val appEventRepository: AppEventRepository = get()
        ProcessLifecycleOwner.get().lifecycle.addObserver(
            AppLifecycleObserver(appEventRepository)
        )

        // 2. Comprobación inmediata de Remote Config al arrancar (para pruebas)
        val configRepository: ConfigRepository = get()
        CoroutineScope(Dispatchers.IO).launch {
            configRepository.checkAndUpdateConfigs()
        }

        // 3. Programar Worker periódico
        SyncConfigWorker.enqueue(this)
    }
}