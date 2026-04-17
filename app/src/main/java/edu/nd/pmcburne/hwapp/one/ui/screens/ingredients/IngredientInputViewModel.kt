package edu.nd.pmcburne.hwapp.one.ui.screens.ingredients

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class IngredientInputViewModel(
    private val repository: TheMealDbIngredientRepository = TheMealDbIngredientRepository()
) : ViewModel() {
    var uiState by mutableStateOf(IngredientInputUiState())
        private set

    init {
        loadIngredients()
    }

    fun onIngredientNameChange(newValue: String) {
        uiState = uiState.copy(
            ingredientName = newValue,
            errorMessage = null
        )
    }

    fun addIngredient() {
        val newIngredient = uiState.ingredientName.trim()
        if (newIngredient.isBlank()) {
            uiState = uiState.copy(errorMessage = "Enter an ingredient first.")
            return
        }

        val matchingIngredient = uiState.availableIngredients.firstOrNull {
            it.equals(newIngredient, ignoreCase = true)
        }

        if (matchingIngredient == null) {
            uiState = uiState.copy(errorMessage = "Choose an ingredient from the list.")
            return
        }

        if (uiState.ingredients.any { it.equals(newIngredient, ignoreCase = true) }) {
            uiState = uiState.copy(
                ingredientName = "",
                errorMessage = "That ingredient is already in the list."
            )
            return
        }

        uiState = uiState.copy(
            ingredientName = "",
            ingredients = uiState.ingredients + matchingIngredient,
            errorMessage = null
        )
    }

    fun removeIngredient(ingredient: String) {
        uiState = uiState.copy(
            ingredients = uiState.ingredients.filterNot { it == ingredient },
            errorMessage = null
        )
    }

    fun retryLoadingIngredients() {
        loadIngredients()
    }

    private fun loadIngredients() {
        uiState = uiState.copy(
            isLoadingIngredients = true,
            errorMessage = null
        )

        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    repository.fetchIngredients()
                }
            }.onSuccess { ingredients ->
                uiState = uiState.copy(
                    availableIngredients = ingredients,
                    isLoadingIngredients = false
                )
            }.onFailure {
                uiState = uiState.copy(
                    availableIngredients = emptyList(),
                    isLoadingIngredients = false,
                    errorMessage = "Couldn't load ingredients from TheMealDB. Check your connection and try again."
                )
            }
        }
    }
}
