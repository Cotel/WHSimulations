package io.cotel.whsimulations.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.cotel.whsimulations.data.repository.ProfileRepository
import io.cotel.whsimulations.domain.model.Profile
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

sealed interface ProfilesListUiState {
  data object Loading : ProfilesListUiState

  data object Empty : ProfilesListUiState

  data class Success(
    val profiles: List<Profile>,
  ) : ProfilesListUiState
}

@HiltViewModel
class ProfilesListViewModel
  @Inject
  constructor(
    profileRepository: ProfileRepository,
  ) : ViewModel() {
    val uiState: StateFlow<ProfilesListUiState> =
      profileRepository
        .getAllProfiles()
        .map { profiles ->
          if (profiles.isEmpty()) {
            ProfilesListUiState.Empty
          } else {
            ProfilesListUiState.Success(profiles)
          }
        }.stateIn(
          scope = viewModelScope,
          started = SharingStarted.WhileSubscribed(5000),
          initialValue = ProfilesListUiState.Loading,
        )
  }
