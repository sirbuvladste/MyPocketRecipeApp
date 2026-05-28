package com.vld.mypocketrecipe.ui.screen

import android.text.Html
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.vld.mypocketrecipe.ui.viewmodel.RecipeViewModel
import com.vld.mypocketrecipe.ui.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(
    recipeId: Int,
    isUserRecipe: Boolean = false,
    viewModel: RecipeViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.recipeDetailState.collectAsState()
    val isFavorite by viewModel.isFavorite.collectAsState()

    LaunchedEffect(recipeId, isUserRecipe) {
        viewModel.getRecipeDetail(recipeId, isUserRecipe)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isUserRecipe) "My Recipe" else "Recipe Detail") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor        = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor     = MaterialTheme.colorScheme.onPrimaryContainer,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            if (!isUserRecipe && state is UiState.Success) {
                val recipe = (state as UiState.Success).data
                FloatingActionButton(
                    onClick = { viewModel.toggleFavorite(recipe) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor   = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(
                        if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite"
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (val result = state) {
                is UiState.Loading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.primary
                )
                is UiState.Error -> Text(result.message, modifier = Modifier.align(Alignment.Center))
                is UiState.Success -> {
                    val recipe = result.data
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        if (recipe.image.isNotEmpty()) {
                            AsyncImage(
                                model = recipe.image,
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                contentScale = ContentScale.Crop
                            )
                        } else if (isUserRecipe) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                                    .padding(bottom = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = getCategoryIcon(recipe.summary),
                                    contentDescription = null,
                                    modifier = Modifier.size(100.dp),
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text(recipe.title, style = MaterialTheme.typography.headlineMedium)

                        if (isUserRecipe) {
                            Text(
                                text = "Category: ${recipe.summary}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        SectionHeader("Ingredients")
                        recipe.extendedIngredients.forEach { ingredient ->
                            Text("  ${ingredient.original}", modifier = Modifier.padding(vertical = 2.dp))
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        SectionHeader("Instructions")
                        val instructionsText = if (isUserRecipe) {
                            recipe.instructions ?: ""
                        } else {
                            Html.fromHtml(recipe.instructions ?: "", Html.FROM_HTML_MODE_COMPACT).toString()
                        }
                        Text(instructionsText)

                        recipe.nutrition?.let { nutrition ->
                            Spacer(modifier = Modifier.height(16.dp))
                            SectionHeader("Nutrition")
                            nutrition.nutrients.take(5).forEach { nutrient ->
                                Text("${nutrient.name}: ${nutrient.amount} ${nutrient.unit}")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )
    Spacer(Modifier.height(4.dp))
}
