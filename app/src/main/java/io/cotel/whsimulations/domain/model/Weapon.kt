package io.cotel.whsimulations.domain.model

sealed class Weapon {
  abstract val id: Long
  abstract val name: String
  abstract val attacks: String
  abstract val skill: Int
  abstract val strength: Int
  abstract val armorPenetration: Int
  abstract val damage: String
}

data class RangedWeapon(
  override val id: Long = 0,
  override val name: String,
  override val attacks: String,
  override val skill: Int,
  override val strength: Int,
  override val armorPenetration: Int,
  override val damage: String,
  val range: Int,
) : Weapon()

data class MeleeWeapon(
  override val id: Long = 0,
  override val name: String,
  override val attacks: String,
  override val skill: Int,
  override val strength: Int,
  override val armorPenetration: Int,
  override val damage: String,
) : Weapon()
