package edu.nd.pmcburne.hwapp.one.ui.screens.favorites

import edu.nd.pmcburne.hwapp.one.ui.screens.results.RecipeSummary

data class FavoritesUiState(
    val favoriteRecipes: List<RecipeSummary> = emptyList(),
    val isLoading: Boolean = false
)
