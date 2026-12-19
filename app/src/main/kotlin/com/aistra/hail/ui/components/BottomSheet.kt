package com.aistra.hail.ui.components

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.window.core.layout.WindowSizeClass

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun BottomSheet(
    onDismissRequest: () -> Unit,
    options: SheetOptions =
        SheetOptions(
            containerColor = BottomSheetDefaults.ContainerColor,
            fillMaxHeight = false,
            sheetState = null,
        ),
    content: @Composable ColumnScope.() -> Unit,
) {
    val adaptiveInfo = currentWindowAdaptiveInfoV2()
    val isSideSheet =
        adaptiveInfo.windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND)
    if (isSideSheet) {
        SideSheet(onDismissRequest = onDismissRequest, options = options, content = content)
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
    if (options.sheetState == null) {
        LaunchedEffect(Unit) { runCatching { state.show() } }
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
private fun SideSheet(
    onDismissRequest: () -> Unit,
    options: SheetOptions,
    content: @Composable ColumnScope.() -> Unit,
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.CenterEnd,
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = slideInHorizontally(initialOffsetX = { it }),
                exit = slideOutHorizontally(targetOffsetX = { it }),
            ) {
                Surface(
                    color = options.containerColor,
                    shape = RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp),
                    shadowElevation = 2.dp,
                    modifier =
                        Modifier
                            .fillMaxHeight()
                            .widthIn(max = 400.dp)
                            .padding(16.dp),
                ) {
                    Column(Modifier.fillMaxHeight()) {
                        content()
                    }
                }
            }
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
