package com.routerwizard.app.net

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URL

/** Результат одной подпроверки «есть ли интернет». */
enum class InternetCheckKind { WIFI, GATEWAY, INTERNET, DNS, PORTAL }

/** Вердикт проверки интернета. */
enum class InternetVerdict { OK, NO_INTERNET, CAPTIVE, SLOW, NOT_CONNECTED }

data class InternetCheck(
    val kind: InternetCheckKind,
    val ok: Boolean,
    val detail: String,
)

data class InternetReport(
    val checks: List<InternetCheck>,
    val verdict: InternetVerdict,
)

/** Быстрая проверка «по-глупому»: есть ли по-настоящему рабочий интернет. */
object InternetChecker {

    suspend fun run(context: Context): InternetReport = withContext(Dispatchers.IO) {
        val checks = ArrayList<InternetCheck>()

        val cm = context.getSystemService(ConnectivityManager::class.java)
        val caps = cm?.activeNetwork?.let { cm.getNetworkCapabilities(it) }
        val onWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val connected = caps != null

        // 1. Подключение к сети
        checks += InternetCheck(InternetCheckKind.WIFI, connected, "")

        if (!connected) {
            return@withContext InternetReport(checks, InternetVerdict.NOT_CONNECTED)
        }

        // 2. Шлюз (роутер) — только для Wi-Fi с известным шлюзом
        val gateway = NetworkUtils.networkInfo(context).gateway
        var gatewayOk = false
        if (onWifi && gateway != null) {
            gatewayOk = pingTcp(gateway, 80, 1) != null || pingTcp(gateway, 443, 1) != null || pingTcp(gateway, 53, 1) != null
            checks += InternetCheck(InternetCheckKind.GATEWAY, gatewayOk, gateway)
        }

        // 3. Доступ в интернет (DNS-резолв + HTTP)
        val internetOk = checkInternet()
        checks += InternetCheck(InternetCheckKind.INTERNET, internetOk, "")

        // 4. DNS
        val dns = currentDns(context)
        checks += InternetCheck(InternetCheckKind.DNS, dns != null, dns ?: "")

        // 5. Каптивный портал: интернет вроде есть, но запросы перехватываются
        var captive = false
        if (internetOk) {
            captive = detectCaptive()
            checks += InternetCheck(InternetCheckKind.PORTAL, !captive, "")
        }

        val verdict = when {
            !internetOk -> InternetVerdict.NO_INTERNET
            captive -> InternetVerdict.CAPTIVE
            !gatewayOk && onWifi && gateway != null -> InternetVerdict.SLOW
            else -> InternetVerdict.OK
        }
        InternetReport(checks, verdict)
    }

    private fun checkInternet(): Boolean {
        val urls = listOf(
            "https://connectivitycheck.gstatic.com/generate_204",
            "https://clients3.google.com/generate_204",
            "https://www.bing.com/",
        )
        for (url in urls) {
            try {
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 4000
                    readTimeout = 4000
                    instanceFollowRedirects = false
                    setRequestProperty("Cache-Control", "no-cache")
                }
                val code = conn.responseCode
                conn.disconnect()
                if (code in 200..399) return true
            } catch (e: Exception) {
                // пробуем следующий адрес
            }
        }
        return false
    }

    /** Если запрос к generate_204 возвращает не 204, а редирект/200 с телом — вероятно портал. */
    private fun detectCaptive(): Boolean {
        return try {
            val conn = (URL("http://connectivitycheck.gstatic.com/generate_204").openConnection() as HttpURLConnection).apply {
                connectTimeout = 4000
                readTimeout = 4000
                instanceFollowRedirects = false
            }
            val code = conn.responseCode
            conn.disconnect()
            code != 204
        } catch (e: Exception) {
            false
        }
    }

    private fun currentDns(context: Context): String? = try {
        val cm = context.getSystemService(ConnectivityManager::class.java)
        val network = cm?.activeNetwork ?: return null
        val lp = cm.getLinkProperties(network) ?: return null
        lp.dnsServers.firstOrNull()?.hostAddress
    } catch (e: Exception) {
        null
    }

    private fun pingTcp(host: String, port: Int, samples: Int): Long? {
        var best: Long? = null
        repeat(samples) {
            try {
                val start = System.nanoTime()
                Socket().use { it.connect(InetSocketAddress(host, port), 1200) }
                val ms = (System.nanoTime() - start) / 1_000_000
                if (best == null || ms < best!!) best = ms
            } catch (e: Exception) {
                // пропускаем
            }
        }
        return best
    }
}

/** Определение активного VPN / Wi-Fi / мобильной сети для главного экрана. */
object VpnDetector {
    fun isVpnActive(context: Context): Boolean {
        return try {
            val cm = context.getSystemService(ConnectivityManager::class.java) ?: return false
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
        } catch (e: Exception) {
            false
        }
    }
}
