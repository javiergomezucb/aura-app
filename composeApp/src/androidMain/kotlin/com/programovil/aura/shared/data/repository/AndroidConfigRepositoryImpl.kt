package com.programovil.aura.shared.data.repository

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.app
import com.programovil.aura.notification.NotificationHelper
import com.programovil.aura.shared.FeatureFlag
import com.programovil.aura.shared.RemoteConfigService
import com.programovil.aura.shared.data.local.dao.ConfigDao
import com.programovil.aura.shared.data.local.entity.ConfigEntity
import com.programovil.aura.shared.domain.repository.ConfigRepository
import kotlinx.datetime.Clock

class AndroidConfigRepositoryImpl(
    private val context: Context,
    private val configDao: ConfigDao,
    private val remoteConfigService: RemoteConfigService
) : ConfigRepository {

    override suspend fun checkAndUpdateConfigs() {
        val projectId = Firebase.app.options.projectId
        println("Config Sync: Iniciando en proyecto -> $projectId")
        
        val result = remoteConfigService.fetchAndActivate()
        println("Config Sync: Resultado de descarga: $result")

        FeatureFlag.entries.forEach { flag ->
            val remoteValue = remoteConfigService.getBoolean(flag).toString()
            val localConfig = configDao.getConfig(flag.key)
            
            println("Config Sync: [${flag.key}] Remoto: $remoteValue | Local: ${localConfig?.value ?: "null"}")

            if (localConfig != null && localConfig.value != remoteValue) {
                println("Config Update: ¡CAMBIO DETECTADO! ${flag.key} -> $remoteValue")
                
                NotificationHelper.showConfigUpdateNotification(context, flag.key, remoteValue)

                configDao.saveConfig(
                    ConfigEntity(
                        key = flag.key,
                        value = remoteValue,
                        lastUpdated = Clock.System.now().toEpochMilliseconds()
                    )
                )
            } else if (localConfig == null) {
                // Primer inicio: guardamos el valor sin notificar para tener una base
                configDao.saveConfig(
                    ConfigEntity(
                        key = flag.key,
                        value = remoteValue,
                        lastUpdated = Clock.System.now().toEpochMilliseconds()
                    )
                )
                println("Config Sync: Valor inicial guardado para ${flag.key}")
            }
        }
    }
}