package io.cotel.whsimulations.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.cotel.whsimulations.data.local.WHSimulationsDatabase
import io.cotel.whsimulations.data.local.dao.ProfileDao
import io.cotel.whsimulations.data.local.dao.WeaponDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
  @Provides
  @Singleton
  fun provideDatabase(
    @ApplicationContext context: Context,
  ): WHSimulationsDatabase =
    Room
      .databaseBuilder(
        context,
        WHSimulationsDatabase::class.java,
        "whsimulations_database",
      ).build()

  @Provides
  fun provideProfileDao(database: WHSimulationsDatabase): ProfileDao = database.profileDao()

  @Provides
  fun provideWeaponDao(database: WHSimulationsDatabase): WeaponDao = database.weaponDao()
}
