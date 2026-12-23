package io.github.anshuly315.gunjan.expect

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.maxrave.domain.data.model.update.UpdateFile
import com.maxrave.logger.Logger
import io.github.anshuly315.gunjan.BuildKonfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.koin.mp.KoinPlatform.getKoin
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/** Only files attached to this project's own releases are ever downloaded. */
private const val OWN_FILES = "https://github.com/anshuly315/goonj/releases/download/"

actual fun updateFileFor(files: List<UpdateFile>): UpdateFile? =
    Build.SUPPORTED_ABIS.firstNotNullOfOrNull { abi ->
        files.firstOrNull { it.url.startsWith(OWN_FILES) && it.name.endsWith("-$abi.apk") }
    }

actual suspend fun downloadAndInstall(
    file: UpdateFile,
    onProgress: (Float) -> Unit,
): String? {
    val activity: AppCompatActivity = getKoin().get()
    if (!file.url.startsWith(OWN_FILES)) return "This update isn't from Goonj's own page"
    val apk = File(File(activity.cacheDir, "updates"), "goonj.apk")
    val problem =
        withContext(Dispatchers.IO) {
            try {
                // Kept from last time when the user had to go and allow installs first.
                if (!apk.exists() || apk.sha256() != file.sha256) {
                    apk.parentFile?.mkdirs()
                    download(file, apk, onProgress)
                }
                check(activity, apk, file)
            } catch (e: CancellationException) {
                apk.delete()
                throw e
            } catch (e: Exception) {
                Logger.w("AppUpdate", "Update failed: ${e::class.simpleName} ${e.message}")
                apk.delete()
                "The download didn't finish. Check your connection and try again"
            }
        }
    if (problem != null) return problem
    if (!activity.packageManager.canRequestPackageInstalls()) {
        activity.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, "package:${activity.packageName}".toUri()))
        return "Allow Goonj to install updates, come back and tap Install"
    }
    val uri = FileProvider.getUriForFile(activity, "${activity.packageName}.FileProvider", apk)
    activity.startActivity(
        Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK),
    )
    return null
}

private suspend fun download(
    file: UpdateFile,
    to: File,
    onProgress: (Float) -> Unit,
) {
    val connection = URL(file.url).openConnection() as HttpURLConnection
    connection.connectTimeout = 15_000
    connection.readTimeout = 30_000
    try {
        check(connection.responseCode == HttpURLConnection.HTTP_OK) { "HTTP ${connection.responseCode}" }
        val total = file.size.takeIf { it > 0 } ?: connection.contentLengthLong
        connection.inputStream.use { input ->
            to.outputStream().use { output ->
                val buffer = ByteArray(64 * 1024)
                var done = 0L
                var shown = -1
                while (true) {
                    kotlin.coroutines.coroutineContext.ensureActive()
                    val read = input.read(buffer)
                    if (read < 0) break
                    output.write(buffer, 0, read)
                    done += read
                    val percent = if (total > 0) (done * 100 / total).toInt() else 0
                    if (percent != shown) {
                        shown = percent
                        onProgress((percent / 100f).coerceIn(0f, 1f))
                    }
                }
            }
        }
    } finally {
        connection.disconnect()
    }
}

/**
 * The file has to match the checksum GitHub took of the upload. Android itself checks the signing
 * key: from build 127 that is a private one, so a copy signed with the old public key is refused.
 */
private fun check(
    context: Context,
    apk: File,
    file: UpdateFile,
): String? {
    if (apk.sha256() != file.sha256) {
        apk.delete()
        return "The download was damaged. Please try again"
    }
    val info = context.packageManager.getPackageArchiveInfo(apk.path, 0)
    if (info == null || info.packageName != context.packageName) {
        apk.delete()
        return "This file isn't a Goonj update"
    }
    return if (androidx.core.content.pm.PackageInfoCompat.getLongVersionCode(info) <= BuildKonfig.versionCode) "Goonj is up to date" else null
}

private fun File.sha256(): String {
    val digest = MessageDigest.getInstance("SHA-256")
    inputStream().use { input ->
        val buffer = ByteArray(64 * 1024)
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            digest.update(buffer, 0, read)
        }
    }
    return digest.digest().joinToString("") { "%02x".format(it) }
}
