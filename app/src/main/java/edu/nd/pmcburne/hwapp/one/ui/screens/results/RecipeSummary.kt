package edu.nd.pmcburne.hwapp.one.ui.screens.results

data class RecipeSummary(
    val id: String,
    val name: String,
    val thumbnailUrl: String,
    val matchedIngredients: List<String>,
    val category: String = "",
    val area: String = "",
    val tags: List<String> = emptyList(),
    val instructions: String = "",
    val ingredients: List<RecipeIngredient> = emptyList(),
    val inferredDifficulty: String = ""
)

data class RecipeIngredient(
    val name: String,
    val measurement: String
)
