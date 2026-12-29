package com.whatsappisland.v24

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import android.Manifest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.whatsappisland.v24.core.installer.InstallEventBus
import com.whatsappisland.v24.core.installer.PackageInstallEngine
import com.whatsappisland.v24.core.profile.WorkProfileManager
import com.whatsappisland.v24.data.InstalledWorkApp
import com.whatsappisland.v24.data.IslandPrefs
import com.whatsappisland.v24.data.ManagedPack
import com.whatsappisland.v24.data.PackCatalog
import com.whatsappisland.v24.data.SourceType
import com.whatsappisland.v24.ui.home.IosHomeLauncher
import com.whatsappisland.v24.ui.installer.InstallerScreen
import com.whatsappisland.v24.ui.key.KeyActivationScreen
import com.whatsappisland.v24.ui.settings.ProfileSettingsScreen
import com.whatsappisland.v24.ui.theme.IconChat
import com.whatsappisland.v24.ui.theme.IconHome
import com.whatsappisland.v24.ui.theme.IconInstall
import com.whatsappisland.v24.ui.theme.IconSettings
import com.whatsappisland.v24.ui.theme.IconTheme
import com.whatsappisland.v24.ui.theme.IconTrash
import com.whatsappisland.v24.ui.theme.IslandThemes
import com.whatsappisland.v24.ui.wizard.WorkProfileWizard
import com.whatsappisland.v24.workprofile.PenjagaSesiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class RootScreen { KEY, WIZARD, MAIN }
private enum class DockTab { HOME, INSTALLER, SETTINGS }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            val svc = Intent(this, PenjagaSesiService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(svc)
            else startService(svc)
        } catch (_: Exception) {
        }
        val prefs = IslandPrefs(this)
        val profileManager = WorkProfileManager(this)
        val installEngine = PackageInstallEngine(this)

        setContent {
            WhatsAppIslandRoot(
                activity = this,
                prefs = prefs,
                profileManager = profileManager,
                installEngine = installEngine
            )
        }
    }
}

