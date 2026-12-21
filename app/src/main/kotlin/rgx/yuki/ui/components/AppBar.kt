@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package rgx.yuki.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier

/**
 * Shared plain-mode app bar composable.
 *
 * Renders an M3E [TopAppBar] with a title slot, optional leading navigation icon, and a trailing
 * actions slot. Each screen passes its own selection-aware actions; the bar knows nothing about
 * selection state. Forward `TopAppBarDefaults.exitUntilCollapsedScrollBehavior()` as
 * `scrollBehavior` and add `Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)` to the
 * enclosing Scaffold modifier for scroll-collapse behavior.
 */
@Composable
fun YukiBar(
    title: @Composable () -> Unit,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    scrollBehavior: TopAppBarScrollBehavior? = null,
    modifier: Modifier = Modifier,
) {
    TopAppBar(
        title = { title() },
        navigationIcon = { navigationIcon?.invoke() },
        actions = actions,
        scrollBehavior = scrollBehavior,
        windowInsets = WindowInsets.statusBars.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        modifier = modifier,
    )
}

@Composable
fun YukiBarLarge(
    title: @Composable () -> Unit,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    scrollBehavior: TopAppBarScrollBehavior? = null,
    modifier: Modifier = Modifier,
) {
    LargeFlexibleTopAppBar(
        title = {
            val collapsedFraction = scrollBehavior?.state?.collapsedFraction ?: 0f
            val titleStyle =
                if (collapsedFraction < 0.5f) {
                    MaterialTheme.typography.displaySmall
                } else {
                    MaterialTheme.typography.titleLarge
                }
            CompositionLocalProvider(LocalTextStyle provides titleStyle) {
                title()
            }
        },
        navigationIcon = { navigationIcon?.invoke() },
        actions = actions,
        scrollBehavior = scrollBehavior,
        windowInsets = WindowInsets.statusBars.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        modifier = modifier,
    )
}
