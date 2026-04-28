package edu.nd.pmcburne.hwapp.one.ui.screens.ingredients

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import edu.nd.pmcburne.hwapp.one.ui.components.AppTopBar
import edu.nd.pmcburne.hwapp.one.ui.theme.HWStarterRepoTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IngredientInputScreen(
    uiState: IngredientInputUiState,
    onIngredientNameChange: (String) -> Unit,
    onAddIngredientClick: () -> Unit,
    onRemoveIngredientClick: (String) -> Unit,
    onContinueClick: () -> Unit,
    onHomeClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSocialClick: () -> Unit,
    onRetryLoadIngredientsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val suggestions = remember(uiState.ingredientName, uiState.availableIngredients) {
        if (uiState.ingredientName.isBlank()) {
            emptyList()
        } else {
            uiState.availableIngredients
                .filter { ingredient ->
                    ingredient.contains(uiState.ingredientName.trim(), ignoreCase = true)
                }
                .take(8)
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            AppTopBar(
                title = "Recipe Finder",
                onLogoClick = onHomeClick,
                actions = {
                    IconButton(onClick = onSocialClick) {
                        Icon(
                            imageVector = Icons.Outlined.Groups,
                            contentDescription = "Community Feed"
                        )
                    }
                    IconButton(onClick = onFavoritesClick) {
                        Icon(
                            imageVector = Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favorites"
                        )
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Settings"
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
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Add Ingredients",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.headlineSmall
                )
                Button(onClick = onSocialClick) {
                    Icon(
                        imageVector = Icons.Outlined.Groups,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Community Posts")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = uiState.ingredientName,
                    onValueChange = onIngredientNameChange,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text(text = "Type ingredient...") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = { onAddIngredientClick() }
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = onAddIngredientClick,
                    modifier = Modifier.height(56.dp),
                    enabled = uiState.ingredientName.isNotBlank() && !uiState.isLoadingIngredients
                ) {
                    Text(text = "Add")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (suggestions.isNotEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        suggestions.forEach { ingredient ->
                            Text(
                                text = ingredient,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onIngredientNameChange(ingredient) }
                                    .padding(vertical = 10.dp, horizontal = 4.dp),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            when {
                uiState.isLoadingIngredients -> {
                    Text(
                        text = "Loading ingredients from TheMealDB...",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                uiState.availableIngredients.isEmpty() -> {
                    Text(
                        text = "Ingredient list is unavailable right now.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Tap retry to load TheMealDB ingredients again.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(onClick = onRetryLoadIngredientsClick) {
                        Text(text = "Retry")
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            if (!uiState.errorMessage.isNullOrBlank()) {
                Text(
                    text = uiState.errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (uiState.ingredients.isEmpty()) {
                Text(
                    text = "No ingredients added yet.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    uiState.ingredients.forEach { ingredient ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            modifier = Modifier.clickable {
                                onRemoveIngredientClick(ingredient)
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = ingredient,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Remove",
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Tap an ingredient card to remove it.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onContinueClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = uiState.ingredients.isNotEmpty()
            ) {
                Text(text = "Search Recipes")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun IngredientInputScreenPreview() {
    HWStarterRepoTheme {
        IngredientInputScreen(
            uiState = IngredientInputUiState(
                ingredientName = "",
                ingredients = listOf("Chicken", "Rice", "Tomatoes")
            ),
            onIngredientNameChange = {},
            onAddIngredientClick = {},
            onRemoveIngredientClick = {},
            onContinueClick = {},
            onHomeClick = {},
            onFavoritesClick = {},
            onSettingsClick = {},
            onSocialClick = {},
            onRetryLoadIngredientsClick = {}
        )
    }
}
