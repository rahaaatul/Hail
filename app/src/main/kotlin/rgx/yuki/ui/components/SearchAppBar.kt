@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package rgx.yuki.ui.components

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
import kotlinx.coroutines.launch
import rgx.yuki.R
import rgx.yuki.ui.icons.ArrowBack
import rgx.yuki.ui.icons.Close
import rgx.yuki.ui.icons.Search

/**
 * Shared search app bar composable for home and other screens.
 *
 * Uses plain state (`query`, `onQueryChange`) and composable slots (`content`, `actions`) so it is
 * screen-independent. The bar hides its passed `actions` while expanded; each screen supplies its
 * own selection-aware actions.
 *
 * Leading icon: Search (collapsed, non-empty query) -> ArrowBack (expanded, empty query,
 * collapses) -> Close (expanded with text, clears). App-bar actions hide while expanded.
 *
 * The `content` slot is the expanded full-screen results body.
 *
 * `scrollBehavior` is forwarded to `AppBarWithSearch`. For search mode, use
 * `SearchBarDefaults.enterAlwaysSearchBarScrollBehavior()` in the host and add
 * `Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)` to the Scaffold modifier.
 *
 * The bar applies status-bar top insets internally so its background draws edge-to-edge;
 * callers should not add extra top padding for the status bar. There is no `modifier` parameter
 * — the bar applies `Modifier` internally to `AppBarWithSearch`.
 */
@Composable
fun SearchAppBar(
    query: String,
    onQueryChange: (String) -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit = {},
    scrollBehavior: SearchBarScrollBehavior? = null,
) {
    SearchAppBarContent(
        SearchBarSpec(
            query = query,
            onQueryChange = onQueryChange,
            actions = actions,
            content = content,
            scrollBehavior = scrollBehavior,
        ),
    )
}

/**
 * Full-screen M3E search page that opens already expanded.
 *
 * The leading ArrowBack calls [onBack] instead of collapsing, so a screen that navigates here can
 * pop back to its previous destination. [content] is the results body shown while expanded.
 */
@Composable
fun SearchPage(
    query: String,
    onQueryChange: (String) -> Unit,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    SearchAppBarContent(
        SearchBarSpec(
            query = query,
            onQueryChange = onQueryChange,
            actions = {},
            content = content,
            scrollBehavior = null,
            initialValue = SearchBarValue.Expanded,
            onBack = onBack,
            collapseOnSearch = false,
        ),
    )
}

private data class SearchBarSpec(
    val query: String,
    val onQueryChange: (String) -> Unit,
    val actions: @Composable RowScope.() -> Unit,
    val content: @Composable ColumnScope.() -> Unit,
    val scrollBehavior: SearchBarScrollBehavior?,
    val initialValue: SearchBarValue = SearchBarValue.Collapsed,
    val onBack: (() -> Unit)? = null,
    val collapseOnSearch: Boolean = true,
)

@Composable
private fun SearchAppBarContent(spec: SearchBarSpec) {
    val searchBarState = rememberContainedSearchBarState(initialValue = spec.initialValue)
    val textFieldState = rememberTextFieldState()
    val scope = rememberCoroutineScope()
    val isExpanded = searchBarState.currentValue == SearchBarValue.Expanded
    val colors = SearchBarDefaults.containedColors(state = searchBarState)

    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text }.collect { text ->
            spec.onQueryChange(text.toString())
        }
    }

    val inputField: @Composable () -> Unit = {
        SearchBarDefaults.InputField(
            textFieldState = textFieldState,
            searchBarState = searchBarState,
            onSearch = { if (spec.collapseOnSearch) scope.launch { searchBarState.animateToCollapsed() } },
            placeholder = {
                Text(
                    text = stringResource(R.string.action_search),
                    modifier = Modifier.clearAndSetSemantics { },
                )
            },
            leadingIcon = {
                SearchLeadingIcon(
                    isExpanded = isExpanded,
                    queryEmpty = spec.query.isEmpty(),
                    onBack = {
                        if (spec.onBack != null) {
                            spec.onBack()
                        } else {
                            scope.launch { searchBarState.animateToCollapsed() }
                        }
                    },
                    onClear = {
                        textFieldState.setTextAndPlaceCursorAtEnd("")
                        spec.onQueryChange("")
                    },
                )
            },
            trailingIcon = { if (!isExpanded) Row { spec.actions(this) } },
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
        scrollBehavior = spec.scrollBehavior,
    )
    ExpandedFullScreenContainedSearchBar(
        state = searchBarState,
        inputField = inputField,
        colors = colors,
        content = spec.content,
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
