package com.programovil.aura.shared.domain.repository

interface ConfigRepository {
    suspend fun checkAndUpdateConfigs()
}