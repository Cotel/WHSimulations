package io.cotel.whsimulations.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.cotel.whsimulations.data.repository.ProfileRepository
import io.cotel.whsimulations.domain.model.Profile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ProfileDetailUiState {
  data object Loading : ProfileDetailUiState

  data class Success(
    val profile: Profile,
  ) : ProfileDetailUiState

  data object Error : ProfileDetailUiState

  data object Deleted : ProfileDetailUiState
}

@HiltViewModel
class ProfileDetailViewModel
  @Inject
  constructor(
    private val profileRepository: ProfileRepository,
  ) : ViewModel() {
    private val _uiState = MutableStateFlow<ProfileDetailUiState>(ProfileDetailUiState.Loading)
    val uiState: StateFlow<ProfileDetailUiState> = _uiState.asStateFlow()

    private var currentProfileId: Long? = null

    fun loadProfile(profileId: Long) {
      currentProfileId = profileId
      viewModelScope.launch {
        val profile = profileRepository.getProfileById(profileId)
        _uiState.value =
          if (profile != null) {
            ProfileDetailUiState.Success(profile)
          } else {
            ProfileDetailUiState.Error
          }
      }
    }

    fun deleteProfile() {
      currentProfileId?.let { id ->
        viewModelScope.launch {
          profileRepository.deleteProfile(id)
          _uiState.value = ProfileDetailUiState.Deleted
        }
      }
    }
  }
