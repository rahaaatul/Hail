@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package rgx.yuki.ui.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.materialkolor.PaletteStyle
import com.materialkolor.material3.rememberDynamicColorScheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import rgx.yuki.R
import rgx.yuki.YukiApp.Companion.app
import rgx.yuki.YukiData
import rgx.yuki.YukiSettings
import rgx.yuki.ui.RowTokens
import rgx.yuki.ui.components.BottomSheet
import rgx.yuki.ui.components.SheetOptions
import rgx.yuki.ui.components.YukiBarLarge
import rgx.yuki.ui.components.animateHide
import rgx.yuki.ui.icons.Appearance
import rgx.yuki.ui.icons.ArrowBack
import rgx.yuki.ui.icons.BrightnessLow
import rgx.yuki.ui.icons.DarkMode
import rgx.yuki.ui.icons.DarkModeFilled
import rgx.yuki.ui.icons.FilterBAndW
import rgx.yuki.ui.icons.Layers
import rgx.yuki.ui.icons.Palette
import rgx.yuki.ui.icons.ThemeLight
import rgx.yuki.ui.icons.ThemeLightFilled
import rgx.yuki.ui.icons.ThemeSystem
import rgx.yuki.ui.icons.ThemeSystemFilled
import rgx.yuki.ui.navigation.Navigator
import rgx.yuki.ui.theme.AppTheme
import rgx.yuki.ui.theme.rememberAppDarkTheme

private val themeSchemes: List<ThemeScheme> =
    listOf(
        ThemeScheme("Tonal Spot", PaletteStyle.TonalSpot),
        ThemeScheme("Vibrant", PaletteStyle.Vibrant),
        ThemeScheme("Expressive", PaletteStyle.Expressive),
        ThemeScheme("Fidelity", PaletteStyle.Fidelity),
        ThemeScheme("Monochrome", PaletteStyle.Monochrome),
        ThemeScheme("Neutral", PaletteStyle.Neutral),
        ThemeScheme("Content", PaletteStyle.Content),
        ThemeScheme("Rainbow", PaletteStyle.Rainbow),
        ThemeScheme("Fruit Salad", PaletteStyle.FruitSalad),
        ThemeScheme("CMF", PaletteStyle.Cmf()),
    )

private const val ITEM_GAP_DP = 8
private const val SWATCH_DP = 24
private const val SHEET_ICON_DP = 24

private val SheetRowPadding =
    PaddingValues(
        horizontal = RowTokens.RowInnerHorizontalPadding,
        vertical = RowTokens.RowInnerVerticalPadding,
    )

private enum class ThemeModeOption(
    val modeIndex: Int,
    @StringRes val label: Int,
    val icon: ImageVector,
    val filledIcon: ImageVector,
) {
    SYSTEM(1, R.string.follow_system, ThemeSystem, ThemeSystemFilled),
    LIGHT(0, R.string.theme_light, ThemeLight, ThemeLightFilled),
    DARK(2, R.string.theme_dark, DarkMode, DarkModeFilled),
}

private const val IDX_SELECTED_SCHEME = 0
private const val IDX_THEME_MODE = 1
private const val IDX_SPEC_VERSION = 2
private const val IDX_DYNAMIC = 3
private const val IDX_CONTRAST = 4
private const val IDX_PALETTE = 5
private const val IDX_CUSTOM_COLOR = 6

private const val C1 = 0xFF6750A4
private const val C2 = 0xFF0061A4
private const val C3 = 0xFF65558F
private const val C4 = 0xFF006A6A
private const val C5 = 0xFF386A20
private const val C6 = 0xFF8C5000
private const val C7 = 0xFFBA1A1A
private const val C8 = 0xFF984061
private const val C9 = 0xFF335481
private const val C10 = 0xFF6B5778
private const val C11 = 0xFF006874
private const val C12 = 0xFF7D5700

private data class PresetColor(
    val color: Color,
    val name: String,
)

