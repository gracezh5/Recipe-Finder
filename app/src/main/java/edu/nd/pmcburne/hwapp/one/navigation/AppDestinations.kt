package edu.nd.pmcburne.hwapp.one.navigation

object AppDestinations {
    const val LOGIN = "login"
    const val INGREDIENTS = "ingredients"
    const val SETTINGS = "settings"
    const val CREATE_ACCOUNT = "create_account"
    const val FORGOT_PASSWORD = "forgot_password"
    const val GOOGLE_SIGN_IN = "google_sign_in"

    const val FAVORITES = "favorites"

    const val SOCIAL_FEED = "social_feed"

    const val CREATE_POST = "create_post"

    private const val RECIPE_RESULTS_BASE = "recipe_results"
    const val RECIPE_RESULTS_INGREDIENTS_ARG = "ingredients"
    const val RECIPE_RESULTS = "$RECIPE_RESULTS_BASE/{$RECIPE_RESULTS_INGREDIENTS_ARG}"
    private const val RECIPE_DETAILS_BASE = "recipe_details"
    const val RECIPE_DETAILS_ID_ARG = "mealId"
    const val RECIPE_DETAILS = "$RECIPE_DETAILS_BASE/{$RECIPE_DETAILS_ID_ARG}"

    fun recipeResultsRoute(encodedIngredients: String): String {
        return "$RECIPE_RESULTS_BASE/$encodedIngredients"
    }

    fun recipeDetailsRoute(mealId: String): String {
        return "$RECIPE_DETAILS_BASE/$mealId"
    }
}
