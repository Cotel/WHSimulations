package io.cotel.whsimulations.domain.simulation

import kotlin.random.Random

object DiceRoller {
  private val dicePattern = Regex("""^(\d+)?[Dd](\d+)([+-]\d+)?$""")
  private val constantPattern = Regex("""^(\d+)$""")

  fun parseAndRoll(expression: String): Int {
    val trimmed = expression.trim().uppercase()

    // Check for constant value
    constantPattern.matchEntire(trimmed)?.let { match ->
      return match.groupValues[1].toInt()
    }

    // Check for dice expression
    dicePattern.matchEntire(trimmed)?.let { match ->
      val numDice = match.groupValues[1].ifEmpty { "1" }.toInt()
      val dieSize = match.groupValues[2].toInt()
      val modifier = match.groupValues[3].ifEmpty { "0" }.toInt()

      var total = 0
      repeat(numDice) {
        total += Random.nextInt(1, dieSize + 1)
      }
      return maxOf(0, total + modifier)
    }

    // If nothing matches, try to parse as constant
    return trimmed.toIntOrNull() ?: 1
  }

  fun rollD6(): Int = Random.nextInt(1, 7)

  fun rollWithRerolls(
    targetValue: Int,
    rerollOnes: Boolean = false,
    rerollAll: Boolean = false,
  ): Boolean {
    var roll = rollD6()

    if (rerollAll && roll < targetValue) {
      roll = rollD6()
    } else if (rerollOnes && roll == 1) {
      roll = rollD6()
    }

    return roll >= targetValue
  }
}
