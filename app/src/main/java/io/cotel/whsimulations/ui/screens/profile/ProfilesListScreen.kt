package io.cotel.whsimulations.ui.screens.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import io.cotel.whsimulations.domain.model.Profile
import io.cotel.whsimulations.ui.viewmodel.ProfilesListUiState
import io.cotel.whsimulations.ui.viewmodel.ProfilesListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilesListScreen(
  onNavigateToDetail: (Long) -> Unit,
  onNavigateToCreate: () -> Unit,
  viewModel: ProfilesListViewModel = hiltViewModel(),
) {
  val uiState by viewModel.uiState.collectAsState()

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Profiles") },
      )
    },
    floatingActionButton = {
      FloatingActionButton(onClick = onNavigateToCreate) {
        Icon(Icons.Default.Add, contentDescription = "Add Profile")
      }
    },
  ) { padding ->
    when (val state = uiState) {
      is ProfilesListUiState.Loading -> {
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
      is ProfilesListUiState.Empty -> {
        Box(
          modifier =
            Modifier
              .fillMaxSize()
              .padding(padding),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "No profiles yet.\nTap + to create one.",
            style = MaterialTheme.typography.bodyLarge,
          )
        }
      }
      is ProfilesListUiState.Success -> {
        LazyColumn(
          modifier =
            Modifier
              .fillMaxSize()
              .padding(padding),
          verticalArrangement = Arrangement.spacedBy(8.dp),
          contentPadding = PaddingValues(16.dp),
        ) {
          items(state.profiles) { profile ->
            ProfileCard(
              profile = profile,
              onClick = { onNavigateToDetail(profile.id) },
            )
          }
        }
      }
    }
  }
}

@Composable
fun ProfileCard(
  profile: Profile,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier =
      modifier
        .fillMaxWidth()
        .clickable(onClick = onClick),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
    ) {
      Text(
        text = profile.name,
        style = MaterialTheme.typography.titleMedium,
      )
      Row(
        modifier = Modifier.padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        StatChip("T${profile.defensiveStats.toughness}")
        StatChip("${profile.defensiveStats.armorSave}+")
        profile.defensiveStats.invulnerableSave?.let {
          StatChip("$it++")
        }
        StatChip("${profile.defensiveStats.woundsPerModel}W")
        profile.defensiveStats.feelNoPain?.let {
          StatChip("$it+++")
        }
      }
      Row(
        modifier = Modifier.padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (profile.rangedWeapons.isNotEmpty()) {
          Text(
            text = "${profile.rangedWeapons.size} ranged",
            style = MaterialTheme.typography.bodySmall,
          )
        }
        if (profile.meleeWeapons.isNotEmpty()) {
          Text(
            text = "${profile.meleeWeapons.size} melee",
            style = MaterialTheme.typography.bodySmall,
          )
        }
      }
    }
  }
}

@Composable
private fun StatChip(text: String) {
  Text(
    text = text,
    style = MaterialTheme.typography.labelMedium,
  )
}
