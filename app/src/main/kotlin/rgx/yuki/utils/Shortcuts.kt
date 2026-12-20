package rgx.yuki.utils

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.zhanghai.android.appiconloader.AppIconLoader
import rgx.yuki.R
import rgx.yuki.YukiApi
import rgx.yuki.YukiApp.Companion.app
import rgx.yuki.YukiAppInfo
import rgx.yuki.YukiData
import rgx.yuki.YukiSettings
import kotlin.coroutines.CoroutineContext

object Shortcuts : CoroutineScope {
    override val coroutineContext: CoroutineContext get() = Dispatchers.Main

    private val iconLoader by lazy {
        AppIconLoader(
            app.resources.getDimensionPixelSize(R.dimen.app_icon_size),
            YukiSettings.synthesizeAdaptiveIcons,
            app,
        )
    }

    fun addPinShortcut(
        icon: Drawable,
        id: String,
        label: CharSequence,
        intent: Intent,
    ) {
        launch {
            addPinShortcut(getDrawableIcon(icon), id, label, intent)
        }
    }

    fun addPinShortcut(
        appInfo: YukiAppInfo,
        id: String,
        label: CharSequence,
        intent: Intent,
    ) {
        launch {
            val icon =
                appInfo.applicationInfo?.let {
                    withContext(Dispatchers.IO) {
                        IconPack.loadIcon(it.packageName) ?: iconLoader.loadIcon(it)
                    }
                }
            if (icon != null) {
                addPinShortcut(IconCompat.createWithBitmap(icon), id, label, intent)
            } else {
                addPinShortcut(app.packageManager.defaultActivityIcon, id, label, intent)
            }
        }
    }

    fun addActionShortcut(action: LaunchAction) {
        val label = YukiAppInfo(action.launchPackage).name
        launch {
            addPinShortcut(
                YukiAppInfo(action.launchPackage),
                "action_${action.id}",
                label,
                Intent(YukiApi.ACTION_LAUNCH_ACTION).putExtra(YukiApi.EXTRA_ACTION_ID, action.id),
            )
        }
    }

    fun updateActionShortcut(action: LaunchAction) {
        val label = YukiAppInfo(action.launchPackage).name
        launch {
            val icon =
                YukiAppInfo(action.launchPackage).applicationInfo?.let {
                    withContext(Dispatchers.IO) {
                        IconPack.loadIcon(it.packageName) ?: iconLoader.loadIcon(it)
                    }
                }
            val builder =
                ShortcutInfoCompat
                    .Builder(app, "action_${action.id}")
                    .setShortLabel(label)
                    .setIntent(Intent(YukiApi.ACTION_LAUNCH_ACTION).putExtra(YukiApi.EXTRA_ACTION_ID, action.id))
            if (icon != null) {
                builder.setIcon(IconCompat.createWithBitmap(icon))
            }
            ShortcutManagerCompat.updateShortcuts(app, listOf(builder.build()))
        }
    }

    private fun addPinShortcut(
        icon: IconCompat,
        id: String,
        label: CharSequence,
        intent: Intent,
    ) {
        if (ShortcutManagerCompat.isRequestPinShortcutSupported(app)) {
            val shortcut =
                ShortcutInfoCompat
                    .Builder(app, id)
                    .setIcon(icon)
                    .setShortLabel(label)
                    .setIntent(intent)
                    .build()
            ShortcutManagerCompat.requestPinShortcut(app, shortcut, null)
        } else {
            UI.showToast(
                R.string.operation_failed,
                app.getString(R.string.action_add_pin_shortcut),
            )
        }
    }

    fun addDynamicShortcut(packageName: String) {
        if (YukiSettings.biometricLogin) return
        val applicationInfo = Packages.getApplicationInfoOrNull(packageName)
        launch {
            val shortcut =
                ShortcutInfoCompat
                    .Builder(app, packageName.hashCode().toString())
                    .setIcon(
                        IconCompat.createWithBitmap(
                            applicationInfo?.let {
                                withContext(Dispatchers.IO) {
                                    IconPack.loadIcon(it.packageName) ?: iconLoader.loadIcon(it)
                                }
                            } ?: getBitmapFromDrawable(
                                app.packageManager.defaultActivityIcon,
                            ),
                        ),
                    ).setShortLabel(
                        applicationInfo?.loadLabel(app.packageManager) ?: packageName,
                    ).setIntent(YukiApi.getIntentForPackage(YukiApi.ACTION_LAUNCH, packageName))
                    .build()
            ShortcutManagerCompat.pushDynamicShortcut(app, shortcut)
            addDynamicShortcutAction(YukiSettings.dynamicShortcutAction)
        }
    }

    fun addDynamicShortcutAction(action: String) {
        if (action == YukiData.ACTION_NONE) return
        val id =
            when (action) {
                YukiData.ACTION_FREEZE_ALL -> YukiApi.ACTION_FREEZE_ALL
                YukiData.ACTION_FREEZE_NON_WHITELISTED -> YukiApi.ACTION_FREEZE_NON_WHITELISTED
                YukiData.ACTION_LOCK -> YukiApi.ACTION_LOCK
                YukiData.ACTION_LOCK_FREEZE -> YukiApi.ACTION_LOCK_FREEZE
                else -> YukiApi.ACTION_UNFREEZE_ALL
            }
        val icon =
            when (action) {
                YukiData.ACTION_FREEZE_ALL, YukiData.ACTION_FREEZE_NON_WHITELISTED -> R.drawable.ic_round_frozen_shortcut
                YukiData.ACTION_LOCK, YukiData.ACTION_LOCK_FREEZE -> R.drawable.ic_outline_lock_shortcut
                else -> R.drawable.ic_round_unfrozen_shortcut
            }
        val label =
            when (action) {
                YukiData.ACTION_FREEZE_ALL -> R.string.action_freeze_all
                YukiData.ACTION_FREEZE_NON_WHITELISTED -> R.string.action_freeze_unpinned
                YukiData.ACTION_LOCK -> R.string.action_lock
                YukiData.ACTION_LOCK_FREEZE -> R.string.action_lock_freeze
                else -> R.string.action_unfreeze_all
            }
        launch {
            val shortcut =
                ShortcutInfoCompat
                    .Builder(app, id)
                    .setIcon(
                        getDrawableIcon(
                            ContextCompat.getDrawable(
                                app,
                                icon,
                            )!!,
                        ),
                    ).setShortLabel(app.getString(label))
                    .setIntent(Intent(id))
                    .build()
            ShortcutManagerCompat.pushDynamicShortcut(app, shortcut)
        }
    }

    fun removeAllDynamicShortcuts() {
        ShortcutManagerCompat.removeAllDynamicShortcuts(app)
    }

    private suspend fun getDrawableIcon(drawable: Drawable): IconCompat = IconCompat.createWithBitmap(getBitmapFromDrawable(drawable))

    private suspend fun getBitmapFromDrawable(drawable: Drawable): Bitmap =
        withContext(Dispatchers.IO) {
            Bitmap
                .createBitmap(
                    drawable.intrinsicWidth,
                    drawable.intrinsicHeight,
                    Bitmap.Config.ARGB_8888,
                ).also {
                    with(Canvas(it)) {
                        drawable.setBounds(0, 0, width, height)
                        drawable.draw(this)
                    }
                }
        }
}
