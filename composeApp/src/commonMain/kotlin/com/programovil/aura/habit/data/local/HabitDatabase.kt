package com.programovil.aura.habit.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.programovil.aura.habit.data.local.entity.HabitCompletionEntity
import com.programovil.aura.habit.data.local.entity.HabitEntity
import com.programovil.aura.shared.data.local.dao.AppEventDao
import com.programovil.aura.shared.data.local.dao.ConfigDao
import com.programovil.aura.shared.data.local.entity.AppEventEntity
import com.programovil.aura.shared.data.local.entity.ConfigEntity

@Database(
    entities = [HabitEntity::class, HabitCompletionEntity::class, AppEventEntity::class, ConfigEntity::class],
    version = 3,
    exportSchema = false
)
abstract class HabitDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun habitCompletionDao(): HabitCompletionDao
    abstract fun appEventDao(): AppEventDao
    abstract fun configDao(): ConfigDao
}

expect fun getHabitDatabaseBuilder(): RoomDatabase.Builder<HabitDatabase>

fun getHabitDatabase(builder: RoomDatabase.Builder<HabitDatabase>): HabitDatabase {
    return builder
        .setDriver(androidx.sqlite.driver.bundled.BundledSQLiteDriver())
        .setQueryCoroutineContext(kotlinx.coroutines.Dispatchers.IO)
        .fallbackToDestructiveMigrationOnDowngrade(true)
        .fallbackToDestructiveMigration(true)
        .build()
}
