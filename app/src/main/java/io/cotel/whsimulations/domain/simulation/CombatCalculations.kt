package io.cotel.whsimulations.domain.simulation

object CombatCalculations {
  fun getWoundRoll(
    strength: Int,
    toughness: Int,
  ): Int =
    when {
      strength >= toughness * 2 -> 2
      strength > toughness -> 3
      strength * 2 <= toughness -> 6
      strength < toughness -> 5
      else -> 4
    }

  fun getEffectiveSave(
    armorSave: Int,
    armorPenetration: Int,
    invulnerableSave: Int?,
  ): Int? {
    val modifiedArmorSave = armorSave - armorPenetration

    return when {
      invulnerableSave == null -> {
        if (modifiedArmorSave <= 6) modifiedArmorSave else null
      }
      modifiedArmorSave > 6 -> invulnerableSave
      else -> minOf(modifiedArmorSave, invulnerableSave)
    }
  }

  fun passesFeelNoPain(fnpValue: Int?): Boolean {
    if (fnpValue == null) return false
    return DiceRoller.rollD6() >= fnpValue
  }
}
