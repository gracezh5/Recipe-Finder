package edu.nd.pmcburne.hwapp.one.ui.screens.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.nd.pmcburne.hwapp.one.ui.screens.results.RecipeSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val repository: FavoritesRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState = _uiState.asStateFlow()

    fun loadFavorites() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        viewModelScope.launch {
            val favorites = repository.getFavorites()
            _uiState.value = FavoritesUiState(
                favoriteRecipes = favorites,
                isLoading = false
            )
        }
    }

    fun removeFavorite(recipeId: String) {
        viewModelScope.launch {
            repository.removeFavorite(recipeId)
            loadFavorites()
        }
    }
}
