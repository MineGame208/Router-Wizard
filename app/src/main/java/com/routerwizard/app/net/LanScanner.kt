package com.routerwizard.app.net

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket

data class LanDevice(
    val ip: String,
    val isGateway: Boolean,
    val isSelf: Boolean,
    val vendor: String?,
)

/** Поиск устройств в локальной сети /24: сначала ARP, затем быстрый ping-скан. */
object LanScanner {

    suspend fun scan(
        context: Context,
        onProgress: (done: Int, total: Int) -> Unit,
    ): List<LanDevice> = withContext(Dispatchers.IO) {
        val info = NetworkUtils.networkInfo(context)
        val self = info.localIp
        val gateway = info.gateway
        val base = (self ?: gateway)?.substringBeforeLast('.', missingDelimiterValue = "")
        if (base.isNullOrEmpty()) return@withContext emptyList()

        // MAC-таблица из ARP (быстро, но требует доступности /proc/net/arp).
        val arpMacs = readArp()
        val total = 254
        var done = 0
        val lock = Any()
        val semaphore = Semaphore(64)
        val found = ArrayList<LanDevice>()

        coroutineScope {
            (1..254).map { host ->
                async(Dispatchers.IO) {
                    semaphore.withPermit {
                        val ip = "$base.$host"
                        val alive = isAlive(ip)
                        if (alive) {
                            val vendor = arpMacs[ip]?.let { macVendor(it) }
                            synchronized(lock) {
                                found.add(
                                    LanDevice(
                                        ip = ip,
                                        isGateway = ip == gateway,
                                        isSelf = ip == self,
                                        vendor = vendor,
                                    ),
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

    private fun isAlive(ip: String): Boolean {
        // TCP-проверка на частых портах (работает без root и часто точнее ICMP).
        for (port in intArrayOf(80, 443, 53, 22, 8080)) {
            try {
                Socket().use { it.connect(InetSocketAddress(ip, port), 200) }
                return true
            } catch (e: Exception) {
                // продолжаем
            }
        }
        // В конце — ICMP через InetAddress (может не сработать без прав).
        return try {
            InetAddress.getByName(ip).isReachable(300)
        } catch (e: Exception) {
            false
        }
    }

    private fun readArp(): Map<String, String> {
        val result = HashMap<String, String>()
        try {
            val file = java.io.File("/proc/net/arp")
            if (!file.exists()) return result
            file.forEachLine { line ->
                val parts = line.trim().split(Regex("\\s+"))
                if (parts.size >= 4 && parts[0].firstOrNull()?.isDigit() == true) {
                    val ip = parts[0]
                    val mac = parts[3]
                    if (mac != "00:00:00:00:00:00" && mac.length >= 17) {
                        result[ip] = mac
                    }
                }
            }
        } catch (e: Exception) {
            // ARP недоступен
        }
        return result
    }

    /** Определение производителя по префиксу MAC (короткий встроенный список). */
    fun macVendor(mac: String): String? {
        val prefix = mac.take(8).uppercase().replace('-', ':')
        return VENDOR_BY_PREFIX[prefix]
    }

    private val VENDOR_BY_PREFIX = mapOf(
        "3C:84:6A" to "TP-Link", "50:C7:BF" to "TP-Link", "EC:08:6B" to "TP-Link",
        "F4:F2:6D" to "TP-Link", "B0:BE:76" to "TP-Link",
        "1C:1B:0D" to "Giga-Byte", "3C:5A:B4" to "ASUS", "04:D9:F5" to "ASUS",
        "2C:FD:A1" to "ASUS", "F8:32:E4" to "ASUS",
        "6C:3B:6B" to "Xiaomi", "64:09:80" to "Xiaomi", "F0:B4:29" to "Xiaomi",
        "34:12:98" to "Apple", "A4:83:E7" to "Apple", "F0:18:98" to "Apple",
        "DC:2C:6E" to "Samsung", "28:39:5E" to "Samsung", "5C:49:7D" to "Samsung",
        "00:1A:2B" to "Google", "F4:F5:D8" to "Google",
        "D8:9C:67" to "Huawei", "48:DB:50" to "Huawei", "C0:EE:FB" to "Intel",
        "44:85:00" to "Intel", "D4:6E:5C" to "D-Link", "F4:8C:EB" to "D-Link",
        "E4:95:6E" to "NETGEAR", "A0:40:A0" to "NETGEAR",
    )
}
