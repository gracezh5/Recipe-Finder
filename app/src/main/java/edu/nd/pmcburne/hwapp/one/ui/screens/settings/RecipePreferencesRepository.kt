package edu.nd.pmcburne.hwapp.one.ui.screens.settings

import android.content.Context
import android.content.SharedPreferences
import com.google.firebase.auth.FirebaseAuth

class RecipePreferencesRepository(private val context: Context) {
    private fun getPrefs(): SharedPreferences {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: "guest"
        return context.getSharedPreferences("recipe_preferences_$userId", Context.MODE_PRIVATE)
    }

    fun loadPreferences(): RecipePreferences {
        val sharedPreferences = getPrefs()
        return RecipePreferences(
            isVegetarian = sharedPreferences.getBoolean(KEY_VEGETARIAN, false),
            isVegan = sharedPreferences.getBoolean(KEY_VEGAN, false),
            isPescatarian = sharedPreferences.getBoolean(KEY_PESCATARIAN, false),
            isGlutenFree = sharedPreferences.getBoolean(KEY_GLUTEN_FREE, false),
            isDairyFree = sharedPreferences.getBoolean(KEY_DAIRY_FREE, false),
            cookingDifficulty = sharedPreferences.getEnum(
                key = KEY_DIFFICULTY,
                defaultValue = CookingDifficulty.ANY
            ),
            measurementUnit = sharedPreferences.getEnum(
                key = KEY_MEASUREMENT_UNIT,
                defaultValue = MeasurementUnit.METRIC
            )
        )
    }

    fun savePreferences(preferences: RecipePreferences) {
        getPrefs().edit()
            .putBoolean(KEY_VEGETARIAN, preferences.isVegetarian)
            .putBoolean(KEY_VEGAN, preferences.isVegan)
            .putBoolean(KEY_PESCATARIAN, preferences.isPescatarian)
            .putBoolean(KEY_GLUTEN_FREE, preferences.isGlutenFree)
            .putBoolean(KEY_DAIRY_FREE, preferences.isDairyFree)
            .putString(KEY_DIFFICULTY, preferences.cookingDifficulty.name)
            .putString(KEY_MEASUREMENT_UNIT, preferences.measurementUnit.name)
            .apply()
    }

    private inline fun <reified T : Enum<T>> android.content.SharedPreferences.getEnum(
        key: String,
        defaultValue: T
    ): T {
        val storedValue = getString(key, defaultValue.name) ?: defaultValue.name
        return enumValues<T>().firstOrNull { it.name == storedValue } ?: defaultValue
    }

    private companion object {
        const val KEY_VEGETARIAN = "vegetarian"
        const val KEY_VEGAN = "vegan"
        const val KEY_PESCATARIAN = "pescatarian"
        const val KEY_GLUTEN_FREE = "gluten_free"
        const val KEY_DAIRY_FREE = "dairy_free"
        const val KEY_DIFFICULTY = "difficulty"
        const val KEY_MEASUREMENT_UNIT = "measurement_unit"
    }
}
