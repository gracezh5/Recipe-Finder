package edu.nd.pmcburne.hwapp.one.ui.screens.results

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import org.json.JSONObject

class TheMealDbRecipeRepository {
    fun fetchRecipesForIngredients(ingredients: List<String>): List<RecipeSummary> {
        if (ingredients.isEmpty()) {
            return emptyList()
        }

        val normalizedIngredients = ingredients
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val resultsByIngredient = normalizedIngredients.map { ingredient ->
            ingredient to fetchRecipesForSingleIngredient(ingredient)
        }

        val recipeCounts = linkedMapOf<String, Int>()
        val recipeLookup = linkedMapOf<String, RecipeSummary>()

        resultsByIngredient.forEach { (ingredient, recipes) ->
            recipes.forEach { recipe ->
                recipeCounts[recipe.id] = (recipeCounts[recipe.id] ?: 0) + 1
                val currentIngredients = recipeLookup[recipe.id]?.matchedIngredients.orEmpty()
                recipeLookup[recipe.id] = recipe.copy(
                    matchedIngredients = (currentIngredients + ingredient).distinct()
                )
            }
        }

        return resultsByIngredient
            .firstOrNull()
            ?.second
            .orEmpty()
            .filter { recipe -> recipeCounts[recipe.id] == normalizedIngredients.size }
            .mapNotNull { recipeLookup[it.id] }
    }

    private fun fetchRecipesForSingleIngredient(ingredient: String): List<RecipeSummary> {
        val encodedIngredient = URLEncoder.encode(ingredient.lowercase().replace(' ', '_'), "UTF-8")
        val connection = URL("$FILTER_BY_INGREDIENT_URL$encodedIngredient").openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000

            if (connection.responseCode !in 200..299) {
                throw IllegalStateException("Recipe request failed with code ${connection.responseCode}.")
            }

            val responseBody = connection.inputStream.bufferedReader().use { it.readText() }
            val meals = JSONObject(responseBody).optJSONArray("meals")
                ?: return emptyList()

            buildList {
                for (index in 0 until meals.length()) {
                    val meal = meals.getJSONObject(index)
                    add(
                        RecipeSummary(
                            id = meal.optString("idMeal"),
                            name = meal.optString("strMeal"),
                            thumbnailUrl = meal.optString("strMealThumb"),
                            matchedIngredients = listOf(ingredient)
                        )
                    )
                }
            }
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val FILTER_BY_INGREDIENT_URL = "https://www.themealdb.com/api/json/v1/1/filter.php?i="
    }
}
