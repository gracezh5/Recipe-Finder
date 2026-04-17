package edu.nd.pmcburne.hwapp.one.ui.screens.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

class LoginViewModel : ViewModel() {
    private val auth = Firebase.auth

    var uiState by mutableStateOf(
        LoginUiState(isAuthenticated = auth.currentUser != null)
    )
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

    fun signIn() {
        val email = uiState.email.trim()
        val password = uiState.password

        if (email.isBlank() || password.isBlank()) {
            uiState = uiState.copy(errorMessage = "Enter both email and password.")
            return
        }

        uiState = uiState.copy(
            isLoading = true,
            errorMessage = null
        )

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                uiState = if (task.isSuccessful) {
                    uiState.copy(
                        isLoading = false,
                        errorMessage = null,
                        isAuthenticated = true
                    )
                } else {
                    uiState.copy(
                        isLoading = false,
                        errorMessage = task.exception?.localizedMessage
                            ?: "Email/password sign-in failed."
                    )
                }
            }
    }

    fun onGoogleSignInStarted() {
        uiState = uiState.copy(
            isLoading = true,
            errorMessage = null
        )
    }

    fun onGoogleSignInSuccess() {
        uiState = uiState.copy(
            isLoading = false,
            errorMessage = null,
            isAuthenticated = true
        )
    }

    fun onGoogleSignInError(message: String) {
        uiState = uiState.copy(
            isLoading = false,
            errorMessage = message
        )
    }

    fun clearError() {
        uiState = uiState.copy(errorMessage = null)
    }

    fun consumeAuthentication() {
        uiState = uiState.copy(isAuthenticated = false)
    }
}
