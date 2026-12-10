package com.routerwizard.app.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.routerwizard.app.R
import com.routerwizard.app.i18n.bandLabel
import com.routerwizard.app.i18n.t
import com.routerwizard.app.net.ChannelAnalyzer
import com.routerwizard.app.net.WifiScanner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun ChannelAnalysisScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val s = t
    var hasPermission by remember { mutableStateOf(hasWifiPermission(context)) }
    var reports by remember { mutableStateOf<List<ChannelAnalyzer.BandReport>>(emptyList()) }
    var myAdvice by remember { mutableStateOf<ChannelAnalyzer.MyNetworkAdvice?>(null) }
    var scanning by remember { mutableStateOf(false) }
    var refreshKey by remember { mutableIntStateOf(0) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        hasPermission = hasWifiPermission(context)
        if (hasPermission) refreshKey++
    }

    LaunchedEffect(Unit) {
        if (!hasWifiPermission(context)) {
            permissionLauncher.launch(wifiPermissions())
        }
    }

    LaunchedEffect(hasPermission, refreshKey) {
        if (!hasPermission) return@LaunchedEffect
        scanning = true
        withContext(Dispatchers.IO) { WifiScanner.requestScan(context) }
        delay(1800)
        val nets = withContext(Dispatchers.IO) { WifiScanner.results(context) }
        val computed = withContext(Dispatchers.Default) { ChannelAnalyzer.analyze(nets) }
        reports = computed
        myAdvice = ChannelAnalyzer.adviseMyNetwork(
            networks = nets,
            reports = computed,
            connectedSsid = WifiScanner.connectedSsid(context),
        )
        scanning = false
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = s.channelAnalysisTitle,
                onBack = onBack,
                actions = {
                    IconButton(onClick = { if (hasPermission) refreshKey++ }) {
                        Icon(Icons.Filled.Refresh, contentDescription = s.refresh)
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!hasPermission) {
                item {
                    ChannelPermissionCard(
                        onRequest = { permissionLauncher.launch(wifiPermissions()) },
                        onOpenSettings = {
                            val intent = Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.parse("package:${context.packageName}"),
                            )
                            context.startActivity(intent)
                        },
                    )
                }
            } else {
                if (scanning) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(12.dp))
                            Text(s.scanningAnalyzing, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                } else if (reports.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text(
                                    s.noNetworks,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    s.noNetworksHint,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                } else {
                    myAdvice?.let { advice ->
                        item { MyNetworkCard(advice) }
                    }

                    items(reports) { report ->
                        BandReportCard(report)
                    }

                    item {
                        ChannelTipsCard()
                    }
                }
            }
        }
    }
}

@Composable
private fun MyNetworkCard(advice: ChannelAnalyzer.MyNetworkAdvice) {
    val accents = appAccents()
    val s = t
    val accent = when {
        advice.needsChange -> accents.bad
        advice.betterChannel != null -> accents.warn
        else -> accents.good
    }
    val messageText = when (advice.case) {
        ChannelAnalyzer.AdviceCase.ALREADY_BEST ->
            s.myNetBest.format(advice.channel, s.bandLabel(advice.band))
        ChannelAnalyzer.AdviceCase.OK_BUT_BETTER_EXISTS ->
            s.myNetOkBut.format(advice.channel, advice.betterChannel ?: advice.channel)
        ChannelAnalyzer.AdviceCase.INTERFERING ->
            s.myNetInterfering.format(advice.channel, advice.betterChannel ?: advice.channel)
        ChannelAnalyzer.AdviceCase.OVERLOADED ->
            s.myNetOverloaded.format(advice.channel, advice.betterChannel ?: advice.channel)
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = accent.copy(alpha = 0.10f),
        ),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_wifi),
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = s.myNetworkLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = advice.ssid,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${s.channel} ${advice.channel}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                    )
                    Text(
                        text = s.bandLabel(advice.band),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = messageText,
                style = MaterialTheme.typography.bodyMedium,
            )
            if (advice.betterChannel != null) {
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.16f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = "${s.recommendedChannel}: ${advice.betterChannel}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                    )
                }
            }
        }
    }
}

