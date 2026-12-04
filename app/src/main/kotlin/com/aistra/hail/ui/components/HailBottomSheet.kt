package com.aistra.hail.ui.components

import android.util.Log
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HailBottomSheet(
    onDismissRequest: () -> Unit,
    options: SheetOptions =
        SheetOptions(
            containerColor = BottomSheetDefaults.ContainerColor,
            fillMaxHeight = false,
            sheetState = null,
        ),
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
        Log.w("HailBottomSheet", "animateHide: sheet state race", e)
    }
    onHidden()
}
