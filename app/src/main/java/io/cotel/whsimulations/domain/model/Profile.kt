package io.cotel.whsimulations.domain.model

data class Profile(
  val id: Long = 0,
  val name: String,
  val rangedWeapons: List<RangedWeapon> = emptyList(),
  val meleeWeapons: List<MeleeWeapon> = emptyList(),
  val defensiveStats: DefensiveStats,
)
