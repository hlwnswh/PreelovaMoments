package id.my.byhilwa.preelovamoments.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SunsetScheme = lightColorScheme(
    primary = SunsetPink, onPrimary = SunsetBrown,
    secondary = SoftPeach, onSecondary = SunsetBrown,
    tertiary = LavenderSky, onTertiary = SunsetBrown,
    background = CloudCream, onBackground = SunsetBrown,
    surface = White, onSurface = SunsetBrown,
    surfaceVariant = SoftPink, onSurfaceVariant = SunsetBrown
)

@Composable
fun PreelovaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = SunsetScheme, content = content)
}
