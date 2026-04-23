package com.programovil.aura.shared.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.programovil.aura.shared.data.local.entity.AppEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppEventDao {
    @Insert
    suspend fun insertEvent(event: AppEventEntity)

    @Query("SELECT * FROM app_events WHERE isSynced = 0")
    suspend fun getUnsyncedEvents(): List<AppEventEntity>

    @Update
    suspend fun updateEvent(event: AppEventEntity)

    @Query("SELECT * FROM app_events ORDER BY timestamp DESC")
    fun getAllEvents(): Flow<List<AppEventEntity>>
}