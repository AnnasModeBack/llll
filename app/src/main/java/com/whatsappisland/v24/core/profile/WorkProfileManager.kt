package com.whatsappisland.v24.core.profile

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.net.Uri
import android.os.Build
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import android.provider.Settings
import com.whatsappisland.v24.WorkProfileAdminReceiver

data class ProfileDiagnostics(
    val isAdminActive: Boolean,
    val isProfileOwner: Boolean,
    val hasWorkProfile: Boolean,
    val isPaused: Boolean,
    val isMdmManaged: Boolean,
    val statusLabel: String
)

class WorkProfileManager(private val context: Context) {
    private val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    private val userManager = context.getSystemService(Context.USER_SERVICE) as UserManager
    private val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
    val adminComponent = ComponentName(context, WorkProfileAdminReceiver::class.java)

    fun deactivateDeviceAdmin(): Result<String> = try {
        if (isDeviceAdminActive()) {
            dpm.removeActiveAdmin(adminComponent)
            Result.success("Izin Device Admin dimatikan.")
        } else {
            Result.success("Izin Device Admin sudah nonaktif.")
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun isDeviceAdminActive(): Boolean = try {
        dpm.isAdminActive(adminComponent)
    } catch (_: Exception) {
        false
    }

    fun isProfileOwner(): Boolean = try {
        dpm.isProfileOwnerApp(context.packageName)
    } catch (_: Exception) {
        false
    }

    fun getWorkUserHandle(): UserHandle? = try {
        val current = Process.myUserHandle()
        userManager.userProfiles.firstOrNull { it != current }
    } catch (_: Exception) {
        null
    }

    fun getDiagnostics(localPausedFlag: Boolean): ProfileDiagnostics {
        val admin = isDeviceAdminActive()
        val owner = isProfileOwner()
        val workUser = getWorkUserHandle()
        val hasWork = workUser != null || owner
        val mdm = !owner && dpm.activeAdmins.orEmpty().any { it.packageName != context.packageName }
        val paused = if (workUser != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            userManager.isQuietModeEnabled(workUser) || localPausedFlag
        } else {
            localPausedFlag
        }
        val label = when {
            mdm -> "Terdeteksi Admin IT / MDM Eksternal"
            hasWork && paused -> "Profil Kerja Dijeda"
            hasWork -> "Profil Kerja Aktif"
            admin -> "Admin Siap • Belum Ada Profil"
            else -> "Belum Dibuat"
        }
        return ProfileDiagnostics(admin, owner, hasWork, paused, mdm, label)
    }

    fun listWorkProfileApps(): List<com.whatsappisland.v24.data.InstalledWorkApp> {
        val workUser = getWorkUserHandle() ?: return emptyList()
        return try {
            launcherApps.getActivityList(null, workUser)
                .filter { it.applicationInfo.packageName != context.packageName }
                .distinctBy { it.applicationInfo.packageName }
                .map { info ->
                    com.whatsappisland.v24.data.InstalledWorkApp(
                        packageName = info.applicationInfo.packageName,
                        label = info.label?.toString() ?: info.applicationInfo.packageName,
                        isWorkBadge = true
                    )
                }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun isAppInstalledInWorkProfile(packageName: String): Boolean {
        val workUser = getWorkUserHandle() ?: return false
        return try {
            launcherApps.getActivityList(packageName, workUser).isNotEmpty()
        } catch (_: Exception) {
            false
        }
    }

    fun launchInWorkProfile(packageName: String): Result<String> {
        val workUser = getWorkUserHandle()
            ?: return Result.failure(IllegalStateException("Profil Kerja belum aktif."))
        return try {
            val activities = launcherApps.getActivityList(packageName, workUser)
            if (activities.isEmpty()) {
                Result.failure(IllegalStateException("Aplikasi belum terpasang di Profil Kerja."))
            } else {
                launcherApps.startMainActivity(activities.first().componentName, workUser, null, null)
                Result.success("Dibuka di dalam Profil Kerja.")
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun openAppInfoInWorkProfile(packageName: String): Result<String> {
        val workUser = getWorkUserHandle()
            ?: return Result.failure(IllegalStateException("Profil Kerja belum aktif."))
        return try {
            val activities = launcherApps.getActivityList(packageName, workUser)
            if (activities.isNotEmpty()) {
                launcherApps.startAppDetailsActivity(activities.first().componentName, workUser, null, null)
                Result.success("Info aplikasi dibuka.")
            } else {
                Result.failure(IllegalStateException("Aplikasi tidak ditemukan di Profil Kerja."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun buildAddDeviceAdminIntent(): Intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
        putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
        putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "Diperlukan untuk menyiapkan ruang clone Profil Kerja WhatsApp Island.")
    }

    fun buildProvisionManagedProfileIntent(): Intent {
        @Suppress("DEPRECATION")
        return Intent(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE).apply {
            putExtra(DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME, adminComponent)
            putExtra(DevicePolicyManager.EXTRA_PROVISIONING_SKIP_ENCRYPTION, true)
        }
    }

    fun toggleQuietMode(pause: Boolean): Boolean {
        val workUser = getWorkUserHandle() ?: return false
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                userManager.requestQuietModeEnabled(pause, workUser)
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }

    fun deleteWorkProfile(activity: Activity): Result<String> = try {
        if (isProfileOwner()) {
            dpm.wipeData(0)
            Result.success("Profil Kerja lama dihapus.")
        } else {
            activity.startActivity(Intent(Settings.ACTION_SYNC_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
            Result.success("Buka setelan Akun/Profil Kerja untuk menghapus profil lama.")
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun openUninstallFromWork(activity: Activity, packageName: String) {
        try {
            val intent = Intent(Intent.ACTION_DELETE, Uri.parse("package:$packageName")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            activity.startActivity(intent)
        } catch (_: Exception) {
        }
    }
}
