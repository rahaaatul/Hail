package rgx.yuki.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontLoadingStrategy
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import rgx.yuki.R

private const val WEIGHT_REGULAR = 400
private const val WEIGHT_MEDIUM = 500
private const val WEIGHT_SEMI_BOLD = 600
private const val WEIGHT_BOLD = 700

private val GoogleSansFlex =
    FontFamily(
        Font(
            R.font.google_sans_flex,
            FontWeight.Normal,
            FontStyle.Normal,
            FontLoadingStrategy.Blocking,
            FontVariation.Settings(FontVariation.weight(WEIGHT_REGULAR)),
        ),
        Font(
            R.font.google_sans_flex,
            FontWeight.Medium,
            FontStyle.Normal,
            FontLoadingStrategy.Blocking,
            FontVariation.Settings(FontVariation.weight(WEIGHT_MEDIUM)),
        ),
        Font(
            R.font.google_sans_flex,
            FontWeight.SemiBold,
            FontStyle.Normal,
            FontLoadingStrategy.Blocking,
            FontVariation.Settings(FontVariation.weight(WEIGHT_SEMI_BOLD)),
        ),
        Font(
            R.font.google_sans_flex,
            FontWeight.Bold,
            FontStyle.Normal,
            FontLoadingStrategy.Blocking,
            FontVariation.Settings(FontVariation.weight(WEIGHT_BOLD)),
        ),
    )

val AppTypography = Typography(fontFamily = GoogleSansFlex)

/**
 * Returns the app-wide [Typography] for [fontId]. The [Typography.fontFamily] drives the font used
 * across the whole app; selecting a new font id changes it everywhere [AppTheme] recomposes.
 */
fun appTypography(fontId: String): Typography = Typography(fontFamily = fontFamilyFor(fontId))
