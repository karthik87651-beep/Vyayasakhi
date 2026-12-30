package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = DeepEmerald,
    onPrimary = Color.White,
    primaryContainer = EmeraldTint,
    onPrimaryContainer = DeepEmerald,
    secondary = Terracotta,
    onSecondary = Color.White,
    secondaryContainer = TerracottaBgLight,
    onSecondaryContainer = Terracotta,
    tertiary = WarmAmber,
    onTertiary = Color.White,
    background = WarmCanvas,
    onBackground = DeepInk,
    surface = PureWhite,
    onSurface = DeepInk,
    surfaceVariant = SoftStone,
    onSurfaceVariant = MutedSlate,
    outline = HairlineLight,
    outlineVariant = HairlineLight,
    error = Terracotta,
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = LuminousEmerald,
    onPrimary = Color(0xFF0A241D),
    primaryContainer = EmeraldDarkTint,
    onPrimaryContainer = Color(0xFFA7E3D2),
    secondary = TerracottaDark,
    onSecondary = Color(0xFF2D120C),
    secondaryContainer = TerracottaBgDark,
    onSecondaryContainer = TerracottaDark,
    tertiary = WarmAmberDark,
    onTertiary = Color(0xFF2C1F0A),
    background = CharcoalCanvas,
    onBackground = WarmIvory,
    surface = CharcoalCard,
    onSurface = WarmIvory,
    surfaceVariant = CharcoalElevated,
    onSurfaceVariant = MutedAsh,
    outline = HairlineDark,
    outlineVariant = HairlineDark,
    error = TerracottaDark,
    onError = Color(0xFF2D120C)
)

val VyayaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

val LocalVyayaColors = staticCompositionLocalOf { LightVyayaColors }

object VyayaThemeTokens {
    val colors: VyayaColors
        @Composable
        @ReadOnlyComposable
        get() = LocalVyayaColors.current
}

@Composable
fun VyayaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val vyayaColors = if (darkTheme) DarkVyayaColors else LightVyayaColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    CompositionLocalProvider(LocalVyayaColors provides vyayaColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = VyayaTypography,
            shapes = VyayaShapes,
            content = content
        )
    }
}
