@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package rgx.yuki.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import rgx.yuki.R
import rgx.yuki.YukiSettings
import rgx.yuki.ui.components.BottomSheet
import rgx.yuki.ui.components.SheetOptions
import rgx.yuki.ui.components.YukiBarLarge
import rgx.yuki.ui.icons.ArrowBack
import rgx.yuki.ui.icons.TextFields
import rgx.yuki.ui.navigation.Navigator
import rgx.yuki.ui.theme.ALL_FONTS
import rgx.yuki.ui.theme.AppTheme
import rgx.yuki.ui.theme.rememberAppDarkTheme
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
    val darkTheme = rememberAppDarkTheme()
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
        contentWindowInsets =
            WindowInsets.safeDrawing.only(
                WindowInsetsSides.Horizontal,
            ),
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                item(key = R.string.home_font_size, contentType = "SettingsRow") {
                    HomeFontSizeRow(homeFontSizeState = homeFontSizeState, darkTheme = darkTheme)
                }
                item(key = R.string.font, contentType = "SettingsRow") {
                    FontRow(fontState = fontState, darkTheme = darkTheme)
                }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun HomeFontSizeRow(
    homeFontSizeState: androidx.compose.runtime.MutableState<Float>,
    darkTheme: Boolean,
) {
    val showDialog = remember { mutableStateOf(false) }
    SettingsRow(
        row =
            SettingsRowModel(
                id = "home_font_size",
                title = R.string.home_font_size,
                icon = TextFields,
                iconColor = SettingsTileColor.BLUE,
            ),
        darkTheme = darkTheme,
        shapeState = SettingsShapeState.START,
        onClick = { showDialog.value = true },
        trailing = {
            Text(
                text = "%.0f".format(homeFontSizeState.value),
                style = MaterialTheme.typography.labelLarge,
            )
        },
    )
    if (showDialog.value) {
        AlertDialog(
            onDismissRequest = { showDialog.value = false },
            title = { Text(text = stringResource(R.string.home_font_size)) },
            text = {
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
            },
            confirmButton = {
                TextButton(onClick = { showDialog.value = false }) { Text(text = stringResource(android.R.string.ok)) }
            },
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun FontRow(
    fontState: androidx.compose.runtime.MutableState<String>,
    darkTheme: Boolean,
) {
    val sheetState =
        rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded),
        )
    val showSheet = remember { mutableStateOf(false) }
    val selected = ALL_FONTS.firstOrNull { it.id == fontState.value } ?: ALL_FONTS.first()
    SettingsRow(
        row =
            SettingsRowModel(
                id = "font",
                title = R.string.font,
                icon = TextFields,
                iconColor = SettingsTileColor.PURPLE,
            ),
        darkTheme = darkTheme,
        shapeState = SettingsShapeState.END,
        onClick = { showSheet.value = true },
        trailing = {
            Text(
                text = selected.name,
                style = MaterialTheme.typography.labelLarge,
            )
        },
    )
    if (showSheet.value) {
        FontSheet(
            fontState = fontState,
            sheetState = sheetState,
            showSheet = showSheet,
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun FontSheet(
    fontState: androidx.compose.runtime.MutableState<String>,
    sheetState: androidx.compose.material3.SheetState,
    showSheet: androidx.compose.runtime.MutableState<Boolean>,
) {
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
