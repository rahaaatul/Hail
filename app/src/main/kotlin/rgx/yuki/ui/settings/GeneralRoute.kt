@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package rgx.yuki.ui.settings

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rgx.yuki.R
import rgx.yuki.YukiApp.Companion.app
import rgx.yuki.YukiData
import rgx.yuki.YukiSettings
import rgx.yuki.ui.components.BottomSheet
import rgx.yuki.ui.components.SheetOptions
import rgx.yuki.ui.components.YukiBarLarge
import rgx.yuki.ui.components.animateHide
import rgx.yuki.ui.components.isCompactWidth
import rgx.yuki.ui.icons.Adb
import rgx.yuki.ui.icons.ArrowBack
import rgx.yuki.ui.navigation.Navigator
import rgx.yuki.ui.theme.AppTheme
import rgx.yuki.ui.theme.rememberAppDarkTheme
import rgx.yuki.utils.DevicePolicy
import rgx.yuki.utils.SettingsData
import rgx.yuki.utils.Target
import rgx.yuki.utils.YukiSystem

@Composable
fun GeneralRoute(
    navigator: Navigator? = null,
    onBack: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val settingsState = YukiSettings.settingsData.collectAsStateWithLifecycle()
    val workingModeState =
        rememberSettingState(settingsState, SettingsData::workingMode) { YukiSettings.workingMode = it }

    val requestPermissionLauncher =
        rememberLauncherForActivityResult(RequestPermission()) {}

    var showDeviceOwnerDialog by remember { mutableStateOf(false) }

    val onWorkingModeChange: (MutableState<String>, String) -> Boolean = { state, mode ->
        handleWorkingModeChange(
            rememberState = state,
            mode = mode,
            ctx =
                WorkingModeContext(
                    context = context,
                    scope = scope,
                    requestPermissionLauncher = requestPermissionLauncher,
                    onShowDeviceOwnerDialog = { showDeviceOwnerDialog = true },
                ),
        )
    }

    AppTheme {
        GeneralScreen(
            navigator = navigator,
            onBack = onBack,
            workingModeState = workingModeState,
            onWorkingModeChange = onWorkingModeChange,
        )
        if (showDeviceOwnerDialog) {
            AlertDialog(
                onDismissRequest = { showDeviceOwnerDialog = false },
                title = { Text(text = stringResource(R.string.title_remove_owner)) },
                text = { Text(text = stringResource(R.string.msg_remove_owner)) },
                confirmButton = {
                    TextButton(onClick = {
                        DevicePolicy.setOrganizationName()
                        DevicePolicy.removeDeviceOwner()
                        showDeviceOwnerDialog = false
                    }) {
                        Text(text = stringResource(R.string.action_continue))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeviceOwnerDialog = false }) {
                        Text(text = stringResource(android.R.string.cancel))
                    }
                },
            )
        }
    }
}

@Composable
private fun GeneralScreen(
    navigator: Navigator?,
    onBack: (() -> Unit)? = null,
    workingModeState: MutableState<String>,
    onWorkingModeChange: (MutableState<String>, String) -> Boolean,
) {
    val context = LocalContext.current
    val darkTheme = rememberAppDarkTheme()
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
                title = { Text(text = stringResource(R.string.title_general)) },
                navigationIcon = {
                    if (isCompactWidth()) {
                        IconButton(onClick = { navigator?.let { it.goBack() } ?: onBack?.invoke() }) {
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
            val entries = context.resources.getStringArray(R.array.working_mode_entries)
            val currentIndex = YukiData.WORKING_MODE_VALUES.indexOf(workingModeState.value)
            val summaryText = entries.getOrElse(currentIndex) { workingModeState.value }
            val showDialog = remember { mutableStateOf(false) }
            GeneralList(
                darkTheme = darkTheme,
                summaryText = summaryText,
                onShowDialog = { showDialog.value = true },
            )
            if (showDialog.value) {
                GeneralWorkingModeDialog(
                    showDialog = showDialog,
                    entries = entries,
                    workingModeState = workingModeState,
                    onWorkingModeChange = onWorkingModeChange,
                )
            }
        }
    }
}

@Composable
private fun GeneralList(
    darkTheme: Boolean,
    summaryText: String,
    onShowDialog: () -> Unit,
) {
    androidx.compose.foundation.lazy.LazyColumn(modifier = Modifier.fillMaxSize()) {
        item(key = R.string.working_mode, contentType = "SettingsRow") {
            SettingsRow(
                row =
                    SettingsRowModel(
                        id = "working_mode",
                        title = R.string.working_mode,
                        icon = Adb,
                        iconColor = SettingsTileColor.GRAY,
                    ),
                darkTheme = darkTheme,
                shapeState = SettingsShapeState.ALL,
                onClick = onShowDialog,
                trailing = {
                    Text(
                        text = summaryText,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GeneralWorkingModeDialog(
    showDialog: MutableState<Boolean>,
    entries: Array<String>,
    workingModeState: MutableState<String>,
    onWorkingModeChange: (MutableState<String>, String) -> Boolean,
) {
    val scope = rememberCoroutineScope()
    val sheetState =
        rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded),
        )
    BottomSheet(
        onDismissRequest = { showDialog.value = false },
        title = stringResource(R.string.working_mode),
        options =
            SheetOptions(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                fillMaxHeight = false,
                sheetState = sheetState,
            ),
    ) {
        Column {
            YukiData.WORKING_MODE_VALUES.forEachIndexed { index, value ->
                TextButton(
                    onClick = {
                        if (onWorkingModeChange(workingModeState, value)) workingModeState.value = value
                        scope.launch { animateHide(sheetState) { showDialog.value = false } }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = entries.getOrElse(index) { value })
                }
            }
        }
    }
}
