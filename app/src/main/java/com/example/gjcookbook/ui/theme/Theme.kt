package com.example.gjcookbook.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = Terracotta,
    onPrimary = Color.White,
    primaryContainer = SoftChip,
    onPrimaryContainer = OnWarm,
    secondary = Caramel,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF0E6DB),
    onSecondaryContainer = OnWarm,
    tertiary = Clay,
    onTertiary = Color.White,
    background = WarmRice,
    onBackground = OnWarm,
    surface = WarmSurface,
    onSurface = OnWarm,
    surfaceVariant = SoftChip,
    onSurfaceVariant = MutedText,
    outline = WarmOutline,
    error = FavoriteRose,
)

private val DarkColorScheme = darkColorScheme(
    primary = CaramelDark,
    onPrimary = WarmRiceDark,
    primaryContainer = SoftChipDark,
    onPrimaryContainer = OnWarmDark,
    secondary = CaramelDark,
    onSecondary = WarmRiceDark,
    secondaryContainer = Color(0xFF3F342C),
    onSecondaryContainer = OnWarmDark,
    tertiary = Color(0xFFBCAAA4),
    onTertiary = WarmRiceDark,
    background = WarmRiceDark,
    onBackground = OnWarmDark,
    surface = WarmSurfaceDark,
    onSurface = OnWarmDark,
    surfaceVariant = SoftChipDark,
    onSurfaceVariant = MutedTextDark,
    outline = Color(0xFF5A5048),
    error = FavoriteRose,
)

@Composable
fun GJcookBookTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
