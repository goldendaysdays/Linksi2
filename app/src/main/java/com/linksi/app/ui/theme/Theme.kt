package com.linksi.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.graphics.ColorUtils
import androidx.core.view.WindowCompat
import androidx.datastore.preferences.core.stringPreferencesKey
import com.linksi.app.utils.dataStore
import kotlinx.coroutines.flow.map
import kotlin.math.cos
import kotlin.math.sin

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = OnPrimaryDark,
    primaryContainer = PrimaryContainerDark,
    onPrimaryContainer = OnPrimaryContainerDark,
    secondary = SecondaryDark,
    onSecondary = OnSecondaryDark,
    secondaryContainer = SecondaryContainerDark,
    onSecondaryContainer = OnSecondaryContainerDark,
    tertiary = TertiaryDark,
    onTertiary = OnTertiaryDark,
    tertiaryContainer = TertiaryContainerDark,
    onTertiaryContainer = OnTertiaryContainerDark,
    error = ErrorDark,
    onError = OnErrorDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    inverseSurface = InverseSurfaceDark,
    inverseOnSurface = InverseOnSurfaceDark,
    inversePrimary = InversePrimaryDark,
    surfaceDim = SurfaceDimDark,
    surfaceBright = SurfaceBrightDark,
    surfaceContainerLowest = SurfaceContainerLowestDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    surfaceContainerHighest = SurfaceContainerHighestDark
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryLight,
    onPrimary = OnPrimaryLight,
    primaryContainer = PrimaryContainerLight,
    onPrimaryContainer = OnPrimaryContainerLight,
    secondary = SecondaryLight,
    onSecondary = OnSecondaryLight,
    secondaryContainer = SecondaryContainerLight,
    onSecondaryContainer = OnSecondaryContainerLight,
    tertiary = TertiaryLight,
    onTertiary = OnTertiaryLight,
    tertiaryContainer = TertiaryContainerLight,
    onTertiaryContainer = OnTertiaryContainerLight,
    error = ErrorLight,
    onError = OnErrorLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    inverseSurface = InverseSurfaceLight,
    inverseOnSurface = InverseOnSurfaceLight,
    inversePrimary = InversePrimaryLight,
    surfaceDim = SurfaceDimLight,
    surfaceBright = SurfaceBrightLight,
    surfaceContainerLowest = SurfaceContainerLowestLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    surfaceContainerHighest = SurfaceContainerHighestLight
)

// Colour choices: name to hue angle. "mono" is the original black & white.
val APP_ACCENT = stringPreferencesKey("app_accent")
const val DEFAULT_ACCENT = "purple"
val AccentHues = linkedMapOf(
    "mono" to null, "blue" to 285f, "purple" to 312f, "pink" to 355f,
    "red" to 35f, "orange" to 60f, "green" to 145f, "teal" to 195f
)

fun accentSwatch(name: String): Color =
    AccentHues[name]?.let { shade(it, 55f, 55f) } ?: Color(0xFF101010)

// lightness 0 = black, 100 = white, so text stays readable on every hue
private fun shade(hue: Float, strength: Float, lightness: Float): Color {
    val angle = Math.toRadians(hue.toDouble())
    return Color(
        ColorUtils.LABToColor(lightness.toDouble(), strength * cos(angle), strength * sin(angle))
    )
}

private fun accentScheme(hue: Float, dark: Boolean): ColorScheme {
    fun main(strength: Float, light: Float, night: Float) = shade(hue, strength, if (dark) night else light)
    fun extra(strength: Float, light: Float, night: Float) = shade(hue + 85f, strength, if (dark) night else light)
    fun blue(strength: Float, light: Float, night: Float) = shade(hue - 40f, strength, if (dark) night else light)
    val base = if (dark) DarkColorScheme else LightColorScheme
    return base.copy(
        primary = main(50f, 42f, 80f),
        onPrimary = main(10f, 100f, 18f),
        primaryContainer = main(30f, 88f, 32f),
        onPrimaryContainer = main(30f, 15f, 92f),
        secondary = blue(28f, 40f, 78f),
        onSecondary = blue(6f, 100f, 18f),
        secondaryContainer = blue(24f, 86f, 30f),
        onSecondaryContainer = blue(20f, 15f, 92f),
        tertiary = extra(40f, 40f, 80f),
        onTertiary = extra(8f, 100f, 18f),
        tertiaryContainer = extra(30f, 88f, 32f),
        onTertiaryContainer = extra(25f, 15f, 92f),
        background = main(4f, 98f, 7f),
        onBackground = main(5f, 10f, 92f),
        surface = main(4f, 98f, 7f),
        onSurface = main(5f, 10f, 92f),
        surfaceVariant = main(12f, 90f, 28f),
        onSurfaceVariant = main(12f, 32f, 82f),
        surfaceTint = main(50f, 42f, 80f),
        outline = main(14f, 48f, 62f),
        outlineVariant = main(12f, 80f, 32f),
        inverseSurface = main(8f, 20f, 92f),
        inverseOnSurface = main(4f, 95f, 15f),
        inversePrimary = main(40f, 80f, 42f),
        surfaceDim = main(8f, 87f, 7f),
        surfaceBright = main(6f, 98f, 26f),
        surfaceContainerLowest = main(0f, 100f, 4f),
        surfaceContainerLow = main(7f, 96f, 11f),
        surfaceContainer = main(9f, 94f, 14f),
        surfaceContainerHigh = main(11f, 92f, 18f),
        surfaceContainerHighest = main(13f, 89f, 23f)
    )
}

private val LinksShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun LinksTheme(
    themeMode: String = "system",
    useDynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        "light" -> false
        "dark" -> true
        else -> isSystemInDarkTheme()
    }

    val appContext = LocalContext.current
    val accent by remember {
        appContext.dataStore.data.map { it[APP_ACCENT] ?: DEFAULT_ACCENT }
    }.collectAsState(initial = DEFAULT_ACCENT)
    val hue = AccentHues[accent]

    val colorScheme = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        hue != null -> accentScheme(hue, darkTheme)
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()

            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = LinksTypography,
        shapes = LinksShapes,
        content = content
    )
}
