@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package rgx.yuki.ui.theme

import android.app.WallpaperManager
import android.os.Build
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.material3.rememberDynamicColorScheme
import rgx.yuki.YukiData
import rgx.yuki.YukiSettings
import rgx.yuki.utils.Target

private val lightScheme =
    lightColorScheme(
        primary = primaryLight,
        onPrimary = onPrimaryLight,
        primaryContainer = primaryContainerLight,
        onPrimaryContainer = onPrimaryContainerLight,
        secondary = secondaryLight,
        onSecondary = onSecondaryLight,
        secondaryContainer = secondaryContainerLight,
        onSecondaryContainer = onSecondaryContainerLight,
        tertiary = tertiaryLight,
        onTertiary = onTertiaryLight,
        tertiaryContainer = tertiaryContainerLight,
        onTertiaryContainer = onTertiaryContainerLight,
        error = errorLight,
        onError = onErrorLight,
        errorContainer = errorContainerLight,
        onErrorContainer = onErrorContainerLight,
        background = backgroundLight,
        onBackground = onBackgroundLight,
        surface = surfaceLight,
        onSurface = onSurfaceLight,
        surfaceVariant = surfaceVariantLight,
        onSurfaceVariant = onSurfaceVariantLight,
        outline = outlineLight,
        outlineVariant = outlineVariantLight,
        scrim = scrimLight,
        inverseSurface = inverseSurfaceLight,
        inverseOnSurface = inverseOnSurfaceLight,
        inversePrimary = inversePrimaryLight,
        surfaceDim = surfaceDimLight,
        surfaceBright = surfaceBrightLight,
        surfaceContainerLowest = surfaceContainerLowestLight,
        surfaceContainerLow = surfaceContainerLowLight,
        surfaceContainer = surfaceContainerLight,
        surfaceContainerHigh = surfaceContainerHighLight,
        surfaceContainerHighest = surfaceContainerHighestLight,
        primaryFixed = primaryFixedLight,
        primaryFixedDim = primaryFixedDimLight,
        onPrimaryFixed = onPrimaryFixedLight,
        onPrimaryFixedVariant = onPrimaryFixedVariantLight,
        secondaryFixed = secondaryFixedLight,
        secondaryFixedDim = secondaryFixedDimLight,
        onSecondaryFixed = onSecondaryFixedLight,
        onSecondaryFixedVariant = onSecondaryFixedVariantLight,
        tertiaryFixed = tertiaryFixedLight,
        tertiaryFixedDim = tertiaryFixedDimLight,
        onTertiaryFixed = onTertiaryFixedLight,
        onTertiaryFixedVariant = onTertiaryFixedVariantLight,
    )

private val darkScheme =
    darkColorScheme(
        primary = primaryDark,
        onPrimary = onPrimaryDark,
        primaryContainer = primaryContainerDark,
        onPrimaryContainer = onPrimaryContainerDark,
        secondary = secondaryDark,
        onSecondary = onSecondaryDark,
        secondaryContainer = secondaryContainerDark,
        onSecondaryContainer = onSecondaryContainerDark,
        tertiary = tertiaryDark,
        onTertiary = onTertiaryDark,
        tertiaryContainer = tertiaryContainerDark,
        onTertiaryContainer = onTertiaryContainerDark,
        error = errorDark,
        onError = onErrorDark,
        errorContainer = errorContainerDark,
        onErrorContainer = onErrorContainerDark,
        background = backgroundDark,
        onBackground = onBackgroundDark,
        surface = surfaceDark,
        onSurface = onSurfaceDark,
        surfaceVariant = surfaceVariantDark,
        onSurfaceVariant = onSurfaceVariantDark,
        outline = outlineDark,
        outlineVariant = outlineVariantDark,
        scrim = scrimDark,
        inverseSurface = inverseSurfaceDark,
        inverseOnSurface = inverseOnSurfaceDark,
        inversePrimary = inversePrimaryDark,
        surfaceDim = surfaceDimDark,
        surfaceBright = surfaceBrightDark,
        surfaceContainerLowest = surfaceContainerLowestDark,
        surfaceContainerLow = surfaceContainerLowDark,
        surfaceContainer = surfaceContainerDark,
        surfaceContainerHigh = surfaceContainerHighDark,
        surfaceContainerHighest = surfaceContainerHighestDark,
        primaryFixed = primaryFixedDark,
        primaryFixedDim = primaryFixedDimDark,
        onPrimaryFixed = onPrimaryFixedDark,
        onPrimaryFixedVariant = onPrimaryFixedVariantDark,
        secondaryFixed = secondaryFixedDark,
        secondaryFixedDim = secondaryFixedDimDark,
        onSecondaryFixed = onSecondaryFixedDark,
        onSecondaryFixedVariant = onSecondaryFixedVariantDark,
        tertiaryFixed = tertiaryFixedDark,
        tertiaryFixedDim = tertiaryFixedDimDark,
        onTertiaryFixed = onTertiaryFixedDark,
        onTertiaryFixedVariant = onTertiaryFixedVariantDark,
    )

@Composable
fun rememberAppDarkTheme(): Boolean {
    val appTheme by YukiSettings.settingsData.collectAsStateWithLifecycle()
    return when (appTheme.appTheme) {
        YukiData.THEME_LIGHT -> false
        YukiData.THEME_DARK -> true
        else -> isSystemInDarkTheme()
    }
}

