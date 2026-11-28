package com.zenfocus.pro.receiver

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

/**
 * Optional Device Admin Receiver for the Guard screen.
 * Never enabled automatically on launch so the user can always toggle it off and uninstall cleanly.
 */
class ZenFocusDeviceAdminReceiver : DeviceAdminReceiver() {

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Toast.makeText(
            context,
            "ZenFocus Pro Anti-Uninstall Guard enabled",
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        Toast.makeText(
            context,
            "ZenFocus Pro Anti-Uninstall Guard disabled — clean uninstall unlocked",
            Toast.LENGTH_SHORT
        ).show()
    }
}
