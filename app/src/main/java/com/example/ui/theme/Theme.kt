package com.example.ui.theme

import android.content.Context
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

object AppThemeStore {
    private const val PREFS_NAME = "neon_chat_theme_prefs"
    private const val KEY_IS_LIGHT_THEME = "is_light_theme"

    fun isLightTheme(context: Context): Boolean =
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_IS_LIGHT_THEME, true)

    fun setLightTheme(context: Context, isLight: Boolean) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_IS_LIGHT_THEME, isLight)
            .apply()
    }
}

val LocalIsLightTheme = staticCompositionLocalOf { true }

private val NeonChatLightColorScheme = lightColorScheme(
    primary = PureBlack,
    onPrimary = PureWhite,
    primaryContainer = SoftGraySurface,
    onPrimaryContainer = PureBlack,
    secondary = PureBlack,
    onSecondary = PureWhite,
    secondaryContainer = SoftGraySurface,
    onSecondaryContainer = PureBlack,
    tertiary = VerifiedBlue,
    onTertiary = PureWhite,
    background = PureWhite,
    onBackground = PureBlack,
    surface = PureWhite,
    onSurface = PureBlack,
    surfaceVariant = SoftGraySurface,
    onSurfaceVariant = MutedText,
    outline = NavBarBorder,
    outlineVariant = LightGrayDivider,
    error = BanRed,
    onError = PureWhite,
    errorContainer = SoftRedBg,
    onErrorContainer = BanRed
)

private val NeonChatDarkColorScheme = darkColorScheme(
    primary = PureWhite,
    onPrimary = PureBlack,
    primaryContainer = DarkSurfaceVariant,
    onPrimaryContainer = PureWhite,
    secondary = PureWhite,
    onSecondary = PureBlack,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = PureWhite,
    tertiary = VerifiedBlue,
    onTertiary = PureWhite,
    background = DarkBackground,
    onBackground = PureWhite,
    surface = DarkSurface,
    onSurface = PureWhite,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMutedText,
    outline = DarkDivider,
    outlineVariant = DarkDivider,
    error = BanRed,
    onError = PureWhite,
    errorContainer = ColorTokens.DarkErrorBg,
    onErrorContainer = PureWhite
)

private object ColorTokens {
    val DarkErrorBg = androidx.compose.ui.graphics.Color(0xFF450A0A)
}

private val NeonChatShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun NeonChatTheme(
    isLightTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val scheme = if (isLightTheme) NeonChatLightColorScheme else NeonChatDarkColorScheme
    CompositionLocalProvider(LocalIsLightTheme provides isLightTheme) {
        MaterialTheme(
            colorScheme = scheme,
            typography = NeonChatTypography,
            shapes = NeonChatShapes,
            content = content
        )
    }
}
