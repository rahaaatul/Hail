package com.aistra.hail.ui.about

import android.content.Context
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.LinkInteractionListener
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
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
import com.aistra.hail.ui.theme.AppTheme
import com.aistra.hail.utils.HPackages
import com.aistra.hail.utils.HUI
import java.text.SimpleDateFormat

@Composable
fun AboutScreen(
    installTime: Long,
    onDonate: () -> Unit,
) {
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
            AboutHeader()
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.space200)))
            AboutVersionCard(installTime = installTime)
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.space200)))
            AboutCommunityCard(onDonate = onDonate)
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.space200)))
            AboutLinksCard(onOpenLicenses = { openLicenseDialog = true })
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.space200)))
        }
    }
}

@Composable
private fun ClickableItem(
    icon: ImageVector,
    title: Int,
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
                            val lines =
                                LocalContext.current.resources
                                    .openRawResource(R.raw.licenses)
                                    .bufferedReader()
                                    .readLines()
                            lines.forEach {
                                if (it.isNotBlank()) {
                                    withLink(
                                        LinkAnnotation.Url(
                                            it.substringAfter(": "),
                                            TextLinkStyles(style = SpanStyle(color = MaterialTheme.colorScheme.primary)),
                                            object : LinkInteractionListener {
                                                override fun onClick(link: LinkAnnotation) {
                                                    HUI.openLink((link as LinkAnnotation.Url).url)
                                                }
                                            },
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

@Composable
private fun AboutHeader() {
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
}

@Composable
private fun AboutVersionCard(installTime: Long) {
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
}

@Composable
private fun AboutCommunityCard(onDonate: () -> Unit) {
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
            onClick = onDonate,
        )
    }
}

@Composable
private fun AboutLinksCard(onOpenLicenses: () -> Unit) {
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
        ) { onOpenLicenses() }
    }
}
