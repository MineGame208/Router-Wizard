package com.routerwizard.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.routerwizard.app.R
import com.routerwizard.app.data.SpeedHistoryStore
import com.routerwizard.app.i18n.t
import com.routerwizard.app.data.SpeedRecord
import com.routerwizard.app.net.SpeedTester
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class TestPhase { Idle, Ping, Download, Upload, Done }

private enum class TestStatus { Ready, Ping, Download, Upload, Done, Stopped, Error }

@Composable
fun SpeedTestScreen(onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val s = t
    var job by remember { mutableStateOf<Job?>(null) }
    var running by remember { mutableStateOf(false) }
    var history by remember { mutableStateOf(SpeedHistoryStore.load(context)) }
    var phase by remember { mutableStateOf(TestPhase.Idle) }
    var status by remember { mutableStateOf(TestStatus.Ready) }
    var ping by remember { mutableStateOf<Long?>(null) }
    var download by remember { mutableStateOf<Double?>(null) }
    var upload by remember { mutableStateOf<Double?>(null) }
    var currentMbps by remember { mutableDoubleStateOf(0.0) }
    var progress by remember { mutableFloatStateOf(0f) }
    var error by remember { mutableStateOf<String?>(null) }

    fun start() {
        if (running) return
        running = true
        error = null
        ping = null
        download = null
        upload = null
        currentMbps = 0.0
        progress = 0f
        phase = TestPhase.Ping
        status = TestStatus.Ping

        job = scope.launch {
            try {
                ping = SpeedTester.measurePing()

                phase = TestPhase.Download
                status = TestStatus.Download
                download = SpeedTester.measureDownload { done, mbps ->
                    currentMbps = mbps
                    progress = (done.toFloat() / SpeedTester.DOWNLOAD_BYTES).coerceIn(0f, 1f)
                }
                progress = 0f

                phase = TestPhase.Upload
                status = TestStatus.Upload
                upload = SpeedTester.measureUpload { sent, mbps ->
                    currentMbps = mbps
                    progress = (sent.toFloat() / SpeedTester.UPLOAD_BYTES).coerceIn(0f, 1f)
                }
                progress = 0f
                currentMbps = 0.0
                phase = TestPhase.Done
                status = TestStatus.Done
                ping?.let { p ->
                    download?.let { d ->
                        upload?.let { u ->
                            SpeedHistoryStore.add(
                                context,
                                SpeedRecord(
                                    timestamp = System.currentTimeMillis(),
                                    pingMs = p,
                                    downloadMbps = d,
                                    uploadMbps = u,
                                ),
                            )
                            history = SpeedHistoryStore.load(context)
                        }
                    }
                }
            } catch (e: CancellationException) {
                phase = TestPhase.Idle
                status = TestStatus.Stopped
                currentMbps = 0.0
                progress = 0f
                throw e
            } catch (e: Exception) {
                phase = TestPhase.Idle
                status = TestStatus.Error
                currentMbps = 0.0
                progress = 0f
                error = e.message
            } finally {
                running = false
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
    }

    val activeValue = when {
        phase == TestPhase.Download || phase == TestPhase.Upload -> currentMbps
        download != null -> download!!
        else -> 0.0
    }

    val statusText = when (status) {
        TestStatus.Ready -> s.readyForTest
        TestStatus.Ping -> s.measuringPing
        TestStatus.Download -> s.measuringDownload
        TestStatus.Upload -> s.measuringUpload
        TestStatus.Done -> s.testDone
        TestStatus.Stopped -> s.testStopped
        TestStatus.Error -> s.testError
    }

    Scaffold(topBar = { AppTopBar(s.speedTest, onBack) }) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF0D47A1), Color(0xFF00838F)),
                            )
                        )
                        .padding(20.dp),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(R.drawable.ic_speed),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.size(8.dp))
                            Text(
                                text = s.internetSpeed,
                                color = Color.White.copy(alpha = 0.75f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.sp,
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = formatSpeed(activeValue),
                                color = Color.White,
                                fontSize = 52.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.size(8.dp))
                            Text(
                                text = s.mbps,
                                color = Color.White.copy(alpha = 0.8f),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(bottom = 12.dp),
                            )
                        }
                        Text(
                            text = statusText,
                            color = Color.White.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        if (running) {
                            Spacer(Modifier.height(16.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = Color.White,
                                trackColor = Color.White.copy(alpha = 0.25f),
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        MetricColumn(label = s.ping, value = ping?.let { "$it ${s.ms}" } ?: "—")
                        MetricColumn(label = s.download, value = download?.let { formatSpeed(it) } ?: "—", unit = s.mbps)
                        MetricColumn(label = s.upload, value = upload?.let { formatSpeed(it) } ?: "—", unit = s.mbps)
                    }
                }
            }

            if (error != null) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f),
                        ),
                    ) {
                        Text(
                            text = "${s.testError}: ${error ?: s.testErrorGeneric}",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = { if (running) stop() else start() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    if (running) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                        Spacer(Modifier.size(10.dp))
                        Text(s.stop, fontWeight = FontWeight.SemiBold)
                    } else {
                        Icon(
                            painter = painterResource(R.drawable.ic_speed),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.size(10.dp))
                        Text(
                            if (phase == TestPhase.Done) s.repeatTest else s.startTest,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    ),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            text = s.howItWorks,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(8.dp))
                        BulletPoint(s.howItWorks1)
                        BulletPoint(s.howItWorks2)
                        BulletPoint(s.howItWorks3)
                        BulletPoint(s.howItWorks4)
                    }
                }
            }

            if (history.isNotEmpty()) {
                item { SectionTitle(s.history) }
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            SpeedHistoryChart(history)
                            Spacer(Modifier.height(14.dp))
                            history.reversed().take(10).forEach { record ->
                                HistoryRow(record)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpeedHistoryChart(history: List<SpeedRecord>) {
    val items = history.takeLast(12)
    val maxValue = items.maxOfOrNull { it.downloadMbps }?.coerceAtLeast(1.0) ?: 1.0
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        items.forEach { record ->
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val heightFraction = (record.downloadMbps / maxValue).coerceIn(0.03, 1.0).toFloat()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.9f),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(heightFraction)
                            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                            .background(primary),
                    )
                    val upFraction = (record.uploadMbps / maxValue).coerceIn(0.03, 1.0).toFloat()
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(upFraction)
                            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                            .background(tertiary),
                    )
                }
            }
        }
    }
    Spacer(Modifier.height(6.dp))
    val s = t
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(primary))
        Spacer(Modifier.width(4.dp))
        Text(s.download, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(12.dp))
        Box(Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(tertiary))
        Spacer(Modifier.width(4.dp))
        Text(s.uploadShort, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.weight(1f))
        Text(
            "${formatSpeed(maxValue)} ${s.mbps}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.outline,
        )
    }
}

@Composable
private fun HistoryRow(record: SpeedRecord) {
    val formatter = remember { SimpleDateFormat("dd.MM HH:mm", Locale.getDefault()) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = formatter.format(Date(record.timestamp)),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(84.dp),
        )
        Text(
            text = "↓ ${formatSpeed(record.downloadMbps)}",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = "↑ ${formatSpeed(record.uploadMbps)}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = "${record.pingMs} ${t.ms}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.outline,
        )
    }
}

@Composable
private fun MetricColumn(label: String, value: String, unit: String? = null) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )
        if (unit != null) {
            Text(
                text = unit,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline,
            )
        }
    }
}

private fun formatSpeed(value: Double): String {
    if (value <= 0.0) return "—"
    return String.format(Locale.getDefault(), "%.1f", value)
}
