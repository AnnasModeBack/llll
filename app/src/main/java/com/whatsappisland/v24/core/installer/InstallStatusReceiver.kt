package com.whatsappisland.v24.core.installer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller

object InstallEventBus {
    var onStatusUpdate: ((packId: String, status: Int, message: String) -> Unit)? = null
}

class InstallStatusReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val packId = intent.getStringExtra("pack_id") ?: "unknown"
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
        val message = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE) ?: ""

        if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            val confirmIntent = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(Intent.EXTRA_INTENT)
            }
            confirmIntent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (confirmIntent != null) {
                context.startActivity(confirmIntent)
            }
        }
        InstallEventBus.onStatusUpdate?.invoke(packId, status, message)
    }
}
