package dev.petrsu.widgets.data

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import org.json.JSONObject

data class UpdateInfo(
    val latestVersion: String,
    val hasUpdate: Boolean,
    val notes: String,
    val apkUrl: String?,
    val releaseUrl: String,
)

object AppUpdater {
    const val CURRENT_VERSION = "3.5.0"
    private const val REPO = "Wasyliy/PetrSU.Widgets"
    private const val API_URL = "https://api.github.com/repos/$REPO/releases/latest"
    private const val PREFS = "petrsu_updater_v1"
    private const val KEY_NOTIFIED_VERSION = "notified_top_version"

    fun shouldShowTopNotificationOnce(context: Context, latestVersion: String): Boolean {
        if (latestVersion.isBlank()) return false
        val shown = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_NOTIFIED_VERSION, "") ?: ""
        return shown != latestVersion
    }

    fun markTopNotificationShown(context: Context, latestVersion: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_NOTIFIED_VERSION, latestVersion)
            .apply()
    }

    fun checkForUpdate(context: Context): UpdateInfo {
        val (body, _) = DirectNetwork.getTextBypassVpn(
            context = context,
            urlStr = API_URL,
            headers = mapOf("Accept" to "application/vnd.github+json"),
            timeoutMs = 9000,
        )
        val json = JSONObject(body)
        val tag = json.optString("tag_name", CURRENT_VERSION).removePrefix("v").trim()
        val notes = json.optString("body", "").take(300)
        val htmlUrl = json.optString("html_url", "https://github.com/$REPO/releases")
        var apkUrl: String? = null
        val assets = json.optJSONArray("assets")
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val a = assets.optJSONObject(i) ?: continue
                val name = a.optString("name", "")
                if (name.endsWith(".apk", ignoreCase = true)) {
                    apkUrl = a.optString("browser_download_url", "")
                    break
                }
            }
        }
        return UpdateInfo(
            latestVersion = tag,
            hasUpdate = compareVersions(tag, CURRENT_VERSION) > 0,
            notes = notes,
            apkUrl = apkUrl?.takeIf { it.isNotBlank() },
            releaseUrl = htmlUrl,
        )
    }

    fun startDownload(context: Context, info: UpdateInfo) {
        val url = info.apkUrl
        if (url.isNullOrBlank()) {
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(info.releaseUrl))) }
            return
        }
        val req = DownloadManager.Request(Uri.parse(url))
            .setTitle("PetrSU.Widgets ${info.latestVersion}")
            .setDescription("Загрузка обновления APK...")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "petrsu-widgets-${info.latestVersion}.apk")
        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
        dm?.enqueue(req)
    }

    private fun compareVersions(a: String, b: String): Int {
        val pa = a.split(".").map { it.toIntOrNull() ?: 0 }
        val pb = b.split(".").map { it.toIntOrNull() ?: 0 }
        for (i in 0 until maxOf(pa.size, pb.size)) {
            val va = pa.getOrElse(i) { 0 }
            val vb = pb.getOrElse(i) { 0 }
            if (va != vb) return va.compareTo(vb)
        }
        return 0
    }
}
