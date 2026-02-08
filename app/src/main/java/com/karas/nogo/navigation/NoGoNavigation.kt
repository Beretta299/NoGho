package com.karas.nogo.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.karas.nogo.presentation.chat.ChatScreen
import com.karas.nogo.presentation.matches.MatchesScreen
import com.karas.nogo.presentation.profile.ProfileScreen
import com.karas.nogo.presentation.swipe.SwipeScreen

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Swipe : Screen("swipe", "Discover", Icons.Default.PlayArrow)
    object Matches : Screen("matches", "Matches", Icons.Default.Favorite)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
    object Chat : Screen("chat/{matchId}/{userName}", "Chat", Icons.Default.Email)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoGoNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val bottomBarScreens = listOf(
        Screen.Swipe,
        Screen.Matches,
        Screen.Profile
    )

    val showBottomBar = currentDestination?.route in bottomBarScreens.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomBarScreens.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = null) },
                            label = { Text(screen.title) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Swipe.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Swipe.route) {
                SwipeScreen(
                    onNavigateToMatches = {
                        navController.navigate(Screen.Matches.route)
                    }
                )
            }

            composable(Screen.Matches.route) {
                MatchesScreen(
                    onNavigateToChat = { matchId, userName ->
//                        navController.navigate("chat/$matchId/$userName")
                    }
                )
            }

            composable(Screen.Profile.route) {
                ProfileScreen()
            }

            composable(Screen.Chat.route) {
                ChatScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
