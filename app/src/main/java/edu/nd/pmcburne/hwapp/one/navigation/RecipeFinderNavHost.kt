package edu.nd.pmcburne.hwapp.one.navigation

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CustomCredential
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import edu.nd.pmcburne.hwapp.one.R
import edu.nd.pmcburne.hwapp.one.ui.screens.createaccount.CreateAccountScreen
import edu.nd.pmcburne.hwapp.one.ui.screens.createaccount.CreateAccountViewModel
import edu.nd.pmcburne.hwapp.one.ui.screens.favorites.FavoritesRepository
import edu.nd.pmcburne.hwapp.one.ui.screens.favorites.FavoritesRoute
import edu.nd.pmcburne.hwapp.one.ui.screens.favorites.FavoritesViewModel
import edu.nd.pmcburne.hwapp.one.ui.screens.ingredients.IngredientInputScreen
import edu.nd.pmcburne.hwapp.one.ui.screens.ingredients.IngredientInputViewModel
import edu.nd.pmcburne.hwapp.one.ui.screens.login.LoginScreen
import edu.nd.pmcburne.hwapp.one.ui.screens.login.LoginViewModel
import edu.nd.pmcburne.hwapp.one.ui.screens.results.RecipeDetailsRoute
import edu.nd.pmcburne.hwapp.one.ui.screens.results.RecipeDetailsViewModel
import edu.nd.pmcburne.hwapp.one.ui.screens.results.RecipeResultsRoute
import edu.nd.pmcburne.hwapp.one.ui.screens.results.RecipeResultsViewModel
import edu.nd.pmcburne.hwapp.one.ui.screens.settings.RecipePreferencesRepository
import edu.nd.pmcburne.hwapp.one.ui.screens.settings.SettingsScreen
import edu.nd.pmcburne.hwapp.one.ui.screens.social.CreatePostScreen
import edu.nd.pmcburne.hwapp.one.ui.screens.social.SocialFeedScreen
import edu.nd.pmcburne.hwapp.one.ui.screens.social.SocialRepository
import edu.nd.pmcburne.hwapp.one.ui.screens.social.SocialViewModel
import java.net.URLDecoder
import java.net.URLEncoder
import kotlinx.coroutines.launch

