@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.aistra.hail.ui.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.AppBarWithSearch
import androidx.compose.material3.ExpandedFullScreenContainedSearchBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarScrollBehavior
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberContainedSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.aistra.hail.R
import com.aistra.hail.ui.icons.ArrowBack
import com.aistra.hail.ui.icons.Close
import com.aistra.hail.ui.icons.Search
import kotlinx.coroutines.launch

/**
 * Shared search app bar composable for home and other screens.
 *
 * Uses plain state (`query`, `onQueryChange`) and composable slots (`content`, `actions`,
 * `navigationIcon`) so it is home-independent. The bar hides its passed `actions` while
 * expanded; each screen supplies its own selection-aware actions.
 *
 * Leading icon: Search (collapsed, non-empty query) -> ArrowBack (expanded, empty query,
 * collapses) -> Close (expanded with text, clears). App-bar actions hide while expanded.
 *
 * The `content` slot is the expanded full-screen results body. Home passes its results list
 * block with its own `rememberLazyListState()`.
 *
 * `scrollBehavior` is forwarded to `AppBarWithSearch`. For search mode, use
 * `SearchBarDefaults.enterAlwaysSearchBarScrollBehavior()` in the host and add
 * `Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)` to the Scaffold modifier.
 *
 * The bar applies status-bar top insets internally so its background draws edge-to-edge;
 * callers should not add extra top padding for the status bar. There is no `navigationIcon` slot — the leading
 * Search/Back/Clear icon lives inside the input field. There is no `modifier` parameter —
 * the bar applies `Modifier` internally to `AppBarWithSearch`.
 */
@Composable
fun SearchAppBar(
    query: String,
    onQueryChange: (String) -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit = {},
    scrollBehavior: SearchBarScrollBehavior? = null,
) {
    val searchBarState = rememberContainedSearchBarState()
    val textFieldState = rememberTextFieldState()
    val scope = rememberCoroutineScope()
    val isExpanded = searchBarState.currentValue == SearchBarValue.Expanded
    val colors = SearchBarDefaults.containedColors(state = searchBarState)

    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text }.collect { text ->
            onQueryChange(text.toString())
        }
    }

    val inputField: @Composable () -> Unit = {
        SearchBarDefaults.InputField(
            textFieldState = textFieldState,
            searchBarState = searchBarState,
            onSearch = { scope.launch { searchBarState.animateToCollapsed() } },
            placeholder = {
                Text(
                    text = stringResource(R.string.action_search),
                    modifier = Modifier.clearAndSetSemantics { },
                )
            },
            leadingIcon = {
                SearchLeadingIcon(
                    isExpanded = isExpanded,
                    queryEmpty = query.isEmpty(),
                    onBack = { scope.launch { searchBarState.animateToCollapsed() } },
                    onClear = {
                        textFieldState.setTextAndPlaceCursorAtEnd("")
                        onQueryChange("")
                    },
                )
            },
            trailingIcon = { if (!isExpanded) Row { actions() } },
            colors = colors.inputFieldColors,
        )
    }

    AppBarWithSearch(
        state = searchBarState,
        inputField = inputField,
        modifier = Modifier.fillMaxWidth(),
        colors = SearchBarDefaults.appBarWithSearchColors(searchBarColors = colors),
        contentPadding = PaddingValues(horizontal = 16.dp),
        windowInsets = WindowInsets.statusBars,
        scrollBehavior = scrollBehavior,
    )
    ExpandedFullScreenContainedSearchBar(
        state = searchBarState,
        inputField = inputField,
        colors = colors,
        content = content,
    )
}

@Composable
private fun SearchLeadingIcon(
    isExpanded: Boolean,
    queryEmpty: Boolean,
    onBack: () -> Unit,
    onClear: () -> Unit,
) {
    when {
        !isExpanded -> {
            Icon(
                imageVector = Search,
                contentDescription = stringResource(R.string.action_search),
            )
        }

        queryEmpty -> {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = ArrowBack,
                    contentDescription = stringResource(R.string.action_back),
                    modifier =
                        Modifier.scale(
                            scaleX = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f,
                            scaleY = 1f,
                        ),
                )
            }
        }

        else -> {
            IconButton(onClick = onClear) {
                Icon(
                    imageVector = Close,
                    contentDescription = stringResource(R.string.action_clear),
                )
            }
        }
    }
}
