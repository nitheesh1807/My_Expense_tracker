package nith.daily.myexpensetracker.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = FinancialGreenDarkPrimary,
    onPrimary = FinancialGreenDarkOnPrimary,
    primaryContainer = FinancialGreenDarkPrimaryContainer,
    onPrimaryContainer = FinancialGreenDarkOnPrimaryContainer,
    secondary = FinancialGreenDarkSecondary,
    onSecondary = FinancialGreenDarkOnSecondary,
    secondaryContainer = FinancialGreenDarkSecondaryContainer,
    onSecondaryContainer = FinancialGreenDarkOnSecondaryContainer,
    tertiary = FinancialGreenDarkTertiary,
    onTertiary = FinancialGreenDarkOnTertiary,
    tertiaryContainer = FinancialGreenDarkTertiaryContainer,
    onTertiaryContainer = FinancialGreenDarkOnTertiaryContainer,
    background = FinancialGreenDarkBackground,
    onBackground = FinancialGreenDarkOnBackground,
    surface = FinancialGreenDarkSurface,
    onSurface = FinancialGreenDarkOnSurface,
    surfaceVariant = FinancialGreenDarkSurfaceVariant,
    onSurfaceVariant = FinancialGreenDarkOnSurfaceVariant
)

private val LightColorScheme = lightColorScheme(
    primary = FinancialGreenLightPrimary,
    onPrimary = FinancialGreenLightOnPrimary,
    primaryContainer = FinancialGreenLightPrimaryContainer,
    onPrimaryContainer = FinancialGreenLightOnPrimaryContainer,
    secondary = FinancialGreenLightSecondary,
    onSecondary = FinancialGreenLightOnSecondary,
    secondaryContainer = FinancialGreenLightSecondaryContainer,
    onSecondaryContainer = FinancialGreenLightOnSecondaryContainer,
    tertiary = FinancialGreenLightTertiary,
    onTertiary = FinancialGreenLightOnTertiary,
    tertiaryContainer = FinancialGreenLightTertiaryContainer,
    onTertiaryContainer = FinancialGreenLightOnTertiaryContainer,
    background = FinancialGreenLightBackground,
    onBackground = FinancialGreenLightOnBackground,
    surface = FinancialGreenLightSurface,
    onSurface = FinancialGreenLightOnSurface,
    surfaceVariant = FinancialGreenLightSurfaceVariant,
    onSurfaceVariant = FinancialGreenLightOnSurfaceVariant
)

@Composable
fun MyExpenseTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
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