@Composable
private fun WhatsAppIslandRoot(
    activity: ComponentActivity,
    prefs: IslandPrefs,
    profileManager: WorkProfileManager,
    installEngine: PackageInstallEngine
) {
    var isDark by remember { mutableStateOf(prefs.isDarkTheme) }
    val colors = if (isDark) IslandThemes.Dark else IslandThemes.Light

    var rootScreen by remember {
        mutableStateOf(
            when {
                !prefs.isActivated -> RootScreen.KEY
                !prefs.wizardDone -> RootScreen.WIZARD
                else -> RootScreen.MAIN
            }
        )
    }
    var dockTab by remember { mutableStateOf(DockTab.HOME) }
    var diagnostics by remember { mutableStateOf(profileManager.getDiagnostics(prefs.isWorkProfilePaused)) }
    var isProvisioning by remember { mutableStateOf(false) }
    var wizardError by remember { mutableStateOf<String?>(null) }
    var cacheMb by remember { mutableFloatStateOf(installEngine.getStageCacheSizeMb()) }
    var pendingLocalPack by remember { mutableStateOf<ManagedPack?>(null) }

    val installedMap = remember {
        mutableStateMapOf<String, Boolean>().apply {
            PackCatalog.items.forEach { put(it.id, profileManager.isAppInstalledInWorkProfile(it.packageName)) }
        }
    }
    val progressMap = remember { mutableStateMapOf<String, Float>() }
    var workApps by remember { mutableStateOf<List<InstalledWorkApp>>(emptyList()) }
    val scope = rememberCoroutineScope()

    fun refreshAll() {
        diagnostics = profileManager.getDiagnostics(prefs.isWorkProfilePaused)
        cacheMb = installEngine.getStageCacheSizeMb()
        PackCatalog.items.forEach { installedMap[it.id] = profileManager.isAppInstalledInWorkProfile(it.packageName) }
        workApps = profileManager.listWorkProfileApps()
    }

    val adminLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        refreshAll()
    }

    val provisionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        isProvisioning = false
        refreshAll()
        if (diagnostics.hasWorkProfile) {
            prefs.wizardDone = true
            rootScreen = RootScreen.MAIN
        } else {
            wizardError = "Provisioning belum selesai atau diblokir kebijakan perangkat."
        }
    }

    val localApkPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val pack = pendingLocalPack ?: ManagedPack(
            id = "custom_url",
            name = "Custom APK/APKS",
            packageName = "com.whatsappisland.custom",
            sourceType = SourceType.LOCAL_OR_CLONE,
            sourceUrl = "",
            formatLabel = "APK/APKS",
            accentHex = 0xFF3B82F6,
            estSizeMb = 0f
        )
        pendingLocalPack = null
        if (uri != null) {
            scope.launch {
                progressMap[pack.id] = 0.1f
                val res = withContext(Dispatchers.IO) {
                    installEngine.installFromLocalUri(pack, uri) { p -> progressMap[pack.id] = p }
                }
                res.onFailure {
                    progressMap.remove(pack.id)
                    Toast.makeText(activity, it.message ?: "Gagal instal file lokal", Toast.LENGTH_LONG).show()
                }
                cacheMb = installEngine.getStageCacheSizeMb()
            }
        }
    }

    val storagePermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        localApkPicker.launch(arrayOf("*/*"))
    }


    DisposableEffect(Unit) {
        InstallEventBus.onStatusUpdate = { packId, _, msg ->
            progressMap.remove(packId)
            refreshAll()
            if (msg.isNotBlank()) Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show()
        }
        onDispose { InstallEventBus.onStatusUpdate = null }
    }

    fun startPackInstall(pack: ManagedPack) {
        if (!installEngine.canRequestPackageInstalls()) {
            installEngine.openInstallUnknownAppsSettings(activity)
            Toast.makeText(activity, "Izinkan Install unknown apps terlebih dahulu", Toast.LENGTH_SHORT).show()
            return
        }
        if (pack.sourceType == SourceType.LOCAL_OR_CLONE) {
            pendingLocalPack = pack
            localApkPicker.launch(arrayOf("*/*"))
            return
        }
        scope.launch {
            progressMap[pack.id] = 0.05f
            val res = withContext(Dispatchers.IO) {
                installEngine.downloadAndInstallPack(pack) { p -> progressMap[pack.id] = p }
            }
            res.onFailure {
                progressMap.remove(pack.id)
                Toast.makeText(activity, it.message ?: "Gagal download ${pack.name}", Toast.LENGTH_LONG).show()
            }
            cacheMb = installEngine.getStageCacheSizeMb()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("WhatsApp Island", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = colors.textPrimary)
                    Text(
                        diagnostics.statusLabel,
                        fontSize = 11.sp,
                        color = if (diagnostics.hasWorkProfile && !diagnostics.isPaused) colors.accent else colors.textSecondary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                            .clickable {
                                activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(prefs.adminChatUrl)))
                            }
                            .padding(8.dp)
                    ) { IconChat(tint = colors.textPrimary, size = 18.dp) }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                            .clickable {
                                isDark = !isDark
                                prefs.isDarkTheme = isDark
                            }
                            .padding(8.dp)
                    ) { IconTheme(isDark = isDark, tint = colors.textPrimary, size = 18.dp) }
                }
            }

            AnimatedContent(
                targetState = rootScreen,
                transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
                label = "root_nav",
                modifier = Modifier.weight(1f)
            ) { screen ->
                when (screen) {
                    RootScreen.KEY -> KeyActivationScreen(
                        colors = colors,
                        prefs = prefs,
                        onActivated = {
                            refreshAll()
                            rootScreen = RootScreen.WIZARD
                        }
                    )

                    RootScreen.WIZARD -> WorkProfileWizard(
                        colors = colors,
                        prefs = prefs,
                        diagnostics = diagnostics,
                        isProvisioning = isProvisioning,
                        errorMessage = wizardError,
                        onRequestAdmin = { adminLauncher.launch(profileManager.buildAddDeviceAdminIntent()) },
                        onStartProvisioning = {
                            wizardError = null
                            isProvisioning = true
                            provisionLauncher.launch(profileManager.buildProvisionManagedProfileIntent())
                        },
                        onResetOldProfile = {
                            prefs.resetProfileStateOnly()
                            profileManager.deleteWorkProfile(activity)
                            refreshAll()
                        },
                        onFinishToHome = {
                            refreshAll()
                            rootScreen = RootScreen.MAIN
                        }
                    )

                    RootScreen.MAIN -> Column(modifier = Modifier.fillMaxSize()) {
                        Box(modifier = Modifier.weight(1f)) {
                            when (dockTab) {
                                DockTab.HOME -> IosHomeLauncher(
                                    colors = colors,
                                    isPaused = prefs.isWorkProfilePaused,
                                    cacheMb = cacheMb,
                                    workApps = workApps,
                                    onTogglePause = { pause ->
                                        prefs.isWorkProfilePaused = pause
                                        profileManager.toggleQuietMode(pause)
                                        refreshAll()
                                    },
                                    onLaunchApp = { app ->
                                        profileManager.launchInWorkProfile(app.packageName).onFailure {
                                            Toast.makeText(activity, it.message, Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                )

                                DockTab.INSTALLER -> InstallerScreen(
                                    colors = colors,
                                    installedMap = installedMap,
                                    progressMap = progressMap,
                                    onInstallOne = { startPackInstall(it) },
                                    onInstallAllOnline = {
                                        PackCatalog.items
                                            .filter { it.sourceType != SourceType.LOCAL_OR_CLONE }
                                            .forEach { startPackInstall(it) }
                                    },
                                    onDownloadCustomUrl = { url ->
                                        if (!installEngine.canRequestPackageInstalls()) {
                                            installEngine.openInstallUnknownAppsSettings(activity)
                                            Toast.makeText(activity, "Izinkan Install unknown apps dulu", Toast.LENGTH_SHORT).show()
                                        } else {
                                            scope.launch {
                                                progressMap["custom_url"] = 0.05f
                                                val res = withContext(Dispatchers.IO) {
                                                    installEngine.downloadAndInstallCustomUrl(url) { p -> progressMap["custom_url"] = p }
                                                }
                                                res.onFailure {
                                                    progressMap.remove("custom_url")
                                                    Toast.makeText(activity, it.message ?: "Gagal download link", Toast.LENGTH_LONG).show()
                                                }
                                                cacheMb = installEngine.getStageCacheSizeMb()
                                            }
                                        }
                                    },
                                    onUploadCustomFile = {
                                        if (!installEngine.canRequestPackageInstalls()) {
                                            installEngine.openInstallUnknownAppsSettings(activity)
                                            Toast.makeText(activity, "Izinkan Install unknown apps dulu", Toast.LENGTH_SHORT).show()
                                        } else {
                                            pendingLocalPack = null
                                            val perms = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                arrayOf(
                                                    Manifest.permission.READ_MEDIA_IMAGES,
                                                    Manifest.permission.READ_MEDIA_VIDEO,
                                                    Manifest.permission.READ_MEDIA_AUDIO
                                                )
                                            } else {
                                                arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
                                            }
                                            storagePermLauncher.launch(perms)
                                        }
                                    },
                                    fileNameMap = installEngine.lastDownloadedNames,
                                    onDestroyWorkProfile = {
                                        prefs.resetProfileStateOnly()
                                        profileManager.deleteWorkProfile(activity)
                                        refreshAll()
                                        rootScreen = RootScreen.WIZARD
                                    }
                                )

                                DockTab.SETTINGS -> ProfileSettingsScreen(
                                    colors = colors,
                                    prefs = prefs,
                                    isAdminActive = diagnostics.isAdminActive,
                                    onToggleAdminAuto = { enable ->
                                        if (enable) {
                                            adminLauncher.launch(profileManager.buildAddDeviceAdminIntent())
                                        } else {
                                            profileManager.deactivateDeviceAdmin().onSuccess {
                                                Toast.makeText(activity, it, Toast.LENGTH_SHORT).show()
                                            }.onFailure {
                                                Toast.makeText(activity, it.message ?: "Gagal mematikan Admin", Toast.LENGTH_LONG).show()
                                            }
                                            refreshAll()
                                        }
                                    },
                                    onTogglePause = { pause ->
                                        prefs.isWorkProfilePaused = pause
                                        profileManager.toggleQuietMode(pause)
                                        refreshAll()
                                    },
                                    onClearCache = {
                                        installEngine.clearStageCache()
                                        refreshAll()
                                        Toast.makeText(activity, "Cache download dibersihkan", Toast.LENGTH_SHORT).show()
                                    },
                                    onResetProfile = {
                                        prefs.resetProfileStateOnly()
                                        profileManager.deleteWorkProfile(activity)
                                        refreshAll()
                                        rootScreen = RootScreen.WIZARD
                                    }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 12.dp)
                                .clip(RoundedCornerShape(28.dp))
                                .background(colors.surfaceElevated)
                                .border(1.dp, colors.border, RoundedCornerShape(28.dp))
                                .padding(vertical = 10.dp, horizontal = 20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.clickable { dockTab = DockTab.HOME }.padding(6.dp)) {
                                IconHome(tint = if (dockTab == DockTab.HOME) colors.accent else colors.textSecondary)
                            }
                            Box(modifier = Modifier.clickable { dockTab = DockTab.INSTALLER }.padding(6.dp)) {
                                IconInstall(tint = if (dockTab == DockTab.INSTALLER) colors.accent else colors.textSecondary)
                            }
                            Box(modifier = Modifier.clickable { dockTab = DockTab.SETTINGS }.padding(6.dp)) {
                                IconSettings(tint = if (dockTab == DockTab.SETTINGS) colors.accent else colors.textSecondary)
                            }
                            Box(modifier = Modifier.clickable {
                                installEngine.clearStageCache()
                                refreshAll()
                                Toast.makeText(activity, "Cache dibersihkan", Toast.LENGTH_SHORT).show()
                            }.padding(6.dp)) {
                                IconTrash(tint = colors.danger)
                            }
                        }
                    }
                }
            }
        }
    }
}
