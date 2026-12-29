package com.whatsappisland.v24.data

import android.content.Context

enum class SourceType { GITHUB_API, DIRECT_URL, LOCAL_OR_CLONE }

data class ManagedPack(
    val id: String,
    val name: String,
    val packageName: String,
    val sourceType: SourceType,
    val sourceUrl: String,
    val formatLabel: String,
    val accentHex: Long,
    val estSizeMb: Float
)

data class InstalledWorkApp(
    val packageName: String,
    val label: String,
    val isWorkBadge: Boolean = true
)

object PackCatalog {
    val items = listOf(
        ManagedPack(
            id = "proton_vpn",
            name = "Proton VPN",
            packageName = "ch.protonvpn.android",
            sourceType = SourceType.DIRECT_URL,
            sourceUrl = "https://github.com/ProtonVPN/android-app/releases/download/5.22.38.0/ProtonVPN-5.22.38.0.605223800.-production-vanilla-direct-release.apk",
            formatLabel = "DIRECT APK",
            accentHex = 0xFF8B5CF6,
            estSizeMb = 48.0f
        ),
        ManagedPack(
            id = "super_proxy",
            name = "Super Proxy",
            packageName = "com.scheler.superproxy",
            sourceType = SourceType.DIRECT_URL,
            sourceUrl = "https://cdn.apkba.com/apks/apps/super-proxy/3.2.2/super_proxy_3.2.2.xapk",
            formatLabel = "XAPK",
            accentHex = 0xFF3B82F6,
            estSizeMb = 14.2f
        ),
        ManagedPack(
            id = "wa_biz",
            name = "WhatsApp Business",
            packageName = "com.whatsapp.w4b",
            sourceType = SourceType.LOCAL_OR_CLONE,
            sourceUrl = "",
            formatLabel = "APK / APKS",
            accentHex = 0xFF25D366,
            estSizeMb = 68.4f
        ),
        ManagedPack(
            id = "nord_vpn",
            name = "NordVPN",
            packageName = "com.nordvpn.android",
            sourceType = SourceType.LOCAL_OR_CLONE,
            sourceUrl = "",
            formatLabel = "APK / APKS",
            accentHex = 0xFF0EA5E9,
            estSizeMb = 58.9f
        )
    )
}

class IslandPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("whatsapp_island_ios_vault", Context.MODE_PRIVATE)

    var licenseKey: String
        get() = prefs.getString("license_key", "") ?: ""
        set(value) = prefs.edit().putString("license_key", value.trim()).apply()

    var licenseStatus: String
        get() = prefs.getString("license_status", "trial") ?: "trial"
        set(value) = prefs.edit().putString("license_status", value).apply()

    var isActivated: Boolean
        get() = prefs.getBoolean("is_activated", false)
        set(value) = prefs.edit().putBoolean("is_activated", value).apply()

    var trialStartMs: Long
        get() = prefs.getLong("trial_start_ms", 0L)
        set(value) = prefs.edit().putLong("trial_start_ms", value).apply()

    var wizardDone: Boolean
        get() = prefs.getBoolean("wizard_done", false)
        set(value) = prefs.edit().putBoolean("wizard_done", value).apply()

    var isDarkTheme: Boolean
        get() = prefs.getBoolean("is_dark_theme", true)
        set(value) = prefs.edit().putBoolean("is_dark_theme", value).apply()

    var isWorkProfilePaused: Boolean
        get() = prefs.getBoolean("work_profile_paused", false)
        set(value) = prefs.edit().putBoolean("work_profile_paused", value).apply()

    var crossProfileContacts: Boolean
        get() = prefs.getBoolean("cross_profile_contacts", true)
        set(value) = prefs.edit().putBoolean("cross_profile_contacts", value).apply()

    var crossProfileCalendar: Boolean
        get() = prefs.getBoolean("cross_profile_calendar", false)
        set(value) = prefs.edit().putBoolean("cross_profile_calendar", value).apply()

    var adminChatUrl: String
        get() = prefs.getString("admin_chat_url", "https://t.me/gfsolah") ?: "https://t.me/gfsolah"
        set(value) = prefs.edit().putString("admin_chat_url", value.trim()).apply()

    fun remainingTrialHours(): Long {
        if (trialStartMs == 0L) return 72L
        val elapsedHours = (System.currentTimeMillis() - trialStartMs) / (1000L * 60L * 60L)
        return (72L - elapsedHours).coerceAtLeast(0L)
    }

    fun activateKey(key: String) {
        val clean = key.trim()
        licenseKey = clean
        isActivated = true
        if (clean.contains("TRIAL", ignoreCase = true) || clean.isEmpty()) {
            licenseStatus = "trial"
            if (trialStartMs == 0L) trialStartMs = System.currentTimeMillis()
        } else {
            licenseStatus = "active"
        }
    }

    fun resetProfileStateOnly() {
        wizardDone = false
        isWorkProfilePaused = false
    }
}
