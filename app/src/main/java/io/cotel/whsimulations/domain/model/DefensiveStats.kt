package io.cotel.whsimulations.domain.model

data class DefensiveStats(
  val toughness: Int,
  val armorSave: Int,
  val invulnerableSave: Int?,
  val woundsPerModel: Int,
  val feelNoPain: Int?,
)
