package rgx.yuki.services

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.annotation.RequiresApi
import rgx.yuki.R
import rgx.yuki.YukiApi
import rgx.yuki.YukiApp.Companion.app
import rgx.yuki.YukiData
import rgx.yuki.YukiSettings
import rgx.yuki.utils.YukiTarget

@RequiresApi(Build.VERSION_CODES.N)
class QSTileService : TileService() {
    override fun onStartListening() {
        super.onStartListening()
        updateTile()
    }

    override fun onClick() {
        super.onClick()
        if (YukiSettings.tileAction == YukiData.AUTO_FREEZE_AFTER_LOCK) {
            val enabled = !YukiSettings.autoFreezeAfterLock
            YukiSettings.autoFreezeAfterLock = enabled
            app.setAutoFreezeService(enabled, context = this)
            updateTile()
            return
        }
        val intent =
            Intent(
                when (YukiSettings.tileAction) {
                    YukiData.ACTION_FREEZE_ALL -> YukiApi.ACTION_FREEZE_ALL
                    YukiData.ACTION_FREEZE_NON_WHITELISTED -> YukiApi.ACTION_FREEZE_NON_WHITELISTED
                    YukiData.ACTION_LOCK -> YukiApi.ACTION_LOCK
                    YukiData.ACTION_LOCK_FREEZE -> YukiApi.ACTION_LOCK_FREEZE
                    else -> YukiApi.ACTION_UNFREEZE_ALL
                },
            ).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (YukiTarget.U) {
            startActivityAndCollapse(
                PendingIntent.getActivity(
                    this,
                    0,
                    intent,
                    PendingIntent.FLAG_IMMUTABLE,
                ),
            )
        } else {
            @Suppress("DEPRECATION")
            @SuppressLint("StartActivityAndCollapseDeprecated")
            startActivityAndCollapse(intent)
        }
    }

    override fun onTileAdded() {
        updateTile()
    }

    private fun updateTile() {
        qsTile.icon =
            Icon.createWithResource(
                this,
                when (YukiSettings.tileAction) {
                    YukiData.ACTION_UNFREEZE_ALL -> R.drawable.ic_round_unfrozen
                    YukiData.ACTION_LOCK, YukiData.ACTION_LOCK_FREEZE -> R.drawable.ic_outline_lock
                    else -> R.drawable.ic_round_frozen
                },
            )
        qsTile.label =
            resources.getStringArray(R.array.tile_action_entries)[YukiData.TILE_ACTION_VALUES.indexOf(YukiSettings.tileAction)]
        qsTile.state =
            if (YukiSettings.tileAction != YukiData.AUTO_FREEZE_AFTER_LOCK || YukiSettings.autoFreezeAfterLock) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        qsTile.updateTile()
    }
}
