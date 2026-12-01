package com.myowntrip.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.myowntrip.app.data.local.entity.TripStopEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TripStopDao {
  @Query("SELECT * FROM trip_stops WHERE tripId = :tripId ORDER BY sortOrder ASC, name ASC")
  fun observeByTrip(tripId: String): Flow<List<TripStopEntity>>

  @Query("SELECT * FROM trip_stops WHERE tripId = :tripId ORDER BY sortOrder ASC, name ASC")
  suspend fun getByTrip(tripId: String): List<TripStopEntity>

  @Query("SELECT COUNT(*) FROM trip_stops WHERE tripId = :tripId")
  suspend fun countForTrip(tripId: String): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(stop: TripStopEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(stops: List<TripStopEntity>)

  @Query("DELETE FROM trip_stops WHERE id = :stopId")
  suspend fun deleteById(stopId: String)
}