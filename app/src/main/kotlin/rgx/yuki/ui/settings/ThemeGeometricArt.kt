package rgx.yuki.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import rgx.yuki.ui.components.geometric.GeometricTile
import rgx.yuki.ui.components.geometric.TileSpec

private const val CARD_ASPECT_RATIO = 9f / 16f

/**
 * A 9:16 card showing procedural geometric art for a scheme, with the scheme
 * name as a title (medium-big, bold) in the bottom area. When selected, a
 * check icon precedes the title.
 */
@Composable
fun GeometricArtCard(
    spec: TileSpec,
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(onClick = onClick, modifier = modifier.aspectRatio(CARD_ASPECT_RATIO)) {
        Column(modifier = Modifier.fillMaxWidth()) {
            GeometricTile(
                spec = spec,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )
            Text(
                text = if (selected) "✓ $title" else title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
