package com.aistra.hail.ui.home

import android.content.Context
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.aistra.hail.R

/** Action a home snackbar warning can offer. */
enum class HomeSnackAction(
    val labelRes: Int,
) {
    SelectSettings(R.string.action_select_method),
    UnfreezeDirect(R.string.action_unfreeze),
    FilterPin(R.string.action_filter),
}

/** Warning situations mapped by [HomeSnack.forWarning] (plan T9). */
enum class WarningKind {
    NoFreezeMethod,
    FrozenBeforeUnfreeze,
    DeleteTagPinnedConflict,
}

/** A fully-resolved snackbar to show: message + optional action. */
data class HomeSnackSpec(
    val messageRes: Int,
    val action: HomeSnackAction,
)

/** Pure warning → spec mapping (resource IDs only, unit-testable). */
object HomeSnack {
    fun forWarning(kind: WarningKind): HomeSnackSpec =
        when (kind) {
            WarningKind.NoFreezeMethod -> {
                HomeSnackSpec(
                    messageRes = R.string.warning_no_freeze_method,
                    action = HomeSnackAction.SelectSettings,
                )
            }

            WarningKind.FrozenBeforeUnfreeze -> {
                HomeSnackSpec(
                    messageRes = R.string.warning_frozen_before_unfreeze,
                    action = HomeSnackAction.UnfreezeDirect,
                )
            }

            WarningKind.DeleteTagPinnedConflict -> {
                HomeSnackSpec(
                    messageRes = R.string.warning_delete_tag_pinned_conflict,
                    action = HomeSnackAction.FilterPin,
                )
            }
        }
}

/**
 * Shows [spec] on this host; invokes [onAction] only when the user taps the action.
 * [context] resolves the message/action strings (pass LocalContext.current from UI).
 */
suspend fun SnackbarHostState.showHomeSnack(
    spec: HomeSnackSpec,
    context: Context,
    onAction: (HomeSnackAction) -> Unit,
) {
    val result =
        showSnackbar(
            message = context.getString(spec.messageRes),
            actionLabel = context.getString(spec.action.labelRes),
            duration = SnackbarDuration.Long,
        )
    if (result == SnackbarResult.ActionPerformed) {
        onAction(spec.action)
    }
}

@Composable
fun HomeSnackHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    SnackbarHost(hostState = hostState, modifier = modifier)
}
