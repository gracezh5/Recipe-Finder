package edu.nd.pmcburne.hwapp.one.ui.screens.results

data class RecipeResultsUiState(
    val selectedIngredients: List<String> = emptyList(),
    val recipes: List<RecipeSummary> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)
