package rgx.yuki.utils

import android.content.ActivityNotFoundException
import android.content.Intent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import rgx.yuki.R
import rgx.yuki.YukiApp
import rgx.yuki.YukiAppManager
import rgx.yuki.YukiData
import rgx.yuki.YukiSettings
import rgx.yuki.utils.BatchResult

object AppActions {
    internal fun app(): YukiApp = YukiApp.app

    suspend fun ensureUnfrozen(packageName: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            if (Packages.getApplicationInfoOrNull(packageName) == null) {
                return@withContext Result.failure(
                    IllegalArgumentException(app().getString(R.string.action_app_unavailable, packageName)),
                )
            }
            if (YukiAppManager.isAppFrozen(packageName) && !YukiAppManager.setAppFrozen(packageName, false)) {
                return@withContext Result.failure(
                    IllegalStateException(app().getString(R.string.action_unfreeze_failed, packageName)),
                )
            }
            if (YukiAppManager.isAppFrozen(packageName)) {
                return@withContext Result.failure(
                    IllegalStateException(app().getString(R.string.action_unfreeze_failed, packageName)),
                )
            }
            Result.success(Unit)
        }

    suspend fun getLaunchIntent(packageName: String): Result<Intent> =
        withContext(Dispatchers.IO) {
            if (YukiSettings.workingMode == YukiData.MODE_ISLAND_HIDE) {
                IslandPolicy.ensureLaunchIntentExists(packageName)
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
                Result.success(YukiAppManager.setListFrozen(frozen, packages))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                Result.failure(e)
            }
        }
}