@Composable
fun RecipeFinderNavHost() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val activity = context.findActivity()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val firebaseAuth = remember { Firebase.auth }
    val scope = rememberCoroutineScope()
    val webClientId = context.getString(R.string.default_web_client_id)
    
    val preferencesRepository = remember(context) {
        RecipePreferencesRepository(context.applicationContext)
    }
    val favoritesRepository = remember(context) {
        FavoritesRepository(context.applicationContext)
    }
    val socialRepository = remember(context) {
        SocialRepository(context.applicationContext)
    }
    
    var recipePreferences by remember {
        mutableStateOf(preferencesRepository.loadPreferences())
    }
    var currentUserId by remember {
        mutableStateOf(firebaseAuth.currentUser?.uid)
    }
    val navigateToIngredients = {
        navController.navigate(AppDestinations.INGREDIENTS) {
            popUpTo(AppDestinations.INGREDIENTS) { inclusive = false }
            launchSingleTop = true
        }
    }

    DisposableEffect(firebaseAuth) {
        val authStateListener = FirebaseAuth.AuthStateListener { auth ->
            currentUserId = auth.currentUser?.uid
        }
        firebaseAuth.addAuthStateListener(authStateListener)
        onDispose {
            firebaseAuth.removeAuthStateListener(authStateListener)
        }
    }

    LaunchedEffect(currentUserId) {
        recipePreferences = preferencesRepository.loadPreferences()
    }

    NavHost(
        navController = navController,
        startDestination = AppDestinations.LOGIN
    ) {
        composable(AppDestinations.LOGIN) {
            val viewModel: LoginViewModel = viewModel()

            LaunchedEffect(viewModel.uiState.isAuthenticated) {
                if (viewModel.uiState.isAuthenticated) {
                    navController.navigate(AppDestinations.INGREDIENTS) {
                        popUpTo(AppDestinations.LOGIN) { inclusive = true }
                    }
                    viewModel.consumeAuthentication()
                }
            }

            LoginScreen(
                uiState = viewModel.uiState,
                onEmailChange = viewModel::onEmailChange,
                onPasswordChange = viewModel::onPasswordChange,
                onLoginClick = {
                    if (activity == null) {
                        viewModel.onGoogleSignInError("Authentication is unavailable right now.")
                        return@LoginScreen
                    }
                    viewModel.signIn()
                },
                onCreateAccountClick = {
                    viewModel.clearError()
                    navController.navigate(AppDestinations.CREATE_ACCOUNT)
                },
                onGoogleSignInClick = {
                    if (activity == null) {
                        viewModel.onGoogleSignInError("Google sign-in is unavailable right now.")
                        return@LoginScreen
                    }
                    if (webClientId.isBlank()) {
                        viewModel.onGoogleSignInError(
                            "Google sign-in is not configured. Check Firebase google-services setup."
                        )
                        return@LoginScreen
                    }

                    viewModel.onGoogleSignInStarted()

                    scope.launch {
                        try {
                            val response = try {
                                credentialManager.getCredential(
                                    context = activity,
                                    request = buildGoogleSignInRequest(
                                        webClientId = webClientId,
                                        filterAuthorizedAccounts = true
                                    )
                                )
                            } catch (_: NoCredentialException) {
                                credentialManager.getCredential(
                                    context = activity,
                                    request = buildGoogleSignInRequest(
                                        webClientId = webClientId,
                                        filterAuthorizedAccounts = false
                                    )
                                )
                            }

                            val credential = response.credential
                            if (
                                credential is CustomCredential &&
                                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                            ) {
                                val googleTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                                val firebaseCredential = GoogleAuthProvider.getCredential(
                                    googleTokenCredential.idToken,
                                    null
                                )

                                firebaseAuth.signInWithCredential(firebaseCredential)
                                    .addOnCompleteListener(activity) { task ->
                                        if (task.isSuccessful) {
                                            viewModel.onGoogleSignInSuccess()
                                        } else {
                                            viewModel.onGoogleSignInError(
                                                task.exception?.localizedMessage ?: "Google sign-in failed."
                                            )
                                        }
                                    }
                            } else {
                                viewModel.onGoogleSignInError(
                                    "Google sign-in returned an unexpected credential."
                                )
                            }
                        } catch (error: GetCredentialException) {
                            viewModel.onGoogleSignInError(
                                when (error) {
                                    is NoCredentialException -> {
                                        "No Google account is available on this device. On an emulator, use a Google Play system image and add an account in Android Settings."
                                    }

                                    else -> error.localizedMessage ?: "Google sign-in failed."
                                }
                            )
                        } catch (error: Exception) {
                            viewModel.onGoogleSignInError(
                                error.localizedMessage ?: "Google sign-in failed."
                            )
                        }
                    }
                },
                onForgotPasswordClick = {
                    navController.navigate(AppDestinations.FORGOT_PASSWORD)
                }
            )
        }

        composable(AppDestinations.INGREDIENTS) {
            val viewModel: IngredientInputViewModel = viewModel()
            IngredientInputScreen(
                uiState = viewModel.uiState,
                onIngredientNameChange = viewModel::onIngredientNameChange,
                onAddIngredientClick = viewModel::addIngredient,
                onRemoveIngredientClick = viewModel::removeIngredient,
                onContinueClick = {
                    val encodedIngredients = viewModel.uiState.ingredients.joinToString("|") {
                        URLEncoder.encode(it, "UTF-8")
                    }
                    navController.navigate(AppDestinations.recipeResultsRoute(encodedIngredients))
                },
                onHomeClick = navigateToIngredients,
                onFavoritesClick = {
                    navController.navigate(AppDestinations.FAVORITES)
                },
                onSettingsClick = {
                    navController.navigate(AppDestinations.SETTINGS)
                },
                onRetryLoadIngredientsClick = viewModel::retryLoadingIngredients,
                onSocialClick = {
                    navController.navigate(AppDestinations.SOCIAL_FEED)
                }
            )
        }

        composable(AppDestinations.SETTINGS) {
            SettingsScreen(
                currentUserEmail = firebaseAuth.currentUser?.email,
                authProvider = firebaseAuth.currentUser
                    ?.providerData
                    ?.firstOrNull { it.providerId != "firebase" }
                    ?.providerId,
                preferences = recipePreferences,
                onPreferencesChange = { updatedPreferences ->
                    recipePreferences = updatedPreferences
                    preferencesRepository.savePreferences(updatedPreferences)
                },
                onBackClick = { navController.popBackStack() },
                onHomeClick = navigateToIngredients,
                onLogoutClick = {
                    scope.launch {
                        try {
                            credentialManager.clearCredentialState(ClearCredentialStateRequest())
                        } catch (_: Exception) {
                            // Best effort; Firebase sign-out is still the source of truth.
                        } finally {
                            firebaseAuth.signOut()
                            navController.navigate(AppDestinations.LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }
                }
            )
        }

        composable(AppDestinations.FAVORITES) {
            val viewModel: FavoritesViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return FavoritesViewModel(favoritesRepository) as T
                    }
                }
            )
            FavoritesRoute(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() },
                onRecipeClick = { recipe ->
                    navController.navigate(AppDestinations.recipeDetailsRoute(recipe.id))
                },
                onSocialClick = {
                    navController.navigate(AppDestinations.SOCIAL_FEED)
                },
                onSettingsClick = {
                    navController.navigate(AppDestinations.SETTINGS)
                },
                onRecipesClick = navigateToIngredients
            )
        }

        composable(AppDestinations.SOCIAL_FEED) {
            val viewModel: SocialViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return SocialViewModel(socialRepository) as T
                    }
                }
            )
            SocialFeedScreen(
                viewModel = viewModel,
                onCreatePostClick = {
                    navController.navigate(AppDestinations.CREATE_POST)
                },
                onBackClick = {
                    navController.popBackStack()
                },
                onFavoritesClick = {
                    navController.navigate(AppDestinations.FAVORITES)
                },
                onSettingsClick = {
                    navController.navigate(AppDestinations.SETTINGS)
                },
                onRecipesClick = navigateToIngredients
            )
        }

        composable(AppDestinations.CREATE_POST) {
            val viewModel: SocialViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return SocialViewModel(socialRepository) as T
                    }
                }
            )
            CreatePostScreen(
                viewModel = viewModel,
                onPostCreated = {
                    navController.popBackStack()
                },
                onBackClick = {
                    navController.popBackStack()
                },
                onHomeClick = navigateToIngredients
            )
        }

        composable(AppDestinations.CREATE_ACCOUNT) {
            val viewModel: CreateAccountViewModel = viewModel()

            LaunchedEffect(viewModel.uiState.isAccountCreated) {
                if (viewModel.uiState.isAccountCreated) {
                    navController.navigate(AppDestinations.INGREDIENTS) {
                        popUpTo(AppDestinations.LOGIN) { inclusive = true }
                    }
                    viewModel.consumeAccountCreated()
                }
            }

            CreateAccountScreen(
                uiState = viewModel.uiState,
                onEmailChange = viewModel::onEmailChange,
                onPasswordChange = viewModel::onPasswordChange,
                onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
                onCreateAccountClick = {
                    if (activity == null) {
                        viewModel.clearError()
                        return@CreateAccountScreen
                    }
                    viewModel.createAccount()
                },
                onBackToLoginClick = {
                    viewModel.clearError()
                    navController.popBackStack()
                }
            )
        }

        composable(AppDestinations.FORGOT_PASSWORD) {
            PlaceholderScreen(
                title = "Forgot Password",
                description = "TODO: Add password reset flow here later.",
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(AppDestinations.GOOGLE_SIGN_IN) {
            PlaceholderScreen(
                title = "Google Sign-In",
                description = "TODO: Add Google authentication later.",
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = AppDestinations.RECIPE_RESULTS,
            arguments = listOf(
                navArgument(AppDestinations.RECIPE_RESULTS_INGREDIENTS_ARG) {
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val viewModel: RecipeResultsViewModel = viewModel()
            val selectedIngredients = backStackEntry.arguments
                ?.getString(AppDestinations.RECIPE_RESULTS_INGREDIENTS_ARG)
                .orEmpty()
                .split("|")
                .mapNotNull { encoded ->
                    URLDecoder.decode(encoded, "UTF-8").takeIf { it.isNotBlank() }
                }

            RecipeResultsRoute(
                viewModel = viewModel,
                selectedIngredients = selectedIngredients,
                preferences = recipePreferences,
                onBackClick = { navController.popBackStack() },
                onHomeClick = navigateToIngredients,
                onRecipeClick = { recipe ->
                    navController.navigate(AppDestinations.recipeDetailsRoute(recipe.id))
                }
            )
        }

        composable(
            route = AppDestinations.RECIPE_DETAILS,
            arguments = listOf(
                navArgument(AppDestinations.RECIPE_DETAILS_ID_ARG) {
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val viewModel: RecipeDetailsViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return RecipeDetailsViewModel(favoritesRepository = favoritesRepository) as T
                    }
                }
            )
            val mealId = backStackEntry.arguments
                ?.getString(AppDestinations.RECIPE_DETAILS_ID_ARG)
                .orEmpty()

            RecipeDetailsRoute(
                viewModel = viewModel,
                mealId = mealId,
                measurementUnit = recipePreferences.measurementUnit,
                onBackClick = { navController.popBackStack() },
                onHomeClick = navigateToIngredients
            )
        }
    }
}

private fun buildGoogleSignInRequest(
    webClientId: String,
    filterAuthorizedAccounts: Boolean
): GetCredentialRequest {
    val googleIdOption = GetGoogleIdOption.Builder()
        .setServerClientId(webClientId)
        .setFilterByAuthorizedAccounts(filterAuthorizedAccounts)
        .build()

    return GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
}

private tailrec fun Context.findActivity(): Activity? {
    return when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}
