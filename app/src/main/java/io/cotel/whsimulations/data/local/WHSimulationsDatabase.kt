package io.cotel.whsimulations.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import io.cotel.whsimulations.data.local.dao.ProfileDao
import io.cotel.whsimulations.data.local.dao.WeaponDao
import io.cotel.whsimulations.data.local.entity.ProfileEntity
import io.cotel.whsimulations.data.local.entity.WeaponEntity

@Database(
  entities = [
    ProfileEntity::class,
    WeaponEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class WHSimulationsDatabase : RoomDatabase() {
  abstract fun profileDao(): ProfileDao

  abstract fun weaponDao(): WeaponDao
}
