package com.programovil.aura.shared

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.programovil.aura.shared.domain.repository.AppEventRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppLifecycleObserver(
    private val repository: AppEventRepository
) : DefaultLifecycleObserver {

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onStart(owner: LifecycleOwner) {
        scope.launch {
            repository.logEvent("APP_OPEN")
        }
    }

    override fun onStop(owner: LifecycleOwner) {
        scope.launch {
            repository.logEvent("APP_CLOSE")
        }
    }
}