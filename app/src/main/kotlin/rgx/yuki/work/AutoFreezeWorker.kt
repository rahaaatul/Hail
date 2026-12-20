package rgx.yuki.work

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import rgx.yuki.YukiApp.Companion.app
import rgx.yuki.YukiAppInfo
import rgx.yuki.YukiAppManager
import rgx.yuki.YukiData
import rgx.yuki.YukiSettings
import rgx.yuki.services.AutoFreezeService
import rgx.yuki.utils.YukiSystem

class AutoFreezeWorker(
    context: Context,
    params: WorkerParameters,
) : Worker(context, params) {
    override fun doWork(): Result {
        val actionLock = inputData.getBoolean(YukiData.ACTION_LOCK, true)
        if (
            AutoFreezeDecision.shouldSkip(
                actionLock = actionLock,
                autoFreezeAfterLock = YukiSettings.autoFreezeAfterLock,
                delayMinutes = YukiSettings.autoFreezeDelay,
                isInteractive = YukiSystem.isInteractive(applicationContext),
                skipWhileCharging = isSkipWhileCharging(applicationContext),
            )
        ) {
            return Result.success() // Not stopping the AutoFreezeService here.
        }
        // The worker will run at some point. Then we'll stop the Service
        val checkedList = YukiData.checkedList.filter { !isSkipApp(applicationContext, it) }
        repeat(3) {
            val result = YukiAppManager.setListFrozen(true, checkedList.map { it.packageName })
            if (result.succeeded > 0) {
                app.setAutoFreezeService()
                return Result.success()
            }
        }
        // Nothing was frozen: let the service re-evaluate and stop itself when no eligible apps remain.
        app.setAutoFreezeService()
        return Result.success() // 3 tries failed -> stop WorkManager retries
    }

    private fun isSkipWhileCharging(context: Context): Boolean = YukiSettings.skipWhileCharging && YukiSystem.isCharging(context)

    private fun isSkipApp(
        context: Context,
        appInfo: YukiAppInfo,
    ): Boolean =
        YukiAppManager.isAppFrozen(appInfo.packageName) || (
            YukiSettings.skipForegroundApp &&
                YukiSystem.isForegroundApp(
                    context,
                    appInfo.packageName,
                )
        ) || (
            YukiSettings.skipNotifyingApp &&
                AutoFreezeService.instance?.activeNotifications?.any { it.packageName == appInfo.packageName } == true
        ) || appInfo.pinned
}

/**
 * Pure skip/freeze policy for the auto-freeze lifecycle. Kept free of Android and [YukiData]
 * dependencies so the timing rules can be unit-tested without a device or WorkManager.
 */
internal object AutoFreezeDecision {
    /**
     * Returns `true` when the worker must not freeze apps this run.
     *
     * - A lock-triggered run is ignored when the user disabled auto-freeze after lock.
     * - A lock-triggered run with a positive delay is ignored while the device is interactive:
     *   the delay is a "leave me alone" window, so an active screen cancels this run.
     * - Any run is ignored while charging when the user asked to skip charging.
     */
    fun shouldSkip(
        actionLock: Boolean,
        autoFreezeAfterLock: Boolean,
        delayMinutes: Float,
        isInteractive: Boolean,
        skipWhileCharging: Boolean,
    ): Boolean {
        val lockSkipped = actionLock && (!autoFreezeAfterLock || (delayMinutes > 0f && isInteractive))
        return lockSkipped || skipWhileCharging
    }
}
