package com.routerwizard.app.data

import android.content.Context

data class SpeedRecord(
    val timestamp: Long,
    val pingMs: Long,
    val downloadMbps: Double,
    val uploadMbps: Double,
)

object SpeedHistoryStore {

    private const val PREFS = "router_wizard_speed_history"
    private const val KEY = "records"
    private const val MAX = 50
    private const val SEP = "\n"
    private const val FIELD = "|"

    fun load(context: Context): List<SpeedRecord> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, null) ?: return emptyList()
        return raw.split(SEP)
            .mapNotNull { line ->
                val p = line.split(FIELD)
                if (p.size != 4) return@mapNotNull null
                SpeedRecord(
                    timestamp = p[0].toLongOrNull() ?: return@mapNotNull null,
                    pingMs = p[1].toLongOrNull() ?: 0L,
                    downloadMbps = p[2].toDoubleOrNull() ?: 0.0,
                    uploadMbps = p[3].toDoubleOrNull() ?: 0.0,
                )
            }
    }

    fun add(context: Context, record: SpeedRecord) {
        val updated = (load(context) + record).takeLast(MAX)
        val raw = updated.joinToString(SEP) {
            "${it.timestamp}$FIELD${it.pingMs}$FIELD${it.downloadMbps}$FIELD${it.uploadMbps}"
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY, raw)
            .apply()
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }
}
