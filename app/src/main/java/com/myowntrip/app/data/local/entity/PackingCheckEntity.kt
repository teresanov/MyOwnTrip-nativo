package com.myowntrip.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "packing_checks",
  primaryKeys = ["tripStopId", "packingItemId"],
  foreignKeys = [
    ForeignKey(
      entity = TripStopEntity::class,
      parentColumns = ["id"],
      childColumns = ["tripStopId"],
      onDelete = ForeignKey.CASCADE,
    ),
    ForeignKey(
      entity = PackingItemEntity::class,
      parentColumns = ["id"],
      childColumns = ["packingItemId"],
      onDelete = ForeignKey.CASCADE,
    ),
  ],
  indices = [Index("tripStopId"), Index("packingItemId")],
)
data class PackingCheckEntity(
  val tripStopId: String,
  val packingItemId: String,
  val isChecked: Boolean,
  val checkedAt: Long?,
)