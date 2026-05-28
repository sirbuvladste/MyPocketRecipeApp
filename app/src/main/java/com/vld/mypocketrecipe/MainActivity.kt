package com.vld.mypocketrecipe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.vld.mypocketrecipe.ui.navigation.Screen
import com.vld.mypocketrecipe.ui.screen.*
import com.vld.mypocketrecipe.ui.theme.MyPocketRecipeTheme
import com.vld.mypocketrecipe.ui.viewmodel.MyPocketViewModel
import com.vld.mypocketrecipe.ui.viewmodel.RecipeViewModel
import com.vld.mypocketrecipe.ui.viewmodel.SettingsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settingsViewModel: SettingsViewModel = hiltViewModel()
            val isDarkMode by settingsViewModel.isDarkMode.collectAsState()

            MyPocketRecipeTheme(darkTheme = isDarkMode) {
                MainContent(
                    isDarkMode = isDarkMode,
                    onDarkModeChange = { settingsViewModel.setDarkMode(it) }
                )
            }
        }
    }
}

sealed class BottomNavItem(val route: String, val icon: ImageVector, val label: String) {
    object Explorer : BottomNavItem(Screen.CategoryExplorer.route, Icons.Default.Home, "Explore")
    object MyPocket : BottomNavItem(Screen.MyPocket.route, Icons.Default.Person, "My Pocket")
    object Settings : BottomNavItem(Screen.Settings.route, Icons.Default.Settings, "Settings")
}

@Composable
fun MainContent(
    isDarkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val items = listOf(
        BottomNavItem.Explorer,
        BottomNavItem.MyPocket,
        BottomNavItem.Settings
    )

    Scaffold(
        bottomBar = {
            if (currentDestination?.route?.split("/")?.firstOrNull()?.split("?")?.firstOrNull() in items.map { it.route }) {
                NavigationBar {
                    items.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            selected = selected,
                            // Explicit colors so the amber brand color shows in both
                            // light and dark — Material3 would otherwise use secondaryContainer
                            // which differs from primary.
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor   = MaterialTheme.colorScheme.onPrimary,
                                selectedTextColor   = MaterialTheme.colorScheme.primary,
                                indicatorColor      = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                            onClick = {
                                navController.navigate(item.route) {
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
            startDestination = Screen.CategoryExplorer.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.CategoryExplorer.route) {
                CategoryExplorerScreen(
                    onCategoryClick = { category ->
                        navController.navigate(Screen.RecipeList.createRoute(category))
                    }
                )
            }
            composable(
                route = Screen.RecipeList.route,
                arguments = listOf(navArgument("category") { type = NavType.StringType })
            ) { backStackEntry ->
                val category = backStackEntry.arguments?.getString("category") ?: ""
                val viewModel: RecipeViewModel = hiltViewModel()
                RecipeListScreen(
                    category = category,
                    viewModel = viewModel,
                    onRecipeClick = { recipeId ->
                        navController.navigate(Screen.RecipeDetail.createRoute(recipeId))
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = Screen.RecipeDetail.route,
                arguments = listOf(
                    navArgument("recipeId") { type = NavType.IntType },
                    navArgument("isUserRecipe") { type = NavType.BoolType; defaultValue = false }
                )
            ) { backStackEntry ->
                val recipeId = backStackEntry.arguments?.getInt("recipeId") ?: 0
                val isUserRecipe = backStackEntry.arguments?.getBoolean("isUserRecipe") ?: false
                val viewModel: RecipeViewModel = hiltViewModel()
                RecipeDetailScreen(
                    recipeId = recipeId,
                    isUserRecipe = isUserRecipe,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.MyPocket.route) {
                val viewModel: MyPocketViewModel = hiltViewModel()
                MyPocketScreen(
                    viewModel = viewModel,
                    onRecipeClick = { recipeId, isUserRecipe ->
                        navController.navigate(Screen.RecipeDetail.createRoute(recipeId, isUserRecipe = isUserRecipe))
                    },
                    onCreateRecipeClick = {
                        navController.navigate(Screen.CreateRecipe.route)
                    },
                    onEditRecipeClick = { recipeId ->
                        navController.navigate(Screen.EditRecipe.createRoute(recipeId))
                    }
                )
            }
            composable(Screen.CreateRecipe.route) {
                val viewModel: MyPocketViewModel = hiltViewModel()
                CreateRecipeScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = Screen.EditRecipe.route,
                arguments = listOf(navArgument("recipeId") { type = NavType.IntType })
            ) { backStackEntry ->
                val recipeId = backStackEntry.arguments?.getInt("recipeId") ?: return@composable
                val viewModel: MyPocketViewModel = hiltViewModel()
                EditRecipeScreen(
                    recipeId = recipeId,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    isDarkMode = isDarkMode,
                    onDarkModeChange = onDarkModeChange
                )
            }
        }
    }
}
