package com.myowntrip.gallery.embed

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.myowntrip.app.ui.components.MotSwipeableRow
import com.myowntrip.app.ui.components.date.MotDateField
import com.myowntrip.app.ui.components.date.MotDateRangeField
import com.myowntrip.app.ui.components.date.MotTimeField
import com.myowntrip.app.ui.components.date.motToday
import com.myowntrip.app.ui.components.home.HomeQuickAction
import com.myowntrip.app.ui.components.home.HomeSpeedDial
import com.myowntrip.app.ui.theme.MOTIcons
import com.myowntrip.app.ui.components.trip.TripStopsEditor
import com.myowntrip.app.ui.theme.MOTSpacing
import com.myowntrip.app.ui.theme.MotExposedDropdownTrailingIcon
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.plus

/*
 * Patrones con el flujo entero. Textos y pasos copiados de la app:
 * TripDetailScreen (Wallet: eliminar y archivar documentos) y TripListScreen (viajes),
 * CreateTripScreen (fechas del viaje) y WalletFormScreen (fecha y hora de un documento),
 * HomeFabAddSheet (cuaderno) y MoveBlockDayDialog / UpdateDocumentPlanSheet (día del plan),
 * TripListScreen (acciones rápidas de Home) y JournalCaptureFabMenu (añadir a la página del Diario).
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

/**
 * Destinos del viaje (crear / editar): varias paradas con resumen «Viena · Salzburgo · Múnich».
 * run: reinicia el estado del specimen.
 */
@Composable
fun TripStopsPattern(p: Map<String, String>) {
  val run = p["run"]
  var stops by remember(run) { mutableStateOf(listOf("Viena", "Salzburgo", "Múnich")) }
  Box(Modifier.fillMaxSize()) {
    Column(
      Modifier
        .align(Alignment.TopCenter)
        .width(PhoneWidth)
        .padding(horizontal = MOTSpacing.screenHorizontal, vertical = MOTSpacing.layoutMd),
    ) {
      TripStopsEditor(
        stops = stops,
        onStopChange = { index, value ->
          stops = stops.toMutableList().also { if (index in it.indices) it[index] = value }
        },
        onAddStop = { stops = stops + "" },
        onRemoveStop = { index ->
          if (stops.size > 1) stops = stops.toMutableList().also { it.removeAt(index) }
        },
        error = null,
        enabled = true,
      )
    }
  }
}

/**
 * Elegir fechas, como en la app.
 * flow=trip: Crear viaje, rango que empieza hoy y dura una semana (valores por defecto de CreateTripViewModel).
 * flow=wallet: añadir un documento a mano, fecha y hora opcionales, vacías al empezar.
 * run: cambia para volver a empezar.
 */
