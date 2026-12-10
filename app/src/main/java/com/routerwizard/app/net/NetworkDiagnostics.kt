package com.routerwizard.app.net

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URL

enum class DiagnosticLevel { GOOD, WARN, BAD, INFO }

/** Тип показателя диагностики (для локализации названия и подсказки). */
enum class DiagnosticKind {
    CONNECTION,
    VPN,
    WIFI_SIGNAL,
    ROUTER,
    INTERNET,
    DNS,
}

/** Вердикт диагностики (для локализации текста). */
enum class VerdictKind {
    NO_INTERNET,
    BAD_WIFI,
    SLOW_ROUTER,
    SLOW_INTERNET,
    OK,
}

data class DiagnosticCheck(
    val kind: DiagnosticKind,
    val value: String,
    val level: DiagnosticLevel,
    val rssi: Int? = null,
)

data class DiagnosticReport(
    val checks: List<DiagnosticCheck>,
    val verdict: VerdictKind,
    val wifiRssi: Int?,
)

/** Диагностика «почему медленно»: где узкое место — Wi-Fi или интернет/провайдер. */
object NetworkDiagnostics {

    suspend fun run(context: Context): DiagnosticReport = withContext(Dispatchers.IO) {
        val checks = ArrayList<DiagnosticCheck>()

        val info = NetworkUtils.networkInfo(context)

        // 1. Тип подключения
        val cm = context.getSystemService(ConnectivityManager::class.java)
        val caps = cm?.activeNetwork?.let { cm.getNetworkCapabilities(it) }
        val onWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val onCellular = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
        val vpnActive = caps?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true
        checks += DiagnosticCheck(
            kind = DiagnosticKind.CONNECTION,
            value = when {
                vpnActive -> "VPN"
                onWifi -> info.ssid?.let { "Wi-Fi · $it" } ?: "Wi-Fi"
                onCellular -> "4G / 5G"
                else -> "—"
            },
            level = if (onWifi) DiagnosticLevel.GOOD else DiagnosticLevel.INFO,
        )

        if (vpnActive) {
            checks += DiagnosticCheck(
                kind = DiagnosticKind.VPN,
                value = "On",
                level = DiagnosticLevel.WARN,
            )
        }

        // 2. Сигнал Wi-Fi (только если мы в Wi-Fi)
        var wifiRssi: Int? = null
        if (onWifi) {
            wifiRssi = currentRssi(context)
            val rssi = wifiRssi
            if (rssi != null) {
                val level = when {
                    rssi >= -55 -> DiagnosticLevel.GOOD
                    rssi >= -67 -> DiagnosticLevel.GOOD
                    rssi >= -78 -> DiagnosticLevel.WARN
                    else -> DiagnosticLevel.BAD
                }
                checks += DiagnosticCheck(
                    kind = DiagnosticKind.WIFI_SIGNAL,
                    value = "$rssi dBm",
                    level = level,
                    rssi = rssi,
                )
            }
        }

        // 3. Пинг до шлюза (локальная сеть)
        var gatewayPing: Long? = null
        if (info.gateway != null) {
            gatewayPing = pingTcp(info.gateway, 80, 3)
                ?: pingTcp(info.gateway, 443, 3)
                ?: pingTcp(info.gateway, 53, 3)
            val ms = gatewayPing
            if (ms != null) {
                val level = when {
                    ms < 25 -> DiagnosticLevel.GOOD
                    ms < 80 -> DiagnosticLevel.WARN
                    else -> DiagnosticLevel.BAD
                }
                checks += DiagnosticCheck(
                    kind = DiagnosticKind.ROUTER,
                    value = "$ms ms",
                    level = level,
                )
            }
        }

        // 4. Пинг до интернета
        val internetPing = pingHttp("https://speed.cloudflare.com/__down?bytes=0", 3)
        if (internetPing != null) {
            val level = when {
                internetPing < 60 -> DiagnosticLevel.GOOD
                internetPing < 150 -> DiagnosticLevel.WARN
                else -> DiagnosticLevel.BAD
            }
            checks += DiagnosticCheck(
                kind = DiagnosticKind.INTERNET,
                value = "$internetPing ms",
                level = level,
            )
        } else {
            checks += DiagnosticCheck(
                kind = DiagnosticKind.INTERNET,
                value = "",
                level = DiagnosticLevel.BAD,
            )
        }

        // 5. DNS
        val dns = currentDns(context)
        checks += DiagnosticCheck(
            kind = DiagnosticKind.DNS,
            value = dns ?: "",
            level = DiagnosticLevel.INFO,
        )

        val verdict = buildVerdict(checks, gatewayPing, internetPing, wifiRssi)
        DiagnosticReport(checks = checks, verdict = verdict, wifiRssi = wifiRssi)
    }

    private fun buildVerdict(
        checks: List<DiagnosticCheck>,
        gatewayPing: Long?,
        internetPing: Long?,
        wifiRssi: Int?,
    ): VerdictKind {
        val hasBadWifi = wifiRssi != null && wifiRssi < -78
        val slowGateway = gatewayPing != null && gatewayPing > 80
        val slowInternet = internetPing != null && internetPing > 150
        val noInternet = checks.any { it.kind == DiagnosticKind.INTERNET && it.level == DiagnosticLevel.BAD }

        return when {
            noInternet -> VerdictKind.NO_INTERNET
            hasBadWifi -> VerdictKind.BAD_WIFI
            slowGateway && !slowInternet -> VerdictKind.SLOW_ROUTER
            slowInternet -> VerdictKind.SLOW_INTERNET
            else -> VerdictKind.OK
        }
    }

    @Suppress("DEPRECATION")
    private fun currentRssi(context: Context): Int? = try {
        val wm = context.applicationContext.getSystemService(WifiManager::class.java)
        wm?.connectionInfo?.rssi
    } catch (e: SecurityException) {
        null
    }

    private fun currentDns(context: Context): String? {
        return try {
            val cm = context.getSystemService(ConnectivityManager::class.java)
            val network = cm?.activeNetwork ?: return null
            val lp = cm.getLinkProperties(network) ?: return null
            lp.dnsServers.firstOrNull()?.hostAddress
        } catch (e: Exception) {
            null
        }
    }

    /** Задержка TCP-соединения к хосту/порту (лучшее из попыток), мс. */
    private fun pingTcp(host: String, port: Int, samples: Int): Long? {
        var best: Long? = null
        repeat(samples) {
            try {
                val start = System.nanoTime()
                Socket().use { it.connect(InetSocketAddress(host, port), 1500) }
                val ms = (System.nanoTime() - start) / 1_000_000
                if (best == null || ms < best!!) best = ms
            } catch (e: Exception) {
                // пропускаем неудачную попытку
            }
        }
        return best
    }

    private fun pingHttp(url: String, samples: Int): Long? {
        var best: Long? = null
        repeat(samples) {
            try {
                val start = System.nanoTime()
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 5000
                    readTimeout = 5000
                    setRequestProperty("Cache-Control", "no-cache")
                }
                conn.responseCode
                conn.inputStream?.use { it.read() }
                conn.disconnect()
                val ms = (System.nanoTime() - start) / 1_000_000
                if (best == null || ms < best!!) best = ms
            } catch (e: Exception) {
                // пропускаем
            }
        }
        return best
    }
}
