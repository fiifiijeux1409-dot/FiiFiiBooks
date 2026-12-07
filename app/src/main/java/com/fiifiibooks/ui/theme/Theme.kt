
package com.fiifiibooks.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val FiiDarkColorScheme = darkColorScheme(
    primary = FiiGreen,
    onPrimary = FiiBlack,
    secondary = FiiCyan,
    onSecondary = FiiBlack,
    background = FiiBlack,
    onBackground = FiiWhite,
    surface = FiiDark,
    onSurface = FiiWhite,
    surfaceVariant = FiiDark,
    onSurfaceVariant = FiiGrey,
    outline = FiiGreenDark
)

@Composable
fun FiiFiiBooksTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FiiDarkColorScheme,
        typography = FiiTypography,
        content = content
    )
}
