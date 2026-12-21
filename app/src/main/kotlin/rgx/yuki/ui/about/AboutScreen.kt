package rgx.yuki.ui.about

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import rgx.yuki.R
import rgx.yuki.YukiApp.Companion.app
import rgx.yuki.YukiData
import rgx.yuki.ui.components.YukiBar
import rgx.yuki.ui.components.isCompactWidth
import rgx.yuki.ui.icons.ArrowBack
import rgx.yuki.ui.icons.Code
import rgx.yuki.ui.icons.Coffee
import rgx.yuki.ui.icons.Description
import rgx.yuki.ui.icons.Group
import rgx.yuki.ui.icons.InstallMobile
import rgx.yuki.ui.icons.LocalMall
import rgx.yuki.ui.icons.Send
import rgx.yuki.ui.icons.Translate
import rgx.yuki.ui.icons.Update
import rgx.yuki.ui.theme.AppTheme
import rgx.yuki.utils.Packages
import rgx.yuki.utils.UI
import java.text.SimpleDateFormat

@Composable
fun AboutScreen(
    installTime: Long,
    onDonate: () -> Unit,
    onOpenLicenses: () -> Unit,
    onBack: (() -> Unit)? = null,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            YukiBar(
                title = { Text(text = stringResource(R.string.title_about)) },
                navigationIcon = {
                    if (isCompactWidth() && onBack != null) {
                        androidx.compose.material3.IconButton(onClick = onBack) {
                            androidx.compose.material3.Icon(
                                imageVector = ArrowBack,
                                contentDescription = stringResource(R.string.action_back),
                            )
                        }
                    }
                },
            )
        },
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
            AboutLinksCard(onOpenLicenses = onOpenLicenses)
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
private fun AboutHeader() {
    Card(
        onClick = { UI.openLink(YukiData.URL_WHY_FREE_SOFTWARE) },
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
            desc = YukiData.VERSION,
        ) { UI.openLink(YukiData.URL_RELEASES) }
        ClickableItem(
            icon = InstallMobile,
            title = R.string.label_time,
            desc = SimpleDateFormat.getDateInstance().format(installTime),
        ) { UI.showToast("\uD83E\uDD76\uD83D\uDCA8\uD83D\uDC09") }
    }
}

@Composable
private fun AboutCommunityCard(onDonate: () -> Unit) {
    OutlinedCard(modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.space200))) {
        ClickableItem(
            icon = Send,
            title = R.string.action_telegram,
            mirrored = true,
        ) { UI.openLink(YukiData.URL_TELEGRAM) }
        ClickableItem(
            icon = Group,
            title = R.string.action_qq,
        ) { UI.openLink(YukiData.URL_QQ) }
        ClickableItem(
            icon = LocalMall,
            title = R.string.action_fdroid,
        ) { UI.openLink(YukiData.URL_FDROID) }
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
        ) { UI.openLink(YukiData.URL_GITHUB) }
        ClickableItem(
            icon = Translate,
            title = R.string.action_translate,
        ) { UI.openLink(YukiData.URL_TRANSLATE) }
        ClickableItem(
            icon = Description,
            title = R.string.action_licenses,
        ) { onOpenLicenses() }
    }
}
