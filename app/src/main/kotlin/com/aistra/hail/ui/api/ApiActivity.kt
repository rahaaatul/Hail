package com.aistra.hail.ui.api

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager.NameNotFoundException
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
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
import com.aistra.hail.HailApp.Companion.app
import com.aistra.hail.R
import com.aistra.hail.app.AppInfo
import com.aistra.hail.app.AppManager
import com.aistra.hail.app.HailApi
import com.aistra.hail.app.HailData
import com.aistra.hail.app.HailSettings
import com.aistra.hail.ui.icons.AcUnit
import com.aistra.hail.ui.icons.BrightnessLow
import com.aistra.hail.ui.icons.Launch
import com.aistra.hail.ui.theme.AppTheme
import com.aistra.hail.utils.ActionExecutor
import com.aistra.hail.utils.ActionsRepository
import com.aistra.hail.utils.HIsland
import com.aistra.hail.utils.HPackages
import com.aistra.hail.utils.HShortcuts
import com.aistra.hail.utils.HTarget
import com.aistra.hail.utils.HUI
import com.aistra.hail.work.HWork.setAutoFreeze
import kotlinx.coroutines.launch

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

            HailApi.ACTION_LAUNCH -> {
                launchApp(requirePackage, runCatching { requireTagId }.getOrNull())
            }

            HailApi.ACTION_LAUNCH_ACTION -> {
                lifecycleScope.launch {
                    val actionId =
                        intent.getStringExtra(HailApi.EXTRA_ACTION_ID)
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

            HailApi.ACTION_FREEZE -> {
                setAppFrozen(requirePackage, true)
            }

            HailApi.ACTION_UNFREEZE -> {
                setAppFrozen(requirePackage, false)
            }

            HailApi.ACTION_FREEZE_TAG -> {
                setListFrozen(
                    true,
                    HailData.checkedList.filter { requireTagId in it.tagIdList },
                    true,
                )
            }

            HailApi.ACTION_UNFREEZE_TAG -> {
                setListFrozen(false, HailData.checkedList.filter { requireTagId in it.tagIdList })
            }

            HailApi.ACTION_FREEZE_ALL -> {
                setListFrozen(true)
            }

            HailApi.ACTION_UNFREEZE_ALL -> {
                setListFrozen(false)
            }

            HailApi.ACTION_FREEZE_NON_WHITELISTED -> {
                setListFrozen(true, skipPinned = true)
            }

            HailApi.ACTION_FREEZE_AUTO -> {
                setAutoFreeze(false)
            }

            HailApi.ACTION_LOCK -> {
                lockScreen(false)
            }

            HailApi.ACTION_LOCK_FREEZE -> {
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
     * hail://launch?package=xxx
     * hail://freeze?package=xxx
     * hail://unfreeze?package=xxx
     * hail://freeze_tag?tag=xxx
     * hail://unfreeze_tag?tag=xxx
     * hail://freeze_all
     * hail://unfreeze_all
     * hail://freeze_non_whitelisted
     * hail://freeze_auto
     * hail://lock
     * hail://lock_freeze
     */
    private fun handleSchema(uri: Uri?): Boolean {
        if (uri?.scheme != "hail") throw IllegalArgumentException("Unknown scheme:\n${uri?.scheme}")
        return handleAction(
            when (uri.host) {
                "launch" -> HailApi.ACTION_LAUNCH
                "freeze" -> HailApi.ACTION_FREEZE
                "unfreeze" -> HailApi.ACTION_UNFREEZE
                "freeze_tag" -> HailApi.ACTION_FREEZE_TAG
                "unfreeze_tag" -> HailApi.ACTION_UNFREEZE_TAG
                "freeze_all" -> HailApi.ACTION_FREEZE_ALL
                "unfreeze_all" -> HailApi.ACTION_UNFREEZE_ALL
                "freeze_non_whitelisted" -> HailApi.ACTION_FREEZE_NON_WHITELISTED
                "freeze_auto" -> HailApi.ACTION_FREEZE_AUTO
                "lock" -> HailApi.ACTION_LOCK
                "lock_freeze" -> HailApi.ACTION_LOCK_FREEZE
                else -> throw IllegalArgumentException("Unknown host:\n${uri.host}")
            },
        )
    }

    private fun setErrorDialog(t: Throwable) = setContent { AppTheme { ErrorDialog(t) } }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun RedirectBottomSheet(pkg: String) =
        ModalBottomSheet(
            onDismissRequest = ::finish,
            sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden),
        ) {
            Column {
                Text(
                    text = HPackages.getApplicationInfoOrNull(pkg)?.loadLabel(packageManager)?.toString() ?: pkg,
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
                    if (!HailData.isChecked(pkg)) HailData.addCheckedApp(pkg)
                    setAppFrozen(pkg, true)
                }
                ClickableItem(
                    icon = BrightnessLow,
                    title = R.string.action_unfreeze,
                ) { setAppFrozen(pkg, false) }
            }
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
                        data?.getQueryParameter(HailData.KEY_PACKAGE)
                    } else {
                        getStringExtra(
                            if (action != Intent.ACTION_SHOW_APP_INFO) {
                                HailData.KEY_PACKAGE
                            } else if (HTarget.N) {
                                Intent.EXTRA_PACKAGE_NAME
                            } else {
                                "android.intent.extra.PACKAGE_NAME"
                            },
                        )
                    }
                }?.also {
                    HPackages.getApplicationInfoOrNull(it) ?: throw NameNotFoundException(getString(R.string.app_not_installed))
                } ?: throw IllegalArgumentException("Package must not be null")

    private val requireTagId: Int
        get() =
            intent
                .run {
                    if (action == Intent.ACTION_VIEW) {
                        data?.getQueryParameter(HailData.KEY_TAG)
                    } else {
                        getStringExtra(HailData.KEY_TAG)
                    }
                }?.let {
                    HailData.tags.find { tag -> tag.first == it }?.second
                        ?: throw IllegalStateException("Tag unavailable:\n$it")
                } ?: throw IllegalArgumentException("Tag must not be null")

    private fun launchApp(
        pkg: String,
        tagId: Int? = null,
    ) {
        if (tagId != null) setListFrozen(false, HailData.checkedList.filter { tagId in it.tagIdList })
        if (AppManager.isAppFrozen(pkg) && AppManager.setAppFrozen(pkg, false)) {
            app.setAutoFreezeService()
        }
        if (HailSettings.workingMode == HailData.MODE_ISLAND_HIDE) {
            HIsland.ensureLaunchIntentExists(packageName)
        }
        packageManager.getLaunchIntentForPackage(pkg)?.let {
            HShortcuts.addDynamicShortcut(pkg)
            startActivity(it)
        } ?: throw ActivityNotFoundException(getString(R.string.activity_not_found))
    }

    private fun setAppFrozen(
        pkg: String,
        frozen: Boolean,
    ) = when {
        frozen && !HailData.isChecked(pkg) -> {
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
            HUI.showToast(
                if (frozen) R.string.msg_freeze else R.string.msg_unfreeze,
                HPackages.getApplicationInfoOrNull(pkg)?.loadLabel(packageManager) ?: pkg,
            )
            app.setAutoFreezeService()
        }
    }

    private fun setListFrozen(
        frozen: Boolean,
        list: List<AppInfo> = HailData.checkedList,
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
        HUI.showToast(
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
