package io.cotel.whsimulations.data.repository

import io.cotel.whsimulations.data.local.dao.ProfileDao
import io.cotel.whsimulations.data.local.dao.WeaponDao
import io.cotel.whsimulations.data.local.mapper.toDomain
import io.cotel.whsimulations.data.local.mapper.toEntity
import io.cotel.whsimulations.domain.model.Profile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepositoryImpl
  @Inject
  constructor(
    private val profileDao: ProfileDao,
    private val weaponDao: WeaponDao,
  ) : ProfileRepository {
    override fun getAllProfiles(): Flow<List<Profile>> =
      profileDao.getAllProfilesWithWeapons().map { profiles ->
        profiles.map { it.toDomain() }
      }

    override suspend fun getProfileById(id: Long): Profile? = profileDao.getProfileWithWeaponsById(id)?.toDomain()

    override suspend fun saveProfile(profile: Profile): Long {
      val profileId =
        profile.id.let { id ->
          if (id == 0L) {
            profileDao.insertProfile(profile.toEntity())
          } else {
            profileDao.updateProfile(profile.toEntity())
            return@let id
          }
        }

      weaponDao.deleteByProfileId(profileId)

      if (profile.rangedWeapons.isNotEmpty()) {
        weaponDao.insertAll(
          profile.rangedWeapons.map { it.toEntity(profileId) },
        )
      }
      if (profile.meleeWeapons.isNotEmpty()) {
        weaponDao.insertAll(
          profile.meleeWeapons.map { it.toEntity(profileId) },
        )
      }

      return profileId
    }

    override suspend fun deleteProfile(id: Long) {
      profileDao.deleteProfileById(id)
    }
  }
