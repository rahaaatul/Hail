package com.aistra.hail.ui.about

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
import com.aistra.hail.HailApp.Companion.app
import com.aistra.hail.R
import com.aistra.hail.app.HailData
import com.aistra.hail.ui.theme.AppTheme
import com.aistra.hail.utils.HPackages
import com.aistra.hail.utils.HUI

@Composable
fun AboutRoute() {
    val context = LocalContext.current
    var showDonateDialog by remember { mutableStateOf(false) }
    var showWechatDialog by remember { mutableStateOf(false) }
    val installTime = HPackages.getUnhiddenPackageInfoOrNull(app.packageName)!!.firstInstallTime
    val donateActions: List<() -> Unit> =
        listOf(
            { if (HUI.openLink(HailData.URL_ALIPAY_API).not()) HUI.openLink(HailData.URL_ALIPAY) },
            { showWechatDialog = true },
            { HUI.openLink(HailData.URL_KOFI) },
            { HUI.openLink(HailData.URL_LIBERAPAY) },
            { HUI.openLink(HailData.URL_PAYPAL) },
        )
    AppTheme {
        AboutScreen(installTime = installTime, onDonate = { showDonateDialog = true })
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
                        HUI.showToast(R.string.app_not_installed)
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
