package com.myowntrip.app.domain.model

data class TripStop(
  val id: String,
  val tripId: String,
  val name: String,
  val sortOrder: Int,
)