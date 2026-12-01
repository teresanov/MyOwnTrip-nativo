package com.myowntrip.app.ui.features.packing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import com.myowntrip.app.domain.model.PackingItem
import com.myowntrip.app.domain.model.PackingRow
import com.myowntrip.app.domain.model.PackingSection
import com.myowntrip.app.domain.model.TripStop
import com.myowntrip.app.ui.theme.MOTTonalButton
import com.myowntrip.app.ui.theme.MOTSpacing
import com.myowntrip.app.ui.theme.MyOwnTripTheme

@Composable
fun TripPackingTab(
  sections: List<PackingSection>,
  onToggleItem: (stopId: String, itemId: String, checked: Boolean) -> Unit,
  onMarkAllForStop: (stopId: String, checked: Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val hasItems = sections.any { it.rows.isNotEmpty() }

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = MOTSpacing.screenHorizontal),
  ) {
    Text(
      text = "Misma lista en todas las paradas; marca lo que llevas al salir de cada ciudad.",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(top = MOTSpacing.layoutMd, bottom = MOTSpacing.componentSm),
    )
    if (sections.isEmpty()) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(vertical = MOTSpacing.layoutLg),
        verticalArrangement = Arrangement.Center,
      ) {
        Text(
          text = "Edita el viaje para añadir destinos y poder preparar el equipaje por ciudad.",
          style = MaterialTheme.typography.bodyLarge,
        )
      }
    } else if (!hasItems) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(vertical = MOTSpacing.layoutLg),
        verticalArrangement = Arrangement.Center,
      ) {
        Text(text = "Tu lista está vacía", style = MaterialTheme.typography.bodyLarge)
        Text(
          text = "Pulsa + para añadir lo que no quieras olvidar al cambiar de parada.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(top = MOTSpacing.componentXs),
        )
      }
    } else {
      LazyColumn(
        contentPadding = PaddingValues(bottom = MOTSpacing.screenContentBottomWithFab),
        verticalArrangement = Arrangement.spacedBy(MOTSpacing.componentSm),
      ) {
        sections.forEachIndexed { index, section ->
          item(key = "header-${section.stop.id}") {
            if (index > 0) {
              HorizontalDivider(modifier = Modifier.padding(top = MOTSpacing.layoutMd, bottom = MOTSpacing.componentSm))
            }
            PackingStopHeader(
              stopName = section.stop.name,
              checkedCount = section.checkedCount,
              totalCount = section.totalCount,
              onMarkAll = { checked -> onMarkAllForStop(section.stop.id, checked) },
            )
          }
          items(section.rows, key = { "${section.stop.id}-${it.item.id}" }) { row ->
            PackingItemRow(
              label = row.item.label,
              checked = row.isChecked,
              onCheckedChange = { checked ->
                onToggleItem(section.stop.id, row.item.id, checked)
              },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun PackingStopHeader(
  stopName: String,
  checkedCount: Int,
  totalCount: Int,
  onMarkAll: (Boolean) -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = MOTSpacing.layoutMd, bottom = MOTSpacing.componentXs),
    verticalArrangement = Arrangement.spacedBy(MOTSpacing.componentXs),
  ) {
    Text(
      text = stopName,
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.primary,
    )
    if (totalCount > 0) {
      Text(
        text = "$checkedCount de $totalCount listos",
        style = MaterialTheme.typography.bodyMedium,
      )
      MOTTonalButton(onClick = { onMarkAll(checkedCount < totalCount) }) {
        Text(if (checkedCount < totalCount) "Marcar todo en $stopName" else "Desmarcar todo en $stopName")
      }
    }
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
private fun TripPackingTabSectionsPreview() {
  val stop1 = TripStop("s1", "t1", "Viena", 0)
  val stop2 = TripStop("s2", "t1", "Salzburgo", 1)
  val item1 = PackingItem("i1", "t1", "Cargador", 0)
  val item2 = PackingItem("i2", "t1", "Pasaportes", 1)
  val sections = listOf(
    PackingSection(
      stop = stop1,
      rows = listOf(
        PackingRow(item1, true),
        PackingRow(item2, false),
      ),
    ),
    PackingSection(
      stop = stop2,
      rows = listOf(
        PackingRow(item1, false),
        PackingRow(item2, false),
      ),
    ),
  )
  MyOwnTripTheme {
    TripPackingTab(
      sections = sections,
      onToggleItem = { _, _, _ -> },
      onMarkAllForStop = { _, _ -> },
    )
  }
}