@Composable
fun PickDatesPattern(p: Map<String, String>) {
  val today = remember { motToday() }
  val run = p["run"]
  var start by remember(run) { mutableStateOf(today) }
  var end by remember(run) { mutableStateOf(today.plus(6, DateTimeUnit.DAY)) }
  var date by remember(run) { mutableStateOf<LocalDate?>(null) }
  var time by remember(run) { mutableStateOf<LocalTime?>(null) }
  Box(Modifier.fillMaxSize()) {
    Column(
      Modifier.align(Alignment.TopCenter).width(PhoneWidth).padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(MOTSpacing.layoutMd),
    ) {
      if (p["flow"] == "wallet") {
        MotDateField(date = date, onDateChange = { date = it }, label = "Fecha (opcional)", modifier = Modifier.fillMaxWidth())
        MotTimeField(time = time, onTimeChange = { time = it }, modifier = Modifier.fillMaxWidth())
      } else {
        MotDateRangeField(
          startDate = start,
          endDate = end,
          onRangeChange = { s, e -> start = s; end = e },
          label = "Fechas del viaje",
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }
  }
}

private class DemoTrip(val name: String, val destination: String)

/** Nombres de viaje que ya usan las vistas previas y demos de la app. */
private val DemoTrips = listOf(
  DemoTrip("Barcelona fin de semana", "Barcelona"),
  DemoTrip("Cracovia finde", "Cracovia"),
  DemoTrip("Lisboa 2026", "Lisboa"),
)

/**
 * Días de un viaje del 20 al 22 de noviembre de 2026. En la app, el campo y la lista los escriben
 * distinto: el campo con «EEEE d MMM» y cada opción con «d MMM yyyy» (MoveBlockDayDialog).
 */
private val DemoDays = listOf(
  "Día 1 · viernes 20 nov" to "Día 1 · 20 nov 2026",
  "Día 2 · sábado 21 nov" to "Día 2 · 21 nov 2026",
  "Día 3 · domingo 22 nov" to "Día 3 · 22 nov 2026",
)

/**
 * Elegir de una lista: campo de solo lectura con chevron que abre el menú debajo.
 * flow=notebook: «Cuaderno de viaje» al añadir desde Home (HomeFabAddSheet), con el destino debajo.
 * flow=day: «Día del plan» al mover un bloque a otro día (MoveBlockDayDialog).
 * run: cambia para volver a empezar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickFromListPattern(p: Map<String, String>) {
  val run = p["run"]
  val day = p["flow"] == "day"
  var expanded by remember(run, day) { mutableStateOf(false) }
  var selected by remember(run, day) { mutableStateOf(0) }
  Box(Modifier.fillMaxSize()) {
    Column(
      Modifier.align(Alignment.TopCenter).width(PhoneWidth).padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(MOTSpacing.layoutMd),
    ) {
      if (!day) Text("Cuaderno", style = MaterialTheme.typography.labelLarge)
      if (day) {
        DayField(selected, expanded, { expanded = it }) { selected = it; expanded = false }
      } else {
        NotebookField(selected, expanded, { expanded = it }) { selected = it; expanded = false }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DayField(selected: Int, expanded: Boolean, onExpandedChange: (Boolean) -> Unit, onSelect: (Int) -> Unit) {
  ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = onExpandedChange, modifier = Modifier.fillMaxWidth()) {
    OutlinedTextField(
      value = DemoDays[selected].first,
      onValueChange = {},
      readOnly = true,
      label = { Text("Día del plan") },
      trailingIcon = { MotExposedDropdownTrailingIcon(expanded = expanded) },
      modifier = Modifier.menuAnchor().fillMaxWidth(),
    )
    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { onExpandedChange(false) }) {
      DemoDays.forEachIndexed { i, (_, item) ->
        DropdownMenuItem(text = { Text(item) }, onClick = { onSelect(i) })
      }
    }
  }
}

/** «Cuaderno de viaje» de HomeFabAddSheet: nombre en el campo, destino debajo y en cada opción. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NotebookField(selected: Int, expanded: Boolean, onExpandedChange: (Boolean) -> Unit, onSelect: (Int) -> Unit) {
  ExposedDropdownMenuBox(
    expanded = expanded,
    onExpandedChange = onExpandedChange,
    modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Seleccionar cuaderno de viaje" },
  ) {
    OutlinedTextField(
      value = DemoTrips[selected].name,
      onValueChange = {},
      readOnly = true,
      label = { Text("Cuaderno de viaje") },
      supportingText = { Text(DemoTrips[selected].destination) },
      trailingIcon = { MotExposedDropdownTrailingIcon(expanded = expanded) },
      modifier = Modifier.menuAnchor().fillMaxWidth(),
    )
    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { onExpandedChange(false) }) {
      DemoTrips.forEachIndexed { i, trip ->
        DropdownMenuItem(
          text = {
            Column {
              Text(trip.name, maxLines = 1)
              Text(
                trip.destination,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          },
          onClick = { onSelect(i) },
        )
      }
    }
  }
}

/**
 * Añadir desde el FAB en Home: acciones rápidas (HomeSpeedDial real). «Documento» y «Recuerdo» abren
 * la hoja de HomeFabAddSheet (copiada aquí porque vive en la app); «Nuevo viaje» abre Crear viaje en la
 * app y aquí solo cierra el menú. El menú del FAB del Diario (FloatingActionButtonMenu, Material 3
 * Expressive) no está en la versión de Material 3 para web que usan las demos.
 * run: cambia para volver a empezar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFromFabPattern(p: Map<String, String>) {
  val run = p["run"]
  var expanded by remember(run) { mutableStateOf(false) }
  var sheet by remember(run) { mutableStateOf<String?>(null) }
  Box(Modifier.fillMaxSize()) {
    HomeSpeedDial(
      actions = listOf(
        HomeQuickAction("Nuevo viaje", MOTIcons.Luggage, "Crear viaje", onClick = {}),
        HomeQuickAction("Recuerdo", MOTIcons.Edit, "Añadir recuerdo al cuaderno", onClick = { sheet = "souvenir" }),
        HomeQuickAction("Documento", MOTIcons.Upload, "Añadir documento a Wallet", onClick = { sheet = "document" }),
      ),
      expanded = expanded,
      onExpandedChange = { expanded = it },
      modifier = Modifier.align(Alignment.TopCenter).width(PhoneWidth).fillMaxSize().padding(16.dp),
    )
  }
  sheet?.let { mode -> HomeAddSheetCopy(document = mode == "document", onDismiss = { sheet = null }) }
}

/**
 * headlineSmallEmphasized de la app (Type.android.kt: Fraunces Black 24/32). La versión de Material 3
 * para web no deja leer ese estilo del tema, así que se escribe aquí igual.
 */
private val HeadlineSmallEmphasized: TextStyle
  @Composable get() = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 0.sp)

/** Copia de HomeFabAddSheet (app) con los mismos textos y piezas. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeAddSheetCopy(document: Boolean, onDismiss: () -> Unit) {
  var menu by remember { mutableStateOf(false) }
  var selected by remember { mutableStateOf(0) }
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    shape = MaterialTheme.shapes.extraLarge,
  ) {
    Column(
      Modifier.fillMaxWidth().padding(horizontal = MOTSpacing.screenHorizontal).padding(bottom = MOTSpacing.screenContentBottom),
      verticalArrangement = Arrangement.spacedBy(MOTSpacing.layoutMd),
    ) {
      Text(if (document) "Añadir documento" else "Añadir recuerdo", style = HeadlineSmallEmphasized)
      Text(
        if (document) "Los billetes, reservas y PDFs se guardan en Wallet del cuaderno que elijas."
        else "Las notas y fotos del viaje van al diario del cuaderno que elijas.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text("Cuaderno", style = MaterialTheme.typography.labelLarge)
      NotebookField(selected, menu, { menu = it }) { selected = it; menu = false }
      HorizontalDivider()
      if (document) {
        SheetActionRow("Importar archivo", "PDF o imagen desde el dispositivo", MOTIcons.Upload, "Importar documento a Wallet", onDismiss)
        SheetActionRow("Entrada manual", "Vuelo, hotel, transporte, actividad u otro", MOTIcons.NoteAdd, "Añadir documento manual a Wallet", onDismiss)
      } else {
        SheetActionRow("Nota o foto", "Texto, imagen, audio o ubicación en el día del viaje", MOTIcons.Edit, "Añadir recuerdo al diario", onDismiss)
      }
    }
  }
}

@Composable
private fun SheetActionRow(title: String, subtitle: String, icon: ImageVector, description: String, onClick: () -> Unit) {
  ListItem(
    headlineContent = { Text(title) },
    supportingContent = { Text(subtitle) },
    leadingContent = { Icon(icon, contentDescription = null) },
    modifier = Modifier.fillMaxWidth().semantics { contentDescription = description }.clickable(onClick = onClick),
  )
}
