package io.cotel.whsimulations.domain.simulation

import io.cotel.whsimulations.domain.model.DefensiveStats
import io.cotel.whsimulations.domain.model.Weapon
import javax.inject.Inject
import javax.inject.Singleton

data class WeaponAttack(
  val weapon: Weapon,
  val quantity: Int,
)

@Singleton
class CombatSimulator
  @Inject
  constructor() {
    companion object {
      const val DEFAULT_ITERATIONS = 1000
    }

    fun simulate(
      weapons: List<WeaponAttack>,
      defenderStats: DefensiveStats,
      defenderCount: Int,
      iterations: Int = DEFAULT_ITERATIONS,
    ): SimulationResult {
      val totalWoundsPool = defenderCount * defenderStats.woundsPerModel

      val weaponResults = mutableListOf<WeaponSimulationResult>()
      val totalKillsPerIteration = mutableListOf<Int>()
      var timesWipedUnit = 0

      repeat(iterations) {
        var remainingWounds = totalWoundsPool
        var totalKills = 0
        var currentModelWounds = defenderStats.woundsPerModel

        val iterationWeaponResults =
          weapons.map { weapon ->
            simulateWeaponAttack(weapon, defenderStats)
          }

        for (weaponResult in iterationWeaponResults) {
          for (damagePoint in 1..weaponResult.totalDamage) {
            if (remainingWounds <= 0) break

            val damageBlocked = CombatCalculations.passesFeelNoPain(defenderStats.feelNoPain)
            if (!damageBlocked) {
              currentModelWounds--
              remainingWounds--

              if (currentModelWounds <= 0) {
                totalKills++
                currentModelWounds = defenderStats.woundsPerModel
              }
            }
          }
        }

        totalKillsPerIteration.add(totalKills)
        if (remainingWounds <= 0) {
          timesWipedUnit++
        }
      }

      val allIterationResults =
        weapons.map { attack ->
          val hitsDistribution = mutableMapOf<Int, Int>()
          val woundsDistribution = mutableMapOf<Int, Int>()
          val unsavedWoundsDistribution = mutableMapOf<Int, Int>()
          val damageDistribution = mutableMapOf<Int, Int>()

          var totalHits = 0
          var totalWounds = 0
          var totalUnsavedWounds = 0
          var totalDamage = 0

          repeat(iterations) {
            val result = simulateWeaponAttack(attack, defenderStats)

            hitsDistribution[result.hits] = hitsDistribution.getOrDefault(result.hits, 0) + 1
            woundsDistribution[result.wounds] =
              woundsDistribution.getOrDefault(result.wounds, 0) + 1
            unsavedWoundsDistribution[result.unsavedWounds] =
              unsavedWoundsDistribution.getOrDefault(result.unsavedWounds, 0) + 1
            damageDistribution[result.totalDamage] =
              damageDistribution.getOrDefault(result.totalDamage, 0) + 1

            totalHits += result.hits
            totalWounds += result.wounds
            totalUnsavedWounds += result.unsavedWounds
            totalDamage += result.totalDamage
          }

          WeaponSimulationResult(
            weaponName = attack.weapon.name,
            averageHits = totalHits.toDouble() / iterations,
            averageWounds = totalWounds.toDouble() / iterations,
            averageUnsavedWounds = totalUnsavedWounds.toDouble() / iterations,
            averageDamageDealt = totalDamage.toDouble() / iterations,
            hitsDistribution = hitsDistribution,
            woundsDistribution = woundsDistribution,
            unsavedWoundsDistribution = unsavedWoundsDistribution,
            damageDistribution = damageDistribution,
          )
        }

      return SimulationResult(
        expectedDeadMiniatures = totalKillsPerIteration.average(),
        percentToKillUnit = (timesWipedUnit.toDouble() / iterations) * 100,
        weaponResults = allIterationResults,
      )
    }

    private data class SingleWeaponResult(
      val hits: Int,
      val wounds: Int,
      val unsavedWounds: Int,
      val totalDamage: Int,
    )

    private fun simulateWeaponAttack(
      attack: WeaponAttack,
      defenderStats: DefensiveStats,
    ): SingleWeaponResult {
      var totalAttacks = 0
      repeat(attack.quantity) {
        totalAttacks += DiceRoller.parseAndRoll(attack.weapon.attacks)
      }

      var hits = 0
      repeat(totalAttacks) {
        if (DiceRoller.rollD6() >= attack.weapon.skill) {
          hits++
        }
      }

      val woundTarget = CombatCalculations.getWoundRoll(attack.weapon.strength, defenderStats.toughness)
      var wounds = 0
      repeat(hits) {
        if (DiceRoller.rollD6() >= woundTarget) {
          wounds++
        }
      }

      val effectiveSave =
        CombatCalculations.getEffectiveSave(
          defenderStats.armorSave,
          attack.weapon.armorPenetration,
          defenderStats.invulnerableSave,
        )

      var unsavedWounds = 0
      repeat(wounds) {
        val saveRoll = DiceRoller.rollD6()
        if (effectiveSave == null || saveRoll < effectiveSave) {
          unsavedWounds++
        }
      }

      var totalDamage = 0
      repeat(unsavedWounds) {
        totalDamage += DiceRoller.parseAndRoll(attack.weapon.damage)
      }

      return SingleWeaponResult(
        hits = hits,
        wounds = wounds,
        unsavedWounds = unsavedWounds,
        totalDamage = totalDamage,
      )
    }

    fun createWeaponAttack(
      weapon: Weapon,
      quantity: Int,
    ): WeaponAttack =
      WeaponAttack(
        weapon = weapon,
        quantity = quantity,
      )
  }
