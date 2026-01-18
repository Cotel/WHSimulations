package io.cotel.whsimulations.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
  val route: String,
) {
  data object ProfilesList : Screen("profiles_list")

  data object Simulation : Screen("simulation")

  data object ProfileDetail : Screen("profile_detail/{profileId}") {
    fun createRoute(profileId: Long) = "profile_detail/$profileId"
  }

  data object ProfileForm : Screen("profile_form?profileId={profileId}") {
    fun createRoute(profileId: Long? = null) = if (profileId != null) "profile_form?profileId=$profileId" else "profile_form"
  }
}

data class BottomNavItem(
  val screen: Screen,
  val title: String,
  val icon: ImageVector,
)

val bottomNavItems =
  listOf(
    BottomNavItem(
      screen = Screen.Simulation,
      title = "Simulation",
      icon = Icons.Default.PlayArrow,
    ),
    BottomNavItem(
      screen = Screen.ProfilesList,
      title = "Profiles",
      icon = Icons.Default.List,
    ),
  )
