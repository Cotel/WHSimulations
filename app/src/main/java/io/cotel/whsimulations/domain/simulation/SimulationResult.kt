package io.cotel.whsimulations.domain.simulation

data class SimulationResult(
  val expectedDeadMiniatures: Double,
  val percentToKillUnit: Double,
  val weaponResults: List<WeaponSimulationResult>,
)

data class WeaponSimulationResult(
  val weaponName: String,
  val averageHits: Double,
  val averageWounds: Double,
  val averageUnsavedWounds: Double,
  val averageDamageDealt: Double,
  val hitsDistribution: Map<Int, Int>,
  val woundsDistribution: Map<Int, Int>,
  val unsavedWoundsDistribution: Map<Int, Int>,
  val damageDistribution: Map<Int, Int>,
)
