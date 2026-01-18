package io.cotel.whsimulations.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.cotel.whsimulations.data.repository.ProfileRepository
import io.cotel.whsimulations.domain.model.DefensiveStats
import io.cotel.whsimulations.domain.model.MeleeWeapon
import io.cotel.whsimulations.domain.model.Profile
import io.cotel.whsimulations.domain.model.RangedWeapon
import io.cotel.whsimulations.ui.screens.profile.ProfileFormState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ProfileFormUiState {
  data object Idle : ProfileFormUiState

  data object Loading : ProfileFormUiState

  data object Saving : ProfileFormUiState

  data object Saved : ProfileFormUiState
}

data class RangedWeaponFormState(
  val name: String = "",
  val range: String = "",
  val attacks: String = "",
  val ballisticSkill: String = "",
  val strength: String = "",
  val armorPenetration: String = "",
  val damage: String = "",
)

data class MeleeWeaponFormState(
  val name: String = "",
  val attacks: String = "",
  val weaponSkill: String = "",
  val strength: String = "",
  val armorPenetration: String = "",
  val damage: String = "",
)

@HiltViewModel
class ProfileFormViewModel
  @Inject
  constructor(
    private val profileRepository: ProfileRepository,
  ) : ViewModel() {
    private val _uiState = MutableStateFlow<ProfileFormUiState>(ProfileFormUiState.Idle)
    val uiState: StateFlow<ProfileFormUiState> = _uiState.asStateFlow()

    private val _formState = MutableStateFlow(ProfileFormState())
    val formState: StateFlow<ProfileFormState> = _formState.asStateFlow()

    private var editingProfileId: Long? = null

    fun loadProfile(profileId: Long) {
      _uiState.value = ProfileFormUiState.Loading
      editingProfileId = profileId

      viewModelScope.launch {
        val profile = profileRepository.getProfileById(profileId)
        if (profile != null) {
          _formState.value =
            ProfileFormState(
              name = profile.name,
              toughness = profile.defensiveStats.toughness.toString(),
              armorSave = profile.defensiveStats.armorSave.toString(),
              invulnerableSave = profile.defensiveStats.invulnerableSave?.toString() ?: "",
              wounds = profile.defensiveStats.woundsPerModel.toString(),
              feelNoPain = profile.defensiveStats.feelNoPain?.toString() ?: "",
              rangedWeapons =
                profile.rangedWeapons.map { weapon ->
                  RangedWeaponFormState(
                    name = weapon.name,
                    range = weapon.range.toString(),
                    attacks = weapon.attacks,
                    ballisticSkill = weapon.skill.toString(),
                    strength = weapon.strength.toString(),
                    armorPenetration = weapon.armorPenetration.toString(),
                    damage = weapon.damage,
                  )
                },
              meleeWeapons =
                profile.meleeWeapons.map { weapon ->
                  MeleeWeaponFormState(
                    name = weapon.name,
                    attacks = weapon.attacks,
                    weaponSkill = weapon.skill.toString(),
                    strength = weapon.strength.toString(),
                    armorPenetration = weapon.armorPenetration.toString(),
                    damage = weapon.damage,
                  )
                },
            )
        }
        _uiState.value = ProfileFormUiState.Idle
      }
    }

    fun updateName(name: String) {
      _formState.update { it.copy(name = name) }
    }

    fun updateToughness(value: String) {
      _formState.update { it.copy(toughness = value) }
    }

    fun updateArmorSave(value: String) {
      _formState.update { it.copy(armorSave = value) }
    }

    fun updateInvulnerableSave(value: String) {
      _formState.update { it.copy(invulnerableSave = value) }
    }

    fun updateWounds(value: String) {
      _formState.update { it.copy(wounds = value) }
    }

    fun updateFeelNoPain(value: String) {
      _formState.update { it.copy(feelNoPain = value) }
    }

    fun addRangedWeapon() {
      _formState.update {
        it.copy(rangedWeapons = it.rangedWeapons + RangedWeaponFormState())
      }
    }

    fun updateRangedWeapon(
      index: Int,
      weapon: RangedWeaponFormState,
    ) {
      _formState.update {
        it.copy(
          rangedWeapons =
            it.rangedWeapons.toMutableList().apply {
              set(index, weapon)
            },
        )
      }
    }

    fun removeRangedWeapon(index: Int) {
      _formState.update {
        it.copy(
          rangedWeapons =
            it.rangedWeapons.toMutableList().apply {
              removeAt(index)
            },
        )
      }
    }

    fun addMeleeWeapon() {
      _formState.update {
        it.copy(meleeWeapons = it.meleeWeapons + MeleeWeaponFormState())
      }
    }

    fun updateMeleeWeapon(
      index: Int,
      weapon: MeleeWeaponFormState,
    ) {
      _formState.update {
        it.copy(
          meleeWeapons =
            it.meleeWeapons.toMutableList().apply {
              set(index, weapon)
            },
        )
      }
    }

    fun removeMeleeWeapon(index: Int) {
      _formState.update {
        it.copy(
          meleeWeapons =
            it.meleeWeapons.toMutableList().apply {
              removeAt(index)
            },
        )
      }
    }

    fun saveProfile() {
      val state = _formState.value
      if (state.name.isBlank()) return

      _uiState.value = ProfileFormUiState.Saving

      viewModelScope.launch {
        val profile =
          Profile(
            id = editingProfileId ?: 0L,
            name = state.name,
            defensiveStats =
              DefensiveStats(
                toughness = state.toughness.toIntOrNull() ?: 4,
                armorSave = state.armorSave.toIntOrNull() ?: 4,
                invulnerableSave = state.invulnerableSave.toIntOrNull(),
                woundsPerModel = state.wounds.toIntOrNull() ?: 1,
                feelNoPain = state.feelNoPain.toIntOrNull(),
              ),
            rangedWeapons =
              state.rangedWeapons.mapNotNull { weapon ->
                if (weapon.name.isBlank()) return@mapNotNull null
                RangedWeapon(
                  name = weapon.name,
                  range = weapon.range.toIntOrNull() ?: 24,
                  attacks = weapon.attacks.ifBlank { "1" },
                  skill = weapon.ballisticSkill.toIntOrNull() ?: 4,
                  strength = weapon.strength.toIntOrNull() ?: 4,
                  armorPenetration = weapon.armorPenetration.toIntOrNull() ?: 0,
                  damage = weapon.damage.ifBlank { "1" },
                )
              },
            meleeWeapons =
              state.meleeWeapons.mapNotNull { weapon ->
                if (weapon.name.isBlank()) return@mapNotNull null
                MeleeWeapon(
                  name = weapon.name,
                  attacks = weapon.attacks.ifBlank { "1" },
                  skill = weapon.weaponSkill.toIntOrNull() ?: 4,
                  strength = weapon.strength.toIntOrNull() ?: 4,
                  armorPenetration = weapon.armorPenetration.toIntOrNull() ?: 0,
                  damage = weapon.damage.ifBlank { "1" },
                )
              },
          )

        profileRepository.saveProfile(profile)
        _uiState.value = ProfileFormUiState.Saved
      }
    }
  }
