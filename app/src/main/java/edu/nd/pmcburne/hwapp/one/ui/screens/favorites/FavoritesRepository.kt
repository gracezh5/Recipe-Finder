package edu.nd.pmcburne.hwapp.one.ui.screens.favorites

import android.content.Context
import android.content.SharedPreferences
import com.google.firebase.auth.FirebaseAuth
import edu.nd.pmcburne.hwapp.one.ui.screens.results.RecipeIngredient
import edu.nd.pmcburne.hwapp.one.ui.screens.results.RecipeSummary
import org.json.JSONArray
import org.json.JSONObject

class FavoritesRepository(private val context: Context) {
    
    private fun getPrefs(): SharedPreferences {
        // Use the Firebase UID to create a unique storage file for each user
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: "guest"
        return context.getSharedPreferences("favorite_recipes_$userId", Context.MODE_PRIVATE)
    }

    fun getFavorites(): List<RecipeSummary> {
        val favoritesJson = getPrefs().getString(KEY_FAVORITES, "[]") ?: "[]"
        val jsonArray = JSONArray(favoritesJson)
        val favorites = mutableListOf<RecipeSummary>()
        for (i in 0 until jsonArray.length()) {
            val jsonObject = jsonArray.getJSONObject(i)
            favorites.add(jsonObject.toRecipeSummary())
        }
        return favorites
    }

    fun isFavorite(recipeId: String): Boolean {
        return getFavorites().any { it.id == recipeId }
    }

    fun addFavorite(recipe: RecipeSummary) {
        val favorites = getFavorites().toMutableList()
        if (favorites.none { it.id == recipe.id }) {
            favorites.add(recipe)
            saveFavorites(favorites)
        }
    }

    fun removeFavorite(recipeId: String) {
        val favorites = getFavorites().toMutableList()
        if (favorites.removeIf { it.id == recipeId }) {
            saveFavorites(favorites)
        }
    }

    private fun saveFavorites(favorites: List<RecipeSummary>) {
        val jsonArray = JSONArray()
        favorites.forEach { recipe ->
            jsonArray.put(recipe.toJson())
        }
        getPrefs().edit()
            .putString(KEY_FAVORITES, jsonArray.toString())
            .apply()
    }

    private fun RecipeSummary.toJson(): JSONObject {
        val json = JSONObject()
        json.put("id", id)
        json.put("name", name)
        json.put("thumbnailUrl", thumbnailUrl)
        json.put("category", category)
        json.put("area", area)
        json.put("instructions", instructions)
        json.put("inferredDifficulty", inferredDifficulty)
        
        val tagsArray = JSONArray()
        tags.forEach { tagsArray.put(it) }
        json.put("tags", tagsArray)

        val ingredientsArray = JSONArray()
        ingredients.forEach { ingredient ->
            val ingJson = JSONObject()
            ingJson.put("name", ingredient.name)
            ingJson.put("measurement", ingredient.measurement)
            ingredientsArray.put(ingJson)
        }
        json.put("ingredients", ingredientsArray)
        
        val matchedArray = JSONArray()
        matchedIngredients.forEach { matchedArray.put(it) }
        json.put("matchedIngredients", matchedArray)

        return json
    }

    private fun JSONObject.toRecipeSummary(): RecipeSummary {
        val tagsArray = optJSONArray("tags") ?: JSONArray()
        val tagsList = mutableListOf<String>()
        for (i in 0 until tagsArray.length()) {
            tagsList.add(tagsArray.getString(i))
        }

        val ingredientsArray = optJSONArray("ingredients") ?: JSONArray()
        val ingredientsList = mutableListOf<RecipeIngredient>()
        for (i in 0 until ingredientsArray.length()) {
            val ingJson = ingredientsArray.getJSONObject(i)
            ingredientsList.add(
                RecipeIngredient(
                    name = ingJson.getString("name"),
                    measurement = ingJson.getString("measurement")
                )
            )
        }
        
        val matchedArray = optJSONArray("matchedIngredients") ?: JSONArray()
        val matchedList = mutableListOf<String>()
        for (i in 0 until matchedArray.length()) {
            matchedList.add(matchedArray.getString(i))
        }

        return RecipeSummary(
            id = getString("id"),
            name = getString("name"),
            thumbnailUrl = getString("thumbnailUrl"),
            matchedIngredients = matchedList,
            category = optString("category"),
            area = optString("area"),
            tags = tagsList,
            instructions = optString("instructions"),
            ingredients = ingredientsList,
            inferredDifficulty = optString("inferredDifficulty")
        )
    }

    companion object {
        private const val KEY_FAVORITES = "favorites_list"
    }
}
