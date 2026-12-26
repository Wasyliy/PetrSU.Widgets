package dev.petrsu.widgets.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Двухрежимный сетевой клиент:
 * 1) getTextBypassVpn — для серверов ПетрГУ (petrsu.egipti.com, student.petrsu.ru):
 *    при включённом VPN запрашивает физический интерфейс (Wi-Fi / 4G с NET_CAPABILITY_NOT_VPN)
 *    с коротким таймаутом, чтобы обойти зарубежный IP VPN и не зависать при строгом kill-switch.
 * 2) getTextCloud / requestCloud — для глобальных HTTPS-443 сервисов (wasy.is-a.dev, GitHub, ntfy.sh):
 *    идёт в первую очередь через активный маршрут (включая VPN!), а при сбое пробует физическую сеть.
 */
object DirectNetwork {
    class ApiHttpException(val code: Int, message: String) : IllegalStateException(message)

    @Volatile
    private var requestedDirectNetwork: Network? = null
    private val callbackRegistered = AtomicBoolean(false)

    fun isVpnActive(context: Context?): Boolean {
        if (context == null) return false
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val activeCaps = runCatching { cm.getNetworkCapabilities(cm.activeNetwork) }.getOrNull()
        if (activeCaps?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true) return true
        @Suppress("DEPRECATION")
        return runCatching {
            cm.allNetworks.any { net ->
                cm.getNetworkCapabilities(net)?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true
            }
        }.getOrDefault(false)
    }

    private fun ensureDirectNetworkCallback(context: Context) {
        if (!callbackRegistered.compareAndSet(false, true)) return
        val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
        runCatching {
            val req = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .addCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)
                .build()
            cm.requestNetwork(
                req,
                object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) {
                        requestedDirectNetwork = network
                    }

                    override fun onLost(network: Network) {
                        if (requestedDirectNetwork == network) requestedDirectNetwork = null
                    }
                },
            )
        }
    }

    private fun findNonVpnNetwork(context: Context?): Network? {
        if (context == null) return null
        ensureDirectNetworkCallback(context)
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return null

        val reqNet = requestedDirectNetwork
        if (reqNet != null) {
            val caps = runCatching { cm.getNetworkCapabilities(reqNet) }.getOrNull()
            if (caps != null &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)
            ) {
                return reqNet
            }
        }

        @Suppress("DEPRECATION")
        val networks = runCatching { cm.allNetworks }.getOrNull() ?: return null
        var validatedCell: Network? = null
        var fallbackNet: Network? = null
        for (net in networks) {
            val caps = cm.getNetworkCapabilities(net) ?: continue
            val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            val notVpn = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)
            val validated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            if (hasInternet && notVpn) {
                if (validated && caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) return net
                if (validated && caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) validatedCell = net
                if (fallbackNet == null && (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR))) {
                    fallbackNet = net
                }
            }
        }
        return validatedCell ?: fallbackNet
    }

    /**
     * Для серверов ПетрГУ: при активном VPN пробует физический интерфейс в обход VPN с быстрым таймаутом.
     */
    fun getTextBypassVpn(
        context: Context?,
        urlStr: String,
        headers: Map<String, String> = emptyMap(),
        timeoutMs: Int = 8000,
    ): Pair<String, List<String>> {
        val url = URL(urlStr)
        val vpnOn = isVpnActive(context)
        if (vpnOn) {
            val directNet = findNonVpnNetwork(context)
            if (directNet != null) {
                val fastConnect = minOf(timeoutMs, 2400)
                val fastRead = minOf(timeoutMs, 4500)
                val res = runCatching {
                    executeGet(directNet.openConnection(url) as HttpURLConnection, headers, fastConnect, fastRead)
                }.getOrNull()
                if (res != null) return res
            }
            val vpnConnect = minOf(timeoutMs, 3000)
            return executeGet(url.openConnection() as HttpURLConnection, headers, vpnConnect, minOf(timeoutMs, 4500))
        }
        return executeGet(url.openConnection() as HttpURLConnection, headers, timeoutMs, timeoutMs)
    }

    /**
     * Для облачных зеркал (wasy.is-a.dev, GitHub API/Raw, ntfy.sh):
     * сначала идёт через активную сеть (включая VPN!), а при сетевой ошибке пробует физический интерфейс.
     */
    fun getTextCloud(
        context: Context?,
        urlStr: String,
        headers: Map<String, String> = emptyMap(),
        timeoutMs: Int = 8000,
    ): Pair<String, List<String>> {
        val url = URL(urlStr)
        val first = runCatching {
            executeGet(url.openConnection() as HttpURLConnection, headers, timeoutMs, timeoutMs)
        }
        if (first.isSuccess) return first.getOrThrow()
        val ex = first.exceptionOrNull()
        if (ex is ApiHttpException) throw ex

        val directNet = findNonVpnNetwork(context)
        if (directNet != null) {
            return executeGet(directNet.openConnection(url) as HttpURLConnection, headers, minOf(timeoutMs, 3500), timeoutMs)
        }
        throw ex ?: IllegalStateException("Нет соединения с облаком")
    }

    /**
     * Отправка POST / PUT запросов в облачные сервисы (ntfy.sh, GitHub Device OAuth, GitHub Contents API)
     * по стандартному HTTPS порту 443.
     */
    fun requestCloud(
        context: Context?,
        method: String,
        urlStr: String,
        body: String? = null,
        contentType: String = "application/json; charset=UTF-8",
        headers: Map<String, String> = emptyMap(),
        timeoutMs: Int = 10000,
    ): String {
        val url = URL(urlStr)
        val first = runCatching {
            executeWrite(url.openConnection() as HttpURLConnection, method, body, contentType, headers, timeoutMs)
        }
        if (first.isSuccess) return first.getOrThrow()
        val ex = first.exceptionOrNull()
        if (ex is ApiHttpException) throw ex

        val directNet = findNonVpnNetwork(context)
        if (directNet != null) {
            return executeWrite(directNet.openConnection(url) as HttpURLConnection, method, body, contentType, headers, timeoutMs)
        }
        throw ex ?: IllegalStateException("Сервер временно недоступен")
    }

    private fun executeGet(
        conn: HttpURLConnection,
        headers: Map<String, String>,
        connectTimeoutMs: Int,
        readTimeoutMs: Int,
    ): Pair<String, List<String>> {
        conn.apply {
            requestMethod = "GET"
            connectTimeout = connectTimeoutMs
            readTimeout = readTimeoutMs
            instanceFollowRedirects = true
            useCaches = false
            setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) PetrSUWidgets/3.5.1")
            for ((k, v) in headers) if (v.isNotBlank()) setRequestProperty(k, v)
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

    private fun executeWrite(
        conn: HttpURLConnection,
        method: String,
        body: String?,
        contentType: String,
        headers: Map<String, String>,
        timeoutMs: Int,
    ): String {
        conn.apply {
            requestMethod = method
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            useCaches = false
            setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) PetrSUWidgets/3.5.1")
            for ((k, v) in headers) if (v.isNotBlank()) setRequestProperty(k, v)
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", contentType)
            }
        }
        try {
            if (body != null) {
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(body) }
            }
            val code = conn.responseCode
            if (code in 200..299) {
                return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            }
            val errRaw = conn.errorStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
            val cleanErr = runCatching {
                val j = JSONObject(errRaw)
                j.optString("error", "").ifBlank { j.optString("message", "") }
            }.getOrDefault("").ifBlank { "HTTP $code" }
            throw ApiHttpException(code, cleanErr)
        } finally {
            conn.disconnect()
        }
    }
}
