@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.aistra.hail.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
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
fun AppBar(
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
