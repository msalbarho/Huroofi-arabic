package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

val LocalReduceMotion = compositionLocalOf { false }
val LocalAnimationsActive = compositionLocalOf { true }
val LocalReduceVisualEffects = compositionLocalOf { false }

object HuroofiTokens {
    val SpaceXS = 4.dp
    val SpaceSM = 8.dp
    val SpaceMD = 16.dp
    val SpaceLG = 24.dp
    val SpaceXL = 32.dp

    val RadiusCard = 26.dp
    val RadiusButton = 28.dp
    val RadiusPill = 20.dp
    val MinTouchTarget = 48.dp

    const val AnimPressMs = 130
    const val AnimTransitionMs = 260
    const val AnimCelebrateMs = 340
}

private val HuroofiLightColorScheme = lightColorScheme(
    primary = DeepBlue,
    onPrimary = CardWhite,
    primaryContainer = SkyBlueLight,
    onPrimaryContainer = DeepBlue,
    secondary = FreshGreen,
    onSecondary = CardWhite,
    secondaryContainer = MintLight,
    onSecondaryContainer = DarkGreen,
    tertiary = SoftPurple,
    onTertiary = CardWhite,
    tertiaryContainer = LilacLight,
    onTertiaryContainer = DeepPurple,
    background = CreamWhite,
    onBackground = TextDark,
    surface = CardWhite,
    onSurface = TextDark,
    surfaceVariant = MintLight,
    onSurfaceVariant = TextDark,
    error = CheerfulRed,
    onError = CardWhite
)

private val HuroofiDarkColorScheme = darkColorScheme(
    primary = SkyBlue,
    onPrimary = TextDark,
    primaryContainer = DeepBlue,
    onPrimaryContainer = CardWhite,
    secondary = FreshGreen,
    onSecondary = TextDark,
    secondaryContainer = DarkGreen,
    onSecondaryContainer = MintLight,
    tertiary = SoftPurple,
    onTertiary = TextDark,
    background = TextDark,
    onBackground = CreamWhite,
    surface = Color(0xFF1E293B),
    onSurface = CreamWhite
)

@Composable
fun HuroofiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    reduceMotion: Boolean = false,
    animationsActive: Boolean = !reduceMotion,
    reduceVisualEffects: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) HuroofiDarkColorScheme else HuroofiLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            window?.let {
                WindowCompat.setDecorFitsSystemWindows(it, false)
                WindowCompat.getInsetsController(it, view).isAppearanceLightStatusBars = !darkTheme
                WindowCompat.getInsetsController(it, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(
        LocalReduceMotion provides reduceMotion,
        LocalAnimationsActive provides (animationsActive && !reduceMotion),
        LocalReduceVisualEffects provides (reduceVisualEffects || reduceMotion)
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
