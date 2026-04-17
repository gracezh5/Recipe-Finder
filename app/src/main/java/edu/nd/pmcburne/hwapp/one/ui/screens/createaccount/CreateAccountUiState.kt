package edu.nd.pmcburne.hwapp.one.ui.screens.createaccount

data class CreateAccountUiState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isAccountCreated: Boolean = false
)
