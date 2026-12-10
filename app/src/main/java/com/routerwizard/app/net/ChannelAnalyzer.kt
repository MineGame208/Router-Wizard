package com.routerwizard.app.net

/**
 * Анализ занятости Wi-Fi каналов по результатам сканирования.
 *
 * Для 2,4 ГГц учитывается перекрытие каналов (20 МГц занимает ~4 соседних
 * канала), для 5/6 ГГц каналы считаются независимыми (учёт соседнего ±1).
 */
object ChannelAnalyzer {

    data class ChannelStat(
        val channel: Int,
        val load: Double,
        val networks: Int,
    ) {
        val rating: Int
            get() = when {
                load < 25 -> 3
                load < 60 -> 2
                load < 110 -> 1
                else -> 0
            }

        val ratingLabel: String
            get() = when (rating) {
                3 -> "Свободен"
                2 -> "Умеренно загружен"
                1 -> "Загружен"
                else -> "Перегружен"
            }
    }

    data class BandReport(
        val band: String,
        val is24: Boolean,
        val stats: List<ChannelStat>,
        val best: ChannelStat?,
    )

    /** Случай рекомендации для собственной сети (для локализации текста). */
    enum class AdviceCase {
        ALREADY_BEST,
        OK_BUT_BETTER_EXISTS,
        INTERFERING,
        OVERLOADED,
    }

    /** Сведения о собственной сети: на каком канале и насколько он загружен. */
    data class MyNetworkAdvice(
        val ssid: String,
        val band: String,
        val channel: Int,
        val current: ChannelStat?,
        val betterChannel: Int?,
        val case: AdviceCase,
        val needsChange: Boolean,
    )

    private fun weight(rssi: Int): Double = when {
        rssi >= -55 -> 1.0
        rssi >= -67 -> 0.75
        rssi >= -78 -> 0.5
        rssi >= -88 -> 0.3
        else -> 0.15
    }

    val channels24: IntRange = 1..13

    val channels5: List<Int> = buildList {
        var c = 36
        while (c <= 64) { add(c); c += 4 }
        c = 100
        while (c <= 144) { add(c); c += 4 }
        c = 149
        while (c <= 177) { add(c); c += 4 }
    }

    val channels6: List<Int> = buildList {
        var c = 1
        while (c <= 229) { add(c); c += 4 }
    }

    fun analyze(networks: List<WifiNetwork>): List<BandReport> {
        return networks
            .groupBy { it.band }
            .map { (band, nets) ->
                val is24 = band == "2,4 ГГц"
                val channels = when (band) {
                    "2,4 ГГц" -> channels24.toList()
                    "6 ГГц" -> channels6
                    else -> channels5
                }
                val stats = channels.map { ch ->
                    var load = 0.0
                    var count = 0
                    for (net in nets) {
                        if (net.channel <= 0) continue
                        val d = kotlin.math.abs(ch - net.channel)
                        val overlap = if (is24) {
                            if (d < 5) 1.0 - d / 5.0 else 0.0
                        } else {
                            when (d) {
                                0 -> 1.0
                                1 -> 0.35
                                else -> 0.0
                            }
                        }
                        if (overlap > 0) {
                            load += weight(net.rssi) * overlap * 100
                            if (d == 0) count++
                        }
                    }
                    ChannelStat(channel = ch, load = load, networks = count)
                }
                val best = stats
                    .filter { !is24 || it.channel in listOf(1, 6, 11) }
                    .minWithOrNull(compareBy<ChannelStat> { it.load }.thenBy { it.channel })
                BandReport(band = band, is24 = is24, stats = stats, best = best)
            }
            .sortedBy { it.band }
    }

    /**
     * Анализ собственной сети: сравнивает загрузку её канала с лучшим
     * каналом в том же диапазоне и даёт конкретную рекомендацию.
     */
    fun adviseMyNetwork(
        networks: List<WifiNetwork>,
        reports: List<BandReport>,
        connectedSsid: String?,
    ): MyNetworkAdvice? {
        if (connectedSsid.isNullOrBlank()) return null
        val mine = networks.filter { it.ssid == connectedSsid }
        val strongest = mine.maxByOrNull { it.rssi } ?: return null
        val report = reports.firstOrNull { it.band == strongest.band } ?: return null
        val current = report.stats.firstOrNull { it.channel == strongest.channel }
        val best = report.best
        if (current == null || best == null) return null

        val needsChange: Boolean
        val betterChannel: Int?
        val adviceCase: AdviceCase

        if (best.channel == current.channel) {
            needsChange = false
            betterChannel = null
            adviceCase = AdviceCase.ALREADY_BEST
        } else {
            val loadDelta = current.load - best.load
            val betterIsMuchBetter = loadDelta > 25 && best.load < current.load * 0.8
            val isInterfering = report.is24 && current.channel !in listOf(1, 6, 11) && best.load < current.load
            needsChange = betterIsMuchBetter || isInterfering
            betterChannel = if (needsChange) best.channel else null
            adviceCase = when {
                !needsChange -> AdviceCase.OK_BUT_BETTER_EXISTS
                isInterfering && !betterIsMuchBetter -> AdviceCase.INTERFERING
                else -> AdviceCase.OVERLOADED
            }
        }

        return MyNetworkAdvice(
            ssid = strongest.ssid,
            band = strongest.band,
            channel = current.channel,
            current = current,
            betterChannel = betterChannel,
            case = adviceCase,
            needsChange = needsChange,
        )
    }
}
