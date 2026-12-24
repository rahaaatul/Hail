package rgx.yuki.ui.components

import android.content.res.Configuration
import android.util.Log
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scrim
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.window.core.layout.WindowSizeClass
import rgx.yuki.ui.icons.Close

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun BottomSheet(
    onDismissRequest: () -> Unit,
    title: String? = null,
    options: SheetOptions =
        SheetOptions(
            containerColor = BottomSheetDefaults.ContainerColor,
            fillMaxHeight = false,
            sheetState = null,
        ),
    content: @Composable ColumnScope.() -> Unit,
) {
    val isSideSheet =
        currentWindowAdaptiveInfoV2().windowSizeClass.isWidthAtLeastBreakpoint(
            WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND,
        ) ||
            LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    if (isSideSheet) {
        SideSheet(onDismissRequest = onDismissRequest, title = title, sheetState = options.sheetState, content = content)
    } else {
        BottomSheetImpl(onDismissRequest = onDismissRequest, options = options, content = content)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BottomSheetImpl(
    onDismissRequest: () -> Unit,
    options: SheetOptions,
    content: @Composable ColumnScope.() -> Unit,
) {
    val state =
        options.sheetState ?: rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded),
        )
    val isControlled = options.sheetState != null
    // Only keep the dialog window in composition while the sheet is visible
    // or animating. An always-composed ModalBottomSheet leaves a transparent
    // scrim/dialog window on screen even when hidden, which blocks touches.
    if (isControlled && state.currentValue == SheetValue.Hidden && state.targetValue == SheetValue.Hidden) {
        return
    }
    if (!isControlled) {
        LaunchedEffect(Unit) { runCatching { state.show() }.onFailure { } }
    }
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = state,
        containerColor = options.containerColor,
        contentWindowInsets = {
            WindowInsets.safeDrawing.only(
                WindowInsetsSides.Bottom + WindowInsetsSides.Top + WindowInsetsSides.Left + WindowInsetsSides.Right,
            )
        },
        content = {
            val fillModifier = if (options.fillMaxHeight) Modifier.fillMaxHeight() else Modifier
            Column(
                fillModifier.animateContentSize(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()),
            ) {
                content()
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun rememberSideSheetVisible(sheetState: SheetState?): Boolean {
    var visible by remember { mutableStateOf(sheetState == null) }
    LaunchedEffect(sheetState) {
        if (sheetState != null) {
            snapshotFlow { sheetState.targetValue }.collect { target ->
                visible = target != SheetValue.Hidden
            }
        } else {
            visible = true
        }
    }
    return visible
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SideSheet(
    onDismissRequest: () -> Unit,
    title: String? = null,
    sheetState: SheetState? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val visible = rememberSideSheetVisible(sheetState)
    if (!visible) return
    val layoutDirection = LocalLayoutDirection.current
    val isRtl = layoutDirection == LayoutDirection.Rtl
    val slideOffset by animateFloatAsState(
        targetValue = if (visible) 0f else 1f,
        animationSpec = tween(durationMillis = 300),
        label = "slideOffset",
    )
    val dismiss: () -> Unit = {
        visible = false
        onDismissRequest()
    }
    Dialog(
        onDismissRequest = dismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, scrimAlpha = 0f, windowShape = RoundedCornerShape(16.dp)),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scrim(
                contentDescription = "Dismiss",
                onClick = dismiss,
                color = MaterialTheme.colorScheme.scrim,
                alpha = { 0.32f },
            )
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = if (isRtl) Alignment.CenterStart else Alignment.CenterEnd,
            ) {
                SideSheetPanel(
                    isRtl = isRtl,
                    slideOffset = slideOffset,
                    title = title,
                    onDismissRequest = onDismissRequest,
                    content = content,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SideSheetPanel(
    isRtl: Boolean,
    slideOffset: Float,
    title: String?,
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 1.dp,
        tonalElevation = 0.dp,
        modifier =
            Modifier
                .fillMaxHeight()
                .widthIn(min = 256.dp, max = 400.dp)
                .padding(16.dp)
                .graphicsLayer {
                    translationX = if (isRtl) -slideOffset * size.width else slideOffset * size.width
                },
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxHeight()
                    .padding(horizontal = 24.dp)
                    .padding(top = 16.dp),
        ) {
            if (title != null) {
                SideSheetHeader(title = title, onDismissRequest = onDismissRequest)
                Spacer(modifier = Modifier.height(12.dp))
            }
            content()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SideSheetHeader(
    title: String,
    onDismissRequest: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onDismissRequest) {
            Icon(imageVector = Close, contentDescription = "Close")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Immutable
data class SheetOptions(
    val containerColor: Color,
    val fillMaxHeight: Boolean,
    val sheetState: SheetState?,
)

@OptIn(ExperimentalMaterial3Api::class)
suspend fun animateHide(
    sheetState: SheetState,
    onHidden: () -> Unit,
) {
    try {
        sheetState.hide()
    } catch (e: IllegalStateException) {
        Log.w("BottomSheet", "animateHide: sheet state race", e)
    }
    onHidden()
}
