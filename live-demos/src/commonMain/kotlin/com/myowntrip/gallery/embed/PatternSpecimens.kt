package com.myowntrip.gallery.embed

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.myowntrip.app.ui.components.MotSwipeableRow
import kotlinx.coroutines.launch

/*
 * Patrones con el flujo entero. Textos y pasos copiados de la app:
 * TripDetailScreen (Wallet: eliminar y archivar documentos) y TripListScreen (viajes).
 */

private const val DocumentTitle = "IB 3254 · Madrid → Barcelona"

/**
 * Eliminar y archivar un documento de Wallet, las dos con «Deshacer».
 * La fila sale de la lista al momento y el snackbar ofrece deshacer; sin diálogo.
 * run: cambia para volver a empezar.
 */
@Composable
fun DeleteArchivePattern(p: Map<String, String>) {
  val host = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  var hidden by remember(p["run"]) { mutableStateOf(false) }
  remember(p["run"]) { host.currentSnackbarData?.dismiss() }

  fun removeWithUndo(message: String) {
    hidden = true
    scope.launch {
      host.currentSnackbarData?.dismiss()
      val result = host.showSnackbar(message = message, actionLabel = "Deshacer", duration = SnackbarDuration.Short)
      if (result == SnackbarResult.ActionPerformed) hidden = false
    }
  }

  Box(Modifier.fillMaxSize()) {
    Column(Modifier.align(Alignment.TopCenter).width(PhoneWidth)) {
      if (!hidden) {
        MotSwipeableRow(
          archived = false,
          itemNoun = "documento",
          onArchive = { removeWithUndo("«$DocumentTitle» archivado") },
          onUnarchive = {},
          onDeleteRequest = { removeWithUndo("Documento eliminado") },
        ) { menuButton ->
          WalletLikeRow(p, menu = { menuButton(Modifier) })
        }
      }
    }
    SnackbarHost(host, Modifier.align(Alignment.BottomCenter).padding(16.dp))
  }
}
