package com.routerwizard.app.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas
import com.routerwizard.app.i18n.t
import com.routerwizard.app.net.WifiScanner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun SignalMonitorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val s = t
    val accents = appAccents()
    var rssi by remember { mutableStateOf<Int?>(null) }
    val history = remember { mutableStateListOf<Int>() }

    LaunchedEffect(Unit) {
        while (true) {
            val r = withContext(Dispatchers.IO) { WifiScanner.currentRssi(context) }
            rssi = r
            if (r != null) {
                history.add(r)
                if (history.size > 60) history.removeAt(0)
            }
            delay(700)
        }
    }

    val r = rssi
    val (label, accent) = when {
        r == null -> s.signalNoWifi to accents.bad
        r >= -55 -> s.signalExcellent to accents.good
        r >= -67 -> s.signalGood to accents.good
        r >= -78 -> s.signalFair to accents.warn
        else -> s.signalWeak to accents.bad
    }
    // 0..1 (dBm -90 .. -30)
    val fraction = ((r ?: -90).coerceIn(-90, -30) + 90) / 60f
    val animated by animateFloatAsState(targetValue = fraction, label = "signal")

    Scaffold(topBar = { AppTopBar(s.signalTitle, onBack) }) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    s.signalIntro,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(220.dp),
                        ) {
                            Canvas(modifier = Modifier.size(220.dp)) {
                                val stroke = 16.dp.toPx()
                                val pad = stroke / 2
                                val arcSize = Size(size.width - stroke, size.height - stroke)
                                // дуга 270°: от 135° по часовой
                                drawArc(
                                    color = Color(0x228B9198),
                                    startAngle = 135f,
                                    sweepAngle = 270f,
                                    useCenter = false,
                                    topLeft = Offset(pad, pad),
                                    size = arcSize,
                                    style = Stroke(width = stroke),
                                )
                                drawArc(
                                    color = accent,
                                    startAngle = 135f,
                                    sweepAngle = 270f * animated,
                                    useCenter = false,
                                    topLeft = Offset(pad, pad),
                                    size = arcSize,
                                    style = Stroke(width = stroke),
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = r?.toString() ?: "—",
                                    fontSize = 42.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = accent,
                                )
                                Text("dBm", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = accent,
                        )
                    }
                }
            }

            if (history.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                s.signalNow,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(8.dp))
                            SignalHistoryChart(history.toList(), accent)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SignalHistoryChart(values: List<Int>, accent: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (values.size < 2) return@Canvas
            val minV = -90f
            val maxV = -30f
            val stepX = size.width / (values.size - 1).coerceAtLeast(1)
            val path = androidx.compose.ui.graphics.Path()
            values.forEachIndexed { i, v ->
                val norm = ((v.coerceIn(-90, -30) - minV) / (maxV - minV))
                val y = size.height - norm * size.height
                val x = i * stepX
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, color = accent, style = Stroke(width = 4f))
        }
    }
}