private val presetColors: List<PresetColor> =
    listOf(
        PresetColor(Color(C1), "Lavender Dusk"),
        PresetColor(Color(C2), "Cobalt Blue"),
        PresetColor(Color(C3), "Dusk Iris"),
        PresetColor(Color(C4), "Peacock Feather"),
        PresetColor(Color(C5), "Pine Needle"),
        PresetColor(Color(C6), "Amber Resin"),
        PresetColor(Color(C7), "Scarlet Blaze"),
        PresetColor(Color(C8), "Raspberry Jam"),
        PresetColor(Color(C9), "Admiral Coat"),
        PresetColor(Color(C10), "Mauve Smoke"),
        PresetColor(Color(C11), "Ocean Depth"),
        PresetColor(Color(C12), "Old Gold"),
    )

private val contrastLabels = listOf("Reduced", "Standard", "Medium", "High")
private val specLabels = listOf("2021", "2025", "2026")

private const val PALETTE_CONTRAST_REDUCED = -1.0
private const val PALETTE_CONTRAST_STANDARD = 0.0
private const val PALETTE_CONTRAST_MEDIUM = 0.5
private const val PALETTE_CONTRAST_HIGH = 1.0

private const val CONTRAST_IDX_REDUCED = 0
private const val CONTRAST_IDX_MEDIUM = 2
private const val CONTRAST_IDX_HIGH = 3

@Composable
fun ThemeRoute(navigator: Navigator? = null) {
    val state = rememberThemeState()

    AppTheme {
        ThemeScreen(state = state, navigator = navigator)
    }
}

@Composable
private fun ThemeScreen(
    state: ThemeUiState,
    navigator: Navigator?,
) {
    val darkTheme = rememberAppDarkTheme()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier =
            Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            YukiBarLarge(
                title = { Text(stringResource(R.string.theme)) },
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
                item(key = "theme_mode", contentType = "SettingsRow") {
                    ThemeModeRow(state = state, darkTheme = darkTheme)
                }
                item(key = "scheme", contentType = "SettingsRow") {
                    SchemeRow(state = state, darkTheme = darkTheme)
                }
                item(key = "spec", contentType = "SettingsRow") {
                    SpecRow(state = state, darkTheme = darkTheme)
                }
                item(key = "dynamic", contentType = "SettingsRow") {
                    DynamicRow(state = state, darkTheme = darkTheme)
                }
                item(key = "gap", contentType = "Spacer") {
                    Spacer(modifier = Modifier.height(RowTokens.BetweenGroupsGap))
                }
                item(key = "palette", contentType = "SettingsRow") {
                    PaletteRow(state = state, darkTheme = darkTheme)
                }
                item(key = "contrast", contentType = "SettingsRow") {
                    ContrastRow(state = state, darkTheme = darkTheme)
                }
            }
        }
    }
    if (state.showCustomPicker) {
        CustomColorSheet(state = state)
    }
}

