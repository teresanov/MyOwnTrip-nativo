package com.myowntrip.app.ui.features.packing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.myowntrip.app.domain.model.PackingRow
import com.myowntrip.app.domain.model.TripStop
import com.myowntrip.app.ui.theme.MOTTonalButton
import com.myowntrip.app.ui.theme.MOTSpacing
import com.myowntrip.app.ui.theme.MyOwnTripTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TripPackingTab(
  stops: List<TripStop>,
  selectedStopId: String?,
  rows: List<PackingRow>,
  onSelectStop: (String) -> Unit,
  onToggleItem: (String, Boolean) -> Unit,
  onMarkAll: (Boolean) -> Unit,
  onAddStop: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val checkedCount = rows.count { it.isChecked }
  val totalCount = rows.size
  var showAddStopDialog by remember { mutableStateOf(false) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = MOTSpacing.screenHorizontal),
  ) {
    Text(
      text = "Antes de salir de cada ciudad",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(top = MOTSpacing.layoutMd),
    )
    if (stops.isNotEmpty()) {
      FlowRow(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = MOTSpacing.componentSm),
        horizontalArrangement = Arrangement.spacedBy(MOTSpacing.componentXs),
        verticalArrangement = Arrangement.spacedBy(MOTSpacing.componentXs),
      ) {
        stops.forEach { stop ->
          val selected = stop.id == selectedStopId
          FilterChip(
            selected = selected,
            onClick = { onSelectStop(stop.id) },
            label = { Text(stop.name) },
            modifier = Modifier.semantics {
              contentDescription = if (selected) {
                "Parada ${stop.name}, seleccionada"
              } else {
                "Parada ${stop.name}"
              }
            },
          )
        }
        FilterChip(
          selected = false,
          onClick = { showAddStopDialog = true },
          label = { Text("Añadir parada") },
        )
      }
    }
  if (totalCount > 0) {
      Text(
        text = "$checkedCount de $totalCount listos",
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = MOTSpacing.layoutMd, bottom = MOTSpacing.componentSm),
      )
      MOTTonalButton(
        onClick = { onMarkAll(checkedCount < totalCount) },
        modifier = Modifier.padding(bottom = MOTSpacing.componentSm),
      ) {
        Text(if (checkedCount < totalCount) "Marcar todo" else "Desmarcar todo")
      }
    }
    if (rows.isEmpty()) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(vertical = MOTSpacing.layoutLg),
        verticalArrangement = Arrangement.Center,
      ) {
        Text(
          text = "Tu lista está vacía",
          style = MaterialTheme.typography.bodyLarge,
        )
        Text(
          text = "Añade lo que no quieras olvidar al cambiar de parada: cargadores, medicación, documentos…",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(top = MOTSpacing.componentXs),
        )
      }
    } else {
      LazyColumn(
        contentPadding = PaddingValues(bottom = MOTSpacing.screenContentBottomWithFab),
        verticalArrangement = Arrangement.spacedBy(MOTSpacing.componentXs),
      ) {
        items(rows, key = { it.item.id }) { row ->
          PackingItemRow(
            label = row.item.label,
            checked = row.isChecked,
            onCheckedChange = { onToggleItem(row.item.id, it) },
          )
        }
      }
    }
  }

  if (showAddStopDialog) {
    AddLabelDialog(
      title = "Nueva parada",
      label = "Ciudad o tramo",
      confirmLabel = "Añadir",
      onDismiss = { showAddStopDialog = false },
      onConfirm = { name ->
        showAddStopDialog = false
        onAddStop(name)
      },
    )
  }
}

@Composable
private fun PackingItemRow(
  label: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  ListItem(
    headlineContent = { Text(label, style = MaterialTheme.typography.bodyLarge) },
    leadingContent = {
      Checkbox(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = Modifier.semantics { contentDescription = "Marcar $label" },
      )
    },
    modifier = Modifier.fillMaxWidth(),
  )
}

@Composable
fun AddPackingItemDialog(
  visible: Boolean,
  onDismiss: () -> Unit,
  onConfirm: (String) -> Unit,
) {
  if (!visible) return
  AddLabelDialog(
    title = "Añadir a la lista",
    label = "Qué llevas o recoges",
    confirmLabel = "Guardar",
    onDismiss = onDismiss,
    onConfirm = onConfirm,
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddLabelDialog(
  title: String,
  label: String,
  confirmLabel: String,
  onDismiss: () -> Unit,
  onConfirm: (String) -> Unit,
) {
  var text by remember { mutableStateOf("") }
  val valid = text.trim().isNotEmpty()
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(title) },
    text = {
      OutlinedTextField(
        value = text,
        onValueChange = { text = it },
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
    },
    confirmButton = {
      TextButton(
        onClick = { onConfirm(text.trim()) },
        enabled = valid,
      ) { Text(confirmLabel) }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancelar") }
    },
  )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun TripPackingTabPreview() {
  val stops = listOf(
    TripStop("s1", "t1", "Viena", 0),
    TripStop("s2", "t1", "Salzburgo", 1),
    TripStop("s3", "t1", "Múnich", 2),
  )
  val rows = listOf(
    PackingRow(
      item = com.myowntrip.app.domain.model.PackingItem("i1", "t1", "Cargador", 0),
      isChecked = true,
    ),
    PackingRow(
      item = com.myowntrip.app.domain.model.PackingItem("i2", "t1", "Pasaportes", 1),
      isChecked = false,
    ),
  )
  MyOwnTripTheme {
    TripPackingTab(
      stops = stops,
      selectedStopId = "s1",
      rows = rows,
      onSelectStop = {},
      onToggleItem = { _, _ -> },
      onMarkAll = {},
      onAddStop = {},
    )
  }
}