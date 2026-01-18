package io.cotel.whsimulations.ui.screens.simulation

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import io.cotel.whsimulations.domain.model.Profile
import io.cotel.whsimulations.domain.simulation.SimulationResult
import io.cotel.whsimulations.domain.simulation.WeaponSimulationResult
import io.cotel.whsimulations.ui.viewmodel.AttackMode
import io.cotel.whsimulations.ui.viewmodel.SimulationUiState
import io.cotel.whsimulations.ui.viewmodel.SimulationViewModel
import io.cotel.whsimulations.ui.viewmodel.WeaponSelection

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimulationScreen(viewModel: SimulationViewModel = hiltViewModel()) {
  val uiState by viewModel.uiState.collectAsState()

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Combat Simulation") },
      )
    },
  ) { padding ->
    when (val state = uiState) {
      is SimulationUiState.Loading -> {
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
      is SimulationUiState.Ready -> {
        SimulationContent(
          profiles = state.profiles,
          selectedAttacker = state.selectedAttacker,
          selectedDefender = state.selectedDefender,
          defenderCount = state.defenderCount,
          attackMode = state.attackMode,
          weaponSelections = state.weaponSelections,
          result = state.result,
          isSimulating = state.isSimulating,
          onAttackerSelected = viewModel::selectAttacker,
          onDefenderSelected = viewModel::selectDefender,
          onDefenderCountChange = viewModel::updateDefenderCount,
          onAttackModeChange = viewModel::setAttackMode,
          onWeaponQuantityChange = viewModel::updateWeaponQuantity,
          onSimulate = viewModel::runSimulation,
          modifier = Modifier.padding(padding),
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SimulationContent(
  profiles: List<Profile>,
  selectedAttacker: Profile?,
  selectedDefender: Profile?,
  defenderCount: String,
  attackMode: AttackMode,
  weaponSelections: List<WeaponSelection>,
  result: SimulationResult?,
  isSimulating: Boolean,
  onAttackerSelected: (Profile) -> Unit,
  onDefenderSelected: (Profile) -> Unit,
  onDefenderCountChange: (String) -> Unit,
  onAttackModeChange: (AttackMode) -> Unit,
  onWeaponQuantityChange: (Int, Int) -> Unit,
  onSimulate: () -> Unit,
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
    // Attacker Selection
    ProfileDropdown(
      label = "Attacker",
      profiles = profiles,
      selectedProfile = selectedAttacker,
      onProfileSelected = onAttackerSelected,
    )

    // Defender Selection
    ProfileDropdown(
      label = "Defender",
      profiles = profiles,
      selectedProfile = selectedDefender,
      onProfileSelected = onDefenderSelected,
    )

    // Defender Count
    OutlinedTextField(
      value = defenderCount,
      onValueChange = onDefenderCountChange,
      label = { Text("Number of Defending Models") },
      modifier = Modifier.fillMaxWidth(),
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
      singleLine = true,
    )

    // Attack Mode
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
      SegmentedButton(
        selected = attackMode == AttackMode.RANGED,
        onClick = { onAttackModeChange(AttackMode.RANGED) },
        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
      ) {
        Text("Shooting")
      }
      SegmentedButton(
        selected = attackMode == AttackMode.MELEE,
        onClick = { onAttackModeChange(AttackMode.MELEE) },
        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
      ) {
        Text("Melee")
      }
    }

    // Weapon Selections
    if (weaponSelections.isNotEmpty()) {
      Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "Weapons",
            style = MaterialTheme.typography.titleMedium,
          )
          Spacer(modifier = Modifier.height(8.dp))
          weaponSelections.forEachIndexed { index, selection ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = selection.weaponName,
                modifier = Modifier.weight(1f),
              )
              OutlinedTextField(
                value = selection.quantity.toString(),
                onValueChange = { newValue ->
                  newValue.toIntOrNull()?.let { qty ->
                    onWeaponQuantityChange(index, qty)
                  }
                },
                modifier = Modifier.width(80.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
              )
            }
          }
        }
      }
    }

    // Simulate Button
    Button(
      onClick = onSimulate,
      modifier = Modifier.fillMaxWidth(),
      enabled =
        !isSimulating &&
          selectedAttacker != null &&
          selectedDefender != null &&
          weaponSelections.any { it.quantity > 0 },
    ) {
      if (isSimulating) {
        CircularProgressIndicator(modifier = Modifier.width(24.dp))
      } else {
        Text("Simulate (1000 rolls)")
      }
    }

    // Results
    result?.let { simResult ->
      SimulationResultsSection(result = simResult)
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileDropdown(
  label: String,
  profiles: List<Profile>,
  selectedProfile: Profile?,
  onProfileSelected: (Profile) -> Unit,
) {
  var expanded by remember { mutableStateOf(false) }

  ExposedDropdownMenuBox(
    expanded = expanded,
    onExpandedChange = { expanded = it },
  ) {
    OutlinedTextField(
      value = selectedProfile?.name ?: "",
      onValueChange = {},
      readOnly = true,
      label = { Text(label) },
      trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
      modifier =
        Modifier
          .fillMaxWidth()
          .menuAnchor(MenuAnchorType.PrimaryNotEditable),
    )
    ExposedDropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
    ) {
      profiles.forEach { profile ->
        DropdownMenuItem(
          text = { Text(profile.name) },
          onClick = {
            onProfileSelected(profile)
            expanded = false
          },
        )
      }
    }
  }
}

@Composable
private fun SimulationResultsSection(result: SimulationResult) {
  Card(modifier = Modifier.fillMaxWidth()) {
    Column(modifier = Modifier.padding(16.dp)) {
      Text(
        text = "Results Summary",
        style = MaterialTheme.typography.titleMedium,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text("Expected kills: %.2f".format(result.expectedDeadMiniatures))
      Text("Chance to wipe unit: %.1f%%".format(result.percentToKillUnit))
    }
  }

  result.weaponResults.forEach { weaponResult ->
    WeaponResultCard(weaponResult = weaponResult)
  }
}

@Composable
private fun WeaponResultCard(weaponResult: WeaponSimulationResult) {
  Card(modifier = Modifier.fillMaxWidth()) {
    Column(modifier = Modifier.padding(16.dp)) {
      Text(
        text = weaponResult.weaponName,
        style = MaterialTheme.typography.titleSmall,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text("Avg Hits: %.2f".format(weaponResult.averageHits))
      Text("Avg Wounds: %.2f".format(weaponResult.averageWounds))
      Text("Avg Unsaved: %.2f".format(weaponResult.averageUnsavedWounds))
      Text("Avg Damage: %.2f".format(weaponResult.averageDamageDealt))

      Spacer(modifier = Modifier.height(8.dp))
      Text("Damage Distribution:", style = MaterialTheme.typography.labelMedium)
      HorizontalBarChart(
        data = weaponResult.damageDistribution,
        modifier =
          Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
      )
    }
  }
}

@Composable
fun HorizontalBarChart(
  data: Map<Int, Int>,
  modifier: Modifier = Modifier,
) {
  if (data.isEmpty()) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
      Text("No data", style = MaterialTheme.typography.bodySmall)
    }
    return
  }

  val maxValue = data.values.maxOrNull() ?: 1
  val sortedData = data.toSortedMap()

  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    sortedData.entries.take(10).forEach { (key, value) ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "$key",
          style = MaterialTheme.typography.labelSmall,
          modifier = Modifier.width(24.dp),
        )
        Box(
          modifier =
            Modifier
              .weight(1f)
              .height(12.dp),
        ) {
          Box(
            modifier =
              Modifier
                .fillMaxWidth(fraction = value.toFloat() / maxValue)
                .height(12.dp)
                .then(
                  Modifier.padding(end = 4.dp),
                ),
          ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
              drawRect(
                color = Color(0xFF6200EE),
              )
            }
          }
        }
      }
    }
  }
}
