package edu.nd.pmcburne.hwapp.one.ui.screens.settings

data class RecipePreferences(
    val isVegetarian: Boolean = false,
    val isVegan: Boolean = false,
    val isPescatarian: Boolean = false,
    val isGlutenFree: Boolean = false,
    val isDairyFree: Boolean = false,
    val cookingDifficulty: CookingDifficulty = CookingDifficulty.ANY,
    val measurementUnit: MeasurementUnit = MeasurementUnit.METRIC
)

enum class CookingDifficulty(val label: String) {
    ANY("Any"),
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard")
}

enum class MeasurementUnit(val label: String) {
    METRIC("Metric"),
    IMPERIAL("Imperial")
}
