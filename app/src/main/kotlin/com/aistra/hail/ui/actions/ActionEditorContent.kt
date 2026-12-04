package com.aistra.hail.ui.actions

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aistra.hail.R

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ActionEditorContent(
    ui: ActionsUiState,
    actions: EditorContentActions,
) {
    val target = ui.editorTarget ?: return
    Column(
        modifier =
            Modifier.padding(
                start = dimensionResource(R.dimen.space300),
                top = 0.dp,
                end = dimensionResource(R.dimen.space300),
                bottom = dimensionResource(R.dimen.space300),
            ),
    ) {
        ActionEditorHeader(target, actions)
        Spacer(Modifier.height(dimensionResource(R.dimen.space200)))
        Column(
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
            modifier = Modifier.padding(bottom = dimensionResource(R.dimen.space300)),
        ) {
            EditorPickerRow(
                label = stringResource(R.string.action_select_unfreeze),
                count = ui.editorUnfreeze.size,
                onClick = actions.onPickUnfreeze,
                index = 0,
            )
            EditorPickerRow(
                label = stringResource(R.string.action_select_launch),
                count = if (ui.editorLaunch.isNotEmpty()) 1 else 0,
                onClick = actions.onPickLaunch,
                index = 1,
            )
        }
    }
}

@Immutable
internal data class EditorContentActions(
    val onSave: () -> Unit,
    val onDelete: () -> Unit,
    val onPickUnfreeze: () -> Unit,
    val onPickLaunch: () -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun EditorPickerRow(
    label: String,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    index: Int = 0,
) {
    SegmentedListItem(
        onClick = onClick,
        shapes = ListItemDefaults.segmentedShapes(index = index, count = 2),
        colors = segmentedColors(),
        contentPadding = segmentedPadding(),
        modifier = modifier,
        content = {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        trailingContent = {
            if (count > 0) {
                CountBadge(count)
            } else {
                Icon(
                    imageVector = ChevronRightIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(dimensionResource(R.dimen.space300)),
                )
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ActionEditorHeader(
    target: EditorTarget,
    actions: EditorContentActions,
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(if (target.existing != null) R.string.action_edit_title else R.string.action_create_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f),
        )
        Row {
            AnimatedVisibility(
                visible = target.existing != null,
                enter = fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()),
                exit = fadeOut(MaterialTheme.motionScheme.defaultEffectsSpec()),
            ) {
                FilledIconButton(
                    onClick = actions.onDelete,
                    modifier = Modifier.size(dimensionResource(R.dimen.space400)),
                    shapes = IconButtonDefaults.shapes(),
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = MaterialTheme.colorScheme.onError),
                ) {
                    Icon(DeleteIcon, contentDescription = stringResource(R.string.action_delete), modifier = Modifier.size(dimensionResource(R.dimen.space300)))
                }
            }
            Spacer(Modifier.size(4.dp))
            FilledIconButton(
                onClick = actions.onSave,
                modifier = Modifier.size(dimensionResource(R.dimen.space400)),
                shapes = IconButtonDefaults.shapes(),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
            ) {
                Icon(CheckIcon, contentDescription = stringResource(R.string.save), modifier = Modifier.size(dimensionResource(R.dimen.space300)))
            }
        }
    }
}
