package com.programovil.aura.shared

expect class FirebaseManager() {
    suspend fun saveData(path: String, value: String)
}