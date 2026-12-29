package com.whatsappisland.v24.core.installer

import android.app.Activity
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.whatsappisland.v24.data.ManagedPack
import com.whatsappisland.v24.data.SourceType
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.ZipInputStream

class PackageInstallEngine(private val context: Context) {
    val lastDownloadedNames = mutableMapOf<String, String>()


    fun canRequestPackageInstalls(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }

    fun openInstallUnknownAppsSettings(activity: Activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            activity.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                data = Uri.parse("package:${context.packageName}")
            })
        }
    }

    private fun resolveGitHubApkUrl(apiUrl: String): String {
        val conn = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15000
            readTimeout = 20000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "WhatsAppIsland-Android")
        }
        val body = conn.inputStream.bufferedReader().use { it.readText() }
        conn.disconnect()
        val json = JSONObject(body)
        val assets = json.optJSONArray("assets") ?: throw IllegalStateException("Tidak ada asset APK di rilis GitHub.")
        var fallbackUrl = ""
        for (i in 0 until assets.length()) {
            val item = assets.getJSONObject(i)
            val name = item.optString("name")
            val dl = item.optString("browser_download_url")
            if (name.endsWith(".apk", ignoreCase = true)) {
                if (name.contains("production", ignoreCase = true) || name.contains("vanilla", ignoreCase = true)) {
                    return dl
                }
                if (fallbackUrl.isEmpty()) fallbackUrl = dl
            }
        }
        if (fallbackUrl.isNotEmpty()) return fallbackUrl
        throw IllegalStateException("Asset .apk tidak ditemukan di rilis terbaru.")
    }

    private fun downloadToFile(urlString: String, target: File, onProgress: (Float) -> Unit) {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = true
            connectTimeout = 20000
            readTimeout = 60000
            setRequestProperty("User-Agent", "WhatsAppIsland-Android")
        }
        val total = conn.contentLengthLong.coerceAtLeast(1L)
        conn.inputStream.use { input ->
            target.outputStream().use { output ->
                val buf = ByteArray(64 * 1024)
                var read: Int
                var sum = 0L
                while (input.read(buf).also { read = it } != -1) {
                    output.write(buf, 0, read)
                    sum += read
                    onProgress((sum.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                }
            }
        }
        conn.disconnect()
    }

    private fun extractIfBundle(downloaded: File, workDir: File): List<File> {
        if (downloaded.name.endsWith(".apk", ignoreCase = true)) {
            return listOf(downloaded)
        }
        val extracted = mutableListOf<File>()
        downloaded.inputStream().use { raw ->
            ZipInputStream(raw).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    if (!entry.isDirectory && entry.name.endsWith(".apk", ignoreCase = true)) {
                        val outFile = File(workDir, File(entry.name).name)
                        outFile.outputStream().use { out -> zis.copyTo(out) }
                        extracted.add(outFile)
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
        }
        return if (extracted.isNotEmpty()) extracted else listOf(downloaded)
    }

    fun downloadAndInstallPack(pack: ManagedPack, onProgress: (Float) -> Unit): Result<String> {
        val workDir = File(context.cacheDir, "install_stage/${pack.id}").apply {
            deleteRecursively()
            mkdirs()
        }
        return try {
            onProgress(0.05f)
            val downloadUrl = when (pack.sourceType) {
                SourceType.GITHUB_API -> resolveGitHubApkUrl(pack.sourceUrl)
                SourceType.DIRECT_URL -> pack.sourceUrl
                SourceType.LOCAL_OR_CLONE -> return Result.failure(
                    IllegalStateException("Pilih file .apk/.apkm/.xapk lokal untuk ${pack.name}.")
                )
            }
            val ext = if (downloadUrl.contains(".xapk", true)) ".xapk"
            else if (downloadUrl.contains(".apkm", true)) ".apkm"
            else ".apk"
            val downloaded = File(workDir, "${pack.id}$ext")
            lastDownloadedNames[pack.id] = "${pack.name} (${downloaded.name})"
            downloadToFile(downloadUrl, downloaded) { p -> onProgress(0.05f + p * 0.55f) }
            val apkFiles = extractIfBundle(downloaded, workDir)
            installApkFilesSession(pack.id, pack.packageName, apkFiles) { p ->
                onProgress(0.60f + p * 0.40f)
            }
        } catch (e: Exception) {
            clearStageCache(pack.id)
            Result.failure(e)
        }
    }

    fun installFromLocalUri(pack: ManagedPack, uri: Uri, onProgress: (Float) -> Unit): Result<String> {
        val workDir = File(context.cacheDir, "install_stage/${pack.id}").apply {
            deleteRecursively()
            mkdirs()
        }
        return try {
            onProgress(0.15f)
            val name = uri.lastPathSegment?.lowercase() ?: "bundle.apk"
            val ext = when {
                name.endsWith(".apks") -> ".apks"
                name.endsWith(".xapk") -> ".xapk"
                name.endsWith(".apkm") -> ".apkm"
                name.endsWith(".zip") -> ".apks"
                else -> ".apk"
            }
            val localCopy = File(workDir, "${pack.id}$ext")
            lastDownloadedNames[pack.id] = uri.lastPathSegment?.substringAfterLast('/') ?: "${pack.name}$ext"
            context.contentResolver.openInputStream(uri)?.use { input ->
                localCopy.outputStream().use { out -> input.copyTo(out) }
            } ?: return Result.failure(IllegalStateException("Tidak bisa membaca file yang dipilih."))
            onProgress(0.45f)
            val apkFiles = extractIfBundle(localCopy, workDir)
            installApkFilesSession(pack.id, pack.packageName, apkFiles) { p ->
                onProgress(0.45f + p * 0.55f)
            }
        } catch (e: Exception) {
            clearStageCache(pack.id)
            Result.failure(e)
        }
    }

    private fun installApkFilesSession(
        packId: String,
        packageName: String,
        apkFiles: List<File>,
        onProgress: (Float) -> Unit
    ): Result<String> {
        return try {
            val installer = context.packageManager.packageInstaller
            val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
                setAppPackageName(packageName)
            }
            val sessionId = installer.createSession(params)
            val session = installer.openSession(sessionId)
            val totalBytes = apkFiles.sumOf { it.length() }.coerceAtLeast(1L)
            var written = 0L

            apkFiles.forEach { apk ->
                session.openWrite(apk.name, 0, apk.length()).use { out ->
                    apk.inputStream().use { input ->
                        val buf = ByteArray(64 * 1024)
                        var read: Int
                        while (input.read(buf).also { read = it } != -1) {
                            out.write(buf, 0, read)
                            written += read
                            onProgress((written.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f))
                        }
                    }
                    session.fsync(out)
                }
            }

            val cb = Intent(context, InstallStatusReceiver::class.java).apply { putExtra("pack_id", packId) }
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }
            val pi = PendingIntent.getBroadcast(context, sessionId, cb, flags)
            session.commit(pi.intentSender)
            session.close()
            Result.success("Sesi instalasi dikirim (${apkFiles.size} file).")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun downloadAndInstallCustomUrl(urlString: String, onProgress: (Float) -> Unit): Result<String> {
        val cleanUrl = urlString.trim()
        if (!cleanUrl.startsWith("http://") && !cleanUrl.startsWith("https://")) {
            return Result.failure(IllegalArgumentException("URL harus diawali http:// atau https://"))
        }
        val workDir = File(context.cacheDir, "install_stage/custom_url").apply {
            deleteRecursively()
            mkdirs()
        }
        return try {
            onProgress(0.05f)
            val ext = when {
                cleanUrl.contains(".apks", true) -> ".apks"
                cleanUrl.contains(".xapk", true) -> ".xapk"
                cleanUrl.contains(".apkm", true) -> ".apkm"
                else -> ".apk"
            }
            val downloaded = File(workDir, "custom_pkg$ext")
            lastDownloadedNames["custom_url"] = cleanUrl.substringAfterLast('/').ifBlank { "custom_pkg$ext" }
            downloadToFile(cleanUrl, downloaded) { p -> onProgress(0.05f + p * 0.55f) }
            val apkFiles = extractIfBundle(downloaded, workDir)
            val pkgName = apkFiles.firstOrNull()?.let { f ->
                context.packageManager.getPackageArchiveInfo(f.absolutePath, 0)?.packageName
            } ?: "com.whatsappisland.custom"
            installApkFilesSession("custom_url", pkgName, apkFiles) { p ->
                onProgress(0.60f + p * 0.40f)
            }
        } catch (e: Exception) {
            clearStageCache("custom_url")
            Result.failure(e)
        }
    }

    fun clearStageCache(packId: String? = null): Long {
        val target = if (packId != null) File(context.cacheDir, "install_stage/$packId")
        else File(context.cacheDir, "install_stage")
        val size = folderSize(target)
        target.deleteRecursively()
        return size
    }

    fun getStageCacheSizeMb(): Float =
        folderSize(File(context.cacheDir, "install_stage")).toFloat() / (1024f * 1024f)

    private fun folderSize(file: File): Long {
        if (!file.exists()) return 0L
        if (file.isFile) return file.length()
        return file.listFiles()?.sumOf { folderSize(it) } ?: 0L
    }
}
