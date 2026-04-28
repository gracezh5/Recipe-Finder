package edu.nd.pmcburne.hwapp.one.ui.screens.results

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import edu.nd.pmcburne.hwapp.one.ui.components.AppTopBar
import edu.nd.pmcburne.hwapp.one.ui.screens.settings.RecipePreferences
import edu.nd.pmcburne.hwapp.one.ui.theme.HWStarterRepoTheme
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeResultsRoute(
    viewModel: RecipeResultsViewModel,
    selectedIngredients: List<String>,
    preferences: RecipePreferences,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onRecipeClick: (RecipeSummary) -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(selectedIngredients, preferences) {
        viewModel.loadRecipes(
            selectedIngredients = selectedIngredients,
            preferences = preferences
        )
    }

    val uiState by viewModel.uiState.collectAsState()
    RecipeResultsScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onHomeClick = onHomeClick,
        onRetryClick = viewModel::retry,
        onRecipeClick = onRecipeClick,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeResultsScreen(
    uiState: RecipeResultsUiState,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onRetryClick: () -> Unit,
    onRecipeClick: (RecipeSummary) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            AppTopBar(
                title = "Recipe Results",
                onLogoClick = onHomeClick,
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                text = if (uiState.selectedIngredients.isEmpty()) {
                    "No ingredients selected"
                } else {
                    "Matches for: ${uiState.selectedIngredients.joinToString()}"
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                !uiState.errorMessage.isNullOrBlank() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = uiState.errorMessage,
                            color = MaterialTheme.colorScheme.error
                        )
                        Button(onClick = onRetryClick) {
                            Text(text = "Retry")
                        }
                    }
                }

                uiState.recipes.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "No recipes matched all selected ingredients and settings.",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "Try removing one ingredient or loosening your dietary or difficulty preferences.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(uiState.recipes, key = { it.id }) { recipe ->
                            RecipeResultCard(
                                recipe = recipe,
                                onClick = { onRecipeClick(recipe) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecipeResultCard(
    recipe: RecipeSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (recipe.thumbnailUrl.isNotBlank()) {
                NetworkMealThumbnail(
                    imageUrl = recipe.thumbnailUrl,
                    contentDescription = recipe.name,
                    modifier = Modifier
                        .size(width = 78.dp, height = 78.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Surface(
                    modifier = Modifier.size(width = 78.dp, height = 78.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {}
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = recipe.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Matches: ${recipe.matchedIngredients.joinToString()}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (recipe.inferredDifficulty.isNotBlank()) {
                    Text(
                        text = "Difficulty: ${recipe.inferredDifficulty}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Text(
                    text = listOf(recipe.category, recipe.area)
                        .filter { it.isNotBlank() }
                        .joinToString(" - ")
                        .ifBlank { "Meal ID: ${recipe.id}" },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun NetworkMealThumbnail(
    imageUrl: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val bitmapState = produceState<Result<android.graphics.Bitmap?>>(initialValue = Result.success(null), imageUrl) {
        value = runCatching {
            withContext(Dispatchers.IO) {
                val connection = URL(imageUrl).openConnection() as HttpURLConnection
                try {
                    connection.connectTimeout = 10_000
                    connection.readTimeout = 10_000
                    connection.inputStream.use { inputStream ->
                        BitmapFactory.decodeStream(inputStream)
                    }
                } finally {
                    connection.disconnect()
                }
            }
        }
    }

    val bitmap = bitmapState.value.getOrNull()

    if (bitmap != null) {
        androidx.compose.foundation.Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    } else if (bitmapState.value.isFailure) {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "No image",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    } else {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Box(contentAlignment = Alignment.Center) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .height(4.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RecipeResultsScreenPreview() {
    HWStarterRepoTheme {
        RecipeResultsScreen(
            uiState = RecipeResultsUiState(
                selectedIngredients = listOf("Chicken", "Rice"),
                isLoading = false,
                recipes = listOf(
                    RecipeSummary(
                        id = "52772",
                        name = "Teriyaki Chicken Casserole",
                        thumbnailUrl = "",
                        matchedIngredients = listOf("Chicken", "Rice")
                    ),
                    RecipeSummary(
                        id = "52818",
                        name = "Chicken Fajita Mac and Cheese",
                        thumbnailUrl = "",
                        matchedIngredients = listOf("Chicken")
                    )
                )
            ),
            onBackClick = {},
            onHomeClick = {},
            onRetryClick = {},
            onRecipeClick = {}
        )
    }
}
