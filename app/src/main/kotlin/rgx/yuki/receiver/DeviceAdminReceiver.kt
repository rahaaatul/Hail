package rgx.yuki.receiver

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import rgx.yuki.R
import rgx.yuki.utils.YukiPolicy

class DeviceAdminReceiver : DeviceAdminReceiver() {
    override fun onEnabled(
        context: Context,
        intent: Intent,
    ) {
        super.onEnabled(context, intent)
        YukiPolicy.enableBackupService()
        YukiPolicy.setOrganizationName(context.getString(R.string.app_name))
    }
}
