package com.routerwizard.app.net

import android.content.Context
import android.net.wifi.WifiManager

data class WifiNetwork(
    val ssid: String,
    val bssid: String,
    val rssi: Int,
    val frequency: Int,
    val capabilities: String,
) {
    val channel: Int
        get() = when {
            frequency in 2412..2484 -> (frequency - 2407) / 5
            frequency in 5000..5900 -> (frequency - 5000) / 5
            frequency >= 5955 -> (frequency - 5950) / 5
            else -> 0
        }

    val band: String
        get() = when {
            frequency >= 5925 -> "6 ГГц"
            frequency >= 4900 -> "5 ГГц"
            else -> "2,4 ГГц"
        }

    val bars: Int
        get() = when {
            rssi >= -55 -> 4
            rssi >= -67 -> 3
            rssi >= -78 -> 2
            rssi >= -88 -> 1
            else -> 0
        }

    val security: String
        get() = when {
            capabilities.contains("WPA3", ignoreCase = true) -> "WPA3"
            capabilities.contains("WPA2", ignoreCase = true) -> "WPA2"
            capabilities.contains("WPA", ignoreCase = true) -> "WPA"
            capabilities.contains("WEP", ignoreCase = true) -> "WEP"
            else -> "Открытая"
        }

    val isOpen: Boolean
        get() = !capabilities.contains("WPA", ignoreCase = true) &&
            !capabilities.contains("WEP", ignoreCase = true)

    /** Тип Wi-Fi по стандарту: 802.11ax = Wi-Fi 6/6E, 802.11ac = Wi-Fi 5, 802.11n = Wi-Fi 4. */
    val wifiStandard: String?
        get() {
            val caps = capabilities.lowercase()
            return when {
                caps.contains("802.11ax") -> "Wi-Fi 6"
                caps.contains("802.11ac") -> "Wi-Fi 5"
                caps.contains("802.11n") -> "Wi-Fi 4"
                caps.contains("802.11g") -> "802.11g"
                caps.contains("802.11a") -> "802.11a"
                caps.contains("802.11b") -> "802.11b"
                else -> null
            }
        }

    /** Ширина канала в МГц, если её удалось определить. */
    val channelWidth: Int?
        get() {
            val caps = capabilities.lowercase()
            return when {
                caps.contains("[160mhz]") -> 160
                caps.contains("[80mhz]") -> 80
                caps.contains("[40mhz]") -> 40
                caps.contains("[20mhz]") -> 20
                else -> null
            }
        }
}

object WifiScanner {

    @Suppress("DEPRECATION")
    fun requestScan(context: Context) {
        try {
            val wm = context.applicationContext.getSystemService(WifiManager::class.java)
            wm?.startScan()
        } catch (e: SecurityException) {
            // нет разрешения — список будет пустым
        }
    }

    @Suppress("DEPRECATION")
    fun results(context: Context): List<WifiNetwork> {
        return try {
            val wm = context.applicationContext.getSystemService(WifiManager::class.java)
                ?: return emptyList()
            wm.scanResults
                .asSequence()
                .filter { it.SSID.isNotBlank() }
                .distinctBy { it.BSSID ?: it.SSID }
                .map {
                    WifiNetwork(
                        ssid = it.SSID,
                        bssid = it.BSSID ?: "",
                        rssi = it.level,
                        frequency = it.frequency,
                        capabilities = it.capabilities ?: "",
                    )
                }
                .sortedByDescending { it.rssi }
                .toList()
        } catch (e: SecurityException) {
            emptyList()
        }
    }

    /** SSID сети, к которой подключён телефон (если известно). */
    @Suppress("DEPRECATION")
    fun connectedSsid(context: Context): String? = try {
        val wm = context.applicationContext.getSystemService(WifiManager::class.java)
        wm?.connectionInfo?.ssid
            ?.trim('"')
            ?.takeIf { it.isNotBlank() && it != "<unknown ssid>" }
    } catch (e: SecurityException) {
        null
    }

    /** Текущий уровень сигнала подключённой сети, dBm. */
    @Suppress("DEPRECATION")
    fun currentRssi(context: Context): Int? = try {
        val wm = context.applicationContext.getSystemService(WifiManager::class.java)
        wm?.connectionInfo?.rssi
    } catch (e: SecurityException) {
        null
    }

    /** Текущая частота подключённой сети, МГц. */
    @Suppress("DEPRECATION")
    fun currentFrequency(context: Context): Int? = try {
        val wm = context.applicationContext.getSystemService(WifiManager::class.java)
        wm?.connectionInfo?.frequency
    } catch (e: SecurityException) {
        null
    }
}
