package rgx.yuki.receiver

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import rgx.yuki.R
import rgx.yuki.utils.Policy

class DeviceAdminReceiver : DeviceAdminReceiver() {
    override fun onEnabled(
        context: Context,
        intent: Intent,
    ) {
        super.onEnabled(context, intent)
        Policy.enableBackupService()
        Policy.setOrganizationName(context.getString(R.string.app_name))
    }
}
