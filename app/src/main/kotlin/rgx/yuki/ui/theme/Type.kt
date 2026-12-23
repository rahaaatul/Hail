package rgx.yuki.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import rgx.yuki.R

private val GoogleSansFlex =
    FontFamily(
        Font(R.font.google_sans_flex_regular, FontWeight.Normal),
        Font(R.font.google_sans_flex_medium, FontWeight.Medium),
        Font(R.font.google_sans_flex_semi_bold, FontWeight.SemiBold),
        Font(R.font.google_sans_flex_bold, FontWeight.Bold),
    )

val AppTypography = Typography(fontFamily = GoogleSansFlex)

/**
 * Returns the app-wide [Typography] for [fontId]. The [Typography.fontFamily] drives the font used
 * across the whole app; selecting a new font id changes it everywhere [AppTheme] recomposes.
 */
fun appTypography(fontId: String): Typography = Typography(fontFamily = fontFamilyFor(fontId))
