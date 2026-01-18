package io.cotel.whsimulations.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import io.cotel.whsimulations.ui.viewmodel.MeleeWeaponFormState
import io.cotel.whsimulations.ui.viewmodel.ProfileFormUiState
import io.cotel.whsimulations.ui.viewmodel.ProfileFormViewModel
import io.cotel.whsimulations.ui.viewmodel.RangedWeaponFormState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileFormScreen(
  profileId: Long?,
  onNavigateBack: () -> Unit,
  viewModel: ProfileFormViewModel = hiltViewModel(),
) {
  val uiState by viewModel.uiState.collectAsState()
  val formState by viewModel.formState.collectAsState()

  LaunchedEffect(profileId) {
    if (profileId != null) {
      viewModel.loadProfile(profileId)
    }
  }

  LaunchedEffect(uiState) {
    if (uiState is ProfileFormUiState.Saved) {
      onNavigateBack()
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text(if (profileId == null) "New Profile" else "Edit Profile") },
        navigationIcon = {
          IconButton(onClick = onNavigateBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
      )
    },
  ) { padding ->
    when (uiState) {
      is ProfileFormUiState.Loading -> {
        Box(
          modifier =
            Modifier
              .fillMaxSize()
              .padding(padding),
          contentAlignment = Alignment.Center,
        ) {
          CircularProgressIndicator()
        }
      }
      else -> {
        ProfileFormContent(
          formState = formState,
          onNameChange = viewModel::updateName,
          onToughnessChange = viewModel::updateToughness,
          onArmorSaveChange = viewModel::updateArmorSave,
          onInvulnerableSaveChange = viewModel::updateInvulnerableSave,
          onWoundsChange = viewModel::updateWounds,
          onFeelNoPainChange = viewModel::updateFeelNoPain,
          onAddRangedWeapon = viewModel::addRangedWeapon,
          onUpdateRangedWeapon = viewModel::updateRangedWeapon,
          onRemoveRangedWeapon = viewModel::removeRangedWeapon,
          onAddMeleeWeapon = viewModel::addMeleeWeapon,
          onUpdateMeleeWeapon = viewModel::updateMeleeWeapon,
          onRemoveMeleeWeapon = viewModel::removeMeleeWeapon,
          onSave = viewModel::saveProfile,
          isSaving = uiState is ProfileFormUiState.Saving,
          modifier = Modifier.padding(padding),
        )
      }
    }
  }
}

@Composable
private fun ProfileFormContent(
  formState: ProfileFormState,
  onNameChange: (String) -> Unit,
  onToughnessChange: (String) -> Unit,
  onArmorSaveChange: (String) -> Unit,
  onInvulnerableSaveChange: (String) -> Unit,
  onWoundsChange: (String) -> Unit,
  onFeelNoPainChange: (String) -> Unit,
  onAddRangedWeapon: () -> Unit,
  onUpdateRangedWeapon: (Int, RangedWeaponFormState) -> Unit,
  onRemoveRangedWeapon: (Int) -> Unit,
  onAddMeleeWeapon: () -> Unit,
  onUpdateMeleeWeapon: (Int, MeleeWeaponFormState) -> Unit,
  onRemoveMeleeWeapon: (Int) -> Unit,
  onSave: () -> Unit,
  isSaving: Boolean,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Name
    OutlinedTextField(
      value = formState.name,
      onValueChange = onNameChange,
      label = { Text("Profile Name") },
      modifier = Modifier.fillMaxWidth(),
      singleLine = true,
    )

    // Defensive Stats
    Card(modifier = Modifier.fillMaxWidth()) {
      Column(modifier = Modifier.padding(16.dp)) {
        Text(
          text = "Defensive Stats",
          style = MaterialTheme.typography.titleMedium,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          StatInputField(
            value = formState.toughness,
            onValueChange = onToughnessChange,
            label = "T",
            modifier = Modifier.weight(1f),
          )
          StatInputField(
            value = formState.armorSave,
            onValueChange = onArmorSaveChange,
            label = "Sv",
            modifier = Modifier.weight(1f),
          )
          StatInputField(
            value = formState.invulnerableSave,
            onValueChange = onInvulnerableSaveChange,
            label = "Inv",
            modifier = Modifier.weight(1f),
          )
          StatInputField(
            value = formState.wounds,
            onValueChange = onWoundsChange,
            label = "W",
            modifier = Modifier.weight(1f),
          )
          StatInputField(
            value = formState.feelNoPain,
            onValueChange = onFeelNoPainChange,
            label = "FNP",
            modifier = Modifier.weight(1f),
          )
        }
      }
    }

    // Ranged Weapons
    Card(modifier = Modifier.fillMaxWidth()) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Ranged Weapons",
            style = MaterialTheme.typography.titleMedium,
          )
          IconButton(onClick = onAddRangedWeapon) {
            Icon(Icons.Default.Add, contentDescription = "Add Ranged Weapon")
          }
        }
        formState.rangedWeapons.forEachIndexed { index, weapon ->
          RangedWeaponFormSection(
            weapon = weapon,
            onUpdate = { onUpdateRangedWeapon(index, it) },
            onRemove = { onRemoveRangedWeapon(index) },
          )
          Spacer(modifier = Modifier.height(8.dp))
        }
      }
    }

    // Melee Weapons
    Card(modifier = Modifier.fillMaxWidth()) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Melee Weapons",
            style = MaterialTheme.typography.titleMedium,
          )
          IconButton(onClick = onAddMeleeWeapon) {
            Icon(Icons.Default.Add, contentDescription = "Add Melee Weapon")
          }
        }
        formState.meleeWeapons.forEachIndexed { index, weapon ->
          MeleeWeaponFormSection(
            weapon = weapon,
            onUpdate = { onUpdateMeleeWeapon(index, it) },
            onRemove = { onRemoveMeleeWeapon(index) },
          )
          Spacer(modifier = Modifier.height(8.dp))
        }
      }
    }

    // Save Button
    Button(
      onClick = onSave,
      modifier = Modifier.fillMaxWidth(),
      enabled = !isSaving && formState.name.isNotBlank(),
    ) {
      if (isSaving) {
        CircularProgressIndicator(modifier = Modifier.width(24.dp))
      } else {
        Text("Save Profile")
      }
    }
  }
}