@Composable
private fun BandReportCard(report: ChannelAnalyzer.BandReport) {
    val s = t
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = s.bandLabel(report.band),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.weight(1f))
                report.best?.let { best ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF00639B).copy(alpha = 0.12f))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = "→ ${s.channel} ${best.channel}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00639B),
                        )
                    }
                }
            }

            report.best?.let { best ->
                Spacer(Modifier.height(6.dp))
                Text(
                    text = when (best.rating) {
                        3 -> s.adviceFree.format(best.channel)
                        2 -> s.adviceModerate.format(best.channel)
                        else -> s.adviceAllBusy.format(best.channel)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(Modifier.height(14.dp))

            if (report.is24) {
                val shown = report.stats.filter { it.channel in listOf(1, 6, 11) }
                if (shown.isNotEmpty()) {
                    Text(
                        s.nonOverlapping,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(Modifier.height(8.dp))
                    shown.forEach { stat ->
                        ChannelBar(stat = stat, isBest = stat.channel == report.best?.channel)
                        Spacer(Modifier.height(6.dp))
                    }

                    Spacer(Modifier.height(4.dp))
                    Text(
                        s.otherChannels,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(Modifier.height(8.dp))
                    report.stats.filter { it.channel !in listOf(1, 6, 11) }.forEach { stat ->
                        ChannelBar(stat = stat, isBest = false)
                        Spacer(Modifier.height(6.dp))
                    }
                }
            } else {
                Text(
                    s.topChannelsByLoad,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(8.dp))
                val sorted = report.stats.sortedBy { it.load }.take(10)
                sorted.forEach { stat ->
                    ChannelBar(stat = stat, isBest = stat.channel == report.best?.channel)
                    Spacer(Modifier.height(6.dp))
                }
            }
        }
    }
}

@Composable
private fun ChannelBar(stat: ChannelAnalyzer.ChannelStat, isBest: Boolean) {
    val s = t
    val maxLoad = 200.0
    val fraction = (stat.load / maxLoad).coerceIn(0.0, 1.0).toFloat()
    val barColor = when (stat.rating) {
        3 -> Color(0xFF2E7D32)
        2 -> Color(0xFFF57C00)
        1 -> Color(0xFFD84315)
        else -> Color(0xFFB71C1C)
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "ch ${stat.channel}",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (isBest) FontWeight.Bold else FontWeight.Normal,
            color = if (isBest) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(44.dp),
        )
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
        ) {
            if (fraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(barColor.copy(alpha = 0.8f)),
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isBest) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = when (stat.rating) {
                    3 -> s.channelFree
                    2 -> s.channelModerate
                    1 -> s.channelBusy
                    else -> s.channelOverloaded
                },
                style = MaterialTheme.typography.labelSmall,
                color = barColor,
                fontWeight = if (isBest) FontWeight.SemiBold else FontWeight.Normal,
            )
        }
    }
}

@Composable
private fun ChannelTipsCard() {
    val s = t
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
        ),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                s.howToApply,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(8.dp))
            BulletPoint(s.howToApply1)
            BulletPoint(s.howToApply2)
            BulletPoint(s.howToApply3)
            BulletPoint(s.howToApply4)
            BulletPoint(s.howToApply5)
        }
    }
}

@Composable
private fun ChannelPermissionCard(onRequest: () -> Unit, onOpenSettings: () -> Unit) {
    val s = t
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    s.needsPermission,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                s.channelPermissionText,
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onRequest, shape = RoundedCornerShape(12.dp)) {
                    Text(s.allow)
                }
                TextButton(onClick = onOpenSettings) {
                    Text(s.openSettings)
                }
            }
        }
    }
}

private fun hasWifiPermission(context: Context): Boolean {
    val fineLocation = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val nearby = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.NEARBY_WIFI_DEVICES,
        ) == PackageManager.PERMISSION_GRANTED
        return fineLocation && nearby
    }
    return fineLocation
}

private fun wifiPermissions(): Array<String> =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        arrayOf(
            Manifest.permission.NEARBY_WIFI_DEVICES,
            Manifest.permission.ACCESS_FINE_LOCATION,
        )
    } else {
        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
    }
