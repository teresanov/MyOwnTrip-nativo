package com.myowntrip.app.data.repository

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Borrado con «Deshacer»: el elemento se oculta al momento y solo se borra de verdad cuando el
 * snackbar se cierra sin pulsar «Deshacer».
 *
 * Las pantallas filtran [hidden] de sus listas. El borrado definitivo corre en un ámbito propio de
 * la app, así que se completa aunque la pantalla que mostraba el snackbar ya no exista.
 * Si el proceso muere antes de confirmar, no se borra nada: el elemento vuelve a aparecer.
 */
@Singleton
class PendingDeletions @Inject constructor() {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private val pending = mutableMapOf<String, suspend () -> Unit>()
  private val _hidden = MutableStateFlow<Set<String>>(emptySet())
  val hidden: StateFlow<Set<String>> = _hidden.asStateFlow()

  /** Oculta [id]; [delete] se ejecuta en [commit]. */
  fun hide(id: String, delete: suspend () -> Unit) {
    synchronized(pending) { pending[id] = delete }
    _hidden.update { it + id }
  }

  /** «Deshacer»: vuelve a mostrarlo sin borrar nada. */
  fun undo(id: String) {
    synchronized(pending) { pending.remove(id) }
    _hidden.update { it - id }
  }

  /**
   * El snackbar se cerró sin «Deshacer»: borra de verdad. El id sigue oculto después (ya no existe),
   * para que la fila no reaparezca un instante antes de que la base de datos avise del borrado.
   * Si el borrado falla, vuelve a mostrarse.
   */
  fun commit(id: String) {
    val delete = synchronized(pending) { pending.remove(id) } ?: return
    scope.launch {
      runCatching { delete() }.onFailure { _hidden.update { it - id } }
    }
  }
}
