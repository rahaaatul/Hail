package rgx.yuki.utils

import android.content.ActivityNotFoundException
import android.content.Intent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import rgx.yuki.AppManager
import rgx.yuki.BatchResult
import rgx.yuki.R
import rgx.yuki.YukiApp
import rgx.yuki.YukiData
import rgx.yuki.YukiSettings

object AppActions {
    internal fun app(): YukiApp = YukiApp.app

    suspend fun ensureUnfrozen(packageName: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            if (YukiPackages.getApplicationInfoOrNull(packageName) == null) {
                return@withContext Result.failure(
                    IllegalArgumentException(app().getString(R.string.action_app_unavailable, packageName)),
                )
            }
            if (AppManager.isAppFrozen(packageName) && !AppManager.setAppFrozen(packageName, false)) {
                return@withContext Result.failure(
                    IllegalStateException(app().getString(R.string.action_unfreeze_failed, packageName)),
                )
            }
            if (AppManager.isAppFrozen(packageName)) {
                return@withContext Result.failure(
                    IllegalStateException(app().getString(R.string.action_unfreeze_failed, packageName)),
                )
            }
            Result.success(Unit)
        }

    suspend fun getLaunchIntent(packageName: String): Result<Intent> =
        withContext(Dispatchers.IO) {
            if (YukiSettings.workingMode == YukiData.MODE_ISLAND_HIDE) {
                YukiIsland.ensureLaunchIntentExists(packageName)
            }
            val launchIntent =
                app().packageManager.getLaunchIntentForPackage(packageName)
                    ?: return@withContext Result.failure(
                        ActivityNotFoundException(app().getString(R.string.activity_not_found)),
                    )
            app().setAutoFreezeService()
            Result.success(launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }

    @Suppress("TooGenericExceptionCaught")
    suspend fun freezePackages(
        frozen: Boolean,
        packages: List<String>,
    ): Result<BatchResult> =
        withContext(Dispatchers.IO) {
            try {
                Result.success(AppManager.setListFrozen(frozen, packages))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                Result.failure(e)
            }
        }
}
