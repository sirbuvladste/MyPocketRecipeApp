package com.vld.mypocketrecipe.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material.icons.filled.LocalPizza
import androidx.compose.material.icons.filled.LunchDining
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.vld.mypocketrecipe.data.local.UserRecipeEntity
import com.vld.mypocketrecipe.ui.viewmodel.MyPocketViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyPocketScreen(
    viewModel: MyPocketViewModel,
    onRecipeClick: (Int, Boolean) -> Unit,
    onCreateRecipeClick: () -> Unit,
    onEditRecipeClick: (Int) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Favorites", "My Creations")

    val favoriteRecipes by viewModel.favoriteRecipes.collectAsState()
    val userRecipes by viewModel.userRecipes.collectAsState()

    var recipeToDelete by remember { mutableStateOf<UserRecipeEntity?>(null) }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("My Pocket") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor    = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor   = MaterialTheme.colorScheme.primaryContainer,
                    contentColor     = MaterialTheme.colorScheme.primary
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick  = { selectedTab = index },
                            text     = { Text(title) }
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (selectedTab == 1) {
                FloatingActionButton(
                    onClick = onCreateRecipeClick,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor   = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Create Recipe")
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (selectedTab == 0) {
                if (favoriteRecipes.isEmpty()) {
                    Text("No favorites yet", modifier = Modifier.align(Alignment.Center))
                } else {
                    LazyColumn {
                        items(favoriteRecipes) { recipe ->
                            ListItem(
                                headlineContent = { Text(recipe.title) },
                                leadingContent = {
                                    AsyncImage(
                                        model = recipe.image,
                                        contentDescription = null,
                                        modifier = Modifier.size(60.dp),
                                        contentScale = ContentScale.Crop
                                    )
                                },
                                modifier = Modifier.clickable {
                                    viewModel.openFavoriteRecipe(recipe.id, onRecipeClick)
                                }
                            )
                            HorizontalDivider()
                        }
                    }
                }
            } else {
                if (userRecipes.isEmpty()) {
                    Text("No creations yet", modifier = Modifier.align(Alignment.Center))
                } else {
                    LazyColumn {
                        items(userRecipes) { recipe ->
                            ListItem(
                                headlineContent = { Text(recipe.title) },
                                supportingContent = {
                                    Text(recipe.category, style = MaterialTheme.typography.bodySmall)
                                },
                                leadingContent = {
                                    if (!recipe.imageUri.isNullOrEmpty()) {
                                        AsyncImage(
                                            model = recipe.imageUri,
                                            contentDescription = null,
                                            modifier = Modifier.size(60.dp),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(60.dp)
                                                .padding(4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = getCategoryIcon(recipe.category),
                                                contentDescription = null,
                                                modifier = Modifier.size(40.dp),
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                },
                                trailingContent = {
                                    Row {
                                        IconButton(onClick = { onEditRecipeClick(recipe.id) }) {
                                            Icon(
                                                Icons.Default.Edit,
                                                contentDescription = "Edit",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        IconButton(onClick = { recipeToDelete = recipe }) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Delete",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                },
                                modifier = Modifier.clickable { onRecipeClick(recipe.id, true) }
                            )
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }

    if (recipeToDelete != null) {
        AlertDialog(
            onDismissRequest = { recipeToDelete = null },
            title = { Text("Delete Recipe") },
            text  = { Text("Are you sure you want to delete \"${recipeToDelete?.title}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    recipeToDelete?.let { viewModel.deleteUserRecipe(it) }
                    recipeToDelete = null
                }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { recipeToDelete = null }) { Text("Cancel") }
            }
        )
    }
}

fun getCategoryIcon(category: String): ImageVector = when (category) {
    "Main Course" -> Icons.Default.Restaurant
    "Breakfast"   -> Icons.Default.LunchDining
    "Dessert"     -> Icons.Default.Fastfood
    "Appetizer"   -> Icons.Default.LocalPizza
    "Salad"       -> Icons.Default.LocalDining
    "Drink"       -> Icons.Default.LocalBar
    "Favourites"  -> Icons.Default.Favorite
    else          -> Icons.Default.Restaurant
}
