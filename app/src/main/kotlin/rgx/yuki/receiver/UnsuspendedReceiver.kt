package rgx.yuki.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import rgx.yuki.YukiApp.Companion.app
import rgx.yuki.utils.ShizukuPolicy.setAppRestricted
import rgx.yuki.utils.Target

class UnsuspendedReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        if (intent.action == ACTION_PACKAGE_UNSUSPENDED_MANUALLY) {
            runCatching {
                if (Target.P) {
                    setAppRestricted(
                        intent.getStringExtra(Intent.EXTRA_PACKAGE_NAME)!!,
                        false,
                    )
                }
                app.setAutoFreezeService()
            }.onFailure { }
        }
    }

    companion object {
        private const val ACTION_PACKAGE_UNSUSPENDED_MANUALLY =
            "android.intent.action.PACKAGE_UNSUSPENDED_MANUALLY"
    }
}
