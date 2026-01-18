package io.cotel.whsimulations.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import io.cotel.whsimulations.data.local.entity.WeaponEntity

@Dao
interface WeaponDao {
  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(weapons: List<WeaponEntity>)

  @Query("DELETE FROM weapons WHERE profileId = :profileId")
  suspend fun deleteByProfileId(profileId: Long)
}
