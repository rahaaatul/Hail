package rgx.yuki.work

import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import rgx.yuki.YukiApi
import rgx.yuki.YukiApp.Companion.app
import rgx.yuki.YukiData
import rgx.yuki.YukiSettings
import java.util.concurrent.TimeUnit

object YukiWork {
    fun cancelWork(name: String) {
        if (WorkManager.isInitialized()) {
            WorkManager.getInstance(app).cancelUniqueWork(name)
        }
    }

    fun setAutoFreeze(screenOff: Boolean) {
        WorkManager.getInstance(app).enqueueUniqueWork(
            YukiApi.ACTION_FREEZE_ALL,
            ExistingWorkPolicy.REPLACE, // in case the old task has not been executed...
            OneTimeWorkRequestBuilder<AutoFreezeWorker>().run {
                // A positive delay means "wait for the user to leave the device alone": only then
                // is the worker postponed. A zero delay (or a screen-on trigger) runs immediately.
                if (screenOff && YukiSettings.autoFreezeDelay > 0f) {
                    setInitialDelay(YukiSettings.autoFreezeDelay.toLong(), TimeUnit.MINUTES)
                }
                setInputData(workDataOf(YukiData.ACTION_LOCK to screenOff))
                build()
            },
        )
    }
}
