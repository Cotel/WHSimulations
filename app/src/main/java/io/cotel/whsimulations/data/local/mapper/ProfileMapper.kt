package io.cotel.whsimulations.data.local.mapper

import io.cotel.whsimulations.data.local.entity.ProfileEntity
import io.cotel.whsimulations.data.local.entity.ProfileWithWeapons
import io.cotel.whsimulations.data.local.entity.WeaponEntity
import io.cotel.whsimulations.domain.model.DefensiveStats
import io.cotel.whsimulations.domain.model.MeleeWeapon
import io.cotel.whsimulations.domain.model.Profile
import io.cotel.whsimulations.domain.model.RangedWeapon
import io.cotel.whsimulations.domain.model.Weapon

fun ProfileWithWeapons.toDomain(): Profile {
  val weapons = weapons.map { it.toDomain() }

  return Profile(
    id = profile.id,
    name = profile.name,
    rangedWeapons = weapons.filterIsInstance<RangedWeapon>(),
    meleeWeapons = weapons.filterIsInstance<MeleeWeapon>(),
    defensiveStats =
      DefensiveStats(
        toughness = profile.toughness,
        armorSave = profile.armorSave,
        invulnerableSave = profile.invulnerableSave,
        woundsPerModel = profile.woundsPerModel,
        feelNoPain = profile.feelNoPain,
      ),
  )
}

fun Profile.toEntity(): ProfileEntity =
  ProfileEntity(
    id = id,
    name = name,
    toughness = defensiveStats.toughness,
    armorSave = defensiveStats.armorSave,
    invulnerableSave = defensiveStats.invulnerableSave,
    woundsPerModel = defensiveStats.woundsPerModel,
    feelNoPain = defensiveStats.feelNoPain,
  )

fun WeaponEntity.toDomain(): Weapon {
  when (this.type) {
    WeaponEntity.WeaponType.RANGED -> return RangedWeapon(
      id = id,
      name = name,
      range = range ?: 0,
      attacks = attacks,
      skill = skill,
      strength = strength,
      armorPenetration = armorPenetration,
      damage = damage,
    )

    WeaponEntity.WeaponType.MELEE -> return MeleeWeapon(
      id = id,
      name = name,
      attacks = attacks,
      skill = skill,
      strength = strength,
      armorPenetration = armorPenetration,
      damage = damage,
    )
  }
}

fun Weapon.toEntity(profileId: Long): WeaponEntity =
  WeaponEntity(
    id = id,
    profileId = profileId,
    name = name,
    type =
      when (this) {
        is RangedWeapon -> WeaponEntity.WeaponType.RANGED
        is MeleeWeapon -> WeaponEntity.WeaponType.MELEE
      },
    attacks = attacks,
    skill = skill,
    strength = strength,
    armorPenetration = armorPenetration,
    damage = damage,
    range =
      when (this) {
        is RangedWeapon -> range
        else -> null
      },
  )
