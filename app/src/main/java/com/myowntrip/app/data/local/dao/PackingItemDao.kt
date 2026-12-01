package com.myowntrip.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.myowntrip.app.data.local.entity.PackingItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PackingItemDao {
  @Query("SELECT * FROM packing_items WHERE tripId = :tripId ORDER BY sortOrder ASC, label ASC")
  fun observeByTrip(tripId: String): Flow<List<PackingItemEntity>>

  @Query("SELECT * FROM packing_items WHERE tripId = :tripId ORDER BY sortOrder ASC, label ASC")
  suspend fun getByTrip(tripId: String): List<PackingItemEntity>

  @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM packing_items WHERE tripId = :tripId")
  suspend fun maxSortOrder(tripId: String): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(item: PackingItemEntity)

  @Query("DELETE FROM packing_items WHERE id = :itemId")
  suspend fun deleteById(itemId: String)
}