@Composable
fun StatInputField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  modifier: Modifier = Modifier,
) {
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label) },
    modifier = modifier,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    singleLine = true,
  )
}

@Composable
fun RangedWeaponFormSection(
  weapon: RangedWeaponFormState,
  onUpdate: (RangedWeaponFormState) -> Unit,
  onRemove: () -> Unit,
) {
  Card {
    Column(modifier = Modifier.padding(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedTextField(
          value = weapon.name,
          onValueChange = { onUpdate(weapon.copy(name = it)) },
          label = { Text("Name") },
          modifier = Modifier.weight(1f),
          singleLine = true,
        )
        IconButton(onClick = onRemove) {
          Icon(Icons.Default.Delete, contentDescription = "Remove")
        }
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        StatInputField(
          value = weapon.range,
          onValueChange = { onUpdate(weapon.copy(range = it)) },
          label = "Rng",
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = weapon.attacks,
          onValueChange = { onUpdate(weapon.copy(attacks = it)) },
          label = { Text("A") },
          modifier = Modifier.weight(1f),
          singleLine = true,
        )
        StatInputField(
          value = weapon.ballisticSkill,
          onValueChange = { onUpdate(weapon.copy(ballisticSkill = it)) },
          label = "BS",
          modifier = Modifier.weight(1f),
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        StatInputField(
          value = weapon.strength,
          onValueChange = { onUpdate(weapon.copy(strength = it)) },
          label = "S",
          modifier = Modifier.weight(1f),
        )
        StatInputField(
          value = weapon.armorPenetration,
          onValueChange = { onUpdate(weapon.copy(armorPenetration = it)) },
          label = "AP",
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = weapon.damage,
          onValueChange = { onUpdate(weapon.copy(damage = it)) },
          label = { Text("D") },
          modifier = Modifier.weight(1f),
          singleLine = true,
        )
      }
    }
  }
}

@Composable
fun MeleeWeaponFormSection(
  weapon: MeleeWeaponFormState,
  onUpdate: (MeleeWeaponFormState) -> Unit,
  onRemove: () -> Unit,
) {
  Card {
    Column(modifier = Modifier.padding(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedTextField(
          value = weapon.name,
          onValueChange = { onUpdate(weapon.copy(name = it)) },
          label = { Text("Name") },
          modifier = Modifier.weight(1f),
          singleLine = true,
        )
        IconButton(onClick = onRemove) {
          Icon(Icons.Default.Delete, contentDescription = "Remove")
        }
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        OutlinedTextField(
          value = weapon.attacks,
          onValueChange = { onUpdate(weapon.copy(attacks = it)) },
          label = { Text("A") },
          modifier = Modifier.weight(1f),
          singleLine = true,
        )
        StatInputField(
          value = weapon.weaponSkill,
          onValueChange = { onUpdate(weapon.copy(weaponSkill = it)) },
          label = "WS",
          modifier = Modifier.weight(1f),
        )
        StatInputField(
          value = weapon.strength,
          onValueChange = { onUpdate(weapon.copy(strength = it)) },
          label = "S",
          modifier = Modifier.weight(1f),
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        StatInputField(
          value = weapon.armorPenetration,
          onValueChange = { onUpdate(weapon.copy(armorPenetration = it)) },
          label = "AP",
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = weapon.damage,
          onValueChange = { onUpdate(weapon.copy(damage = it)) },
          label = { Text("D") },
          modifier = Modifier.weight(1f),
          singleLine = true,
        )
      }
    }
  }
}

data class ProfileFormState(
  val name: String = "",
  val toughness: String = "",
  val armorSave: String = "",
  val invulnerableSave: String = "",
  val wounds: String = "",
  val feelNoPain: String = "",
  val rangedWeapons: List<RangedWeaponFormState> = emptyList(),
  val meleeWeapons: List<MeleeWeaponFormState> = emptyList(),
)
