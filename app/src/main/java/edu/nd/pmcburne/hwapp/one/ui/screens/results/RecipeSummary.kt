package edu.nd.pmcburne.hwapp.one.ui.screens.results

data class RecipeSummary(
    val id: String,
    val name: String,
    val thumbnailUrl: String,
    val matchedIngredients: List<String>
)
