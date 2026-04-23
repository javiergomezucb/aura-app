package com.programovil.aura.shared.data.repository

import com.programovil.aura.shared.FirebaseManager
import com.programovil.aura.shared.data.local.dao.AppEventDao
import com.programovil.aura.shared.data.local.entity.AppEventEntity
import com.programovil.aura.shared.domain.repository.AppEventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.Clock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AppEventRepositoryImpl(
    private val appEventDao: AppEventDao,
    private val firebaseManager: FirebaseManager
) : AppEventRepository {

    private val scope = CoroutineScope(Dispatchers.Default)

    override suspend fun logEvent(type: String) {
        val event = AppEventEntity(
            timestamp = Clock.System.now().toEpochMilliseconds(),
            type = type
        )
        appEventDao.insertEvent(event)
        scope.launch {
            syncEvents()
        }
    }

    override suspend fun syncEvents() {
        val unsyncedEvents = appEventDao.getUnsyncedEvents()
        if (unsyncedEvents.isEmpty()) return

        unsyncedEvents.forEach { event ->
            try {
                val path = "app_events/${event.id}"
                // Enviamos un mapa de datos, no un String
                val eventData = mapOf(
                    "type" to event.type,
                    "timestamp" to event.timestamp,
                    "id" to event.id.toString()
                )
                
                firebaseManager.saveData(path, eventData)
                appEventDao.updateEvent(event.copy(isSynced = true))
                println("Sync: Evento ${event.id} sincronizado correctamente")
            } catch (e: Exception) {
                println("Sync: Error al sincronizar evento ${event.id}: ${e.message}")
            }
        }
    }

    override fun getAllEvents(): Flow<List<AppEventEntity>> {
        return appEventDao.getAllEvents()
    }
}