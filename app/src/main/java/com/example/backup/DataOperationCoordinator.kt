package com.example.backup

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.coroutines.AbstractCoroutineContextElement
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.coroutineContext

/**
 * Serializes backup, restore, recovery, cleanup, factory reset, profile switches,
 * and repository mutations across coroutines without deadlocking nested calls in the
 * same coroutine chain.
 */
class DataOperationCoordinator {

    private val mutex = Mutex()
    private val _isMaintenanceActive = MutableStateFlow(false)
    val isMaintenanceActive: StateFlow<Boolean> = _isMaintenanceActive.asStateFlow()

    private class LockHeldElement(
        val owner: DataOperationCoordinator
    ) : AbstractCoroutineContextElement(Key) {
        companion object Key : CoroutineContext.Key<LockHeldElement>
    }

    suspend fun <T> runExclusive(
        markMaintenance: Boolean = false,
        block: suspend () -> T
    ): T {
        val held = coroutineContext[LockHeldElement]
        if (held?.owner === this) {
            val prevMaintenance = _isMaintenanceActive.value
            if (markMaintenance && !prevMaintenance) {
                _isMaintenanceActive.value = true
            }
            return try {
                block()
            } finally {
                if (markMaintenance && !prevMaintenance) {
                    _isMaintenanceActive.value = false
                }
            }
        }

        return mutex.withLock {
            val prevMaintenance = _isMaintenanceActive.value
            if (markMaintenance) {
                _isMaintenanceActive.value = true
            }
            try {
                withContext(LockHeldElement(this)) {
                    block()
                }
            } finally {
                if (markMaintenance) {
                    _isMaintenanceActive.value = prevMaintenance
                }
            }
        }
    }

    companion object {
        val shared: DataOperationCoordinator = DataOperationCoordinator()
    }
}
