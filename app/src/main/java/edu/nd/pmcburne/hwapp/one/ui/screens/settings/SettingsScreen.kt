package edu.nd.pmcburne.hwapp.one.ui.screens.settings

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import edu.nd.pmcburne.hwapp.one.ui.components.AppTopBar
import edu.nd.pmcburne.hwapp.one.ui.theme.HWStarterRepoTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    currentUserEmail: String?,
    authProvider: String?,
    preferences: RecipePreferences,
    onPreferencesChange: (RecipePreferences) -> Unit,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settingsTabs = listOf("Preferences", "Account")
    val pagerState = rememberPagerState(pageCount = { settingsTabs.size })
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        topBar = {
            AppTopBar(
                title = "Settings",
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
        ) {
            TabRow(selectedTabIndex = pagerState.currentPage) {
                settingsTabs.forEachIndexed { index, title ->
                    Tab(
                        selected = pagerState.currentPage == index,
                        onClick = {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        },
                        text = { Text(text = title) }
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                when (page) {
                    0 -> PreferencesSettingsPage(
                        isVegetarian = preferences.isVegetarian,
                        onVegetarianChange = {
                            onPreferencesChange(preferences.copy(isVegetarian = it))
                        },
                        isVegan = preferences.isVegan,
                        onVeganChange = {
                            onPreferencesChange(preferences.copy(isVegan = it))
                        },
                        isPescatarian = preferences.isPescatarian,
                        onPescatarianChange = {
                            onPreferencesChange(preferences.copy(isPescatarian = it))
                        },
                        isGlutenFree = preferences.isGlutenFree,
                        onGlutenFreeChange = {
                            onPreferencesChange(preferences.copy(isGlutenFree = it))
                        },
                        isDairyFree = preferences.isDairyFree,
                        onDairyFreeChange = {
                            onPreferencesChange(preferences.copy(isDairyFree = it))
                        },
                        selectedDifficulty = preferences.cookingDifficulty,
                        onDifficultyChange = { difficulty ->
                            onPreferencesChange(preferences.copy(cookingDifficulty = difficulty))
                        },
                        selectedMeasurementUnit = preferences.measurementUnit,
                        onMeasurementUnitChange = { unit ->
                            onPreferencesChange(preferences.copy(measurementUnit = unit))
                        }
                    )

                    1 -> AccountSettingsPage(
                        currentUserEmail = currentUserEmail,
                        authProvider = authProvider,
                        onLogoutClick = onLogoutClick
                    )
                }
            }
        }
    }
}

@Composable
private fun PreferencesSettingsPage(
    isVegetarian: Boolean,
    onVegetarianChange: (Boolean) -> Unit,
    isVegan: Boolean,
    onVeganChange: (Boolean) -> Unit,
    isPescatarian: Boolean,
    onPescatarianChange: (Boolean) -> Unit,
    isGlutenFree: Boolean,
    onGlutenFreeChange: (Boolean) -> Unit,
    isDairyFree: Boolean,
    onDairyFreeChange: (Boolean) -> Unit,
    selectedDifficulty: CookingDifficulty,
    onDifficultyChange: (CookingDifficulty) -> Unit,
    selectedMeasurementUnit: MeasurementUnit,
    onMeasurementUnitChange: (MeasurementUnit) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SettingsSectionHeader(title = "Dietary Preferences")
        CheckboxSettingRow(
            text = "Vegetarian",
            checked = isVegetarian,
            onCheckedChange = onVegetarianChange
        )
        CheckboxSettingRow(
            text = "Vegan",
            checked = isVegan,
            onCheckedChange = onVeganChange
        )
        CheckboxSettingRow(
            text = "Pescatarian",
            checked = isPescatarian,
            onCheckedChange = onPescatarianChange
        )
        CheckboxSettingRow(
            text = "Gluten-Free",
            checked = isGlutenFree,
            onCheckedChange = onGlutenFreeChange
        )
        CheckboxSettingRow(
            text = "Dairy-Free",
            checked = isDairyFree,
            onCheckedChange = onDairyFreeChange
        )

        SettingsSectionHeader(title = "Cooking Difficulty")
        CookingDifficulty.entries.forEach { difficulty ->
            RadioSettingRow(
                text = difficulty.label,
                selected = selectedDifficulty == difficulty,
                onClick = { onDifficultyChange(difficulty) }
            )
        }

        SettingsSectionHeader(title = "Measurement Units")
        MeasurementUnit.entries.forEach { unit ->
            RadioSettingRow(
                text = unit.label,
                selected = selectedMeasurementUnit == unit,
                onClick = { onMeasurementUnitChange(unit) }
            )
        }
    }
}

@Composable
private fun AccountSettingsPage(
    currentUserEmail: String?,
    authProvider: String?,
    onLogoutClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Account",
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = currentUserEmail?.let { "Signed in as $it" } ?: "Signed in",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = when (authProvider) {
                "google.com" -> "Provider: Google"
                null -> "Provider: Email/password"
                else -> "Provider: $authProvider"
            },
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
//        Text(
//            text = "If you test Google sign-in on an emulator, use a Google Play image and add a Google account in Android Settings.",
//            color = MaterialTheme.colorScheme.onSurfaceVariant
//        )
        Button(
            onClick = onLogoutClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Log Out")
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HorizontalDivider()
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
private fun CheckboxSettingRow(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge
        )
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun RadioSettingRow(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = selected,
                onClick = onClick
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge
        )
        RadioButton(
            selected = selected,
            onClick = onClick
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    HWStarterRepoTheme {
        SettingsScreen(
            currentUserEmail = "cook@example.com",
            authProvider = "google.com",
            preferences = RecipePreferences(),
            onPreferencesChange = {},
            onBackClick = {},
            onHomeClick = {},
            onLogoutClick = {}
        )
    }
}
