package edu.nd.pmcburne.hwapp.one.ui.screens.ingredients

data class IngredientInputUiState(
    val ingredientName: String = "",
    val ingredients: List<String> = emptyList(),
    val errorMessage: String? = null,
    val availableIngredients: List<String> = emptyList(),
    val isLoadingIngredients: Boolean = true
)
