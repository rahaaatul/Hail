package rgx.yuki.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import rgx.yuki.work.Work

class ScreenOffReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        if (intent.action == Intent.ACTION_SCREEN_OFF) {
            Work.setAutoFreeze(true)
        }
    }
}
