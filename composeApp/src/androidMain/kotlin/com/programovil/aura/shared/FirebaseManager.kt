package com.programovil.aura.shared

import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await

actual class FirebaseManager actual constructor() {
    // Usando el link exacto proporcionado por el usuario
    private val database = FirebaseDatabase.getInstance("https://aura-app-7be47-default-rtdb.firebaseio.com/").reference

    actual suspend fun saveData(path: String, value: Any) {
        try {
            println("Firebase Android: Intentando guardar en $path...")
            database.child(path).setValue(value).await()
            println("Firebase Android: Guardado exitoso en $path")
        } catch (e: Exception) {
            println("Firebase Android: Error al guardar en $path - ${e.message}")
            throw e
        }
    }
}