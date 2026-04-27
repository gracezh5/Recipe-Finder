package edu.nd.pmcburne.hwapp.one.ui.screens.results

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import edu.nd.pmcburne.hwapp.one.ui.screens.settings.CookingDifficulty
import edu.nd.pmcburne.hwapp.one.ui.screens.settings.RecipePreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import org.json.JSONObject

class TheMealDbRecipeRepository {
    suspend fun fetchRecipesForIngredients(
        ingredients: List<String>,
        preferences: RecipePreferences
    ): List<RecipeSummary> = coroutineScope {
        if (ingredients.isEmpty()) {
            return@coroutineScope emptyList()
        }

        val normalizedIngredients = ingredients
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        if (normalizedIngredients.isEmpty()) {
            return@coroutineScope emptyList()
        }

        val primaryIngredient = normalizedIngredients.first()
        val remainingIngredients = normalizedIngredients.drop(1)
        val candidates = fetchRecipesForSingleIngredient(primaryIngredient)

        val enrichedRecipes = candidates
            .take(MAX_DETAIL_LOOKUPS_PER_SEARCH)
            .map { recipe ->
                async(Dispatchers.IO) {
                    runCatching {
                        fetchRecipeDetails(recipe.id)
                    }.getOrNull()
                }
            }
            .awaitAll()
            .filterNotNull()

        if (remainingIngredients.isEmpty() && enrichedRecipes.isEmpty()) {
            return@coroutineScope candidates
                .take(MAX_DETAIL_LOOKUPS_PER_SEARCH)
                .map { recipe -> recipe.copy(matchedIngredients = listOf(primaryIngredient)) }
        }

        return@coroutineScope enrichedRecipes
            .mapNotNull { recipe ->
                val matchedIngredients = normalizedIngredients.filter { selectedIngredient ->
                    selectedIngredient == primaryIngredient ||
                        recipe.containsIngredient(selectedIngredient)
                }

                recipe
                    .takeIf { matchedIngredients.size == normalizedIngredients.size }
                    ?.copy(matchedIngredients = matchedIngredients)
            }
            .filter { recipe -> recipe.matchesDietaryPreferences(preferences) }
            .filter { recipe -> recipe.matchesDifficulty(preferences.cookingDifficulty) }
    }

    fun fetchRecipeDetails(mealId: String): RecipeSummary? {
        if (mealId.isBlank()) {
            return null
        }

        val encodedMealId = URLEncoder.encode(mealId, "UTF-8")
        val connection = URL("$LOOKUP_BY_ID_URL$encodedMealId").openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = REQUEST_TIMEOUT_MS
            connection.readTimeout = REQUEST_TIMEOUT_MS

            if (connection.responseCode !in 200..299) {
                throw IllegalStateException("Recipe details request failed with code ${connection.responseCode}.")
            }

            val responseBody = connection.inputStream.bufferedReader().use { it.readText() }
            val meal = JSONObject(responseBody).optJSONArray("meals")
                ?.takeIf { it.length() > 0 }
                ?.getJSONObject(0)
                ?: return null

            val ingredients = buildList {
                for (index in 1..20) {
                    val ingredient = meal.optString("strIngredient$index").trim()
                    val measure = meal.optString("strMeasure$index").trim()
                    if (ingredient.isNotBlank()) {
                        add(
                            RecipeIngredient(
                                name = ingredient,
                                measurement = measure
                            )
                        )
                    }
                }
            }

            val instructions = meal.optString("strInstructions")
            RecipeSummary(
                id = meal.optString("idMeal"),
                name = meal.optString("strMeal"),
                thumbnailUrl = meal.optString("strMealThumb"),
                matchedIngredients = emptyList(),
                category = meal.optString("strCategory"),
                area = meal.optString("strArea"),
                tags = meal.optString("strTags")
                    .split(",")
                    .map { it.trim() }
                    .filter { it.isNotBlank() },
                instructions = instructions,
                ingredients = ingredients,
                inferredDifficulty = inferDifficulty(
                    ingredientCount = ingredients.size,
                    instructions = instructions
                ).label
            )
        } finally {
            connection.disconnect()
        }
    }

    private fun fetchRecipesForSingleIngredient(ingredient: String): List<RecipeSummary> {
        val encodedIngredient = URLEncoder.encode(ingredient.lowercase().replace(' ', '_'), "UTF-8")
        val connection = URL("$FILTER_BY_INGREDIENT_URL$encodedIngredient").openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = REQUEST_TIMEOUT_MS
            connection.readTimeout = REQUEST_TIMEOUT_MS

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
        const val LOOKUP_BY_ID_URL = "https://www.themealdb.com/api/json/v1/1/lookup.php?i="
        const val MAX_DETAIL_LOOKUPS_PER_SEARCH = 30
        const val REQUEST_TIMEOUT_MS = 5_000
    }
}

