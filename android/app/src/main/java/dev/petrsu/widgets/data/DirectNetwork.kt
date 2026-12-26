package dev.petrsu.widgets.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

/**
 * Сетевой клиент с автоматическим обходом VPN для сервисов ПетрГУ и облачной синхронизации.
 * Если на телефоне включён VPN, Android сохраняет физический интерфейс (Wi-Fi / 4G)
 * без флага NET_CAPABILITY_VPN — мы пробуем маршрут и при ошибке откатываемся на альтернативный.
 */
object DirectNetwork {
    private fun findNonVpnNetwork(context: Context?): Network? {
        if (context == null) return null
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return null
        @Suppress("DEPRECATION")
        val networks = cm.allNetworks
        var cellular: Network? = null
        for (net in networks) {
            val caps = cm.getNetworkCapabilities(net) ?: continue
            val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            val notVpn = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)
            if (hasInternet && notVpn) {
                if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) return net
                if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) cellular = net
            }
        }
        return cellular
    }

    fun openConnection(context: Context?, urlStr: String): HttpURLConnection {
        val url = URL(urlStr)
        val directNet = findNonVpnNetwork(context)
        if (directNet != null) {
            val directConn = runCatching { directNet.openConnection(url) as HttpURLConnection }.getOrNull()
            if (directConn != null) return directConn
        }
        return url.openConnection() as HttpURLConnection
    }

    fun getTextBypassVpn(
        context: Context?,
        urlStr: String,
        headers: Map<String, String> = emptyMap(),
        timeoutMs: Int = 10000,
    ): Pair<String, List<String>> {
        val directNet = findNonVpnNetwork(context)
        if (directNet != null) {
            val res = runCatching { executeGet(directNet.openConnection(URL(urlStr)) as HttpURLConnection, headers, timeoutMs) }.getOrNull()
            if (res != null) return res
        }
        return executeGet(URL(urlStr).openConnection() as HttpURLConnection, headers, timeoutMs)
    }

    fun postJsonWithFallback(
        context: Context?,
        urlStr: String,
        jsonBody: String,
        headers: Map<String, String> = emptyMap(),
        timeoutMs: Int = 10000,
    ): String {
        val url = URL(urlStr)
        val firstAttempt = runCatching {
            executePostJson(url.openConnection() as HttpURLConnection, jsonBody, headers, timeoutMs)
        }
        if (firstAttempt.isSuccess) return firstAttempt.getOrThrow()
        val firstEx = firstAttempt.exceptionOrNull()
        // Если сервер ответил осмысленной HTTP-ошибкой (400/403/429), не дублируем запрос
        if (firstEx is ApiHttpException) throw firstEx

        val directNet = findNonVpnNetwork(context)
        if (directNet != null) {
            return executePostJson(directNet.openConnection(url) as HttpURLConnection, jsonBody, headers, timeoutMs)
        }
        throw firstEx ?: IllegalStateException("Сервер недоступен")
    }

    class ApiHttpException(val code: Int, message: String) : IllegalStateException(message)

    private fun executeGet(
        conn: HttpURLConnection,
        headers: Map<String, String>,
        timeoutMs: Int,
    ): Pair<String, List<String>> {
        conn.apply {
            requestMethod = "GET"
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) PetrSUWidgets/3.5")
            for ((k, v) in headers) setRequestProperty(k, v)
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) throw ApiHttpException(code, "HTTP $code")
            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val setCookies = conn.headerFields["Set-Cookie"] ?: conn.headerFields["set-cookie"] ?: emptyList()
            return body to setCookies
        } finally {
            conn.disconnect()
        }
    }

    private fun executePostJson(
        conn: HttpURLConnection,
        jsonBody: String,
        headers: Map<String, String>,
        timeoutMs: Int,
    ): String {
        conn.apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) PetrSUWidgets/3.5")
            for ((k, v) in headers) if (v.isNotBlank()) setRequestProperty(k, v)
        }
        try {
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(jsonBody) }
            val code = conn.responseCode
            if (code in 200..299) {
                return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            }
            val errRaw = conn.errorStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
            val cleanErr = runCatching { JSONObject(errRaw).optString("error", "") }.getOrDefault("")
                .ifBlank { "Ошибка сервера ($code)" }
            throw ApiHttpException(code, cleanErr)
        } finally {
            conn.disconnect()
        }
    }
}
