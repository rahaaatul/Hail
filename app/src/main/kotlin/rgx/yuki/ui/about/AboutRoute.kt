package rgx.yuki.ui.about

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import rgx.yuki.R
import rgx.yuki.YukiApp.Companion.app
import rgx.yuki.YukiData
import rgx.yuki.ui.navigation.Navigator
import rgx.yuki.ui.theme.AppTheme
import rgx.yuki.utils.Packages
import rgx.yuki.utils.UI

@Composable
fun AboutRoute(navigator: Navigator? = null) {
    val context = LocalContext.current
    var showDonateDialog by remember { mutableStateOf(false) }
    var showWechatDialog by remember { mutableStateOf(false) }
    val installTime = Packages.getUnhiddenPackageInfoOrNull(app.packageName)!!.firstInstallTime
    val donateActions: List<() -> Unit> =
        listOf(
            { if (UI.openLink(YukiData.URL_ALIPAY_API).not()) UI.openLink(YukiData.URL_ALIPAY) },
            { showWechatDialog = true },
            { UI.openLink(YukiData.URL_KOFI) },
            { UI.openLink(YukiData.URL_LIBERAPAY) },
            { UI.openLink(YukiData.URL_PAYPAL) },
        )
    AppTheme {
        AboutScreen(
            installTime = installTime,
            onDonate = { showDonateDialog = true },
            onOpenLicenses = { navigator?.navigate(rgx.yuki.ui.navigation.LicensesKey) },
        )
        if (showDonateDialog) {
            DonateDialog(
                onDismiss = { showDonateDialog = false },
                onSelect = { index ->
                    showDonateDialog = false
                    donateActions.getOrNull(index)?.invoke()
                },
            )
        }
        if (showWechatDialog) {
            WechatDonateDialog(
                onDismiss = { showWechatDialog = false },
                onScan = {
                    showWechatDialog = false
                    val intent = context.packageManager.getLaunchIntentForPackage("com.tencent.mm")
                    if (intent == null) {
                        UI.showToast(R.string.app_not_installed)
                    } else {
                        intent.putExtra("LauncherUI.From.Scaner.Shortcut", true)
                        context.startActivity(intent)
                    }
                },
            )
        }
    }
}

@Composable
private fun DonateDialog(
    onDismiss: () -> Unit,
    onSelect: (Int) -> Unit,
) {
    val entries = stringArrayResource(R.array.donate_payment_entries)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.title_donate)) },
        text = {
            Column {
                entries.forEachIndexed { index, entry ->
                    TextButton(
                        onClick = { onSelect(index) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(text = entry)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(text = stringResource(android.R.string.cancel)) }
        },
    )
}

@Composable
private fun WechatDonateDialog(
    onDismiss: () -> Unit,
    onScan: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.title_donate)) },
        text = {
            Image(
                painter = painterResource(R.mipmap.qr_wechat),
                contentDescription = null,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = dimensionResource(R.dimen.space300)),
                contentScale = ContentScale.Fit,
            )
        },
        confirmButton = {
            TextButton(onClick = onScan) { Text(text = stringResource(R.string.donate_wechat_scan)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(text = stringResource(android.R.string.cancel)) }
        },
    )
}
