package rgx.yuki.ui.settings

import android.content.Context
import android.content.Intent
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import rgx.yuki.R
import rgx.yuki.ui.backup.BackupDialog
import rgx.yuki.ui.backup.BackupRestoreViewModel
import rgx.yuki.ui.backup.BackupUiState
import rgx.yuki.ui.backup.RestoreDialog
import rgx.yuki.ui.backup.RestoreUiState
import rgx.yuki.ui.icons.BatterySaver
import rgx.yuki.ui.icons.DeleteSweep
import rgx.yuki.ui.icons.History
import rgx.yuki.ui.icons.Save
import rgx.yuki.ui.theme.AppTheme

@Composable
internal fun DataScreen(
    viewModel: BackupRestoreViewModel,
    dialogState: SettingsDialogState = SettingsDialogState(),
    onCreateBackupClick: () -> Unit,
    onChooseArchive: () -> Unit,
) {
    var showBackupDialog by remember { mutableStateOf(false) }
    val backupState by viewModel.backupState.collectAsStateWithLifecycle()
    val restoreState by viewModel.restoreState.collectAsStateWithLifecycle()

    val context = LocalContext.current

    observeBackupToast(backupState)

    LaunchedEffect(backupState) {
        if (!backupState.isWorking && backupState.message != null) {
            showBackupDialog = false
        }
    }

    observeRestoreToast(restoreState)

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    ) {
        ListItem(
            modifier = Modifier.fillMaxWidth().clickable(onClick = { showBackupDialog = true }),
            leadingContent = { Icon(imageVector = Save, contentDescription = null) },
            content = { Text(text = stringResource(R.string.action_create_backup)) },
            supportingContent = { Text(text = stringResource(R.string.summary_backup), style = MaterialTheme.typography.bodySmall) },
        )
        ListItem(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onChooseArchive),
            leadingContent = { Icon(imageVector = History, contentDescription = null) },
            content = { Text(text = stringResource(R.string.action_restore)) },
            supportingContent = { Text(text = stringResource(R.string.summary_restore), style = MaterialTheme.typography.bodySmall) },
        )
        HorizontalDivider()
        ListItem(
            modifier = Modifier.fillMaxWidth().clickable(onClick = { dialogState.showRebuildCacheDialog = true }),
            leadingContent = { Icon(imageVector = DeleteSweep, contentDescription = null) },
            content = { Text(text = stringResource(R.string.action_rebuild_cache)) },
            supportingContent = { Text(text = stringResource(R.string.summary_rebuild_cache), style = MaterialTheme.typography.bodySmall) },
        )
        ListItem(
            modifier = Modifier.fillMaxWidth().clickable(onClick = { requestBackgroundActivity(context) }),
            leadingContent = { Icon(imageVector = BatterySaver, contentDescription = null) },
            content = { Text(text = stringResource(R.string.allow_background_activity)) },
            supportingContent = { Text(text = stringResource(R.string.summary_background_activity), style = MaterialTheme.typography.bodySmall) },
        )
    }
    if (showBackupDialog) {
        BackupDialog(
            onDismissRequest = { showBackupDialog = false },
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
