@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package rgx.yuki.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import rgx.yuki.R
import rgx.yuki.YukiSettings
import rgx.yuki.ui.components.BottomSheet
import rgx.yuki.ui.components.SheetOptions
import rgx.yuki.ui.components.YukiBarLarge
import rgx.yuki.ui.components.animateHide
import rgx.yuki.ui.icons.ArrowBack
import rgx.yuki.ui.navigation.Navigator
import rgx.yuki.ui.theme.ALL_FONTS
import rgx.yuki.ui.theme.AppTheme
import rgx.yuki.utils.SettingsData

@Composable
fun FontsRoute(navigator: Navigator? = null) {
    val settingsState = YukiSettings.settingsData.collectAsStateWithLifecycle()
    val homeFontSizeState =
        rememberSettingState(settingsState, SettingsData::homeFontSize) { YukiSettings.homeFontSize = it }
    val fontState =
        rememberSettingState(settingsState, SettingsData::font) { YukiSettings.font = it }

    AppTheme {
        FontsScreen(
            navigator = navigator,
            homeFontSizeState = homeFontSizeState,
            fontState = fontState,
        )
    }
}

@Composable
private fun FontsScreen(
    navigator: Navigator?,
    homeFontSizeState: androidx.compose.runtime.MutableState<Float>,
    fontState: androidx.compose.runtime.MutableState<String>,
) {
    val scrollBehavior =
        TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier =
            Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            YukiBarLarge(
                title = { Text(text = stringResource(R.string.title_fonts)) },
                navigationIcon = {
                    if (navigator != null) {
                        IconButton(onClick = { navigator.goBack() }) {
                            Icon(
                                imageVector = ArrowBack,
                                contentDescription = stringResource(R.string.action_back),
                            )
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text(text = stringResource(R.string.home_font_size))
            val sliderState =
                rememberSliderState(
                    value = homeFontSizeState.value,
                    steps = 4,
                    trackRange = 11f..16f,
                )
            Slider(
                state = sliderState,
                onValueChange = { homeFontSizeState.value = it },
            )
            Spacer(modifier = Modifier.height(24.dp))
            FontRow(fontState = fontState)
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun FontRow(fontState: androidx.compose.runtime.MutableState<String>) {
    val scope = rememberCoroutineScope()
    val sheetState =
        rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded),
        )
    val showSheet = remember { mutableStateOf(false) }
    val selected = ALL_FONTS.firstOrNull { it.id == fontState.value } ?: ALL_FONTS.first()
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = stringResource(R.string.font))
        Spacer(modifier = Modifier.weight(1f))
        TextButton(onClick = { showSheet.value = true }) {
            Text(text = selected.name)
        }
    }
    if (showSheet.value) {
        BottomSheet(
            onDismissRequest = { showSheet.value = false },
            title = stringResource(R.string.title_fonts),
            options =
                SheetOptions(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    fillMaxHeight = false,
                    sheetState = sheetState,
                ),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
            ) {
                ALL_FONTS.forEachIndexed { i, font ->
                    SegmentedListItem(
                        selected = font.id == fontState.value,
                        onClick = {
                            fontState.value = font.id
                            scope.launch { animateHide(sheetState) { showSheet.value = false } }
                        },
                        shapes = segmentedStaticShapes(index = i, count = ALL_FONTS.size),
                        colors =
                            ListItemDefaults.segmentedColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                selectedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                                selectedContentColor = MaterialTheme.colorScheme.onSurface,
                                selectedTrailingContentColor = MaterialTheme.colorScheme.onSurface,
                            ),
                        contentPadding = ListItemDefaults.ContentPadding,
                        trailingContent = { RadioButton(selected = font.id == fontState.value, onClick = null) },
                        content = { Text(text = font.name) },
                    )
                }
            }
        }
    }
}
