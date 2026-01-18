package io.cotel.whsimulations.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import io.cotel.whsimulations.data.local.entity.ProfileEntity
import io.cotel.whsimulations.data.local.entity.ProfileWithWeapons
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
  @Transaction
  @Query("SELECT * FROM profiles ORDER BY name ASC")
  fun getAllProfilesWithWeapons(): Flow<List<ProfileWithWeapons>>

  @Transaction
  @Query("SELECT * FROM profiles WHERE id = :id")
  suspend fun getProfileWithWeaponsById(id: Long): ProfileWithWeapons?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProfile(profile: ProfileEntity): Long

  @Update
  suspend fun updateProfile(profile: ProfileEntity)

  @Query("DELETE FROM profiles WHERE id = :id")
  suspend fun deleteProfileById(id: Long)
}