private fun RecipeSummary.matchesDietaryPreferences(preferences: RecipePreferences): Boolean {
    if (ingredients.isEmpty()) {
        return true
    }

    val normalizedIngredients = ingredients.map { it.name.lowercase() }

    return (!preferences.isVegetarian || normalizedIngredients.none { it.containsAny(MEAT_AND_SEAFOOD_TERMS) }) &&
        (!preferences.isVegan || normalizedIngredients.none { it.containsAny(ANIMAL_PRODUCT_TERMS) }) &&
        (!preferences.isPescatarian || normalizedIngredients.none { it.containsAny(LAND_MEAT_TERMS) }) &&
        (!preferences.isGlutenFree || normalizedIngredients.none { it.containsAny(GLUTEN_TERMS) }) &&
        (!preferences.isDairyFree || normalizedIngredients.none { it.containsAny(DAIRY_TERMS) })
}

private fun RecipeSummary.containsIngredient(selectedIngredient: String): Boolean {
    val normalizedSelectedIngredient = selectedIngredient.normalizeIngredientName()
    return ingredients.any { ingredient ->
        val normalizedRecipeIngredient = ingredient.name.normalizeIngredientName()
        normalizedRecipeIngredient == normalizedSelectedIngredient ||
            normalizedRecipeIngredient.contains(normalizedSelectedIngredient) ||
            normalizedSelectedIngredient.contains(normalizedRecipeIngredient)
    }
}

private fun RecipeSummary.matchesDifficulty(preference: CookingDifficulty): Boolean {
    if (preference == CookingDifficulty.ANY) {
        return true
    }

    if (inferredDifficulty.isBlank()) {
        return true
    }

    return inferredDifficulty == preference.label
}

private fun inferDifficulty(
    ingredientCount: Int,
    instructions: String
): CookingDifficulty {
    val instructionSteps = instructions
        .split(".", "\n")
        .count { it.trim().length > 20 }

    return when {
        ingredientCount <= 8 && instructionSteps <= 6 -> CookingDifficulty.EASY
        ingredientCount <= 13 && instructionSteps <= 12 -> CookingDifficulty.MEDIUM
        else -> CookingDifficulty.HARD
    }
}

private fun String.containsAny(terms: Set<String>): Boolean {
    return terms.any { term -> contains(term) }
}

private fun String.normalizeIngredientName(): String {
    return lowercase()
        .replace("-", " ")
        .replace("_", " ")
        .trim()
}

private val LAND_MEAT_TERMS = setOf(
    "beef",
    "chicken",
    "pork",
    "lamb",
    "mutton",
    "bacon",
    "ham",
    "sausage",
    "turkey",
    "duck",
    "goose",
    "veal",
    "goat",
    "mince",
    "steak",
    "gelatine",
    "gelatin"
)

private val SEAFOOD_TERMS = setOf(
    "fish",
    "salmon",
    "tuna",
    "cod",
    "haddock",
    "trout",
    "sardine",
    "anchovy",
    "shrimp",
    "prawn",
    "crab",
    "lobster",
    "clam",
    "mussel",
    "oyster",
    "scallop",
    "squid",
    "octopus"
)

private val MEAT_AND_SEAFOOD_TERMS = LAND_MEAT_TERMS + SEAFOOD_TERMS

private val DAIRY_TERMS = setOf(
    "milk",
    "cheese",
    "butter",
    "cream",
    "yogurt",
    "yoghurt",
    "ghee",
    "parmesan",
    "mozzarella",
    "cheddar",
    "feta",
    "paneer"
)

private val ANIMAL_PRODUCT_TERMS = MEAT_AND_SEAFOOD_TERMS + DAIRY_TERMS + setOf(
    "egg",
    "honey",
    "mayonnaise",
    "worcestershire"
)

private val GLUTEN_TERMS = setOf(
    "flour",
    "wheat",
    "bread",
    "breadcrumbs",
    "pasta",
    "spaghetti",
    "noodle",
    "noodles",
    "lasagne",
    "lasagna",
    "couscous",
    "barley",
    "rye",
    "soy sauce",
    "tortilla",
    "bun",
    "pastry"
)
