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
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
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
import androidx.compose.material3.Surface
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun RecipeDetailsRoute(
    viewModel: RecipeDetailsViewModel,
    mealId: String,
    measurementUnit: MeasurementUnit,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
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
        onHomeClick = onHomeClick,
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
    onHomeClick: () -> Unit,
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
                onLogoClick = onHomeClick,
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
        // --- Recipe Header Image ---
        if (recipe.thumbnailUrl.isNotBlank()) {
            AsyncImage(
                model = recipe.thumbnailUrl,
                contentDescription = recipe.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(24.dp)),
                contentScale = ContentScale.Crop
            )
        }

        // --- Recipe Title ---
        Text(
            text = recipe.name,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
        )

        // --- Info Chips (Category, Area, Difficulty) ---
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (recipe.category.isNotBlank() && recipe.category.lowercase() != "null") {
                InfoChip(icon = Icons.Default.Category, label = recipe.category)
            }
            if (recipe.area.isNotBlank() && recipe.area.lowercase() != "null") {
                InfoChip(icon = Icons.Default.Public, label = recipe.area)
            }
            if (recipe.inferredDifficulty.isNotBlank()) {
                DifficultyBadge(difficulty = recipe.inferredDifficulty)
            }
        }

        // --- Tags ---
        val filteredTags = recipe.tags.filter { it.isNotBlank() && it.lowercase() != "null" }
        if (filteredTags.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filteredTags.forEach { tag ->
                    SuggestionChip(
                        onClick = { },
                        label = { Text(tag, style = MaterialTheme.typography.labelSmall) },
                        shape = RoundedCornerShape(16.dp)
                    )
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 0.5.dp)

        // --- Ingredients Card ---
        SectionCard(title = "Ingredients (${measurementUnit.label})") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                recipe.ingredients.forEach { ingredient ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "${ingredient.measurement.convertMeasurement(measurementUnit)} ${ingredient.name}".trim(),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // --- Instructions Card ---
        SectionCard(title = "Preparation Steps") {
            Text(
                text = recipe.instructions.ifBlank { "No instructions available." },
                style = MaterialTheme.typography.bodyLarge,
                lineHeight = 26.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
private fun InfoChip(icon: ImageVector, label: String) {
    AssistChip(
        onClick = { },
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
        colors = AssistChipDefaults.assistChipColors(
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            leadingIconContentColor = MaterialTheme.colorScheme.primary
        ),
        border = AssistChipDefaults.assistChipBorder(enabled = false),
        shape = RoundedCornerShape(12.dp)
    )
}

@Composable
private fun DifficultyBadge(difficulty: String) {
    val backgroundColor = when (difficulty.lowercase()) {
        "easy" -> Color(0xFFE8F5E9)
        "medium" -> Color(0xFFFFF3E0)
        "hard" -> Color(0xFFFFEBEE)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val textColor = when (difficulty.lowercase()) {
        "easy" -> Color(0xFF2E7D32)
        "medium" -> Color(0xFFEF6C00)
        "hard" -> Color(0xFFC62828)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = difficulty,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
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
    return convertMeasurementWith(METRIC_CONVERSIONS) ?: this
}

private fun String.convertToImperial(): String {
    return convertMeasurementWith(IMPERIAL_CONVERSIONS) ?: this
}

private fun String.convertMeasurementWith(conversions: List<UnitConversion>): String? {
    val trimmedMeasurement = trim()
    conversions.forEach { conversion ->
        val regex = Regex(
            pattern = """^\s*($AMOUNT_PATTERN)\s*${Regex.escape(conversion.fromUnit)}\.?\b(.*)$""",
            option = RegexOption.IGNORE_CASE
        )
        val match = regex.find(trimmedMeasurement) ?: return@forEach
        val convertedAmount = match.groupValues[1]
            .convertAmountExpression(conversion.multiplier, conversion.toUnit)
            ?: return@forEach
        val suffix = match.groupValues[2].stripAlternativeMeasurement(conversions).trim()
        return "$convertedAmount ${conversion.toUnit} $suffix".trim()
    }

    return null
}

private fun String.convertAmountExpression(multiplier: Double, toUnit: String): String? {
    val rangeSeparator = Regex("""\s*(?:-|to)\s*""", RegexOption.IGNORE_CASE)
    val parts = split(rangeSeparator).filter { it.isNotBlank() }
    if (parts.isEmpty() || parts.size > 2) {
        return null
    }

    val convertedParts = parts.map { part ->
        val amount = part.parseMeasurementAmount() ?: return null
        (amount * multiplier).formatMeasurementAmount(toUnit)
    }

    return convertedParts.joinToString("-")
}

private fun String.parseMeasurementAmount(): Double? {
    return trim()
        .split(Regex("""\s+"""))
        .filter { it.isNotBlank() }
        .sumOf { amountPart ->
            amountPart.parseSingleAmount() ?: return null
        }
}

private fun String.parseSingleAmount(): Double? {
    FRACTION_CHARACTERS[this]?.let { return it }
    toDoubleOrNull()?.let { return it }

    val fractionParts = split("/")
    if (fractionParts.size == 2) {
        val numerator = fractionParts[0].toDoubleOrNull()
        val denominator = fractionParts[1].toDoubleOrNull()
        if (numerator != null && denominator != null && denominator != 0.0) {
            return numerator / denominator
        }
    }

    return null
}

private fun String.stripAlternativeMeasurement(conversions: List<UnitConversion>): String {
    val targetUnits = conversions.map { Regex.escape(it.toUnit) }.joinToString("|")
    val alternativeMeasurementRegex = Regex(
        pattern = """\s*\(\s*$AMOUNT_PATTERN\s*(?:$targetUnits)\.?\s*\)""",
        option = RegexOption.IGNORE_CASE
    )
    return replace(alternativeMeasurementRegex, "")
}

private fun Double.formatMeasurementAmount(unit: String): String {
    val roundedAmount = when (unit) {
        "g", "ml" -> {
            if (this >= 10) {
                (this / 5).roundToInt() * 5.0
            } else {
                (this * 2).roundToInt() / 2.0
            }
        }
        else -> {
            if (this >= 10) {
                roundToInt().toDouble()
            } else {
                (this * 2).roundToInt() / 2.0
            }
        }
    }
    return String.format(Locale.US, "%.1f", roundedAmount).trimEnd('0').trimEnd('.')
}

private data class UnitConversion(
    val fromUnit: String,
    val toUnit: String,
    val multiplier: Double
)

private const val AMOUNT_PATTERN =
    """(?:\d+(?:\.\d+)?|\d+/\d+|[¼½¾⅓⅔⅛⅜⅝⅞])(?:\s+(?:\d+/\d+|[¼½¾⅓⅔⅛⅜⅝⅞]))?(?:\s*(?:-|to)\s*(?:\d+(?:\.\d+)?|\d+/\d+|[¼½¾⅓⅔⅛⅜⅝⅞])(?:\s+(?:\d+/\d+|[¼½¾⅓⅔⅛⅜⅝⅞]))?)?"""

private val METRIC_CONVERSIONS = listOf(
    UnitConversion("fluid ounces", "ml", 29.5735),
    UnitConversion("fluid ounce", "ml", 29.5735),
    UnitConversion("fl oz", "ml", 29.5735),
    UnitConversion("fl. oz", "ml", 29.5735),
    UnitConversion("tablespoons", "ml", 14.7868),
    UnitConversion("tablespoon", "ml", 14.7868),
    UnitConversion("tbsp", "ml", 14.7868),
    UnitConversion("tbs", "ml", 14.7868),
    UnitConversion("teaspoons", "ml", 4.92892),
    UnitConversion("teaspoon", "ml", 4.92892),
    UnitConversion("tsp", "ml", 4.92892),
    UnitConversion("cups", "ml", 236.588),
    UnitConversion("cup", "ml", 236.588),
    UnitConversion("pounds", "g", 453.592),
    UnitConversion("pound", "g", 453.592),
    UnitConversion("lbs", "g", 453.592),
    UnitConversion("lb", "g", 453.592),
    UnitConversion("ounces", "g", 28.3495),
    UnitConversion("ounce", "g", 28.3495),
    UnitConversion("oz", "g", 28.3495)
)

private val IMPERIAL_CONVERSIONS = listOf(
    UnitConversion("kilograms", "lb", 2.20462),
    UnitConversion("kilogram", "lb", 2.20462),
    UnitConversion("kg", "lb", 2.20462),
    UnitConversion("grams", "oz", 0.035274),
    UnitConversion("gram", "oz", 0.035274),
    UnitConversion("g", "oz", 0.035274),
    UnitConversion("milliliters", "fl oz", 0.033814),
    UnitConversion("millilitres", "fl oz", 0.033814),
    UnitConversion("milliliter", "fl oz", 0.033814),
    UnitConversion("millilitre", "fl oz", 0.033814),
    UnitConversion("ml", "fl oz", 0.033814),
    UnitConversion("liters", "fl oz", 33.814),
    UnitConversion("litres", "fl oz", 33.814),
    UnitConversion("liter", "fl oz", 33.814),
    UnitConversion("litre", "fl oz", 33.814),
    UnitConversion("l", "fl oz", 33.814)
)

private val FRACTION_CHARACTERS = mapOf(
    "¼" to 0.25,
    "½" to 0.5,
    "¾" to 0.75,
    "⅓" to 1.0 / 3.0,
    "⅔" to 2.0 / 3.0,
    "⅛" to 0.125,
    "⅜" to 0.375,
    "⅝" to 0.625,
    "⅞" to 0.875
)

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
                    tags = listOf("Healthy", "Quick"),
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
            onHomeClick = {},
            onToggleFavorite = {},
            onShareClick = {},
            onRetryClick = {}
        )
    }
}
