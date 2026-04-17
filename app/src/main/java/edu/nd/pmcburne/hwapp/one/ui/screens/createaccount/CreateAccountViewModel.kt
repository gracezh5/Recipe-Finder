package edu.nd.pmcburne.hwapp.one.ui.screens.createaccount

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

class CreateAccountViewModel : ViewModel() {
    private val auth = Firebase.auth

    var uiState by mutableStateOf(CreateAccountUiState())
        private set

    fun onEmailChange(newValue: String) {
        uiState = uiState.copy(
            email = newValue,
            errorMessage = null
        )
    }

    fun onPasswordChange(newValue: String) {
        uiState = uiState.copy(
            password = newValue,
            errorMessage = null
        )
    }

    fun onConfirmPasswordChange(newValue: String) {
        uiState = uiState.copy(
            confirmPassword = newValue,
            errorMessage = null
        )
    }

    fun createAccount() {
        val email = uiState.email.trim()
        val password = uiState.password
        val confirmPassword = uiState.confirmPassword

        if (email.isBlank() || password.isBlank() || confirmPassword.isBlank()) {
            uiState = uiState.copy(errorMessage = "Fill in all fields.")
            return
        }

        if (password != confirmPassword) {
            uiState = uiState.copy(errorMessage = "Passwords do not match.")
            return
        }

        uiState = uiState.copy(
            isLoading = true,
            errorMessage = null
        )

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                uiState = if (task.isSuccessful) {
                    uiState.copy(
                        isLoading = false,
                        errorMessage = null,
                        isAccountCreated = true
                    )
                } else {
                    uiState.copy(
                        isLoading = false,
                        errorMessage = task.exception?.localizedMessage
                            ?: "Account creation failed."
                    )
                }
            }
    }

    fun clearError() {
        uiState = uiState.copy(errorMessage = null)
    }

    fun consumeAccountCreated() {
        uiState = uiState.copy(isAccountCreated = false)
    }
}
