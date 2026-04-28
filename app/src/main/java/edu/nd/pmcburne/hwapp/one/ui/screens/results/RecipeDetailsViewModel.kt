package edu.nd.pmcburne.hwapp.one.ui.screens.results

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.nd.pmcburne.hwapp.one.ui.screens.favorites.FavoritesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RecipeDetailsViewModel(
    private val repository: TheMealDbRecipeRepository = TheMealDbRecipeRepository(),
    private val favoritesRepository: FavoritesRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(RecipeDetailsUiState())
    val uiState = _uiState.asStateFlow()

    private var lastLoadedMealId: String = ""

    fun loadRecipe(mealId: String) {
        if (mealId == lastLoadedMealId && _uiState.value.recipe != null) {
            _uiState.value = _uiState.value.copy(
                isFavorite = favoritesRepository.isFavorite(mealId)
            )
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
                    isLoading = false,
                    isFavorite = favoritesRepository.isFavorite(mealId)
                )
            }.onFailure {
                _uiState.value = RecipeDetailsUiState(
                    isLoading = false,
                    errorMessage = "Couldn't load recipe details from TheMealDB. Try again."
                )
            }
        }
    }

    fun toggleFavorite() {
        val recipe = _uiState.value.recipe ?: return
        if (_uiState.value.isFavorite) {
            favoritesRepository.removeFavorite(recipe.id)
        } else {
            favoritesRepository.addFavorite(recipe)
        }
        _uiState.value = _uiState.value.copy(isFavorite = !_uiState.value.isFavorite)
    }

    fun retry() {
        loadRecipe(lastLoadedMealId)
    }
}
