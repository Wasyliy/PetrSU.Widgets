package dev.petrsu.widgets.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import java.net.HttpURLConnection
import java.net.URL

/**
 * Сетевой клиент с автоматическим обходом VPN для сервисов ПетрГУ.
 * Если на телефоне включён VPN, Android сохраняет физический интерфейс (Wi-Fi / 4G)
 * без флага NET_CAPABILITY_VPN — мы пробуем открыть соединение напрямую через него,
 * а при режиме "Блокировать без VPN" автоматически откатываемся на стандартный маршрут.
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
            setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) PetrSUWidgets/3.1")
            for ((k, v) in headers) setRequestProperty(k, v)
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) throw IllegalStateException("HTTP $code")
            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val setCookies = conn.headerFields["Set-Cookie"] ?: conn.headerFields["set-cookie"] ?: emptyList()
            return body to setCookies
        } finally {
            conn.disconnect()
        }
    }
}
