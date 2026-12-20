package rgx.yuki.ui.licenses

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import rgx.yuki.R
import rgx.yuki.ui.components.AppBar
import rgx.yuki.ui.icons.ArrowBack
import rgx.yuki.utils.UI

private const val LICENSE_FIELD_COUNT = 5

private data class LicenseEntry(
    val name: String,
    val packageName: String,
    val version: String,
    val licenseName: String,
    val url: String,
)

@OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)
@Composable
fun LicensesScreen() {
    val context = LocalContext.current
    val entries =
        remember {
            context.resources
                .openRawResource(R.raw.licenses)
                .bufferedReader()
                .readLines()
                .filter { it.isNotBlank() }
                .mapNotNull { line ->
                    val parts = line.split("|")
                    if (parts.size < LICENSE_FIELD_COUNT) {
                        null
                    } else {
                        LicenseEntry(
                            name = parts[0].trim(),
                            packageName = parts[1].trim(),
                            version = parts[2].trim(),
                            licenseName = parts[3].trim(),
                            url = parts[4].trim(),
                        )
                    }
                }
        }
    androidx.compose.material3.Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { AppBar(title = { Text(text = stringResource(R.string.action_licenses)) }) },
        contentWindowInsets =
            androidx.compose.foundation.layout.WindowInsets.safeDrawing.only(
                androidx.compose.foundation.layout.WindowInsetsSides.Horizontal,
            ),
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            state = rememberLazyListState(),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
            contentPadding =
                androidx.compose.foundation.layout.PaddingValues(
                    horizontal = dimensionResource(R.dimen.space200),
                    vertical = dimensionResource(R.dimen.space200),
                ),
        ) {
            itemsIndexed(entries, key = { index, _ -> index }) { index, entry ->
                LicenseRow(
                    entry = entry,
                    shapes = ListItemDefaults.segmentedShapes(index = index, count = entries.size),
                )
            }
        }
    }
}

@OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)
@Composable
private fun LicenseRow(
    entry: LicenseEntry,
    shapes: ListItemShapes,
) {
    val colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    SegmentedListItem(
        onClick = { if (entry.url.isNotBlank()) UI.openLink(entry.url) },
        shapes = shapes,
        colors = colors,
        headlineContent = { Text(text = entry.name, style = MaterialTheme.typography.bodyLarge) },
        supportingContent = {
            Column {
                Text(text = entry.packageName, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (entry.version.isNotBlank()) {
                        SuggestionChip(
                            onClick = {},
                            label = { Text(text = entry.version) },
                            colors = SuggestionChipDefaults.suggestionChipColors(),
                        )
                    }
                    if (entry.licenseName.isNotBlank()) {
                        SuggestionChip(
                            onClick = {},
                            label = { Text(text = entry.licenseName) },
                            colors = SuggestionChipDefaults.suggestionChipColors(),
                        )
                    }
                }
            }
        },
        trailingContent = {
            Icon(
                imageVector = ArrowBack,
                contentDescription = entry.name,
                modifier = Modifier.size(24.dp).scale(scaleX = -1f, scaleY = 1f),
            )
        },
    )
}
