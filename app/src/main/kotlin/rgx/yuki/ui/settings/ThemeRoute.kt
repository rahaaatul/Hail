package rgx.yuki.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
private const val THEME_MODE_COUNT = 3
private const val SPEC_COUNT = 3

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

@Composable
fun ThemeRoute(navigator: rgx.yuki.ui.navigation.Navigator? = null) {
    val state = rememberThemeState()
    val schemeListState = rememberLazyListState()
    val paletteListState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        schemeListState.scrollToItem(state.selectedScheme)
        paletteListState.scrollToItem(state.paletteIndex.coerceAtLeast(0))
    }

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
            schemeListState = schemeListState,
            paletteListState = paletteListState,
            scope = scope,
            padding = padding,
        )
    }

    if (state.showCustomPicker) {
        CustomColorDialog(state = state)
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
}

@Composable
private fun ThemeBody(
    state: ThemeUiState,
    schemeListState: androidx.compose.foundation.lazy.LazyListState,
    paletteListState: androidx.compose.foundation.lazy.LazyListState,
    scope: kotlinx.coroutines.CoroutineScope,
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
        ThemeSections(
            state = state,
            schemeListState = schemeListState,
            paletteListState = paletteListState,
            scope = scope,
        )
    }
}

@Composable
private fun ThemeSections(
    state: ThemeUiState,
    schemeListState: androidx.compose.foundation.lazy.LazyListState,
    paletteListState: androidx.compose.foundation.lazy.LazyListState,
    scope: kotlinx.coroutines.CoroutineScope,
) {
    SchemeCarousel(
        selectedScheme = state.selectedScheme,
        listState = schemeListState,
        onSelect = { idx ->
            state.selectedScheme = idx
            YukiSettings.themeSchemeIndex = idx
            scope.launch { schemeListState.animateScrollToItem(idx) }
        },
    )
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
    ContrastRow(
        contrastIndex = state.contrastIndex,
        onSelect = { v ->
            state.contrastIndex = v
            YukiSettings.themeContrastLevel = v
        },
        showMenu = remember { mutableStateOf(false) },
    )
    if (themeSchemes[state.selectedScheme].showPalette) {
        PaletteRow(
            state = state,
            selectedStyle = themeSchemes[state.selectedScheme].style,
            isCmf = themeSchemes[state.selectedScheme].name == "CMF",
            listState = paletteListState,
        )
    }
}

@Composable
private fun SchemeCarousel(
    selectedScheme: Int,
    listState: androidx.compose.foundation.lazy.LazyListState,
    onSelect: (Int) -> Unit,
) {
    LazyRow(
        state = listState,
        horizontalArrangement = Arrangement.spacedBy(ITEM_GAP_DP.dp),
    ) {
        itemsIndexed(themeSchemes) { index, scheme ->
            GeometricArtCard(
                spec =
                    TileSpec(
                        seed = (index + 1).toLong(),
                        archetype = TileArchetype.entries[index % TileArchetype.entries.size],
                    ),
                title = scheme.name,
                selected = selectedScheme == index,
                onClick = { onSelect(index) },
                modifier = Modifier.size(SCHEME_CARD_WIDTH_DP.dp),
            )
        }
    }
}

@Composable
private fun ThemeModeRow(
    themeMode: Int,
    onSelect: (Int) -> Unit,
) {
    SingleChoiceSegmentedButtonRow {
        listOf("Light", "System", "Dark").forEachIndexed { i, label ->
            SegmentedButton(
                selected = themeMode == i,
                onClick = { onSelect(i) },
                shape = SegmentedButtonDefaults.itemShape(i, THEME_MODE_COUNT),
            ) {
                Text(label)
            }
        }
    }
}

@Composable
private fun SpecRow(
    isCmf: Boolean,
    specVersion: Int,
    onSelect: (Int) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Spec")
        Spacer(modifier = Modifier.weight(1f))
        if (isCmf) {
            Text("2026")
        } else {
            SingleChoiceSegmentedButtonRow {
                listOf("2021", "2025", "2026").forEachIndexed { i, label ->
                    SegmentedButton(
                        selected = specVersion == i,
                        onClick = { onSelect(i) },
                        shape = SegmentedButtonDefaults.itemShape(i, SPEC_COUNT),
                    ) {
                        Text(label)
                    }
                }
            }
        }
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
private fun ContrastRow(
    contrastIndex: Int,
    onSelect: (Int) -> Unit,
    showMenu: androidx.compose.runtime.MutableState<Boolean>,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Contrast: ${contrastLabels[contrastIndex]}")
        Spacer(modifier = Modifier.weight(1f))
        TextButton(onClick = { showMenu.value = true }) { Text("Menu") }
        DropdownMenu(
            expanded = showMenu.value,
            onDismissRequest = { showMenu.value = false },
        ) {
            contrastLabels.forEachIndexed { i, label ->
                DropdownMenuItem(
                    text = { Text(label) },
                    onClick = {
                        onSelect(i)
                        showMenu.value = false
                    },
                )
            }
        }
    }
}

