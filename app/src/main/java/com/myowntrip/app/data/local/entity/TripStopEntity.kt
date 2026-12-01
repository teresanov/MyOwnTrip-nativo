package com.myowntrip.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "trip_stops",
  foreignKeys = [
    ForeignKey(
      entity = TripEntity::class,
      parentColumns = ["id"],
      childColumns = ["tripId"],
      onDelete = ForeignKey.CASCADE,
    ),
  ],
  indices = [Index("tripId")],
)
data class TripStopEntity(
  @PrimaryKey val id: String,
  val tripId: String,
  val name: String,
  val sortOrder: Int,
)