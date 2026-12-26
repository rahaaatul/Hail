package rgx.yuki.ui.components.geometric

import android.graphics.Bitmap
import android.graphics.Picture
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import android.graphics.Canvas as AndroidCanvas

private const val GRID_COLUMNS = 5
private const val PADDING_DP = 8
private const val SPACING_DP = 4

@Composable
fun GeometricTileDemo() {
    var seed by remember { mutableStateOf(1L) }
    val specs = remember(seed) { TileSpec.grid(seed) }
    Column(modifier = Modifier.fillMaxSize().padding(PADDING_DP.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Geometric Tiles")
            Button(onClick = { seed = System.currentTimeMillis() }) {
                Text("Shuffle Seed")
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(GRID_COLUMNS),
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(SPACING_DP.dp),
            verticalArrangement = Arrangement.spacedBy(SPACING_DP.dp),
        ) {
            items(specs) { spec ->
                GeometricTile(spec = spec, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

fun exportTileToBitmap(
    width: Int,
    height: Int,
    draw: (AndroidCanvas) -> Unit,
): Bitmap {
    val picture = Picture()
    val canvas = picture.beginRecording(width, height)
    draw(canvas)
    picture.endRecording()
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val c = AndroidCanvas(bitmap)
    c.drawPicture(picture)
    return bitmap
}
