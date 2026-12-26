@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package rgx.yuki.ui.settings

import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import rgx.yuki.R
import rgx.yuki.ui.RowTokens
import rgx.yuki.ui.components.YukiBarLarge
import rgx.yuki.ui.icons.Search
import rgx.yuki.ui.navigation.Navigator
import rgx.yuki.ui.navigation.SettingsSearchKey
import rgx.yuki.ui.navigation.ThemeKey
import rgx.yuki.ui.theme.rememberAppDarkTheme

@Composable
fun SettingsRoute(navigator: Navigator? = null) {
    val scrollBehavior =
        TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
            snapAnimationSpec =
                spring(
                    dampingRatio = 0.8f,
                    stiffness = 380f,
                ),
        )
    Scaffold(
        modifier =
            Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            YukiBarLarge(
                title = { Text(text = stringResource(R.string.title_settings)) },
                actions = {
                    IconButton(onClick = { navigator?.navigate(SettingsSearchKey) }) {
                        Icon(
                            imageVector = Search,
                            contentDescription = stringResource(R.string.action_search),
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { contentPadding ->
        SettingsContent(
            navigator = navigator,
            contentPadding = contentPadding,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun SettingsContent(
    navigator: Navigator?,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val darkTheme = rememberAppDarkTheme()
    val cardImage = painterResource(if (darkTheme) R.drawable.yuki_dark else R.drawable.yuki_light)
    LazyColumn(
        modifier = modifier.padding(contentPadding),
        contentPadding = PaddingValues(top = RowTokens.GroupGap, bottom = RowTokens.BottomGap),
    ) {
        item {
            Card(
                modifier =
                    Modifier
                        .padding(horizontal = RowTokens.RowOuterHorizontalPadding)
                        .fillMaxWidth()
                        .aspectRatio(CARD_ASPECT_RATIO),
            ) {
                Image(
                    painter = cardImage,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
        }
        item {
            Spacer(modifier = Modifier.height(RowTokens.AfterCardGap))
        }
        settingsRows(navigator = navigator, darkTheme = darkTheme)
    }
}

private fun LazyListScope.settingsRows(
    navigator: Navigator?,
    darkTheme: Boolean,
) {
    settingsGroups.forEachIndexed { groupIndex, group ->
        itemsIndexed(
            items = group.rows,
            key = { _, row -> row.id },
        ) { index, row ->
            SettingsRow(
                row = row,
                darkTheme = darkTheme,
                shapeState = settingsShapeState(index, group.rows.size),
                onClick = {
                    val key =
                        when (row.id) {
                            "theme" -> rgx.yuki.ui.navigation.ThemeKey
                            "general" -> rgx.yuki.ui.navigation.GeneralKey
                            "appearance" -> rgx.yuki.ui.navigation.AppearanceKey
                            "security" -> rgx.yuki.ui.navigation.SecurityKey
                            "privacy" -> rgx.yuki.ui.navigation.PrivacyKey
                            "data" -> rgx.yuki.ui.navigation.DataKey
                            "advanced" -> rgx.yuki.ui.navigation.AdvancedKey
                            "automation" -> rgx.yuki.ui.navigation.AutomationKey
                            "developer" -> rgx.yuki.ui.navigation.DeveloperKey
                            "about" -> rgx.yuki.ui.navigation.AboutKey
                            else -> null
                        }
                    key?.let { navigator?.navigate(it) }
                },
            )
        }
        if (groupIndex < settingsGroups.lastIndex) {
            item(key = "gap_${group.id}") {
                Spacer(modifier = Modifier.height(RowTokens.BetweenGroupsGap))
            }
        }
    }
}

private const val CARD_ASPECT_RATIO = 3f / 2f
