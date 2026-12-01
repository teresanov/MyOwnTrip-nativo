package com.myowntrip.app.ui.components.trip

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.myowntrip.app.ui.theme.MOTIconButton
import com.myowntrip.app.ui.theme.MOTIcons
import com.myowntrip.app.ui.theme.MOTSpacing
import com.myowntrip.app.ui.theme.MOTTextButton
import com.myowntrip.app.ui.theme.MyOwnTripTheme
import com.myowntrip.app.ui.util.formatTripDestinationDisplay

@Composable
fun TripStopsEditor(
  stops: List<String>,
  onStopChange: (index: Int, value: String) -> Unit,
  onAddStop: () -> Unit,
  onRemoveStop: (index: Int) -> Unit,
  error: String?,
  enabled: Boolean,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(MOTSpacing.componentSm),
  ) {
    Text(
      text = "Destinos del viaje",
      style = MaterialTheme.typography.titleSmall,
    )
    Text(
      text = "Añade cada ciudad o parada. La lista del equipaje y el resumen del cuaderno usan estos nombres.",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    stops.forEachIndexed { index, value ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(MOTSpacing.componentXs),
      ) {
        OutlinedTextField(
          value = value,
          onValueChange = { onStopChange(index, it) },
          label = { Text("Parada ${index + 1}") },
          modifier = Modifier.weight(1f),
          enabled = enabled,
          singleLine = true,
        )
        if (stops.size > 1) {
          MOTIconButton(
            onClick = { onRemoveStop(index) },
            enabled = enabled,
            modifier = Modifier.semantics {
              contentDescription = "Quitar parada ${index + 1}"
            },
          ) {
            Icon(
              MOTIcons.Close,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }
    }
    if (error != null) {
      Text(
        text = error,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
      )
    }
    MOTTextButton(onClick = onAddStop, enabled = enabled) {
      Icon(MOTIcons.Add, contentDescription = null, modifier = Modifier.size(18.dp))
      Text("Añadir destino")
    }
    val preview = formatTripDestinationDisplay(stops)
    if (preview.isNotEmpty()) {
      Text(
        text = "Resumen: $preview",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun TripStopsEditorPreview() {
  MyOwnTripTheme {
    TripStopsEditor(
      stops = listOf("Viena", "Salzburgo", "Múnich"),
      onStopChange = { _, _ -> },
      onAddStop = {},
      onRemoveStop = {},
      error = null,
      enabled = true,
      modifier = Modifier.padding(MOTSpacing.screenHorizontal),
    )
  }
}