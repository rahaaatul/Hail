package com.aistra.hail.ui.actions

import android.content.pm.ApplicationInfo
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aistra.hail.R
import com.aistra.hail.app.AppInfo
import com.aistra.hail.ui.apps.AppIconStyle
import com.aistra.hail.ui.components.AppIcon

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun AppPickerContent(
    target: PickerTarget,
    apps: List<ApplicationInfo>,
    selected: Set<String>,
    sheetState: SheetState,
    actions: PickerActions,
) {
    var searchExpanded by remember { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(searchExpanded) {
        if (searchExpanded) {
            sheetState.expand()
        }
    }
    val filtered by remember(apps, query, target.exclude) {
        derivedStateOf { filterPickerApps(apps, query, target.exclude) }
    }
    val sorted = remember(filtered, selected.toList()) { sortPickerApps(filtered, selected) }
    Column(
        modifier =
            Modifier
                .padding(
                    start = dimensionResource(R.dimen.space150),
                    top = 0.dp,
                    end = dimensionResource(R.dimen.space150),
                ).fillMaxHeight(),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            PickerSearchField(
                query = query,
                onQueryChange = { query = it },
                search =
                    PickerSearchState(
                        expanded = searchExpanded,
                        onSearchExpandedChange = { searchExpanded = it },
                        onSearchClose = { searchExpanded = false },
                    ),
                modifier = Modifier.weight(1f).height(dimensionResource(R.dimen.space700)),
            )
            if (!searchExpanded || selected.isNotEmpty()) {
                Spacer(Modifier.width(dimensionResource(R.dimen.space150)))
                PickerConfirmButton(
                    onClick = { actions.onConfirm(selected) },
                    modifier = Modifier.size(dimensionResource(R.dimen.space700)),
                )
            }
        }
        Spacer(Modifier.height(dimensionResource(R.dimen.space150)))
        PickerAppList(
            apps = sorted,
            selected = selected,
            onToggle = actions.onToggle,
            modifier = Modifier.fillMaxWidth().weight(1f),
        )
    }
}

@Immutable
internal data class PickerActions(
    val onToggle: (String) -> Unit,
    val onConfirm: (Set<String>) -> Unit,
)

@Immutable
internal data class PickerSearchState(
    val expanded: Boolean,
    val onSearchExpandedChange: (Boolean) -> Unit,
    val onSearchClose: () -> Unit,
)

@Composable
internal fun PickerSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    search: PickerSearchState,
    modifier: Modifier = Modifier,
) {
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.focusRequester(focusRequester).onFocusChanged { search.onSearchExpandedChange(it.isFocused) },
        placeholder = { Text(stringResource(R.string.action_search_apps)) },
        leadingIcon = {
            if (search.expanded) {
                androidx.compose.material3.IconButton(onClick = {
                    search.onSearchClose()
                    focusManager.clearFocus()
                }) {
                    Icon(ChevronLeftIcon, contentDescription = stringResource(R.string.action_back), modifier = Modifier.size(dimensionResource(R.dimen.space300)))
                }
            } else {
                Icon(SearchIcon, contentDescription = null, modifier = Modifier.size(dimensionResource(R.dimen.space300)))
            }
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                androidx.compose.material3.IconButton(onClick = { onQueryChange("") }) {
                    Icon(CloseIcon24, contentDescription = stringResource(R.string.action_clear), modifier = Modifier.size(dimensionResource(R.dimen.space300)))
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(dimensionResource(R.dimen.space400)),
        colors =
            TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
            ),
    )
}

@Composable
internal fun PickerConfirmButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilledIconButton(
        onClick = onClick,
        modifier = modifier,
        shapes = IconButtonDefaults.shapes(),
        colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
    ) {
        Icon(CheckIcon24, contentDescription = stringResource(R.string.action_confirm), modifier = Modifier.size(dimensionResource(R.dimen.space300)))
    }
}

@Composable
internal fun PickerAppList(
    apps: List<ApplicationInfo>,
    selected: Set<String>,
    onToggle: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(),
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
    ) {
        itemsIndexed(apps, key = { _, info -> info.packageName }) { index, info ->
            val isSelected = info.packageName in selected
            val appInfo = remember(info.packageName) { AppInfo(info.packageName) }
            val applicationInfo = remember(info.packageName) { appInfo.applicationInfo }
            SegmentedListItem(
                onClick = { onToggle(info.packageName) },
                selected = isSelected,
                shapes = ListItemDefaults.segmentedShapes(index = index, count = apps.size),
                colors = segmentedColors(MaterialTheme.colorScheme.secondaryContainer),
                contentPadding = segmentedPadding(vertical = dimensionResource(R.dimen.space100)),
                modifier = Modifier.heightIn(min = dimensionResource(R.dimen.space700)),
                leadingContent = {
                    applicationInfo?.let {
                        AppIcon(
                            info = it,
                            dimmed = false,
                            style = AppIconStyle(size = dimensionResource(R.dimen.space600), internalPadding = dimensionResource(R.dimen.space50)),
                            contentDescription = appInfo.name,
                        )
                    }
                },
                content = {
                    Text(
                        text = appInfo.name,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                    )
                },
                trailingContent = {
                    if (isSelected) {
                        Icon(
                            CheckIcon24,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(dimensionResource(R.dimen.space300)),
                        )
                    }
                },
            )
        }
    }
}
