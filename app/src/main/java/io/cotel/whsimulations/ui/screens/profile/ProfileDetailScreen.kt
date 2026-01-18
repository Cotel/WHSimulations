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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import io.cotel.whsimulations.domain.model.MeleeWeapon
import io.cotel.whsimulations.domain.model.Profile
import io.cotel.whsimulations.domain.model.RangedWeapon
import io.cotel.whsimulations.ui.viewmodel.ProfileDetailUiState
import io.cotel.whsimulations.ui.viewmodel.ProfileDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileDetailScreen(
  profileId: Long,
  onNavigateBack: () -> Unit,
  onNavigateToEdit: () -> Unit,
  viewModel: ProfileDetailViewModel = hiltViewModel(),
) {
  val uiState by viewModel.uiState.collectAsState()
  var showDeleteDialog by remember { mutableStateOf(false) }

  LaunchedEffect(profileId) {
    viewModel.loadProfile(profileId)
  }

  LaunchedEffect(uiState) {
    if (uiState is ProfileDetailUiState.Deleted) {
      onNavigateBack()
    }
  }

  if (showDeleteDialog) {
    AlertDialog(
      onDismissRequest = { showDeleteDialog = false },
      title = { Text("Delete Profile") },
      text = { Text("Are you sure you want to delete this profile?") },
      confirmButton = {
        TextButton(
          onClick = {
            viewModel.deleteProfile()
            showDeleteDialog = false
          },
        ) {
          Text("Delete")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteDialog = false }) {
          Text("Cancel")
        }
      },
    )
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            when (val state = uiState) {
              is ProfileDetailUiState.Success -> state.profile.name
              else -> "Profile"
            },
          )
        },
        navigationIcon = {
          IconButton(onClick = onNavigateBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          if (uiState is ProfileDetailUiState.Success) {
            IconButton(onClick = onNavigateToEdit) {
              Icon(Icons.Default.Edit, contentDescription = "Edit")
            }
            IconButton(onClick = { showDeleteDialog = true }) {
              Icon(Icons.Default.Delete, contentDescription = "Delete")
            }
          }
        },
      )
    },
  ) { padding ->
    when (val state = uiState) {
      is ProfileDetailUiState.Loading -> {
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
      is ProfileDetailUiState.Error -> {
        Box(
          modifier =
            Modifier
              .fillMaxSize()
              .padding(padding),
          contentAlignment = Alignment.Center,
        ) {
          Text("Profile not found")
        }
      }
      is ProfileDetailUiState.Success -> {
        ProfileDetailContent(
          profile = state.profile,
          modifier = Modifier.padding(padding),
        )
      }
      is ProfileDetailUiState.Deleted -> {
        // Will navigate back
      }
    }
  }
}

@Composable
private fun ProfileDetailContent(
  profile: Profile,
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
    // Defensive Stats Section
    Card(modifier = Modifier.fillMaxWidth()) {
      Column(modifier = Modifier.padding(16.dp)) {
        Text(
          text = "Defensive Stats",
          style = MaterialTheme.typography.titleMedium,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          StatItem("T", profile.defensiveStats.toughness.toString())
          StatItem("Sv", "${profile.defensiveStats.armorSave}+")
          StatItem("Inv", profile.defensiveStats.invulnerableSave?.let { "$it+" } ?: "-")
          StatItem("W", profile.defensiveStats.woundsPerModel.toString())
          StatItem("FNP", profile.defensiveStats.feelNoPain?.let { "$it+" } ?: "-")
        }
      }
    }

    // Ranged Weapons Section
    if (profile.rangedWeapons.isNotEmpty()) {
      Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "Ranged Weapons",
            style = MaterialTheme.typography.titleMedium,
          )
          Spacer(modifier = Modifier.height(8.dp))
          profile.rangedWeapons.forEach { weapon ->
            RangedWeaponItem(weapon)
            Spacer(modifier = Modifier.height(8.dp))
          }
        }
      }
    }

    // Melee Weapons Section
    if (profile.meleeWeapons.isNotEmpty()) {
      Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "Melee Weapons",
            style = MaterialTheme.typography.titleMedium,
          )
          Spacer(modifier = Modifier.height(8.dp))
          profile.meleeWeapons.forEach { weapon ->
            MeleeWeaponItem(weapon)
            Spacer(modifier = Modifier.height(8.dp))
          }
        }
      }
    }
  }
}

@Composable
private fun StatItem(
  label: String,
  value: String,
) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.titleLarge,
    )
  }
}

@Composable
private fun RangedWeaponItem(weapon: RangedWeapon) {
  Column {
    Text(
      text = weapon.name,
      style = MaterialTheme.typography.bodyMedium,
    )
    Text(
      text =
        "Range ${weapon.range}\" | A:${weapon.attacks} BS:${weapon.skill}+" +
          " S:${weapon.strength} AP:${weapon.armorPenetration} D:${weapon.damage}",
      style = MaterialTheme.typography.bodySmall,
    )
  }
}

@Composable
private fun MeleeWeaponItem(weapon: MeleeWeapon) {
  Column {
    Text(
      text = weapon.name,
      style = MaterialTheme.typography.bodyMedium,
    )
    Text(
      text =
        "A:${weapon.attacks} WS:${weapon.skill}+ S:${weapon.strength}" +
          " AP:${weapon.armorPenetration} D:${weapon.damage}",
      style = MaterialTheme.typography.bodySmall,
    )
  }
}
