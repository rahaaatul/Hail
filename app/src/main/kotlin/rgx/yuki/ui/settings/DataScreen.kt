package rgx.yuki.ui.settings

import android.content.Context
import android.content.Intent
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import rgx.yuki.R
import rgx.yuki.ui.RowTokens
import rgx.yuki.ui.backup.BackupDialog
import rgx.yuki.ui.backup.BackupRestoreViewModel
import rgx.yuki.ui.backup.BackupUiState
import rgx.yuki.ui.backup.RestoreDialog
import rgx.yuki.ui.backup.RestoreUiState
import rgx.yuki.ui.icons.BatterySaver
import rgx.yuki.ui.icons.DeleteSweep
import rgx.yuki.ui.icons.History
import rgx.yuki.ui.icons.Save
import rgx.yuki.ui.theme.rememberAppDarkTheme

@Composable
internal fun DataScreen(
    viewModel: BackupRestoreViewModel,
    dialogState: SettingsDialogState = SettingsDialogState(),
    darkTheme: Boolean = rememberAppDarkTheme(),
    onCreateBackupClick: () -> Unit,
    onChooseArchive: () -> Unit,
) {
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

    DataListContent(
        darkTheme = darkTheme,
        showBackupDialog = showBackupDialog,
        dialogState = dialogState,
        onChooseArchive = onChooseArchive,
        context = context,
    )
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
private fun DataListContent(
    darkTheme: Boolean,
    showBackupDialog: MutableState<Boolean>,
    dialogState: SettingsDialogState,
    onChooseArchive: () -> Unit,
    context: Context,
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    ) {
        itemRow(
            row =
                SettingsRowModel(id = "create_backup", title = R.string.action_create_backup, icon = Save, iconColor = SettingsTileColor.TEAL),
            darkTheme = darkTheme,
            shapeState = SettingsShapeState.START,
            onClick = { showBackupDialog.value = true },
            summary = stringResource(R.string.summary_backup),
        )
        itemRow(
            row =
                SettingsRowModel(id = "restore", title = R.string.action_restore, icon = History, iconColor = SettingsTileColor.TEAL),
            darkTheme = darkTheme,
            shapeState = SettingsShapeState.END,
            onClick = onChooseArchive,
            summary = stringResource(R.string.summary_restore),
        )
        Spacer(modifier = Modifier.height(RowTokens.BetweenGroupsGap))
        itemRow(
            row =
                SettingsRowModel(id = "rebuild_cache", title = R.string.action_rebuild_cache, icon = DeleteSweep, iconColor = SettingsTileColor.RED),
            darkTheme = darkTheme,
            shapeState = SettingsShapeState.START,
            onClick = { dialogState.showRebuildCacheDialog = true },
            summary = stringResource(R.string.summary_rebuild_cache),
        )
        itemRow(
            row =
                SettingsRowModel(id = "background_activity", title = R.string.allow_background_activity, icon = BatterySaver, iconColor = SettingsTileColor.ORANGE),
            darkTheme = darkTheme,
            shapeState = SettingsShapeState.END,
            onClick = { requestBackgroundActivity(context) },
            summary = stringResource(R.string.summary_background_activity),
        )
    }
}

@Composable
private fun itemRow(
    row: SettingsRowModel,
    darkTheme: Boolean,
    shapeState: Int,
    onClick: () -> Unit,
    summary: String,
) {
    SettingsRow(
        row = row,
        darkTheme = darkTheme,
        shapeState = shapeState,
        onClick = onClick,
    )
    Text(
        text = summary,
        modifier = Modifier.padding(start = 60.dp, top = 0.dp, bottom = 8.dp),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