private const val CMF_SCHEME_INDEX = 9
private const val ANIMATION_SPEED_FAST_SCALE = 2.0f
private const val ANIMATION_SPEED_DEFAULT_SCALE = 1.0f
private const val ANIMATION_SPEED_SLOW_SCALE = 0.5f
private const val ANIMATION_SPEED_NONE_SCALE = 0f
private const val ANIMATION_SPEED_FAST_INDEX = 3
private const val CONTRAST_REDUCED = -1.0
private const val CONTRAST_STANDARD = 0.0
private const val CONTRAST_MEDIUM = 0.5
private const val CONTRAST_HIGH = 1.0
private const val CONTRAST_INDEX_MIN = 0
private const val CONTRAST_INDEX_REDUCED = 0
private const val CONTRAST_INDEX_MEDIUM = 2
private const val CONTRAST_INDEX_HIGH = 3
private const val CONTRAST_INDEX_MAX = 3
private val schemeStyles: List<PaletteStyle> =
    listOf(
        PaletteStyle.TonalSpot,
        PaletteStyle.Vibrant,
        PaletteStyle.Expressive,
        PaletteStyle.Fidelity,
        PaletteStyle.Monochrome,
        PaletteStyle.Neutral,
        PaletteStyle.Content,
        PaletteStyle.Rainbow,
        PaletteStyle.FruitSalad,
    )

private fun schemeStyleFor(
    index: Int,
    seed: Color,
): PaletteStyle = if (index == CMF_SCHEME_INDEX) PaletteStyle.Cmf(seed) else schemeStyles.getOrElse(index) { PaletteStyle.TonalSpot }

private fun specVersionFor(
    schemeIndex: Int,
    storedSpec: Int,
): ColorSpec.SpecVersion {
    if (schemeIndex == CMF_SCHEME_INDEX) return ColorSpec.SpecVersion.SPEC_2026
    return when (storedSpec) {
        0 -> ColorSpec.SpecVersion.SPEC_2021
        1 -> ColorSpec.SpecVersion.SPEC_2025
        else -> ColorSpec.SpecVersion.SPEC_2026
    }
}

private fun contrastLevelFor(index: Int): Double =
    when (index.coerceIn(CONTRAST_INDEX_MIN, CONTRAST_INDEX_MAX)) {
        CONTRAST_INDEX_REDUCED -> CONTRAST_REDUCED
        CONTRAST_INDEX_MEDIUM -> CONTRAST_MEDIUM
        CONTRAST_INDEX_HIGH -> CONTRAST_HIGH
        else -> CONTRAST_STANDARD
    }

@Composable
private fun rememberWallpaperSeedColor(): Color? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O_MR1) return null
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            val colors = WallpaperManager.getInstance(context).getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
            val primary = colors?.primaryColor?.toArgb() ?: 0
            if (primary == 0) null else Color(primary)
        }.getOrNull()
    }
}

@Composable
fun AppTheme(
    darkTheme: Boolean = rememberAppDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content:
        @Composable()
        () -> Unit,
) {
    val settings by YukiSettings.settingsData.collectAsStateWithLifecycle()
    val themeDynamic = settings.themeDynamic
    val schemeIndex = settings.themeSchemeIndex
    val seedLong = settings.themeSeedColor
    val specStored = settings.themeSpecVersion
    val contrastIndex = settings.themeContrastLevel
    val animationSpeed = settings.themeAnimationSpeed

    val useSystemDynamic = dynamicColor && themeDynamic && Target.S
    val wallpaperSeed =
        if (dynamicColor && themeDynamic && !Target.S) rememberWallpaperSeedColor() else null
    val seedColor =
        if (seedLong == 0L) Color.Unspecified else Color(seedLong.toULong())

    val colorScheme =
        when {
            useSystemDynamic -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }

            wallpaperSeed != null -> {
                rememberDynamicColorScheme(
                    seedColor = wallpaperSeed,
                    isDark = darkTheme,
                    style = PaletteStyle.TonalSpot,
                    contrastLevel = contrastLevelFor(contrastIndex),
                    specVersion = com.materialkolor.dynamiccolor.ColorSpec.SpecVersion.SPEC_2026,
                )
            }

            seedColor != Color.Unspecified -> {
                rememberDynamicColorScheme(
                    seedColor = seedColor,
                    isDark = darkTheme,
                    style = schemeStyleFor(schemeIndex, seedColor),
                    contrastLevel = contrastLevelFor(contrastIndex),
                    specVersion = specVersionFor(schemeIndex, specStored),
                )
            }

            darkTheme -> {
                darkScheme
            }

            else -> {
                lightScheme
            }
        }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        typography = appTypography(settings.font),
        motionScheme = motionSchemeFor(animationSpeed),
        content = content,
    )
}

@androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
private fun motionSchemeFor(animationSpeed: Int): MotionScheme {
    val scale =
        when (animationSpeed) {
            // None: no motion
            0 -> ANIMATION_SPEED_NONE_SCALE

            // Slow
            1 -> ANIMATION_SPEED_SLOW_SCALE

            // Normal
            2 -> ANIMATION_SPEED_DEFAULT_SCALE

            // Fast
            ANIMATION_SPEED_FAST_INDEX -> ANIMATION_SPEED_FAST_SCALE

            // Legacy/out-of-range: fall back to Normal
            else -> ANIMATION_SPEED_DEFAULT_SCALE
        }
    return ScaledExpressiveMotionScheme(scale)
}

@androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
private class ScaledExpressiveMotionScheme(
    private val scale: Float,
) : MotionScheme {
    override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.8f, stiffness = 380f * scale)

    override fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> = spring(dampingRatio = 1.0f, stiffness = 1600f * scale)

    override fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.6f, stiffness = 800f * scale)

    override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> = spring(dampingRatio = 1.0f, stiffness = 3800f * scale)

    override fun <T> slowSpatialSpec(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.8f, stiffness = 200f * scale)

    override fun <T> slowEffectsSpec(): FiniteAnimationSpec<T> = spring(dampingRatio = 1.0f, stiffness = 800f * scale)
}
