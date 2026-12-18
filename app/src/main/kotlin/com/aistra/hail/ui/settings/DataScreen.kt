package com.aistra.hail.ui.settings

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.aistra.hail.R
import com.aistra.hail.ui.backup.BackupDialog
import com.aistra.hail.ui.backup.BackupRestoreViewModel
import com.aistra.hail.ui.backup.BackupUiState
import com.aistra.hail.ui.backup.RestoreDialog
import com.aistra.hail.ui.backup.RestoreUiState
import com.aistra.hail.ui.icons.History
import com.aistra.hail.ui.icons.Save
import com.aistra.hail.ui.theme.AppTheme

@Composable
fun DataScreen(
    viewModel: BackupRestoreViewModel,
    onCreateBackupClick: () -> Unit,
    onChooseArchive: () -> Unit,
) {
    var showBackupDialog by remember { mutableStateOf(false) }
    val backupState by viewModel.backupState.collectAsState()
    val restoreState by viewModel.restoreState.collectAsState()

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
