package com.myowntrip.app.domain.model

data class PackingItem(
  val id: String,
  val tripId: String,
  val label: String,
  val sortOrder: Int,
)

data class PackingCheck(
  val tripStopId: String,
  val packingItemId: String,
  val isChecked: Boolean,
  val checkedAt: Long?,
)

data class PackingRow(
  val item: PackingItem,
  val isChecked: Boolean,
)

data class PackingSection(
  val stop: TripStop,
  val rows: List<PackingRow>,
) {
  val checkedCount: Int get() = rows.count { it.isChecked }
  val totalCount: Int get() = rows.size
}