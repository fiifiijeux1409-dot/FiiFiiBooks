
package com.fiifiibooks.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val FiiDarkColorScheme = darkColorScheme(
    primary = FiiGreen,
    secondary = FiiCyan,
    background = FiiBlack,
    surface = FiiDark,
    onPrimary = FiiBlack,
    onSecondary = FiiBlack,
    onBackground = FiiWhite,
    onSurface = FiiWhite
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
