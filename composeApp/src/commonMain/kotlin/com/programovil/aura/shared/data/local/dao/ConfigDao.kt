package com.programovil.aura.shared.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.programovil.aura.shared.data.local.entity.ConfigEntity

@Dao
interface ConfigDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveConfig(config: ConfigEntity)

    @Query("SELECT * FROM remote_configs WHERE `key` = :key")
    suspend fun getConfig(key: String): ConfigEntity?
}