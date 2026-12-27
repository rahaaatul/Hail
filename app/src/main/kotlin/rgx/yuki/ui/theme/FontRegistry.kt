package rgx.yuki.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontLoadingStrategy
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import rgx.yuki.R

/** Weight values used for the 'wght' variation axis of variable fonts. */
private const val WEIGHT_REGULAR = 400
private const val WEIGHT_MEDIUM = 500
private const val WEIGHT_SEMI_BOLD = 600
private const val WEIGHT_BOLD = 700

/**
 * A single selectable app font.
 *
 * [id] is the stable settings key used to persist the choice. [name] is the user-visible display
 * name (suffix words such as "flex", "next", "tight" are stripped, per product naming). [family]
 * is the [FontFamily] applied app-wide via [Typography] when this font is selected.
 */
data class AppFont(
    val id: String,
    val name: String,
    val family: FontFamily,
)

/** The device default font. Resolves to [FontFamily.Default] so the app follows the system sans. */
private val SystemFont =
    AppFont(
        id = "system",
        name = "System",
        family = FontFamily.Default,
    )

/** Google Sans Flex (variable). Built from the per-weight static TTFs shipped in res/font. */
private val GoogleSansFont =
    AppFont(
        id = "google_sans",
        name = "Google Sans",
        family =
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
            ),
    )

/** Noto Sans. Variable font; weight applied through the 'wght' variation axis. */
private val NotoSansFont =
    AppFont(
        id = "noto_sans",
        name = "Noto Sans",
        family =
            FontFamily(
                Font(
                    R.font.noto_sans,
                    FontWeight.Normal,
                    FontStyle.Normal,
                    FontLoadingStrategy.Blocking,
                    FontVariation.Settings(FontVariation.weight(WEIGHT_REGULAR)),
                ),
                Font(
                    R.font.noto_sans,
                    FontWeight.Medium,
                    FontStyle.Normal,
                    FontLoadingStrategy.Blocking,
                    FontVariation.Settings(FontVariation.weight(WEIGHT_MEDIUM)),
                ),
                Font(
                    R.font.noto_sans,
                    FontWeight.SemiBold,
                    FontStyle.Normal,
                    FontLoadingStrategy.Blocking,
                    FontVariation.Settings(FontVariation.weight(WEIGHT_SEMI_BOLD)),
                ),
                Font(
                    R.font.noto_sans,
                    FontWeight.Bold,
                    FontStyle.Normal,
                    FontLoadingStrategy.Blocking,
                    FontVariation.Settings(FontVariation.weight(WEIGHT_BOLD)),
                ),
            ),
    )

/** Inter (Inter Tight). Variable font; weight applied through the 'wght' variation axis. */
private val InterFont =
    AppFont(
        id = "inter",
        name = "Inter",
        family =
            FontFamily(
                Font(
                    R.font.inter_tight,
                    FontWeight.Normal,
                    FontStyle.Normal,
                    FontLoadingStrategy.Blocking,
                    FontVariation.Settings(FontVariation.weight(WEIGHT_REGULAR)),
                ),
                Font(
                    R.font.inter_tight,
                    FontWeight.Medium,
                    FontStyle.Normal,
                    FontLoadingStrategy.Blocking,
                    FontVariation.Settings(FontVariation.weight(WEIGHT_MEDIUM)),
                ),
                Font(
                    R.font.inter_tight,
                    FontWeight.SemiBold,
                    FontStyle.Normal,
                    FontLoadingStrategy.Blocking,
                    FontVariation.Settings(FontVariation.weight(WEIGHT_SEMI_BOLD)),
                ),
                Font(
                    R.font.inter_tight,
                    FontWeight.Bold,
                    FontStyle.Normal,
                    FontLoadingStrategy.Blocking,
                    FontVariation.Settings(FontVariation.weight(WEIGHT_BOLD)),
                ),
            ),
    )

/** Roboto Flex (variable). Weight applied through the 'wght' variation axis. */
private val RobotoFont =
    AppFont(
        id = "roboto",
        name = "Roboto",
        family =
            FontFamily(
                Font(
                    R.font.roboto_flex,
                    FontWeight.Normal,
                    FontStyle.Normal,
                    FontLoadingStrategy.Blocking,
                    FontVariation.Settings(FontVariation.weight(WEIGHT_REGULAR)),
                ),
                Font(
                    R.font.roboto_flex,
                    FontWeight.Medium,
                    FontStyle.Normal,
                    FontLoadingStrategy.Blocking,
                    FontVariation.Settings(FontVariation.weight(WEIGHT_MEDIUM)),
                ),
                Font(
                    R.font.roboto_flex,
                    FontWeight.SemiBold,
                    FontStyle.Normal,
                    FontLoadingStrategy.Blocking,
                    FontVariation.Settings(FontVariation.weight(WEIGHT_SEMI_BOLD)),
                ),
                Font(
                    R.font.roboto_flex,
                    FontWeight.Bold,
                    FontStyle.Normal,
                    FontLoadingStrategy.Blocking,
                    FontVariation.Settings(FontVariation.weight(WEIGHT_BOLD)),
                ),
            ),
    )

/** Atkinson Hyperlegible Next. Variable font; weight applied through the 'wght' variation axis. */
private val AtkinsonHyperlegibleFont =
    AppFont(
        id = "atkinson_hyperlegible",
        name = "Atkinson Hyperlegible",
        family =
            FontFamily(
                Font(
                    R.font.atkinson_hyperlegible_next,
                    FontWeight.Normal,
                    FontStyle.Normal,
                    FontLoadingStrategy.Blocking,
                    FontVariation.Settings(FontVariation.weight(WEIGHT_REGULAR)),
                ),
                Font(
                    R.font.atkinson_hyperlegible_next,
                    FontWeight.Medium,
                    FontStyle.Normal,
                    FontLoadingStrategy.Blocking,
                    FontVariation.Settings(FontVariation.weight(WEIGHT_MEDIUM)),
                ),
                Font(
                    R.font.atkinson_hyperlegible_next,
                    FontWeight.SemiBold,
                    FontStyle.Normal,
                    FontLoadingStrategy.Blocking,
                    FontVariation.Settings(FontVariation.weight(WEIGHT_SEMI_BOLD)),
                ),
                Font(
                    R.font.atkinson_hyperlegible_next,
                    FontWeight.Bold,
                    FontStyle.Normal,
                    FontLoadingStrategy.Blocking,
                    FontVariation.Settings(FontVariation.weight(WEIGHT_BOLD)),
                ),
            ),
    )

/** All user-facing fonts, System first then alphabetically by display name. */
val ALL_FONTS: List<AppFont> =
    listOf(
        SystemFont,
        AtkinsonHyperlegibleFont,
        GoogleSansFont,
        InterFont,
        NotoSansFont,
        RobotoFont,
    )

/** The default font id, persisted when the user has not made a choice. */
val DEFAULT_FONT_ID = SystemFont.id

/**
 * Returns the [FontFamily] for [fontId], or [FontFamily.Default] when the id is unknown (safe
 * fallback for values written by older builds).
 */
fun fontFamilyFor(fontId: String): FontFamily = ALL_FONTS.firstOrNull { it.id == fontId }?.family ?: FontFamily.Default
