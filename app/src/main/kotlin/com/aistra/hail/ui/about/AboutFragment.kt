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
                    AboutScreen(
                        installTime = HPackages.getUnhiddenPackageInfoOrNull(app.packageName)!!.firstInstallTime,
                        onDonate = { openDonateDialog() },
                    )
                }
            }
        }

    @Preview(showBackground = true)
    @Composable
    fun PreviewAboutScreen() = AppTheme { AboutScreen(installTime = System.currentTimeMillis(), onDonate = {}) }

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
