package com.vld.mypocketrecipe.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.vld.mypocketrecipe.ui.viewmodel.RecipeViewModel
import com.vld.mypocketrecipe.ui.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeListScreen(
    category: String,
    viewModel: RecipeViewModel,
    onRecipeClick: (Int) -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.recipesState.collectAsState()

    LaunchedEffect(category) {
        viewModel.searchRecipes(category)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(category) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor             = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor          = MaterialTheme.colorScheme.onPrimaryContainer,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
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
                    LazyColumn {
                        items(result.data) { recipe ->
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
                                modifier = Modifier.clickable { onRecipeClick(recipe.id) }
                            )
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}
