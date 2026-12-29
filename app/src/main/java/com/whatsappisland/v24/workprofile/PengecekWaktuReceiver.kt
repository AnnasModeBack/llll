package com.whatsappisland.v24.workprofile

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.whatsappisland.v24.data.IslandPrefs

class PengecekWaktuReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = IslandPrefs(context)
        if (prefs.licenseStatus == "trial" && prefs.remainingTrialHours() <= 0L) {
            prefs.licenseStatus = "expired"
            prefs.isActivated = false
        }
    }
}
