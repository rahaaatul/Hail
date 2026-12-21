package rgx.yuki.utils

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.PowerManager
import androidx.core.content.getSystemService
import rgx.yuki.YukiSettings
import java.util.concurrent.TimeUnit

object YukiSystem {
    fun isInteractive(context: Context): Boolean {
        val powerManger = context.getSystemService<PowerManager>()!!
        return powerManger.isInteractive
    }

    fun isCharging(context: Context): Boolean {
        val batteryStatus =
            IntentFilter(Intent.ACTION_BATTERY_CHANGED).let { filter ->
                context.registerReceiver(null, filter)
            }
        val status = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        return status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
    }

    @Suppress("SameParameterValue")
    private fun checkOp(
        context: Context,
        op: String,
    ): Boolean {
        val opsManager = context.getSystemService<AppOpsManager>()!!
        val result = opsManager.checkOpNoThrow(op, android.os.Process.myUid(), context.packageName)
        return result == AppOpsManager.MODE_ALLOWED
    }

    fun checkOpUsageStats(context: Context): Boolean = checkOp(context, AppOpsManager.OPSTR_GET_USAGE_STATS)

    fun isForegroundApp(
        context: Context,
        packageName: String,
    ): Boolean {
        val usageStatsManager = context.getSystemService<UsageStatsManager>()!!
        val now = System.currentTimeMillis()
        val stats =
            usageStatsManager
                .queryUsageStats(
                    UsageStatsManager.INTERVAL_BEST,
                    now - TimeUnit.MINUTES.toMillis((YukiSettings.autoFreezeDelay + 1).toLong()),
                    now, // to ensure that we can get the last app used
                )?.sortedBy { it.lastTimeUsed }
        val foregroundPackageName =
            stats?.let {
                if (it.isEmpty()) return@let null
                it.last()?.packageName
            }
        return foregroundPackageName == packageName
    }
}
