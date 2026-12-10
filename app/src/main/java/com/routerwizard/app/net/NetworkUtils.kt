package com.routerwizard.app.net

import android.content.Context
import android.net.ConnectivityManager
import android.net.wifi.WifiManager
import com.routerwizard.app.data.RouterBrands
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URL

data class NetworkInfo(
    val ssid: String?,
    val localIp: String?,
    val gateway: String?,
)

data class RouterHost(
    val ip: String,
    val title: String?,
    val server: String?,
    val brand: String?,
    val ports: List<Int>,
)

object NetworkUtils {

    /** Информация о текущем Wi-Fi/ethernet подключении и шлюзе по умолчанию. */
    fun networkInfo(context: Context): NetworkInfo {
        val gateway: String?
        val localIp: String?
        val cm = context.getSystemService(ConnectivityManager::class.java)
        val linkProperties = cm?.activeNetwork?.let { cm.getLinkProperties(it) }
        gateway = linkProperties?.routes
            ?.firstOrNull { it.isDefaultRoute && it.gateway is Inet4Address }
            ?.gateway
            ?.hostAddress
        localIp = linkProperties?.linkAddresses
            ?.firstOrNull { it.address is Inet4Address && !it.address.isLoopbackAddress }
            ?.address
            ?.hostAddress
        return NetworkInfo(ssid = wifiSsid(context), localIp = localIp, gateway = gateway)
    }

    @Suppress("DEPRECATION")
    private fun wifiSsid(context: Context): String? = try {
        val wm = context.applicationContext.getSystemService(WifiManager::class.java)
        wm?.connectionInfo?.ssid
            ?.trim('"')
            ?.takeIf { it.isNotBlank() && it != "<unknown ssid>" }
    } catch (e: SecurityException) {
        null
    }

    /**
     * Сканирует адреса 1..254 в подсети /24 шлюза и ищет устройства
     * с открытыми веб-портами 80/443. Возвращает найденные хосты.
     */
    suspend fun scanSubnet(
        gateway: String,
        onProgress: (done: Int, total: Int) -> Unit,
    ): List<RouterHost> = withContext(Dispatchers.IO) {
        val base = gateway.substringBeforeLast('.', missingDelimiterValue = "")
        if (base.isEmpty()) return@withContext emptyList()

        val total = 254
        var done = 0
        val lock = Any()
        val found = ArrayList<RouterHost>()
        val semaphore = Semaphore(48)

        coroutineScope {
            (1..254).map { host ->
                async(Dispatchers.IO) {
                    semaphore.withPermit {
                        val ip = "$base.$host"
                        val ports = ArrayList<Int>(2)
                        if (isPortOpen(ip, 80)) ports.add(80)
                        if (isPortOpen(ip, 443)) ports.add(443)

                        if (ports.isNotEmpty()) {
                            val page = fetchPage(ip, preferHttp = 80 in ports)
                            val haystack = listOfNotNull(page?.first, page?.second)
                                .joinToString(" ")
                                .lowercase()
                            val brand = RouterBrands.detect(haystack)
                            synchronized(lock) {
                                found.add(
                                    RouterHost(
                                        ip = ip,
                                        title = page?.first,
                                        server = page?.second,
                                        brand = brand,
                                        ports = ports,
                                    )
                                )
                            }
                        }

                        val current = synchronized(lock) {
                            done += 1
                            done
                        }
                        onProgress(current, total)
                    }
                }
            }.awaitAll()
        }

        found.sortedBy { it.ip.substringAfterLast('.').toIntOrNull() ?: 0 }
    }

    private fun isPortOpen(ip: String, port: Int, timeoutMs: Int = 220): Boolean = try {
        Socket().use { socket ->
            socket.connect(InetSocketAddress(ip, port), timeoutMs)
            true
        }
    } catch (e: Exception) {
        false
    }

    /** Загружает заголовок и титул страницы, чтобы угадать бренд роутера. */
    private fun fetchPage(ip: String, preferHttp: Boolean): Pair<String?, String?>? {
        val schemes = if (preferHttp) listOf("http", "https") else listOf("https", "http")
        for (scheme in schemes) {
            try {
                val connection = (URL("$scheme://$ip/").openConnection() as HttpURLConnection).apply {
                    connectTimeout = 1200
                    readTimeout = 1500
                    instanceFollowRedirects = true
                    setRequestProperty(
                        "User-Agent",
                        "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 RouterWizard/1.0",
                    )
                }
                val code = connection.responseCode
                val server = connection.getHeaderField("Server")
                    ?: connection.getHeaderField("WWW-Authenticate")

                val body = try {
                    val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                    stream?.let { readLimited(it, 30000) }
                } catch (e: Exception) {
                    null
                }
                connection.disconnect()

                val title = body
                    ?.let { html ->
                        Regex(
                            "<title[^>]*>(.*?)</title>",
                            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL),
                        ).find(html)?.groupValues?.getOrNull(1)
                    }
                    ?.replace(Regex("\\s+"), " ")
                    ?.trim()
                    ?.take(120)
                    ?.takeIf { it.isNotBlank() }

                if (title != null || server != null) return title to server
            } catch (e: Exception) {
                // пробуем следующий протокол
            }
        }
        return null
    }

    private fun readLimited(stream: java.io.InputStream, limit: Int): String {
        val builder = StringBuilder()
        stream.bufferedReader(Charsets.UTF_8).use { reader ->
            val buffer = CharArray(4096)
            while (builder.length < limit) {
                val read = reader.read(buffer)
                if (read <= 0) break
                builder.append(buffer, 0, read)
            }
        }
        return builder.toString()
    }
}