@Composable
private fun ThemeModeRow(
    state: ThemeUiState,
    darkTheme: Boolean,
) {
    val selected = ThemeModeOption.entries.firstOrNull { it.modeIndex == state.themeMode } ?: ThemeModeOption.SYSTEM
    val sheetState = rememberSheetState()
    val showSheet = remember { mutableStateOf(false) }
    SettingsRow(
        row =
            SettingsRowModel(
                id = "theme_mode",
                title = R.string.app_theme,
                icon = DarkMode,
                iconColor = SettingsTileColor.INDIGO,
            ),
        darkTheme = darkTheme,
        shapeState = SettingsShapeState.START,
        onClick = { showSheet.value = true },
        trailing = {
            Text(
                text = stringResource(selected.label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
    )
    if (showSheet.value) {
        ModeSheet(
            themeMode = state.themeMode,
            sheetState = sheetState,
            showSheet = showSheet,
            onSelect = { idx ->
                state.themeMode = idx
                val value =
                    when (idx) {
                        0 -> YukiData.THEME_LIGHT
                        2 -> YukiData.THEME_DARK
                        else -> YukiData.FOLLOW_SYSTEM
                    }
                YukiSettings.appTheme = value
                app.setAppTheme(value)
            },
        )
    }
}

@Composable
private fun ModeSheet(
    themeMode: Int,
    sheetState: androidx.compose.material3.SheetState,
    showSheet: MutableState<Boolean>,
    onSelect: (Int) -> Unit,
) {
    val options = ThemeModeOption.entries
    ThemeSheet(
        title = stringResource(R.string.app_theme),
        sheetState = sheetState,
        showSheet = showSheet,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            options.forEachIndexed { position, option ->
                val selected = option.modeIndex == themeMode
                SegmentedListItem(
                    selected = selected,
                    onClick = { onSelect(option.modeIndex) },
                    shapes = segmentedStaticShapes(index = position, count = options.size),
                    colors = rememberSheetSegmentedColors(),
                    contentPadding = SheetRowPadding,
                    leadingContent = {
                        Icon(
                            imageVector = if (selected) option.filledIcon else option.icon,
                            contentDescription = null,
                            modifier = Modifier.size(SHEET_ICON_DP.dp),
                        )
                    },
                    trailingContent = { RadioButton(selected = selected, onClick = null) },
                    content = {
                        Text(
                            text = stringResource(option.label),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun SchemeRow(
    state: ThemeUiState,
    darkTheme: Boolean,
) {
    val labels = themeSchemes.map { it.name }
    val safeIndex = state.selectedScheme.coerceIn(0, labels.lastIndex)
    val seed =
        if (YukiSettings.themeSeedColor == 0L) Color(C1) else Color(YukiSettings.themeSeedColor.toULong())
    val style =
        if (safeIndex == themeSchemes.lastIndex) PaletteStyle.Cmf(seed) else themeSchemes[safeIndex].style
    val scheme = rememberDynamicColorScheme(seedColor = seed, isDark = false, style = style)
    val sheetState = rememberSheetState()
    val showSheet = remember { mutableStateOf(false) }
    SettingsRow(
        row =
            SettingsRowModel(
                id = "scheme",
                title = R.string.theme,
                icon = Appearance,
                iconColor = SettingsTileColor.BLUE,
            ),
        darkTheme = darkTheme,
        shapeState = SettingsShapeState.CENTER,
        onClick = { showSheet.value = true },
        trailing = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SchemeColorCircle(
                    primary = scheme.primary,
                    secondary = scheme.secondary,
                    tertiary = scheme.tertiary,
                    selected = false,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.size(RowTokens.RowContentGap))
                Text(
                    text = labels[safeIndex],
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    )
    if (showSheet.value) {
        SchemeListSheet(
            state = state,
            sheetState = sheetState,
            showSheet = showSheet,
        )
    }
}

@Composable
private fun rememberPaletteScheme(
    state: ThemeUiState,
    seed: Color,
): androidx.compose.material3.ColorScheme {
    val schemeStyle =
        if (state.selectedScheme == themeSchemes.lastIndex) PaletteStyle.Cmf(seed) else themeSchemes[state.selectedScheme].style
    val specVersion = resolveSpecVersion(state)
    val contrastLevel = resolveContrastLevel(state.contrastIndex)
    return rememberDynamicColorScheme(
        seedColor = seed,
        isDark = false,
        style = schemeStyle,
        contrastLevel = contrastLevel,
        specVersion = specVersion,
    )
}

private fun resolveSpecVersion(state: ThemeUiState): com.materialkolor.dynamiccolor.ColorSpec.SpecVersion {
    if (state.selectedScheme == themeSchemes.lastIndex) {
        return com.materialkolor.dynamiccolor.ColorSpec.SpecVersion.SPEC_2026
    }
    return when (state.specVersion) {
        0 -> com.materialkolor.dynamiccolor.ColorSpec.SpecVersion.SPEC_2021
        1 -> com.materialkolor.dynamiccolor.ColorSpec.SpecVersion.SPEC_2025
        else -> com.materialkolor.dynamiccolor.ColorSpec.SpecVersion.SPEC_2026
    }
}

private fun resolveContrastLevel(contrastIndex: Int): Double =
    when (contrastIndex.coerceIn(CONTRAST_IDX_REDUCED, CONTRAST_IDX_HIGH)) {
        CONTRAST_IDX_REDUCED -> PALETTE_CONTRAST_REDUCED
        CONTRAST_IDX_MEDIUM -> PALETTE_CONTRAST_MEDIUM
        CONTRAST_IDX_HIGH -> PALETTE_CONTRAST_HIGH
        else -> PALETTE_CONTRAST_STANDARD
    }

@Composable
private fun PaletteRow(
    state: ThemeUiState,
    darkTheme: Boolean,
) {
    val safeIndex = state.paletteIndex.coerceIn(0, presetColors.lastIndex)
    val isCustom = state.paletteIndex == presetColors.size
    val seed =
        if (isCustom) state.customColor.takeIf { it != Color.Unspecified } ?: Color.Gray else presetColors[safeIndex].color
    val scheme = rememberPaletteScheme(state = state, seed = seed)
    val paletteName =
        when {
            !isCustom -> presetColors[safeIndex].name
            state.customColor == Color.Unspecified -> "Create your own"
            else -> remember(seed) { nearestColorName(seed) }
        }
    val scope = rememberCoroutineScope()
    val sheetState = rememberSheetState()
    val showSheet = remember { mutableStateOf(false) }
    LaunchedEffect(state.reopenPaletteSheet) {
        if (state.reopenPaletteSheet) {
            showSheet.value = true
            state.reopenPaletteSheet = false
        }
    }
    SettingsRow(
        row =
            SettingsRowModel(
                id = "palette",
                title = R.string.theme,
                icon = Palette,
                iconColor = SettingsTileColor.PURPLE,
            ),
        darkTheme = darkTheme,
        shapeState = SettingsShapeState.START,
        onClick = { showSheet.value = true },
        trailing = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SchemeColorCircle(
                    primary = scheme.primary,
                    secondary = scheme.secondary,
                    tertiary = scheme.tertiary,
                    selected = false,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.size(RowTokens.RowContentGap))
                Text(
                    text = paletteName,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    )
    if (showSheet.value) {
        PaletteListSheet(
            state = state,
            sheetState = sheetState,
            showSheet = showSheet,
            scope = scope,
        )
    }
}

@Composable
private fun ThemeSheet(
    title: String,
    sheetState: androidx.compose.material3.SheetState,
    showSheet: MutableState<Boolean>,
    content: @Composable () -> Unit,
) {
    BottomSheet(
        onDismissRequest = { showSheet.value = false },
        title = title,
        options =
            SheetOptions(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                fillMaxHeight = false,
                sheetState = sheetState,
            ),
    ) {
        content()
    }
}

@Composable
private fun rememberSheetState(): androidx.compose.material3.SheetState =
    rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded),
    )

@Composable
private fun rememberSheetSegmentedColors(): ListItemColors =
    ListItemDefaults.segmentedColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        selectedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
        selectedContentColor = MaterialTheme.colorScheme.onSurface,
        selectedTrailingContentColor = MaterialTheme.colorScheme.onSurface,
    )

@Composable
private fun SegmentedOptionList(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
        labels.forEachIndexed { i, label ->
            SegmentedListItem(
                selected = i == selectedIndex,
                onClick = { onSelect(i) },
                shapes = segmentedStaticShapes(index = i, count = labels.size),
                colors = rememberSheetSegmentedColors(),
                contentPadding = SheetRowPadding,
                trailingContent = { RadioButton(selected = i == selectedIndex, onClick = null) },
                content = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
            )
        }
    }
}

@Composable
private fun SchemeListSheet(
    state: ThemeUiState,
    sheetState: androidx.compose.material3.SheetState,
    showSheet: MutableState<Boolean>,
) {
    ThemeSheet(
        title = "All schemes",
        sheetState = sheetState,
        showSheet = showSheet,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            themeSchemes.forEachIndexed { index, scheme ->
                val selected = state.selectedScheme == index
                val seed =
                    if (YukiSettings.themeSeedColor == 0L) Color(C1) else Color(YukiSettings.themeSeedColor.toULong())
                val style =
                    if (index == themeSchemes.lastIndex) PaletteStyle.Cmf(seed) else themeSchemes[index].style
                val colorScheme = rememberDynamicColorScheme(seedColor = seed, isDark = false, style = style)
                SegmentedListItem(
                    selected = selected,
                    onClick = {
                        state.selectedScheme = index
                        YukiSettings.themeSchemeIndex = index
                    },
                    shapes = segmentedStaticShapes(index = index, count = themeSchemes.size),
                    colors = rememberSheetSegmentedColors(),
                    contentPadding = SheetRowPadding,
                    leadingContent = {
                        SchemeColorCircle(
                            primary = colorScheme.primary,
                            secondary = colorScheme.secondary,
                            tertiary = colorScheme.tertiary,
                            selected = false,
                            modifier = Modifier.size(SWATCH_DP.dp),
                        )
                    },
                    trailingContent = { RadioButton(selected = selected, onClick = null) },
                    content = {
                        Text(
                            text = scheme.name,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun PaletteListSheet(
    state: ThemeUiState,
    sheetState: androidx.compose.material3.SheetState,
    showSheet: MutableState<Boolean>,
    scope: CoroutineScope,
) {
    ThemeSheet(
        title = "All colors",
        sheetState = sheetState,
        showSheet = showSheet,
    ) {
        val hide: () -> Unit = { scope.launch { animateHide(sheetState) { showSheet.value = false } } }
        val count = presetColors.size + 1
        val customSeed = if (state.customColor == Color.Unspecified) Color.Gray else state.customColor
        val customLabel =
            remember(state.customColor) {
                if (state.customColor == Color.Unspecified) "Create your own" else nearestColorName(customSeed)
            }
        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            PaletteItem(
                scheme = rememberPaletteScheme(state = state, seed = customSeed),
                label = customLabel,
                shapes = segmentedStaticShapes(index = 0, count = count),
                selected = state.paletteIndex == presetColors.size,
                onSelect = {
                    state.paletteIndex = presetColors.size
                    YukiSettings.themePaletteIndex = presetColors.size
                    state.showCustomPicker = true
                    hide()
                },
            )
            presetColors.forEachIndexed { index, preset ->
                PaletteItem(
                    scheme = rememberPaletteScheme(state = state, seed = preset.color),
                    label = preset.name,
                    shapes = segmentedStaticShapes(index = index + 1, count = count),
                    selected = state.paletteIndex == index,
                    onSelect = {
                        state.paletteIndex = index
                        YukiSettings.themePaletteIndex = index
                        YukiSettings.themeSeedColor = preset.color.value.toLong()
                    },
                )
            }
        }
    }
}

@Composable
private fun PaletteItem(
    scheme: androidx.compose.material3.ColorScheme,
    label: String,
    shapes: ListItemShapes,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    SegmentedListItem(
        selected = selected,
        onClick = onSelect,
        shapes = shapes,
        colors = rememberSheetSegmentedColors(),
        contentPadding = SheetRowPadding,
        leadingContent = {
            SchemeColorCircle(
                primary = scheme.primary,
                secondary = scheme.secondary,
                tertiary = scheme.tertiary,
                selected = false,
                modifier = Modifier.size(SWATCH_DP.dp),
            )
        },
        trailingContent = { RadioButton(selected = selected, onClick = null) },
        content = {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
            )
        },
    )
}

@Composable
private fun rememberThemeState(): ThemeUiState {
    val initial =
        ThemeUiState().apply {
            selectedScheme = YukiSettings.themeSchemeIndex
            themeMode =
                when (YukiSettings.appTheme) {
                    YukiData.THEME_LIGHT -> 0
                    YukiData.THEME_DARK -> 2
                    else -> 1
                }
            specVersion = YukiSettings.themeSpecVersion
            dynamic = YukiSettings.themeDynamic
            contrastIndex = YukiSettings.themeContrastLevel
            paletteIndex = YukiSettings.themePaletteIndex
            customColor =
                if (YukiSettings.themeSeedColor == 0L) {
                    Color.Unspecified
                } else {
                    Color(YukiSettings.themeSeedColor.toULong())
                }
        }
    return rememberSaveable(saver = ThemeUiStateSaver) { initial }
}

private val ThemeUiStateSaver =
    androidx.compose.runtime.saveable.Saver<ThemeUiState, List<Any>>(
        save = { state ->
            listOf(
                state.selectedScheme,
                state.themeMode,
                state.specVersion,
                state.dynamic,
                state.contrastIndex,
                state.paletteIndex,
                state.customColor.value.toLong(),
            )
        },
        restore = { saved ->
            ThemeUiState().apply {
                selectedScheme = saved[IDX_SELECTED_SCHEME] as Int
                themeMode = saved[IDX_THEME_MODE] as Int
                specVersion = saved[IDX_SPEC_VERSION] as Int
                dynamic = saved[IDX_DYNAMIC] as Boolean
                contrastIndex = saved[IDX_CONTRAST] as Int
                paletteIndex = saved[IDX_PALETTE] as Int
                customColor = Color(saved[IDX_CUSTOM_COLOR] as Long)
            }
        },
    )

private class ThemeUiState {
    var selectedScheme by mutableIntStateOf(0)
    var themeMode by mutableIntStateOf(1)
    var specVersion by mutableIntStateOf(1)
    var dynamic by mutableStateOf(true)
    var contrastIndex by mutableIntStateOf(1)
    var paletteIndex by mutableIntStateOf(0)
    var customColor by mutableStateOf(Color.Unspecified)
    var showCustomPicker by mutableStateOf(false)
    var showSchemeList by mutableStateOf(false)
    var showPaletteList by mutableStateOf(false)
    var reopenPaletteSheet by mutableStateOf(false)
}

@Composable
private fun SpecSheet(
    specVersion: Int,
    sheetState: androidx.compose.material3.SheetState,
    showSheet: MutableState<Boolean>,
    onSelect: (Int) -> Unit,
) {
    ThemeSheet(
        title = stringResource(R.string.spec),
        sheetState = sheetState,
        showSheet = showSheet,
    ) {
        SegmentedOptionList(
            labels = specLabels,
            selectedIndex = specVersion.coerceIn(0, specLabels.lastIndex),
            onSelect = onSelect,
        )
    }
}

@Composable
private fun SpecRow(
    state: ThemeUiState,
    darkTheme: Boolean,
) {
    val isCmf = state.selectedScheme == themeSchemes.lastIndex
    val safeIndex = state.specVersion.coerceIn(0, specLabels.lastIndex)
    val sheetState = rememberSheetState()
    val showSheet = remember { mutableStateOf(false) }
    SettingsRow(
        row =
            SettingsRowModel(
                id = "spec",
                title = R.string.spec,
                icon = Layers,
                iconColor = SettingsTileColor.TEAL,
            ),
        darkTheme = darkTheme,
        shapeState = SettingsShapeState.CENTER,
        onClick = if (isCmf) null else ({ showSheet.value = true }),
        trailing = {
            Text(
                text = if (isCmf) specLabels.last() else specLabels[safeIndex],
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
    )
    if (showSheet.value) {
        SpecSheet(
            specVersion = state.specVersion,
            sheetState = sheetState,
            showSheet = showSheet,
            onSelect = { v ->
                state.specVersion = v
                YukiSettings.themeSpecVersion = v
            },
        )
    }
}

@Composable
private fun DynamicRow(
    state: ThemeUiState,
    darkTheme: Boolean,
) {
    SettingsRow(
        row =
            SettingsRowModel(
                id = "dynamic",
                title = R.string.app_theme,
                icon = BrightnessLow,
                iconColor = SettingsTileColor.ORANGE,
            ),
        darkTheme = darkTheme,
        shapeState = SettingsShapeState.END,
        trailing = {
            Switch(
                checked = state.dynamic,
                onCheckedChange = { v ->
                    state.dynamic = v
                    YukiSettings.themeDynamic = v
                },
            )
        },
    )
}

@Composable
private fun ContrastSheet(
    contrastIndex: Int,
    sheetState: androidx.compose.material3.SheetState,
    showSheet: MutableState<Boolean>,
    onSelect: (Int) -> Unit,
) {
    ThemeSheet(
        title = stringResource(R.string.contrast),
        sheetState = sheetState,
        showSheet = showSheet,
    ) {
        SegmentedOptionList(
            labels = contrastLabels,
            selectedIndex = contrastIndex.coerceIn(0, contrastLabels.lastIndex),
            onSelect = onSelect,
        )
    }
}

@Composable
private fun ContrastRow(
    state: ThemeUiState,
    darkTheme: Boolean,
) {
    val safeIndex = state.contrastIndex.coerceIn(0, contrastLabels.lastIndex)
    val sheetState = rememberSheetState()
    val showSheet = remember { mutableStateOf(false) }
    SettingsRow(
        row =
            SettingsRowModel(
                id = "contrast",
                title = R.string.contrast,
                icon = FilterBAndW,
                iconColor = SettingsTileColor.GRAY,
            ),
        darkTheme = darkTheme,
        shapeState = SettingsShapeState.END,
        onClick = { showSheet.value = true },
        trailing = {
            Text(
                text = contrastLabels[safeIndex],
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
    )
    if (showSheet.value) {
        ContrastSheet(
            contrastIndex = state.contrastIndex,
            sheetState = sheetState,
            showSheet = showSheet,
            onSelect = { v ->
                state.contrastIndex = v
                YukiSettings.themeContrastLevel = v
            },
        )
    }
}

@Composable
private fun CustomColorSheet(state: ThemeUiState) {
    val initial = state.customColor.takeIf { it != Color.Unspecified } ?: Color.Gray
    var r by remember { mutableStateOf(initial.red) }
    var g by remember { mutableStateOf(initial.green) }
    var b by remember { mutableStateOf(initial.blue) }
    val preview = Color(r, g, b)
    val scope = rememberCoroutineScope()
    val sheetState = rememberSheetState()
    BottomSheet(
        onDismissRequest = {
            state.showCustomPicker = false
            state.reopenPaletteSheet = true
        },
        title = "Custom color",
        options =
            SheetOptions(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                fillMaxHeight = false,
                sheetState = sheetState,
            ),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(ITEM_GAP_DP.dp)) {
            Box(
                modifier =
                    Modifier
                        .size(48.dp)
                        .background(preview, shape = androidx.compose.foundation.shape.CircleShape),
            )
            ColorChannelSlider(label = "Red", value = r) { r = it }
            ColorChannelSlider(label = "Green", value = g) { g = it }
            ColorChannelSlider(label = "Blue", value = b) { b = it }
            Row(horizontalArrangement = Arrangement.spacedBy(ITEM_GAP_DP.dp)) {
                TextButton(onClick = {
                    state.showCustomPicker = false
                    state.reopenPaletteSheet = true
                }) { Text("Cancel") }
                TextButton(onClick = {
                    state.customColor = preview
                    YukiSettings.themeSeedColor = preview.value.toLong()
                    scope.launch {
                        animateHide(sheetState) {
                            state.showCustomPicker = false
                            state.reopenPaletteSheet = true
                        }
                    }
                }) { Text("OK") }
            }
        }
    }
}

@Composable
private fun ColorChannelSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
) {
    Text(label)
    val sliderState = rememberSliderState(value = value, steps = 0, trackRange = 0f..1f)
    Slider(
        state = sliderState,
        onValueChange = {
            sliderState.value = it
            onValueChange(it)
        },
    )
}
