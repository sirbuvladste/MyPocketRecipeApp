package com.vld.mypocketrecipe.ui.viewmodel

import com.vld.mypocketrecipe.data.model.RecipeSummary
import com.vld.mypocketrecipe.data.repository.RecipeRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RecipeViewModelTest {

    private lateinit var viewModel: RecipeViewModel
    private val repository: RecipeRepository = mockk()
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = RecipeViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `searchRecipes updates state to Success when repository returns data`() = runTest {
        // Given
        val mockRecipes = listOf(RecipeSummary(1, "Pasta", "image_url"))
        coEvery { repository.searchRecipes(any(), any()) } returns mockRecipes

        // When
        viewModel.searchRecipes("Desserts")

        // Then
        val state = viewModel.recipesState.value
        assert(state is UiState.Success)
        assertEquals(mockRecipes, (state as UiState.Success).data)
    }

    @Test
    fun `searchRecipes updates state to Error when repository throws exception`() = runTest {
        // Given
        val errorMessage = "Network Error"
        coEvery { repository.searchRecipes(any(), any()) } throws Exception(errorMessage)

        // When
        viewModel.searchRecipes("Desserts")

        // Then
        val state = viewModel.recipesState.value
        assert(state is UiState.Error)
        assertEquals(errorMessage, (state as UiState.Error).message)
    }
}
