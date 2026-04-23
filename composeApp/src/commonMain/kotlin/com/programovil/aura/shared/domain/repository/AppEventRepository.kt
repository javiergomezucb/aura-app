package com.programovil.aura.shared.domain.repository

import com.programovil.aura.shared.data.local.entity.AppEventEntity
import kotlinx.coroutines.flow.Flow

interface AppEventRepository {
    suspend fun logEvent(type: String)
    suspend fun syncEvents()
    fun getAllEvents(): Flow<List<AppEventEntity>>
}