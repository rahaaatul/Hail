package rgx.yuki.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.materialkolor.PaletteStyle
import com.materialkolor.material3.rememberDynamicColorScheme
import kotlinx.coroutines.launch
import rgx.yuki.R
import rgx.yuki.YukiApp.Companion.app
import rgx.yuki.YukiData
import rgx.yuki.YukiSettings
import rgx.yuki.ui.RowTokens
import rgx.yuki.ui.components.BottomSheet
import rgx.yuki.ui.components.SheetOptions
import rgx.yuki.ui.components.animateHide
import rgx.yuki.ui.components.geometric.TileArchetype
import rgx.yuki.ui.components.geometric.TileSpec
import rgx.yuki.ui.theme.AppTheme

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

private const val H_PAD_DP = 16
private const val GAP_DP = 16
private const val ITEM_GAP_DP = 8
private const val SCHEME_CARD_WIDTH_DP = 120
private const val SWATCH_DP = 48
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

private val presetColors: List<Color> =
    listOf(
        Color(C1),
        Color(C2),
        Color(C3),
        Color(C4),
        Color(C5),
        Color(C6),
        Color(C7),
        Color(C8),
        Color(C9),
        Color(C10),
        Color(C11),
        Color(C12),
    )

private val contrastLabels = listOf("Reduced", "Standard", "Medium", "High")

private const val PALETTE_CONTRAST_REDUCED = -1.0
private const val PALETTE_CONTRAST_STANDARD = 0.0
private const val PALETTE_CONTRAST_MEDIUM = 0.5
private const val PALETTE_CONTRAST_HIGH = 1.0

private const val CONTRAST_IDX_REDUCED = 0
private const val CONTRAST_IDX_MEDIUM = 2
private const val CONTRAST_IDX_HIGH = 3

