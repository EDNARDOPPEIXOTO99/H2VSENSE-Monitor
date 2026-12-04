package br.com.h2vsense.monitor.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val H2Blue = Color(0xFF0B3D5C)
val H2Teal = Color(0xFF2C9C93)
val StatusNormal = Color(0xFF2E7D32)
val StatusWarning = Color(0xFFF9A825)
val StatusDanger = Color(0xFFC62828)

private val LightColors = lightColorScheme(
    primary = H2Blue,
    secondary = H2Teal,
    tertiary = H2Teal
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8CC8F0),
    secondary = Color(0xFF6FD6CC),
    tertiary = Color(0xFF6FD6CC)
)

@Composable
fun H2VSENSETheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
