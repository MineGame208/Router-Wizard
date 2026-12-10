package com.routerwizard.app.net

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.coroutineContext

/**
 * Простой тест скорости через публичные эндпоинты speed.cloudflare.com.
 * Загружает и отправляет тестовый объём данных и считает Мбит/с.
 */
object SpeedTester {

    const val DOWNLOAD_BYTES = 20_000_000
    const val UPLOAD_BYTES = 8_000_000

    private const val PING_URL = "https://speed.cloudflare.com/__down?bytes=0"
    private const val DOWNLOAD_URL = "https://speed.cloudflare.com/__down?bytes="
    private const val UPLOAD_URL = "https://speed.cloudflare.com/__up"

    /** Средняя задержка HTTP-запроса в миллисекундах. */
    suspend fun measurePing(samples: Int = 3): Long = withContext(Dispatchers.IO) {
        val times = ArrayList<Long>(samples)
        repeat(samples) {
            coroutineContext.ensureActive()
            val start = System.nanoTime()
            try {
                val connection = (URL(PING_URL).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 7_000
                    readTimeout = 7_000
                    requestMethod = "GET"
                    setRequestProperty("Cache-Control", "no-cache")
                }
                connection.responseCode
                connection.inputStream?.use { it.read() }
                connection.disconnect()
                times.add((System.nanoTime() - start) / 1_000_000)
            } catch (e: Exception) {
                // неудачный замер пропускаем
            }
        }
        if (times.isEmpty()) throw IOException("Не удалось измерить задержку")
        times.average().toLong()
    }

    /** Скорость загрузки в Мбит/с. */
    suspend fun measureDownload(
        bytes: Int = DOWNLOAD_BYTES,
        onProgress: (downloaded: Long, mbps: Double) -> Unit,
    ): Double = withContext(Dispatchers.IO) {
        val connection = (URL(DOWNLOAD_URL + bytes).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 15_000
            setRequestProperty("Cache-Control", "no-cache")
            setRequestProperty("User-Agent", "RouterWizard/1.1")
        }
        try {
            connection.responseCode
            val start = System.nanoTime()
            var total = 0L
            var lastUpdate = 0L
            val buffer = ByteArray(64 * 1024)
            BufferedInputStream(connection.inputStream).use { input ->
                while (true) {
                    coroutineContext.ensureActive()
                    val read = input.read(buffer)
                    if (read <= 0) break
                    total += read
                    val now = System.nanoTime()
                    if (now - lastUpdate >= 150_000_000L) {
                        lastUpdate = now
                        onProgress(total, throughputMbps(total, now - start))
                    }
                }
            }
            val result = throughputMbps(total, System.nanoTime() - start)
            onProgress(total, result)
            result
        } finally {
            connection.disconnect()
        }
    }

    /** Скорость отдачи в Мбит/с. */
    suspend fun measureUpload(
        bytes: Int = UPLOAD_BYTES,
        onProgress: (sent: Long, mbps: Double) -> Unit,
    ): Double = withContext(Dispatchers.IO) {
        val connection = (URL(UPLOAD_URL).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 20_000
            requestMethod = "POST"
            doOutput = true
            setFixedLengthStreamingMode(bytes)
            setRequestProperty("Content-Type", "application/octet-stream")
            setRequestProperty("Cache-Control", "no-cache")
            setRequestProperty("User-Agent", "RouterWizard/1.1")
        }
        try {
            val start = System.nanoTime()
            var sent = 0L
            var lastUpdate = 0L
            val buffer = ByteArray(64 * 1024)
            BufferedOutputStream(connection.outputStream).use { output ->
                while (sent < bytes) {
                    coroutineContext.ensureActive()
                    val chunk = minOf(buffer.size.toLong(), bytes - sent).toInt()
                    output.write(buffer, 0, chunk)
                    sent += chunk
                    val now = System.nanoTime()
                    if (now - lastUpdate >= 150_000_000L) {
                        lastUpdate = now
                        onProgress(sent, throughputMbps(sent, now - start))
                    }
                }
                output.flush()
            }
            try {
                connection.responseCode
            } catch (e: Exception) {
                // ответ сервера не важен для замера
            }
            val result = throughputMbps(sent, System.nanoTime() - start)
            onProgress(sent, result)
            result
        } finally {
            connection.disconnect()
        }
    }

    private fun throughputMbps(bytes: Long, nanos: Long): Double {
        val seconds = nanos / 1_000_000_000.0
        if (seconds <= 0.0) return 0.0
        return bytes * 8.0 / seconds / 1_000_000.0
    }
}
