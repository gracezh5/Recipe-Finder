package edu.nd.pmcburne.hwapp.one.ui.screens.results

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import edu.nd.pmcburne.hwapp.one.ui.components.AppTopBar
import edu.nd.pmcburne.hwapp.one.ui.screens.settings.MeasurementUnit
import edu.nd.pmcburne.hwapp.one.ui.theme.HWStarterRepoTheme
import edu.nd.pmcburne.hwapp.one.utils.sharing.ShareUtils
import kotlin.math.roundToInt

@Composable
fun RecipeDetailsRoute(
    viewModel: RecipeDetailsViewModel,
    mealId: String,
    measurementUnit: MeasurementUnit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(mealId) {
        viewModel.loadRecipe(mealId)
    }

    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    
    RecipeDetailsScreen(
        uiState = uiState,
        measurementUnit = measurementUnit,
        onBackClick = onBackClick,
        onToggleFavorite = viewModel::toggleFavorite,
        onShareClick = { recipe ->
            ShareUtils.shareRecipe(context, recipe.name, recipe.id)
        },
        onRetryClick = viewModel::retry,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailsScreen(
    uiState: RecipeDetailsUiState,
    measurementUnit: MeasurementUnit,
    onBackClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShareClick: (RecipeSummary) -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            AppTopBar(
                title = "Recipe Details",
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    if (uiState.recipe != null) {
                        IconButton(onClick = { onShareClick(uiState.recipe) }) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share recipe"
                            )
                        }
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector = if (uiState.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = if (uiState.isFavorite) "Remove from favorites" else "Add to favorites",
                                tint = if (uiState.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            !uiState.errorMessage.isNullOrBlank() -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp),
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

            uiState.recipe != null -> {
                RecipeDetailsContent(
                    recipe = uiState.recipe,
                    measurementUnit = measurementUnit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecipeDetailsContent(
    recipe: RecipeSummary,
    measurementUnit: MeasurementUnit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Recipe Image
        if (recipe.thumbnailUrl.isNotBlank()) {
            AsyncImage(
                model = recipe.thumbnailUrl,
                contentDescription = recipe.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
        }

        Text(
            text = recipe.name,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = listOf(recipe.category, recipe.area, recipe.inferredDifficulty)
                .filter { it.isNotBlank() && it.lowercase() != "null" }
                .joinToString(" • "),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )

        val filteredTags = recipe.tags.filter { it.isNotBlank() && it.lowercase() != "null" }
        if (filteredTags.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filteredTags.forEach { tag ->
                    SuggestionChip(
                        onClick = { },
                        label = { Text(tag) }
                    )
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        // Ingredients Section in a Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Ingredients (${measurementUnit.label})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                recipe.ingredients.forEach { ingredient ->
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "${ingredient.measurement.convertMeasurement(measurementUnit)} ${ingredient.name}".trim(),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }

        // Instructions Section in a Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Instructions",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = recipe.instructions.ifBlank { "No instructions available." },
                    style = MaterialTheme.typography.bodyLarge,
                    lineHeight = 24.sp
                )
            }
        }
    }
}

private fun String.convertMeasurement(measurementUnit: MeasurementUnit): String {
    if (isBlank()) {
        return ""
    }

    return when (measurementUnit) {
        MeasurementUnit.METRIC -> convertToMetric()
        MeasurementUnit.IMPERIAL -> convertToImperial()
    }
}

private fun String.convertToMetric(): String {
    return convertUnit("lb", "g", 453.592) ?: convertUnit("lbs", "g", 453.592)
        ?: convertUnit("oz", "g", 28.3495)
        ?: convertUnit("fl oz", "ml", 29.5735)
        ?: this
}

private fun String.convertToImperial(): String {
    return convertUnit("kg", "lb", 2.20462) ?: convertUnit("g", "oz", 0.035274)
        ?: convertUnit("ml", "fl oz", 0.033814)
        ?: convertUnit("l", "fl oz", 33.814)
        ?: this
}

private fun String.convertUnit(
    fromUnit: String,
    toUnit: String,
    multiplier: Double
): String? {
    val regex = Regex("""^\s*(\d+(?:\.\d+)?)\s+$fromUnit\b(.*)$""", RegexOption.IGNORE_CASE)
    val match = regex.find(this) ?: return null
    val amount = match.groupValues[1].toDoubleOrNull() ?: return null
    val convertedAmount = amount * multiplier
    val suffix = match.groupValues[2].trim()
    return "${convertedAmount.formatMeasurementAmount()} $toUnit $suffix".trim()
}

private fun Double.formatMeasurementAmount(): String {
    return if (this >= 10) {
        roundToInt().toString()
    } else {
        String.format("%.1f", this).trimEnd('0').trimEnd('.')
    }
}

@Preview(showBackground = true)
@Composable
private fun RecipeDetailsScreenPreview() {
    HWStarterRepoTheme {
        RecipeDetailsScreen(
            uiState = RecipeDetailsUiState(
                isLoading = false,
                recipe = RecipeSummary(
                    id = "52772",
                    name = "Teriyaki Chicken Casserole",
                    thumbnailUrl = "",
                    matchedIngredients = listOf("Chicken", "Rice"),
                    category = "Chicken",
                    area = "Japanese",
                    inferredDifficulty = "Medium",
                    ingredients = listOf(
                        RecipeIngredient("Chicken", "1 lb"),
                        RecipeIngredient("Rice", "2 cups")
                    ),
                    instructions = "Cook everything together until done."
                ),
                isFavorite = true
            ),
            measurementUnit = MeasurementUnit.METRIC,
            onBackClick = {},
            onToggleFavorite = {},
            onShareClick = {},
            onRetryClick = {}
        )
    }
}
