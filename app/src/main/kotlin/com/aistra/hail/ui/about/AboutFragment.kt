package com.aistra.hail.ui.about

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.aistra.hail.HailApp.Companion.app
import com.aistra.hail.R
import com.aistra.hail.app.HailData
import com.aistra.hail.ui.components.AppBar
import com.aistra.hail.ui.icons.Code
import com.aistra.hail.ui.icons.Coffee
import com.aistra.hail.ui.icons.Description
import com.aistra.hail.ui.icons.Group
import com.aistra.hail.ui.icons.InstallMobile
import com.aistra.hail.ui.icons.LocalMall
import com.aistra.hail.ui.icons.Send
import com.aistra.hail.ui.icons.Translate
import com.aistra.hail.ui.icons.Update
import com.aistra.hail.ui.main.MainFragment
import com.aistra.hail.ui.theme.AppTheme
import com.aistra.hail.utils.HPackages
import com.aistra.hail.utils.HUI
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.imageview.ShapeableImageView
import java.text.SimpleDateFormat

class AboutFragment : MainFragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View =
        ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                AppTheme {
                    AboutScreen(HPackages.getUnhiddenPackageInfoOrNull(app.packageName)!!.firstInstallTime)
                }
            }
        }

    @Preview(showBackground = true)
    @Composable
    fun PreviewAboutScreen() = AppTheme { AboutScreen(System.currentTimeMillis()) }

    @Composable
    private fun AboutScreen(installTime: Long) {
        var openLicenseDialog by remember { mutableStateOf(false) }
        if (openLicenseDialog) LicenseDialog { openLicenseDialog = false }
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = { AppBar(title = { Text(text = stringResource(R.string.title_about)) }) },
            contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
        ) { padding ->
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(state = rememberScrollState()),
            ) {
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.space200)))
                Card(
                    onClick = { HUI.openLink(HailData.URL_WHY_FREE_SOFTWARE) },
                    modifier =
                        Modifier
                            .height(dimensionResource(R.dimen.header_height))
                            .padding(horizontal = dimensionResource(R.dimen.space200)),
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement =
                            Arrangement.spacedBy(
                                dimensionResource(R.dimen.space50),
                                Alignment.CenterVertically,
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_launcher_foreground),
                            contentDescription = null,
                            modifier = Modifier.size(72.dp).background(Color.White, CircleShape),
                            contentScale = ContentScale.None,
                        )
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Text(
                            text = stringResource(R.string.app_slogan),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.space200)))
                OutlinedCard(modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.space200))) {
                    ClickableItem(
                        icon = Update,
                        title = R.string.label_version,
                        desc = HailData.VERSION,
                    ) { HUI.openLink(HailData.URL_RELEASES) }
                    ClickableItem(
                        icon = InstallMobile,
                        title = R.string.label_time,
                        desc = SimpleDateFormat.getDateInstance().format(installTime),
                    ) { HUI.showToast("\uD83E\uDD76\uD83D\uDCA8\uD83D\uDC09") }
                }
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.space200)))
                OutlinedCard(modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.space200))) {
                    ClickableItem(
                        icon = Send,
                        title = R.string.action_telegram,
                        mirrored = true,
                    ) { HUI.openLink(HailData.URL_TELEGRAM) }
                    ClickableItem(
                        icon = Group,
                        title = R.string.action_qq,
                    ) { HUI.openLink(HailData.URL_QQ) }
                    ClickableItem(
                        icon = LocalMall,
                        title = R.string.action_fdroid,
                    ) { HUI.openLink(HailData.URL_FDROID) }
                    ClickableItem(
                        icon = Coffee,
                        title = R.string.action_donate,
                        onClick = ::openDonateDialog,
                    )
                }
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.space200)))
                OutlinedCard(modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.space200))) {
                    ClickableItem(
                        icon = Code,
                        title = R.string.action_github,
                    ) { HUI.openLink(HailData.URL_GITHUB) }
                    ClickableItem(
                        icon = Translate,
                        title = R.string.action_translate,
                    ) { HUI.openLink(HailData.URL_TRANSLATE) }
                    ClickableItem(
                        icon = Description,
                        title = R.string.action_licenses,
                    ) { openLicenseDialog = true }
                }
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.space200)))
            }
        }
    }

    @Composable
    private fun ClickableItem(
        icon: ImageVector,
        @StringRes title: Int,
        desc: String? = null,
        mirrored: Boolean = false,
        onClick: () -> Unit,
    ) = Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier =
                Modifier
                    .padding(
                        horizontal = dimensionResource(R.dimen.space200),
                        vertical = dimensionResource(if (desc == null) R.dimen.space200 else R.dimen.space300),
                    ).scale(
                        scaleX = if (mirrored && LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f,
                        scaleY = 1f,
                    ),
        )
        Column {
            Text(text = stringResource(title), style = MaterialTheme.typography.bodyLarge)
            if (desc != null) Text(text = desc, style = MaterialTheme.typography.bodyMedium)
        }
    }

    @Composable
    private fun LicenseDialog(onDismiss: () -> Unit) =
        AlertDialog(
            title = { Text(text = stringResource(R.string.action_licenses)) },
            text = {
                SelectionContainer {
                    Text(
                        text =
                            buildAnnotatedString {
                                val lines = resources.openRawResource(R.raw.licenses).bufferedReader().readLines()
                                lines.forEach {
                                    if (it.isNotBlank()) {
                                        withLink(
                                            LinkAnnotation.Url(
                                                it.substringAfter(": "),
                                                TextLinkStyles(style = SpanStyle(color = MaterialTheme.colorScheme.primary)),
                                            ),
                                        ) {
                                            append(it.substringBefore(": "))
                                        }
                                    }
                                    if (it != lines.last()) append("\n\n")
                                }
                            },
                        modifier = Modifier.verticalScroll(state = rememberScrollState()),
                    )
                }
            },
            onDismissRequest = onDismiss,
            confirmButton = { TextButton(onClick = onDismiss) { Text(text = stringResource(android.R.string.ok)) } },
        )

    private fun openDonateDialog() {
        MaterialAlertDialogBuilder(activity)
            .setTitle(R.string.title_donate)
            .setSingleChoiceItems(R.array.donate_payment_entries, 0) { dialog, which ->
                dialog.dismiss()
                when (which) {
                    0 -> {
                        if (HUI.openLink(HailData.URL_ALIPAY_API).not()) {
                            HUI.openLink(HailData.URL_ALIPAY)
                        }
                    }

                    1 -> {
                        MaterialAlertDialogBuilder(activity)
                            .setTitle(R.string.title_donate)
                            .setView(
                                ShapeableImageView(activity).apply {
                                    val padding = resources.getDimensionPixelOffset(R.dimen.space300)
                                    setPadding(0, padding, 0, padding)
                                    setImageResource(R.mipmap.qr_wechat)
                                },
                            ).setPositiveButton(R.string.donate_wechat_scan) { _, _ ->
                                app.packageManager.getLaunchIntentForPackage("com.tencent.mm")?.let {
                                    it.putExtra("LauncherUI.From.Scaner.Shortcut", true)
                                    startActivity(it)
                                } ?: HUI.showToast(R.string.app_not_installed)
                            }.setNegativeButton(android.R.string.cancel, null)
                            .show()
                    }

                    2 -> {
                        HUI.openLink(HailData.URL_KOFI)
                    }

                    3 -> {
                        HUI.openLink(HailData.URL_LIBERAPAY)
                    }

                    4 -> {
                        HUI.openLink(HailData.URL_PAYPAL)
                    }
                }
            }.setNegativeButton(android.R.string.cancel, null)
            .show()
    }
}
