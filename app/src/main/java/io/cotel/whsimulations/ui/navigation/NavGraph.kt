package io.cotel.whsimulations.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import io.cotel.whsimulations.ui.screens.profile.ProfileDetailScreen
import io.cotel.whsimulations.ui.screens.profile.ProfileFormScreen
import io.cotel.whsimulations.ui.screens.profile.ProfilesListScreen
import io.cotel.whsimulations.ui.screens.simulation.SimulationScreen

@Composable
fun NavGraph(
  navController: NavHostController,
  modifier: Modifier = Modifier,
) {
  NavHost(
    navController = navController,
    startDestination = Screen.Simulation.route,
    modifier = modifier,
  ) {
    composable(Screen.Simulation.route) {
      SimulationScreen()
    }

    composable(Screen.ProfilesList.route) {
      ProfilesListScreen(
        onNavigateToDetail = { profileId ->
          navController.navigate(Screen.ProfileDetail.createRoute(profileId))
        },
        onNavigateToCreate = {
          navController.navigate(Screen.ProfileForm.createRoute())
        },
      )
    }

    composable(
      route = Screen.ProfileDetail.route,
      arguments =
        listOf(
          navArgument("profileId") { type = NavType.LongType },
        ),
    ) { backStackEntry ->
      val profileId = backStackEntry.arguments?.getLong("profileId") ?: return@composable
      ProfileDetailScreen(
        profileId = profileId,
        onNavigateBack = { navController.popBackStack() },
        onNavigateToEdit = {
          navController.navigate(Screen.ProfileForm.createRoute(profileId))
        },
      )
    }

    composable(
      route = Screen.ProfileForm.route,
      arguments =
        listOf(
          navArgument("profileId") {
            type = NavType.LongType
            defaultValue = 0L
          },
        ),
    ) { backStackEntry ->
      val profileId = backStackEntry.arguments?.getLong("profileId")
      ProfileFormScreen(
        profileId = if (profileId == 0L) null else profileId,
        onNavigateBack = { navController.popBackStack() },
      )
    }
  }
}
