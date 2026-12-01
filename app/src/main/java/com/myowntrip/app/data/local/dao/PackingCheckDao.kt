package com.myowntrip.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.myowntrip.app.data.local.entity.PackingCheckEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PackingCheckDao {
  @Query("SELECT * FROM packing_checks WHERE tripStopId = :tripStopId")
  fun observeByStop(tripStopId: String): Flow<List<PackingCheckEntity>>

  @Query("SELECT * FROM packing_checks WHERE tripStopId = :tripStopId")
  suspend fun getByStop(tripStopId: String): List<PackingCheckEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(check: PackingCheckEntity)

  @Query(
    """
    UPDATE packing_checks SET isChecked = :checked, checkedAt = :checkedAt
    WHERE tripStopId = :tripStopId AND packingItemId = :packingItemId
    """,
  )
  suspend fun updateChecked(
    tripStopId: String,
    packingItemId: String,
    checked: Boolean,
    checkedAt: Long?,
  )

  @Query(
    """
    UPDATE packing_checks SET isChecked = :checked, checkedAt = :checkedAt
    WHERE tripStopId = :tripStopId
    """,
  )
  suspend fun updateAllForStop(tripStopId: String, checked: Boolean, checkedAt: Long?)
}