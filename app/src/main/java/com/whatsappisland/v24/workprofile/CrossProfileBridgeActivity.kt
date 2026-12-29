package com.whatsappisland.v24.workprofile

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.whatsappisland.v24.MainActivity

class CrossProfileBridgeActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        when (intent?.action) {
            "com.whatsappisland.v24.action.WIPE_WORK_PROFILE" -> {
                startActivity(Intent(this, MainActivity::class.java).apply {
                    action = intent.action
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                })
            }
        }
        finish()
    }
}