@Composable
fun ThemeRoute(navigator: rgx.yuki.ui.navigation.Navigator? = null) {
    val state = rememberThemeState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.theme)) },
                navigationIcon = {
                    if (navigator != null) {
                        androidx.compose.material3.IconButton(onClick = { navigator.goBack() }) {
                            androidx.compose.material3.Icon(
                                imageVector = rgx.yuki.ui.icons.ArrowBack,
                                contentDescription = stringResource(R.string.action_back),
                            )
                        }
                    }
                },
            )
        },
    ) { padding ->
        ThemeBody(
            state = state,
            padding = padding,
        )
    }

    if (state.showCustomPicker) {
        CustomColorSheet(state = state)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SchemeRow(state: ThemeUiState) {
    val labels = themeSchemes.map { it.name }
    val safeIndex = state.selectedScheme.coerceIn(0, labels.lastIndex)
    val seed =
        if (YukiSettings.themeSeedColor == 0L) Color(C1) else Color(YukiSettings.themeSeedColor.toULong())
    val style =
        if (safeIndex == themeSchemes.lastIndex) PaletteStyle.Cmf(seed) else themeSchemes[safeIndex].style
    val scheme = rememberDynamicColorScheme(seedColor = seed, isDark = false, style = style)
    val sheetState =
        rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded),
        )
    val showSheet = remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.clickable { showSheet.value = true },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SchemeColorCircle(
            primary = scheme.primary,
            secondary = scheme.secondary,
            tertiary = scheme.tertiary,
            selected = false,
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("Scheme")
        Spacer(modifier = Modifier.weight(1f))
        Text(labels[safeIndex])
    }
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
    val specVersion =
        if (state.selectedScheme == themeSchemes.lastIndex) {
            com.materialkolor.dynamiccolor.ColorSpec.SpecVersion.SPEC_2026
        } else {
            when (state.specVersion) {
                0 -> com.materialkolor.dynamiccolor.ColorSpec.SpecVersion.SPEC_2021
                1 -> com.materialkolor.dynamiccolor.ColorSpec.SpecVersion.SPEC_2025
                else -> com.materialkolor.dynamiccolor.ColorSpec.SpecVersion.SPEC_2026
            }
        }
    val contrastLevel =
        when (state.contrastIndex.coerceIn(CONTRAST_IDX_REDUCED, CONTRAST_IDX_HIGH)) {
            CONTRAST_IDX_REDUCED -> PALETTE_CONTRAST_REDUCED
            CONTRAST_IDX_MEDIUM -> PALETTE_CONTRAST_MEDIUM
            CONTRAST_IDX_HIGH -> PALETTE_CONTRAST_HIGH
            else -> PALETTE_CONTRAST_STANDARD
        }
    return rememberDynamicColorScheme(
        seedColor = seed,
        isDark = false,
        style = schemeStyle,
        contrastLevel = contrastLevel,
        specVersion = specVersion,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaletteRow(state: ThemeUiState) {
    val safeIndex = state.paletteIndex.coerceIn(0, presetColors.lastIndex)
    val seed =
        if (state.paletteIndex == presetColors.size) {
            if (state.customColor == Color.Unspecified) Color.Gray else state.customColor
        } else {
            presetColors[safeIndex]
        }
    val scheme = rememberPaletteScheme(state = state, seed = seed)
    val scope = rememberCoroutineScope()
    val sheetState =
        rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded),
        )
    val showSheet = remember { mutableStateOf(false) }
    LaunchedEffect(state.reopenPaletteSheet) {
        if (state.reopenPaletteSheet) {
            showSheet.value = true
            state.reopenPaletteSheet = false
        }
    }
    Row(
        modifier = Modifier.clickable { showSheet.value = true },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SchemeColorCircle(
            primary = scheme.primary,
            secondary = scheme.secondary,
            tertiary = scheme.tertiary,
            selected = false,
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("Palette")
        Spacer(modifier = Modifier.weight(1f))
        Text("Color ${safeIndex + 1}")
    }
    if (showSheet.value) {
        PaletteListSheet(
            state = state,
            sheetState = sheetState,
            showSheet = showSheet,
            scope = scope,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SchemeListSheet(
    state: ThemeUiState,
    sheetState: androidx.compose.material3.SheetState,
    showSheet: androidx.compose.runtime.MutableState<Boolean>,
) {
    BottomSheet(
        onDismissRequest = { showSheet.value = false },
        title = "All schemes",
        options =
            SheetOptions(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                fillMaxHeight = false,
                sheetState = sheetState,
            ),
    ) {
        androidx.compose.foundation.lazy.LazyColumn(
            verticalArrangement = Arrangement.spacedBy(ITEM_GAP_DP.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            itemsIndexed(themeSchemes) { index, scheme ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                state.selectedScheme = index
                                YukiSettings.themeSchemeIndex = index
                            }.padding(ITEM_GAP_DP.dp),
                ) {
                    GeometricArtCard(
                        spec =
                            TileSpec(
                                seed = (index + 1).toLong(),
                                archetype = TileArchetype.entries[index % TileArchetype.entries.size],
                            ),
                        title = scheme.name,
                        selected = state.selectedScheme == index,
                        onClick = {
                            state.selectedScheme = index
                            YukiSettings.themeSchemeIndex = index
                        },
                        modifier = Modifier.size(SCHEME_CARD_WIDTH_DP.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaletteListSheet(
    state: ThemeUiState,
    sheetState: androidx.compose.material3.SheetState,
    showSheet: androidx.compose.runtime.MutableState<Boolean>,
    scope: kotlinx.coroutines.CoroutineScope,
) {
    BottomSheet(
        onDismissRequest = { showSheet.value = false },
        title = "All colors",
        options =
            SheetOptions(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                fillMaxHeight = false,
                sheetState = sheetState,
            ),
    ) {
        val hide: () -> Unit = { scope.launch { animateHide(sheetState) { showSheet.value = false } } }
        PaletteListSheetContent(
            state = state,
            onSelectPreset = { index ->
                state.paletteIndex = index
                YukiSettings.themePaletteIndex = index
                YukiSettings.themeSeedColor = presetColors[index].value.toLong()
            },
            onSelectCustom = {
                state.paletteIndex = presetColors.size
                YukiSettings.themePaletteIndex = presetColors.size
                state.showCustomPicker = true
                hide()
            },
        )
    }
}

@Composable
private fun PaletteListSheetContent(
    state: ThemeUiState,
    onSelectPreset: (Int) -> Unit,
    onSelectCustom: () -> Unit,
) {
    androidx.compose.foundation.lazy.LazyColumn(
        verticalArrangement = Arrangement.spacedBy(ITEM_GAP_DP.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        item {
            PaletteCustomItem(
                customColor = state.customColor,
                state = state,
                selected = state.paletteIndex == presetColors.size,
                onSelect = onSelectCustom,
                label = "Create your own",
            )
        }
        item {
            Spacer(modifier = Modifier.height(ITEM_GAP_DP.dp))
        }
        itemsIndexed(presetColors) { index, seed ->
            PalettePresetItem(
                index = index,
                seed = seed,
                state = state,
                selected = state.paletteIndex == index,
                onSelect = { onSelectPreset(index) },
            )
        }
    }
}

@Composable
private fun PalettePresetItem(
    index: Int,
    seed: Color,
    state: ThemeUiState,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    val schemeStyle =
        if (state.selectedScheme == themeSchemes.lastIndex) PaletteStyle.Cmf(seed) else themeSchemes[state.selectedScheme].style
    val specVersion =
        if (state.selectedScheme == themeSchemes.lastIndex) {
            com.materialkolor.dynamiccolor.ColorSpec.SpecVersion.SPEC_2026
        } else {
            when (state.specVersion) {
                0 -> com.materialkolor.dynamiccolor.ColorSpec.SpecVersion.SPEC_2021
                1 -> com.materialkolor.dynamiccolor.ColorSpec.SpecVersion.SPEC_2025
                else -> com.materialkolor.dynamiccolor.ColorSpec.SpecVersion.SPEC_2026
            }
        }
    val contrastLevel =
        when (state.contrastIndex.coerceIn(CONTRAST_IDX_REDUCED, CONTRAST_IDX_HIGH)) {
            CONTRAST_IDX_REDUCED -> PALETTE_CONTRAST_REDUCED
            CONTRAST_IDX_MEDIUM -> PALETTE_CONTRAST_MEDIUM
            CONTRAST_IDX_HIGH -> PALETTE_CONTRAST_HIGH
            else -> PALETTE_CONTRAST_STANDARD
        }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable { onSelect() }
                .padding(ITEM_GAP_DP.dp),
    ) {
        val scheme =
            rememberDynamicColorScheme(
                seedColor = seed,
                isDark = false,
                style = schemeStyle,
                contrastLevel = contrastLevel,
                specVersion = specVersion,
            )
        SchemeColorCircle(
            primary = scheme.primary,
            secondary = scheme.secondary,
            tertiary = scheme.tertiary,
            selected = selected,
            modifier = Modifier.size(SWATCH_DP.dp),
        )
        Spacer(modifier = Modifier.width(ITEM_GAP_DP.dp))
        Text("Color ${index + 1}")
    }
}

@Composable
private fun PaletteCustomItem(
    customColor: Color,
    state: ThemeUiState,
    selected: Boolean,
    onSelect: () -> Unit,
    label: String = "Custom",
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable { onSelect() }
                .padding(ITEM_GAP_DP.dp),
    ) {
        val seed = if (customColor == Color.Unspecified) Color.Gray else customColor
        val schemeStyle =
            if (state.selectedScheme == themeSchemes.lastIndex) PaletteStyle.Cmf(seed) else themeSchemes[state.selectedScheme].style
        val specVersion =
            if (state.selectedScheme == themeSchemes.lastIndex) {
                com.materialkolor.dynamiccolor.ColorSpec.SpecVersion.SPEC_2026
            } else {
                when (state.specVersion) {
                    0 -> com.materialkolor.dynamiccolor.ColorSpec.SpecVersion.SPEC_2021
                    1 -> com.materialkolor.dynamiccolor.ColorSpec.SpecVersion.SPEC_2025
                    else -> com.materialkolor.dynamiccolor.ColorSpec.SpecVersion.SPEC_2026
                }
            }
        val contrastLevel =
            when (state.contrastIndex.coerceIn(CONTRAST_IDX_REDUCED, CONTRAST_IDX_HIGH)) {
                CONTRAST_IDX_REDUCED -> PALETTE_CONTRAST_REDUCED
                CONTRAST_IDX_MEDIUM -> PALETTE_CONTRAST_MEDIUM
                CONTRAST_IDX_HIGH -> PALETTE_CONTRAST_HIGH
                else -> PALETTE_CONTRAST_STANDARD
            }
        val scheme =
            rememberDynamicColorScheme(
                seedColor = seed,
                isDark = false,
                style = schemeStyle,
                contrastLevel = contrastLevel,
                specVersion = specVersion,
            )
        SchemeColorCircle(
            primary = scheme.primary,
            secondary = scheme.secondary,
            tertiary = scheme.tertiary,
            selected = selected,
            modifier = Modifier.size(SWATCH_DP.dp),
        )
        Spacer(modifier = Modifier.width(ITEM_GAP_DP.dp))
        Text(label)
    }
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
private fun ThemeBody(
    state: ThemeUiState,
    padding: androidx.compose.foundation.layout.PaddingValues,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = H_PAD_DP.dp),
        verticalArrangement = Arrangement.spacedBy(GAP_DP.dp),
    ) {
        ThemeSections(state = state)
    }
}

@Composable
private fun ThemeSections(state: ThemeUiState) {
    ThemeModeRow(
        themeMode = state.themeMode,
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
    Spacer(modifier = Modifier.height(GAP_DP.dp))
    SchemeRow(state = state)
    SpecRow(
        isCmf = state.selectedScheme == themeSchemes.lastIndex,
        specVersion = state.specVersion,
        onSelect = { v ->
            state.specVersion = v
            YukiSettings.themeSpecVersion = v
        },
    )
    DynamicRow(
        dynamic = state.dynamic,
        onToggle = { v ->
            state.dynamic = v
            YukiSettings.themeDynamic = v
        },
    )
    PaletteRow(state = state)
    ContrastRow(
        contrastIndex = state.contrastIndex,
        onSelect = { v ->
            state.contrastIndex = v
            YukiSettings.themeContrastLevel = v
        },
    )
}

@Composable
private fun ThemeModeRow(
    themeMode: Int,
    onSelect: (Int) -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        listOf("Light", "System", "Dark").forEachIndexed { i, label ->
            ToggleButton(
                checked = themeMode == i,
                onCheckedChange = { if (it) onSelect(i) },
                shapes =
                    when (i) {
                        0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                        2 -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                        else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                    },
                modifier = Modifier.weight(1f),
            ) {
                Text(label)
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun SpecSheet(
    specVersion: Int,
    sheetState: androidx.compose.material3.SheetState,
    showSheet: androidx.compose.runtime.MutableState<Boolean>,
    onSelect: (Int) -> Unit,
) {
    val labels = listOf("2021", "2025", "2026")
    val safeIndex = specVersion.coerceIn(0, labels.lastIndex)
    BottomSheet(
        onDismissRequest = { showSheet.value = false },
        title = stringResource(R.string.spec),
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
            labels.forEachIndexed { i, label ->
                SegmentedListItem(
                    selected = i == safeIndex,
                    onClick = {
                        onSelect(i)
                    },
                    shapes = segmentedStaticShapes(index = i, count = labels.size),
                    colors =
                        ListItemDefaults.segmentedColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            selectedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                            selectedContentColor = MaterialTheme.colorScheme.onSurface,
                            selectedTrailingContentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    contentPadding = ListItemDefaults.ContentPadding,
                    trailingContent = { RadioButton(selected = i == safeIndex, onClick = null) },
                    content = { Text(label) },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SpecRow(
    isCmf: Boolean,
    specVersion: Int,
    onSelect: (Int) -> Unit,
) {
    if (isCmf) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.spec))
            Spacer(modifier = Modifier.weight(1f))
            Text("2026")
        }
        return
    }
    val labels = listOf("2021", "2025", "2026")
    val safeIndex = specVersion.coerceIn(0, labels.lastIndex)
    val sheetState =
        rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded),
        )
    val showSheet = remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.clickable { showSheet.value = true },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.spec))
        Spacer(modifier = Modifier.weight(1f))
        Text(labels[safeIndex])
    }
    if (showSheet.value) {
        SpecSheet(
            specVersion = specVersion,
            sheetState = sheetState,
            showSheet = showSheet,
            onSelect = onSelect,
        )
    }
}

@Composable
private fun DynamicRow(
    dynamic: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Dynamic")
        Spacer(modifier = Modifier.weight(1f))
        Switch(checked = dynamic, onCheckedChange = onToggle)
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun ContrastSheet(
    contrastIndex: Int,
    sheetState: androidx.compose.material3.SheetState,
    showSheet: androidx.compose.runtime.MutableState<Boolean>,
    onSelect: (Int) -> Unit,
) {
    val labels = contrastLabels
    val safeIndex = contrastIndex.coerceIn(0, labels.lastIndex)
    BottomSheet(
        onDismissRequest = { showSheet.value = false },
        title = stringResource(R.string.contrast),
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
            labels.forEachIndexed { i, label ->
                SegmentedListItem(
                    selected = i == safeIndex,
                    onClick = {
                        onSelect(i)
                    },
                    shapes = segmentedStaticShapes(index = i, count = labels.size),
                    colors =
                        ListItemDefaults.segmentedColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            selectedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                            selectedContentColor = MaterialTheme.colorScheme.onSurface,
                            selectedTrailingContentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    contentPadding = ListItemDefaults.ContentPadding,
                    trailingContent = { RadioButton(selected = i == safeIndex, onClick = null) },
                    content = { Text(label) },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ContrastRow(
    contrastIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val labels = contrastLabels
    val safeIndex = contrastIndex.coerceIn(0, labels.lastIndex)
    val sheetState =
        rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded),
        )
    val showSheet = remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.clickable { showSheet.value = true },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.contrast))
        Spacer(modifier = Modifier.weight(1f))
        Text(labels[safeIndex])
    }
    if (showSheet.value) {
        ContrastSheet(
            contrastIndex = contrastIndex,
            sheetState = sheetState,
            showSheet = showSheet,
            onSelect = onSelect,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomColorSheet(state: ThemeUiState) {
    val initial = state.customColor.takeIf { it != Color.Unspecified } ?: Color.Gray
    var r by remember { mutableStateOf(initial.red) }
    var g by remember { mutableStateOf(initial.green) }
    var b by remember { mutableStateOf(initial.blue) }
    val preview = Color(r, g, b)
    val scope = rememberCoroutineScope()
    val sheetState =
        rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded),
        )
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
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier =
                    Modifier
                        .size(48.dp)
                        .background(preview, shape = androidx.compose.foundation.shape.CircleShape),
            )
            ColorChannelSlider(label = "Red", value = r) { r = it }
            ColorChannelSlider(label = "Green", value = g) { g = it }
            ColorChannelSlider(label = "Blue", value = b) { b = it }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
