package io.cotel.whsimulations

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import io.cotel.whsimulations.ui.navigation.NavGraph
import io.cotel.whsimulations.ui.navigation.Screen
import io.cotel.whsimulations.ui.navigation.bottomNavItems
import io.cotel.whsimulations.ui.theme.WHSimulationsTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      WHSimulationsTheme {
        MainScreen()
      }
    }
  }
}

@Composable
fun MainScreen() {
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = navBackStackEntry?.destination

  val showBottomBar =
    currentDestination?.route in
      listOf(
        Screen.ProfilesList.route,
        Screen.Simulation.route,
      )

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    bottomBar = {
      if (showBottomBar) {
        NavigationBar {
          bottomNavItems.forEach { item ->
            NavigationBarItem(
              icon = { Icon(item.icon, contentDescription = item.title) },
              label = { Text(item.title) },
              selected =
                currentDestination?.hierarchy?.any {
                  it.route == item.screen.route
                } == true,
              onClick = {
                navController.navigate(item.screen.route) {
                  popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                  }
                  launchSingleTop = true
                  restoreState = true
                }
              },
            )
          }
        }
      }
    },
  ) { innerPadding ->
    NavGraph(
      navController = navController,
      modifier = Modifier.padding(innerPadding),
    )
  }
}
