package rgx.yuki.ui.settings

import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import rgx.yuki.R
import rgx.yuki.ui.backup.BackupRestoreViewModel
import rgx.yuki.ui.theme.AppTheme

@Composable
fun DataRoute() {
    val context = LocalContext.current
    val viewModel: BackupRestoreViewModel = viewModel()
    val createBackupLauncher =
        rememberLauncherForActivityResult(CreateDocument("application/zip")) { uri ->
            uri?.let { destinationUri ->
                context.contentResolver.takePersistableUriPermission(
                    destinationUri,
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
                )
                viewModel.performBackup(destinationUri)
            }
        }
    val chooseArchiveLauncher =
        rememberLauncherForActivityResult(OpenDocument()) { uri ->
            uri?.let { archiveUri ->
                context.contentResolver.takePersistableUriPermission(
                    archiveUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
                viewModel.onArchivePicked(archiveUri)
            }
        }
    AppTheme {
        DataScreen(
            viewModel = viewModel,
            onCreateBackupClick = { createBackupLauncher.launch(backupFileName(context)) },
            onChooseArchive = { chooseArchiveLauncher.launch(arrayOf("application/zip")) },
        )
    }
}

private fun backupFileName(context: Context): String {
    val appName = context.getString(R.string.app_name).lowercase()
    val versionName =
        context.packageManager
            .getPackageInfo(context.packageName, 0)
            .versionName
            ?.substringBefore("-g")
            ?: "unknown"
    return "$appName-$versionName-${System.currentTimeMillis()}.yuki"
}
