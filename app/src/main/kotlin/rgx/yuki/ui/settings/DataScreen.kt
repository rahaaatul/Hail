@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package rgx.yuki.ui.settings

import android.content.Context
import android.content.Intent
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import rgx.yuki.R
import rgx.yuki.ui.RowTokens
import rgx.yuki.ui.backup.BackupDialog
import rgx.yuki.ui.backup.BackupRestoreViewModel
import rgx.yuki.ui.backup.BackupUiState
import rgx.yuki.ui.backup.RestoreDialog
import rgx.yuki.ui.backup.RestoreUiState
import rgx.yuki.ui.components.YukiBarLarge
import rgx.yuki.ui.icons.ArrowBack
import rgx.yuki.ui.icons.BatterySaver
import rgx.yuki.ui.icons.DeleteSweep
import rgx.yuki.ui.icons.History
import rgx.yuki.ui.icons.Save
import rgx.yuki.ui.navigation.Navigator
import rgx.yuki.ui.theme.rememberAppDarkTheme

@Composable
internal fun DataScreen(
    viewModel: BackupRestoreViewModel,
    dialogState: SettingsDialogState = SettingsDialogState(),
    navigator: Navigator? = null,
    onCreateBackupClick: () -> Unit,
    onChooseArchive: () -> Unit,
) {
    val darkTheme = rememberAppDarkTheme()
    val showBackupDialog = remember { mutableStateOf(false) }
    val backupState by viewModel.backupState.collectAsStateWithLifecycle()
    val restoreState by viewModel.restoreState.collectAsStateWithLifecycle()

    val context = LocalContext.current

    observeBackupToast(backupState)

    LaunchedEffect(backupState) {
        if (!backupState.isWorking && backupState.message != null) {
            showBackupDialog.value = false
        }
    }

    observeRestoreToast(restoreState)

    DataScaffold(
        navigator = navigator,
    ) { padding ->
        DataListContent(
            darkTheme = darkTheme,
            showBackupDialog = showBackupDialog,
            dialogState = dialogState,
            onChooseArchive = onChooseArchive,
            modifier = Modifier.fillMaxSize().padding(padding),
        )
    }
    if (showBackupDialog.value) {
        BackupDialog(
            onDismissRequest = { showBackupDialog.value = false },
            viewModel = viewModel,
            onCreateBackupClick = onCreateBackupClick,
        )
    }
    if (restoreState.fileName != null) {
        RestoreDialog(
            onDismissRequest = viewModel::clearStagedArchive,
            viewModel = viewModel,
            onRestoreConfirmed = viewModel::onRestoreConfirmed,
        )
    }
}

@Composable
private fun DataScaffold(
    navigator: Navigator?,
    content: @Composable (androidx.compose.foundation.layout.PaddingValues) -> Unit,
) {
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
                title = { Text(text = stringResource(R.string.title_data)) },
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
        content(padding)
    }
}

@Composable
private fun DataListContent(
    darkTheme: Boolean,
    showBackupDialog: MutableState<Boolean>,
    dialogState: SettingsDialogState,
    onChooseArchive: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    LazyColumn(modifier = modifier) {
        backupItems(
            darkTheme = darkTheme,
            onShowBackup = { showBackupDialog.value = true },
            onChooseArchive = onChooseArchive,
        )
        item(key = "gap", contentType = "Spacer") {
            Spacer(modifier = Modifier.height(RowTokens.BetweenGroupsGap))
        }
        maintenanceItems(
            darkTheme = darkTheme,
            onRebuildCache = { dialogState.showRebuildCacheDialog = true },
            onRequestBackground = { requestBackgroundActivity(context) },
        )
    }
}

private fun LazyListScope.backupItems(
    darkTheme: Boolean,
    onShowBackup: () -> Unit,
    onChooseArchive: () -> Unit,
) {
    item(key = "create_backup", contentType = "SettingsRow") {
        DataRow(
            row =
                SettingsRowModel(
                    id = "create_backup",
                    title = R.string.action_create_backup,
                    icon = Save,
                    iconColor = SettingsTileColor.TEAL,
                    subtitle = R.string.summary_backup,
                ),
            darkTheme = darkTheme,
            shapeState = SettingsShapeState.START,
            onClick = onShowBackup,
        )
    }
    item(key = "restore", contentType = "SettingsRow") {
        DataRow(
            row =
                SettingsRowModel(
                    id = "restore",
                    title = R.string.action_restore,
                    icon = History,
                    iconColor = SettingsTileColor.TEAL,
                    subtitle = R.string.summary_restore,
                ),
            darkTheme = darkTheme,
            shapeState = SettingsShapeState.END,
            onClick = onChooseArchive,
        )
    }
}

private fun LazyListScope.maintenanceItems(
    darkTheme: Boolean,
    onRebuildCache: () -> Unit,
    onRequestBackground: () -> Unit,
) {
    item(key = "rebuild_cache", contentType = "SettingsRow") {
        DataRow(
            row =
                SettingsRowModel(
                    id = "rebuild_cache",
                    title = R.string.action_rebuild_cache,
                    icon = DeleteSweep,
                    iconColor = SettingsTileColor.RED,
                    subtitle = R.string.summary_rebuild_cache,
                ),
            darkTheme = darkTheme,
            shapeState = SettingsShapeState.START,
            onClick = onRebuildCache,
        )
    }
    item(key = "background_activity", contentType = "SettingsRow") {
        DataRow(
            row =
                SettingsRowModel(
                    id = "background_activity",
                    title = R.string.allow_background_activity,
                    icon = BatterySaver,
                    iconColor = SettingsTileColor.ORANGE,
                    subtitle = R.string.summary_background_activity,
                ),
            darkTheme = darkTheme,
            shapeState = SettingsShapeState.END,
            onClick = onRequestBackground,
        )
    }
}

@Composable
private fun DataRow(
    row: SettingsRowModel,
    darkTheme: Boolean,
    shapeState: Int,
    onClick: () -> Unit,
) {
    SettingsRow(
        row = row,
        darkTheme = darkTheme,
        shapeState = shapeState,
        onClick = onClick,
    )
}

@Composable
private fun observeBackupToast(state: BackupUiState) {
    val context = LocalContext.current
    LaunchedEffect(state) {
        if (!state.isWorking) {
            state.error?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
            state.message?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
        }
    }
}

@Composable
private fun observeRestoreToast(state: RestoreUiState) {
    val context = LocalContext.current
    LaunchedEffect(state) {
        if (!state.isWorking) {
            state.error?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
            state.message?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
        }
    }
}

private fun requestBackgroundActivity(context: Context) {
    val powerManager = context.getSystemService(PowerManager::class.java)
    if (powerManager.isIgnoringBatteryOptimizations(context.packageName)) return
    context.startActivity(
        Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = android.net.Uri.parse("package:${context.packageName}")
        },
    )
}
