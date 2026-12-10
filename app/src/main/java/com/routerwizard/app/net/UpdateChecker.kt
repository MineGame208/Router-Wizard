package com.routerwizard.app.net

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

data class UpdateInfo(
    val latestVersionName: String,
    val latestVersionCode: Int,
    val downloadUrl: String?,
)

/**
 * Проверка обновлений. Читает маленький текстовый манифест по адресу
 * [MANIFEST_URL] в формате ключ=значение:
 *   versionCode=9
 *   versionName=1.7
 *   url=https://.../RouterWizard-1.7.apk
 *
 * Если манифест недоступен или адрес не задан — вернёт null (обновлений нет).
 * Поменяйте [MANIFEST_URL] на адрес своего файла после публикации APK.
 */
object UpdateChecker {

    /** Адрес манифеста версий. Замените на свой (например, GitHub raw). */
    private const val MANIFEST_URL = "https://raw.githubusercontent.com/MineGame208/routerwizard/main/version.txt"

    suspend fun check(currentVersionCode: Int): UpdateInfo? = withContext(Dispatchers.IO) {
        try {
            val conn = (URL(MANIFEST_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 6000
                readTimeout = 6000
                setRequestProperty("Cache-Control", "no-cache")
            }
            val body = try {
                conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } finally {
                conn.disconnect()
            }
            val map = body.lineSequence()
                .mapNotNull { line ->
                    val idx = line.indexOf('=')
                    if (idx <= 0) null else line.substring(0, idx).trim() to line.substring(idx + 1).trim()
                }
                .toMap()
            val code = map["versionCode"]?.toIntOrNull() ?: return@withContext null
            val name = map["versionName"] ?: return@withContext null
            if (code <= currentVersionCode) return@withContext null
            UpdateInfo(name, code, map["url"])
        } catch (e: Exception) {
            null
        }
    }
}
