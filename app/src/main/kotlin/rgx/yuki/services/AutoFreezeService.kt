package rgx.yuki.services

import android.app.PendingIntent
import android.content.Intent
import android.content.IntentFilter
import android.service.notification.NotificationListenerService
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import rgx.yuki.R
import rgx.yuki.YukiApi
import rgx.yuki.YukiData
import rgx.yuki.YukiSettings
import rgx.yuki.receiver.ScreenOffReceiver

class AutoFreezeService : NotificationListenerService() {
    private val channelID = javaClass.simpleName
    private val lockReceiver by lazy { ScreenOffReceiver() }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int,
    ): Int {
        if (!YukiSettings.autoFreezeAfterLock) {
            stopSelf()
            return START_NOT_STICKY
        }
        createNotificationChannel()
        val freezeAuto =
            PendingIntent.getActivity(
                applicationContext,
                0,
                Intent(YukiApi.ACTION_FREEZE_AUTO),
                PendingIntent.FLAG_IMMUTABLE,
            )
        val notification =
            NotificationCompat
                .Builder(this, channelID)
                .setContentTitle(getString(R.string.auto_freeze_notification_title))
                .setSmallIcon(R.drawable.ic_round_frozen)
                .addAction(R.drawable.ic_round_frozen, getString(R.string.auto_freeze), freezeAuto)
        if (YukiData.checkedList.any { it.pinned }) {
            val freezeUnpinned =
                PendingIntent.getActivity(
                    applicationContext,
                    0,
                    Intent(YukiApi.ACTION_FREEZE_NON_WHITELISTED),
                    PendingIntent.FLAG_IMMUTABLE,
                )
            notification.addAction(
                R.drawable.ic_round_frozen,
                getString(R.string.action_freeze_unpinned),
                freezeUnpinned,
            )
        }
        startForeground(FOREGROUND_NOTIFICATION_ID, notification.build())
        return START_STICKY
    }

    private fun createNotificationChannel() {
        val name = getString(R.string.auto_freeze)
        val importance = NotificationManagerCompat.IMPORTANCE_LOW
        val channel = NotificationChannelCompat.Builder(channelID, importance).setName(name).build()
        // Register the channel with the system
        NotificationManagerCompat.from(this).createNotificationChannel(channel)
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        registerScreenReceiver()
    }

    private fun registerScreenReceiver() {
        registerReceiver(lockReceiver, IntentFilter(Intent.ACTION_SCREEN_OFF))
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
        unregisterReceiver(lockReceiver)
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
    }

    companion object {
        private const val FOREGROUND_NOTIFICATION_ID = 100

        @Volatile
        var instance: AutoFreezeService? = null
            private set
    }
}
