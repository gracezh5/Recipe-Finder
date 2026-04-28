package edu.nd.pmcburne.hwapp.one.ui.screens.results

data class RecipeDetailsUiState(
    val recipe: RecipeSummary? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val isFavorite: Boolean = false
)