@Composable
private fun PaletteRow(
    state: ThemeUiState,
    selectedStyle: PaletteStyle,
    isCmf: Boolean,
    listState: androidx.compose.foundation.lazy.LazyListState,
) {
    LazyRow(
        state = listState,
        horizontalArrangement = Arrangement.spacedBy(ITEM_GAP_DP.dp),
    ) {
        itemsIndexed(presetColors) { index, seed ->
            PresetSwatch(
                index = index,
                seed = seed,
                styleForSeed = { s -> if (isCmf) PaletteStyle.Cmf(s) else selectedStyle },
                state = state,
                listState = listState,
            )
        }
        item { CustomSwatch(state = state, selectedStyle = selectedStyle, isCmf = isCmf) }
    }
}

@Composable
private fun PresetSwatch(
    index: Int,
    seed: Color,
    styleForSeed: (Color) -> PaletteStyle,
    state: ThemeUiState,
    listState: androidx.compose.foundation.lazy.LazyListState,
) {
    val scope = rememberCoroutineScope()
    val scheme =
        rememberDynamicColorScheme(
            seedColor = seed,
            isDark = false,
            style = styleForSeed(seed),
        )
    androidx.compose.foundation.layout.Box(
        modifier =
            Modifier
                .size(SWATCH_DP.dp)
                .clickable {
                    state.paletteIndex = index
                    YukiSettings.themePaletteIndex = index
                    YukiSettings.themeSeedColor = presetColors[index].value.toLong()
                    scope.launch { listState.animateScrollToItem(index) }
                },
    ) {
        SchemeColorCircle(
            primary = scheme.primary,
            secondary = scheme.secondary,
            tertiary = scheme.tertiary,
            selected = state.paletteIndex == index,
            modifier = Modifier.size(SWATCH_DP.dp),
        )
    }
}

@Composable
private fun CustomSwatch(
    state: ThemeUiState,
    selectedStyle: PaletteStyle,
    isCmf: Boolean,
) {
    val seed =
        if (state.customColor == Color.Unspecified) Color.Gray else state.customColor
    val style = if (isCmf) PaletteStyle.Cmf(seed) else selectedStyle
    val scheme =
        rememberDynamicColorScheme(
            seedColor = seed,
            isDark = false,
            style = style,
        )
    androidx.compose.foundation.layout.Box(
        modifier =
            Modifier
                .size(SWATCH_DP.dp)
                .clickable {
                    state.paletteIndex = presetColors.size
                    YukiSettings.themePaletteIndex = presetColors.size
                    state.showCustomPicker = true
                },
    ) {
        SchemeColorCircle(
            primary = scheme.primary,
            secondary = scheme.secondary,
            tertiary = scheme.tertiary,
            selected = state.paletteIndex == presetColors.size,
            modifier = Modifier.size(SWATCH_DP.dp),
        )
    }
}

@Composable
private fun CustomColorDialog(state: ThemeUiState) {
    val initial = state.customColor.takeIf { it != Color.Unspecified } ?: Color.Gray
    var r by remember { mutableStateOf(initial.red) }
    var g by remember { mutableStateOf(initial.green) }
    var b by remember { mutableStateOf(initial.blue) }
    val preview = Color(r, g, b)
    AlertDialog(
        onDismissRequest = { state.showCustomPicker = false },
        title = { Text("Custom color") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier =
                        Modifier
                            .size(48.dp)
                            .background(preview, shape = androidx.compose.foundation.shape.CircleShape),
                )
                Text("Red")
                Slider(value = r, onValueChange = { r = it }, valueRange = 0f..1f)
                Text("Green")
                Slider(value = g, onValueChange = { g = it }, valueRange = 0f..1f)
                Text("Blue")
                Slider(value = b, onValueChange = { b = it }, valueRange = 0f..1f)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                state.customColor = preview
                YukiSettings.themeSeedColor = preview.value.toLong()
                state.showCustomPicker = false
            }) { Text("OK") }
        },
        dismissButton = {
            TextButton(onClick = { state.showCustomPicker = false }) { Text("Cancel") }
        },
    )
}
