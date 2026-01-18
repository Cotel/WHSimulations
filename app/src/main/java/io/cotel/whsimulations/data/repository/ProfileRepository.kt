package io.cotel.whsimulations.data.repository

import io.cotel.whsimulations.domain.model.Profile
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
  fun getAllProfiles(): Flow<List<Profile>>

  suspend fun getProfileById(id: Long): Profile?

  suspend fun saveProfile(profile: Profile): Long

  suspend fun deleteProfile(id: Long)
}
