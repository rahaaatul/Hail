package rgx.yuki.ui.settings

import androidx.compose.material3.ColorScheme
import com.materialkolor.PaletteStyle

/**
 * Definition of a theme scheme entry in the carousel.
 *
 * [isFixed] marks schemes whose colors are baked in and cannot be regenerated
 * from a seed color. [fixedColors] holds baked-in colors for fixed schemes.
 * [showPalette] controls whether the palette swatch row is shown for this scheme.
 */
data class ThemeScheme(
    val name: String,
    val style: PaletteStyle,
    val isFixed: Boolean = false,
    val fixedColors: ColorScheme? = null,
    val showPalette: Boolean = true,
)
