package edu.nd.pmcburne.hwapp.one.ui.screens.results

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RecipeDetailsViewModel(
    private val repository: TheMealDbRecipeRepository = TheMealDbRecipeRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow(RecipeDetailsUiState())
    val uiState = _uiState.asStateFlow()

    private var lastLoadedMealId: String = ""

    fun loadRecipe(mealId: String) {
        if (mealId == lastLoadedMealId && _uiState.value.recipe != null) {
            return
        }

        lastLoadedMealId = mealId
        _uiState.value = RecipeDetailsUiState(isLoading = true)

        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    repository.fetchRecipeDetails(mealId)
                } ?: throw IllegalStateException("Recipe not found.")
            }.onSuccess { recipe ->
                _uiState.value = RecipeDetailsUiState(
                    recipe = recipe,
                    isLoading = false
                )
            }.onFailure {
                _uiState.value = RecipeDetailsUiState(
                    isLoading = false,
                    errorMessage = "Couldn't load recipe details from TheMealDB. Try again."
                )
            }
        }
    }

    fun retry() {
        loadRecipe(lastLoadedMealId)
    }
}
