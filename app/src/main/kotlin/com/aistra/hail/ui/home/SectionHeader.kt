package com.aistra.hail.ui.home

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistra.hail.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/**
 * Section title row for the segmented Home list (T7). Renders nothing when
 * [HomeUiState.Section.showHeader] is false (C9 hide-headers setting).
 *
 * Titles: pinned section → `pinned_section` string; letter/`#` buckets → the prefix
 * itself; date buckets (`install-/update-yyyy-MM-dd-section`) → localized medium date.
 */
@Composable
fun SectionHeader(
    section: HomeUiState.Section,
    modifier: Modifier = Modifier,
) {
    if (!section.showHeader) return

    val prefix = section.key.removeSuffix("-section")
    val title =
        when {
            section.key == "pinned-section" -> {
                stringResource(R.string.pinned_section)
            }

            prefix.length == 1 && (prefix.first().isLetter() || prefix == "#") -> {
                prefix.uppercase(Locale.getDefault())
            }

            else -> {
                val datePart = prefix.removePrefix("install-").removePrefix("update-")
                runCatching {
                    LocalDate
                        .parse(datePart)
                        .format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(Locale.getDefault()))
                }.getOrDefault(prefix.replaceFirstChar { it.titlecase(Locale.getDefault()) })
            }
        }

    Text(
        text = title,
        style =
            MaterialTheme.typography.labelLarge.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            ),
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 16.dp),
    )
}
