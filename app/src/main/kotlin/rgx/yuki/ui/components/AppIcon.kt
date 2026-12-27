package rgx.yuki.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import rgx.yuki.R
import rgx.yuki.ui.apps.AppIconStyle
import rgx.yuki.ui.icons.Android
import rgx.yuki.utils.AppIconCache
import rgx.yuki.utils.Packages

private val grayscaleColorFilter: ColorFilter =
    ColorFilter.colorMatrix(
        ColorMatrix(
            android.graphics
                .ColorMatrix()
                .apply { setSaturation(0f) }
                .getArray(),
        ),
    )

/** Shared app-icon rendering extracted from AppsScreen (T7): bitmap when loaded, fallback after load, blank while loading. */
@Composable
internal fun AppIcon(
    info: android.content.pm.ApplicationInfo,
    dimmed: Boolean,
    style: AppIconStyle,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    val context = LocalContext.current
    val size = style.size ?: dimensionResource(R.dimen.app_icon_size)
    val internalPadding = style.internalPadding ?: dimensionResource(R.dimen.space100)
    val iconSizePx = with(LocalDensity.current) { size.roundToPx() }
    val revision = style.revision
    var loaded by remember(info.packageName, iconSizePx, revision) { mutableStateOf(false) }
    val bitmap by produceState<ImageBitmap?>(initialValue = null, info.packageName, iconSizePx, revision) {
        value = AppIconCache.loadIconBitmap(context, info, Packages.myUserId, iconSizePx)?.asImageBitmap()
        loaded = true
    }
    Box(modifier = modifier.size(size).padding(internalPadding)) {
        val icon = bitmap
        when {
            icon != null -> {
                Image(
                    bitmap = icon,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    colorFilter = if (dimmed) grayscaleColorFilter else null,
                )
            }

            loaded -> {
                AppIconFallback(contentDescription = contentDescription)
            }

            else -> {
                // No bitmap and not yet loaded: render nothing (the Box is empty for now).
            }
        }
    }
}

@Composable
internal fun AppIconFallback(
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Android,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
