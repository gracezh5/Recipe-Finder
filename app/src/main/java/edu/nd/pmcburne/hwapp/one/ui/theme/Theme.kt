package edu.nd.pmcburne.hwapp.one.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = SageGreenLight,
    onPrimary = DeepOlive,
    primaryContainer = SoftGreenSurfaceDark,
    onPrimaryContainer = InkDark,
    secondary = TomatoRedLight,
    onSecondary = Color(0xFF5F180F),
    secondaryContainer = Color(0xFF7F2E22),
    onSecondaryContainer = TomatoRedLight,
    tertiary = GoldenApricotLight,
    onTertiary = Color(0xFF4D3300),
    tertiaryContainer = Color(0xFF6E4A00),
    onTertiaryContainer = GoldenApricotLight,
    background = WarmPaperDark,
    onBackground = InkDark,
    surface = CardSurfaceDark,
    onSurface = InkDark,
    surfaceVariant = SoftGreenSurfaceDark,
    onSurfaceVariant = InkMutedDark,
    outline = GentleOutlineDark,
    outlineVariant = Color(0xFF3A463E),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val LightColorScheme = lightColorScheme(
    primary = SageGreen,
    onPrimary = Color.White,
    primaryContainer = FreshMint,
    onPrimaryContainer = DeepOlive,
    secondary = TomatoRed,
    onSecondary = Color.White,
    secondaryContainer = TomatoRedLight,
    onSecondaryContainer = Color(0xFF5F180F),
    tertiary = GoldenApricot,
    onTertiary = Color.White,
    tertiaryContainer = GoldenApricotLight,
    onTertiaryContainer = Color(0xFF4D3300),
    background = WarmPaper,
    onBackground = Ink,
    surface = CardSurface,
    onSurface = Ink,
    surfaceVariant = SoftGreenSurface,
    onSurfaceVariant = InkMuted,
    outline = GentleOutline,
    outlineVariant = Color(0xFFDDE8DF),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

@Composable
fun HWStarterRepoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
