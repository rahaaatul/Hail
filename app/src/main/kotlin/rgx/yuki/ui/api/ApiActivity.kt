package rgx.yuki.ui.api

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager.NameNotFoundException
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import rgx.yuki.AppInfo
import rgx.yuki.AppManager
import rgx.yuki.R
import rgx.yuki.YukiApi
import rgx.yuki.YukiApp.Companion.app
import rgx.yuki.YukiData
import rgx.yuki.YukiSettings
import rgx.yuki.ui.components.BottomSheet
import rgx.yuki.ui.icons.AcUnit
import rgx.yuki.ui.icons.BrightnessLow
import rgx.yuki.ui.icons.Launch
import rgx.yuki.ui.theme.AppTheme
import rgx.yuki.utils.ActionExecutor
import rgx.yuki.utils.ActionsRepository
import rgx.yuki.utils.YukiIsland
import rgx.yuki.utils.YukiPackages
import rgx.yuki.utils.YukiShortcuts
import rgx.yuki.utils.YukiTarget
import rgx.yuki.utils.YukiUI
import rgx.yuki.work.YukiWork.setAutoFreeze

class ApiActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.enableEdgeToEdge(window)
        runCatching {
            if (handleAction(intent.action)) finish()
        }.onFailure(::setErrorDialog)
    }

    private fun handleAction(action: String?): Boolean {
        when (action) {
            Intent.ACTION_SHOW_APP_INFO -> {
                setContent { AppTheme { RedirectBottomSheet(requirePackage) } }
                return false
            }

            Intent.ACTION_VIEW -> {
                return handleSchema(intent.data)
            }

            YukiApi.ACTION_LAUNCH -> {
                launchApp(requirePackage, runCatching { requireTagId }.getOrNull())
            }

            YukiApi.ACTION_LAUNCH_ACTION -> {
                lifecycleScope.launch {
                    val actionId =
                        intent.getStringExtra(YukiApi.EXTRA_ACTION_ID)
                            ?: throw IllegalArgumentException(getString(R.string.action_unavailable))
                    val action =
                        ActionsRepository.loadById(actionId)
                            ?: throw IllegalArgumentException(getString(R.string.action_unavailable))
                    ActionExecutor
                        .prepare(action)
                        .onSuccess {
                            startActivity(it)
                            finish()
                        }.onFailure(::setErrorDialog)
                }
                return false
            }

            YukiApi.ACTION_FREEZE -> {
                setAppFrozen(requirePackage, true)
            }

            YukiApi.ACTION_UNFREEZE -> {
                setAppFrozen(requirePackage, false)
            }

            YukiApi.ACTION_FREEZE_TAG -> {
                setListFrozen(
                    true,
                    YukiData.checkedList.filter { requireTagId in it.tagIdList },
                    true,
                )
            }

            YukiApi.ACTION_UNFREEZE_TAG -> {
                setListFrozen(false, YukiData.checkedList.filter { requireTagId in it.tagIdList })
            }

            YukiApi.ACTION_FREEZE_ALL -> {
                setListFrozen(true)
            }

            YukiApi.ACTION_UNFREEZE_ALL -> {
                setListFrozen(false)
            }

            YukiApi.ACTION_FREEZE_NON_WHITELISTED -> {
                setListFrozen(true, skipPinned = true)
            }

            YukiApi.ACTION_FREEZE_AUTO -> {
                setAutoFreeze(false)
            }

            YukiApi.ACTION_LOCK -> {
                lockScreen(false)
            }

            YukiApi.ACTION_LOCK_FREEZE -> {
                lockScreen(true)
            }

            else -> {
                throw IllegalArgumentException("Unknown action:\n$action")
            }
        }
        return true
    }

    /**
     * Handle schema actions
     *
     * yuki://launch?package=xxx
     * yuki://freeze?package=xxx
     * yuki://unfreeze?package=xxx
     * yuki://freeze_tag?tag=xxx
     * yuki://unfreeze_tag?tag=xxx
     * yuki://freeze_all
     * yuki://unfreeze_all
     * yuki://freeze_non_whitelisted
     * yuki://freeze_auto
     * yuki://lock
     * yuki://lock_freeze
     */
    private fun handleSchema(uri: Uri?): Boolean {
        if (uri?.scheme != "yuki") throw IllegalArgumentException("Unknown scheme:\n${uri?.scheme}")
        return handleAction(
            when (uri.host) {
                "launch" -> YukiApi.ACTION_LAUNCH
                "freeze" -> YukiApi.ACTION_FREEZE
                "unfreeze" -> YukiApi.ACTION_UNFREEZE
                "freeze_tag" -> YukiApi.ACTION_FREEZE_TAG
                "unfreeze_tag" -> YukiApi.ACTION_UNFREEZE_TAG
                "freeze_all" -> YukiApi.ACTION_FREEZE_ALL
                "unfreeze_all" -> YukiApi.ACTION_UNFREEZE_ALL
                "freeze_non_whitelisted" -> YukiApi.ACTION_FREEZE_NON_WHITELISTED
                "freeze_auto" -> YukiApi.ACTION_FREEZE_AUTO
                "lock" -> YukiApi.ACTION_LOCK
                "lock_freeze" -> YukiApi.ACTION_LOCK_FREEZE
                else -> throw IllegalArgumentException("Unknown host:\n${uri.host}")
            },
        )
    }

    private fun setErrorDialog(t: Throwable) = setContent { AppTheme { ErrorDialog(t) } }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun RedirectBottomSheet(pkg: String) =
        BottomSheet(
            onDismissRequest = ::finish,
            title = YukiPackages.getApplicationInfoOrNull(pkg)?.loadLabel(packageManager)?.toString() ?: pkg,
        ) {
            Text(
                text = YukiPackages.getApplicationInfoOrNull(pkg)?.loadLabel(packageManager)?.toString() ?: pkg,
                modifier =
                    Modifier.padding(
                        horizontal = dimensionResource(R.dimen.space200),
                        vertical = dimensionResource(R.dimen.space100),
                    ),
                style = MaterialTheme.typography.headlineSmall,
            )
            ClickableItem(
                icon = Launch,
                title = R.string.action_launch,
                mirrored = true,
            ) { launchApp(pkg) }
            ClickableItem(
                icon = AcUnit,
                title = R.string.action_freeze,
            ) {
                if (!YukiData.isChecked(pkg)) YukiData.addCheckedApp(pkg)
                setAppFrozen(pkg, true)
            }
            ClickableItem(
                icon = BrightnessLow,
                title = R.string.action_unfreeze,
            ) { setAppFrozen(pkg, false) }
        }

    @Composable
    private fun ClickableItem(
        icon: ImageVector,
        @StringRes title: Int,
        mirrored: Boolean = false,
        onClick: () -> Unit,
    ) = Row(
        modifier =
            Modifier.fillMaxWidth().clickable(onClick = {
                runCatching {
                    onClick()
                    finish()
                }.onFailure(::setErrorDialog)
            }),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier =
                Modifier.padding(dimensionResource(R.dimen.space200)).scale(
                    scaleX = if (mirrored && LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f,
                    scaleY = 1f,
                ),
        )
        Text(text = stringResource(title), style = MaterialTheme.typography.bodyLarge)
    }

    @Composable
    private fun ErrorDialog(t: Throwable) =
        AlertDialog(
            text = { Text(text = t.message ?: t.stackTraceToString()) },
            onDismissRequest = ::finish,
            confirmButton = {
                TextButton(onClick = ::finish) {
                    Text(text = stringResource(android.R.string.ok))
                }
            },
        )

    private val requirePackage: String
        get() =
            intent
                .run {
                    if (action == Intent.ACTION_VIEW) {
                        data?.getQueryParameter(YukiData.KEY_PACKAGE)
                    } else {
                        getStringExtra(
                            if (action != Intent.ACTION_SHOW_APP_INFO) {
                                YukiData.KEY_PACKAGE
                            } else if (YukiTarget.N) {
                                Intent.EXTRA_PACKAGE_NAME
                            } else {
                                "android.intent.extra.PACKAGE_NAME"
                            },
                        )
                    }
                }?.also {
                    YukiPackages.getApplicationInfoOrNull(it) ?: throw NameNotFoundException(getString(R.string.app_not_installed))
                } ?: throw IllegalArgumentException("Package must not be null")

    private val requireTagId: Int
        get() =
            intent
                .run {
                    if (action == Intent.ACTION_VIEW) {
                        data?.getQueryParameter(YukiData.KEY_TAG)
                    } else {
                        getStringExtra(YukiData.KEY_TAG)
                    }
                }?.let {
                    YukiData.tags.find { tag -> tag.first == it }?.second
                        ?: throw IllegalStateException("Tag unavailable:\n$it")
                } ?: throw IllegalArgumentException("Tag must not be null")

    private fun launchApp(
        pkg: String,
        tagId: Int? = null,
    ) {
        if (tagId != null) setListFrozen(false, YukiData.checkedList.filter { tagId in it.tagIdList })
        if (AppManager.isAppFrozen(pkg) && AppManager.setAppFrozen(pkg, false)) {
            app.setAutoFreezeService()
        }
        if (YukiSettings.workingMode == YukiData.MODE_ISLAND_HIDE) {
            YukiIsland.ensureLaunchIntentExists(packageName)
        }
        packageManager.getLaunchIntentForPackage(pkg)?.let {
            YukiShortcuts.addDynamicShortcut(pkg)
            startActivity(it)
        } ?: throw ActivityNotFoundException(getString(R.string.activity_not_found))
    }

    private fun setAppFrozen(
        pkg: String,
        frozen: Boolean,
    ) = when {
        frozen && !YukiData.isChecked(pkg) -> {
            throw SecurityException("Package not checked")
        }

        AppManager.isAppFrozen(pkg) != frozen &&
            !AppManager.setAppFrozen(
                pkg,
                frozen,
            )
        -> {
            throw IllegalStateException(getString(R.string.permission_denied))
        }

        else -> {
            YukiUI.showToast(
                if (frozen) R.string.msg_freeze else R.string.msg_unfreeze,
                YukiPackages.getApplicationInfoOrNull(pkg)?.loadLabel(packageManager) ?: pkg,
            )
            app.setAutoFreezeService()
        }
    }

    private fun setListFrozen(
        frozen: Boolean,
        list: List<AppInfo> = YukiData.checkedList,
        skipPinned: Boolean = false,
    ) {
        val filtered =
            list.filter { AppManager.isAppFrozen(it.packageName) != frozen && !(skipPinned && it.pinned) }
        val result = AppManager.setListFrozen(frozen, filtered.map { it.packageName })
        val anyExisting = filtered.any { it.applicationInfo != null }
        if (result.total > 0 && result.succeeded == 0 && anyExisting) {
            throw IllegalStateException(getString(R.string.permission_denied))
        }
        val message =
            if (result.total == 1 && result.succeeded == 1) {
                filtered.firstOrNull()?.name ?: result.succeeded.toString()
            } else {
                result.succeeded.toString()
            }
        YukiUI.showToast(
            if (frozen) R.string.msg_freeze else R.string.msg_unfreeze,
            message,
        )
        app.setAutoFreezeService()
    }

    private fun lockScreen(freezeAll: Boolean) {
        if (freezeAll) setListFrozen(true)
        if (AppManager.lockScreen.not()) throw IllegalStateException(getString(R.string.permission_denied))
    }
}
