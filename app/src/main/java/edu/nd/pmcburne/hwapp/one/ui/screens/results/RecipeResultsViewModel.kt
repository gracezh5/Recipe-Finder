package edu.nd.pmcburne.hwapp.one.ui.screens.results

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RecipeResultsViewModel(
    private val repository: TheMealDbRecipeRepository = TheMealDbRecipeRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow(RecipeResultsUiState())
    val uiState = _uiState.asStateFlow()

    private var lastLoadedIngredients: List<String> = emptyList()

    fun loadRecipes(selectedIngredients: List<String>) {
        if (selectedIngredients == lastLoadedIngredients && _uiState.value.recipes.isNotEmpty()) {
            return
        }

        lastLoadedIngredients = selectedIngredients
        _uiState.value = _uiState.value.copy(
            selectedIngredients = selectedIngredients,
            isLoading = true,
            errorMessage = null
        )

        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    repository.fetchRecipesForIngredients(selectedIngredients)
                }
            }.onSuccess { recipes ->
                _uiState.value = _uiState.value.copy(
                    recipes = recipes,
                    isLoading = false,
                    errorMessage = null
                )
            }.onFailure {
                _uiState.value = _uiState.value.copy(
                    recipes = emptyList(),
                    isLoading = false,
                    errorMessage = "Couldn't load recipes from TheMealDB. Try again."
                )
            }
        }
    }

    fun retry() {
        loadRecipes(lastLoadedIngredients)
    }
}
