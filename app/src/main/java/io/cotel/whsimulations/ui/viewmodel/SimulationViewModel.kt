package io.cotel.whsimulations.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.cotel.whsimulations.data.repository.ProfileRepository
import io.cotel.whsimulations.domain.model.Profile
import io.cotel.whsimulations.domain.simulation.CombatSimulator
import io.cotel.whsimulations.domain.simulation.SimulationResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

enum class AttackMode {
  RANGED,
  MELEE,
}

data class WeaponSelection(
  val weaponName: String,
  val weaponIndex: Int,
  val quantity: Int,
)

sealed interface SimulationUiState {
  data object Loading : SimulationUiState

  data class Ready(
    val profiles: List<Profile>,
    val selectedAttacker: Profile?,
    val selectedDefender: Profile?,
    val defenderCount: String,
    val attackMode: AttackMode,
    val weaponSelections: List<WeaponSelection>,
    val result: SimulationResult?,
    val isSimulating: Boolean,
  ) : SimulationUiState
}

@HiltViewModel
class SimulationViewModel
  @Inject
  constructor(
    profileRepository: ProfileRepository,
    private val combatSimulator: CombatSimulator,
  ) : ViewModel() {
    private val _uiState = MutableStateFlow<SimulationUiState>(SimulationUiState.Loading)
    val uiState: StateFlow<SimulationUiState> = _uiState.asStateFlow()

    init {
      viewModelScope.launch {
        profileRepository
          .getAllProfiles()
          .collect { profiles ->
            _uiState.update { currentState ->
              when (currentState) {
                is SimulationUiState.Loading ->
                  SimulationUiState.Ready(
                    profiles = profiles,
                    selectedAttacker = null,
                    selectedDefender = null,
                    defenderCount = "1",
                    attackMode = AttackMode.RANGED,
                    weaponSelections = emptyList(),
                    result = null,
                    isSimulating = false,
                  )

                is SimulationUiState.Ready -> currentState.copy(profiles = profiles)
              }
            }
          }
      }
    }

    fun selectAttacker(profile: Profile) {
      updateReadyState { state ->
        val weaponSelections = getWeaponSelections(profile, state.attackMode)
        state.copy(
          selectedAttacker = profile,
          weaponSelections = weaponSelections,
          result = null,
        )
      }
    }

    fun selectDefender(profile: Profile) {
      updateReadyState { state ->
        state.copy(
          selectedDefender = profile,
          result = null,
        )
      }
    }

    fun updateDefenderCount(count: String) {
      updateReadyState { state ->
        state.copy(
          defenderCount = count,
          result = null,
        )
      }
    }

    fun setAttackMode(mode: AttackMode) {
      updateReadyState { state ->
        val weaponSelections =
          state.selectedAttacker?.let {
            getWeaponSelections(it, mode)
          } ?: emptyList()
        state.copy(
          attackMode = mode,
          weaponSelections = weaponSelections,
          result = null,
        )
      }
    }

    fun updateWeaponQuantity(
      index: Int,
      quantity: Int,
    ) {
      updateReadyState { state ->
        state.copy(
          weaponSelections =
            state.weaponSelections.toMutableList().apply {
              set(index, get(index).copy(quantity = quantity))
            },
          result = null,
        )
      }
    }

    fun runSimulation() {
      val currentState = (_uiState.value as? SimulationUiState.Ready) ?: return
      val attacker = currentState.selectedAttacker ?: return
      val defender = currentState.selectedDefender ?: return
      val defenderCount = currentState.defenderCount.toIntOrNull() ?: return

      updateReadyState { it.copy(isSimulating = true) }

      viewModelScope.launch {
        val weapons =
          currentState.weaponSelections
            .filter { it.quantity > 0 }
            .map { selection ->
              when (currentState.attackMode) {
                AttackMode.RANGED -> {
                  val weapon = attacker.rangedWeapons[selection.weaponIndex]
                  combatSimulator.createWeaponAttack(weapon, selection.quantity)
                }

                AttackMode.MELEE -> {
                  val weapon = attacker.meleeWeapons[selection.weaponIndex]
                  combatSimulator.createWeaponAttack(weapon, selection.quantity)
                }
              }
            }

        val result =
          withContext(Dispatchers.Default) {
            combatSimulator.simulate(
              weapons = weapons,
              defenderStats = defender.defensiveStats,
              defenderCount = defenderCount,
            )
          }

        updateReadyState { state ->
          state.copy(
            result = result,
            isSimulating = false,
          )
        }
      }
    }

    private fun getWeaponSelections(
      profile: Profile,
      mode: AttackMode,
    ): List<WeaponSelection> =
      when (mode) {
        AttackMode.RANGED ->
          profile.rangedWeapons.mapIndexed { index, weapon ->
            WeaponSelection(
              weaponName = weapon.name,
              weaponIndex = index,
              quantity = 0,
            )
          }

        AttackMode.MELEE ->
          profile.meleeWeapons.mapIndexed { index, weapon ->
            WeaponSelection(
              weaponName = weapon.name,
              weaponIndex = index,
              quantity = 0,
            )
          }
      }

    private fun updateReadyState(update: (SimulationUiState.Ready) -> SimulationUiState.Ready) {
      _uiState.update { currentState ->
        when (currentState) {
          is SimulationUiState.Ready -> update(currentState)
          else -> currentState
        }
      }
    }
  }
