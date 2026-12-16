package de.niklasrueth.shoppinglist.ui

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Führt Änderungen an der Datenbank nacheinander aus, in der Reihenfolge, in der sie angestoßen wurden. */
class WriteQueue(private val scope: CoroutineScope) {
    private val lock = Mutex()

    fun add(action: suspend () -> Unit) {
        scope.launch { lock.withLock { action() } }
    }
}
