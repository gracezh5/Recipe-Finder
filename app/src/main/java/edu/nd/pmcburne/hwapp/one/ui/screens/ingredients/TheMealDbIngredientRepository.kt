package edu.nd.pmcburne.hwapp.one.ui.screens.ingredients

import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

class TheMealDbIngredientRepository {
    fun fetchIngredients(): List<String> {
        val connection = URL(INGREDIENT_LIST_URL).openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000

            if (connection.responseCode !in 200..299) {
                throw IllegalStateException("Ingredient request failed with code ${connection.responseCode}.")
            }

            val responseBody = connection.inputStream.bufferedReader().use { it.readText() }
            val meals = JSONObject(responseBody).optJSONArray("meals")
                ?: return emptyList()

            buildList {
                for (index in 0 until meals.length()) {
                    val ingredient = meals.getJSONObject(index)
                        .optString("strIngredient")
                        .trim()
                    if (ingredient.isNotEmpty()) {
                        add(ingredient)
                    }
                }
            }.distinct().sorted()
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val INGREDIENT_LIST_URL = "https://www.themealdb.com/api/json/v1/1/list.php?i=list"
    }
}
