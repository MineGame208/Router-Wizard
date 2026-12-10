package com.routerwizard.app.ui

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.routerwizard.app.i18n.Strings
import com.routerwizard.app.i18n.t
import com.routerwizard.app.net.DiagnosticCheck
import com.routerwizard.app.net.DiagnosticKind
import com.routerwizard.app.net.DiagnosticLevel
import com.routerwizard.app.net.DiagnosticReport
import com.routerwizard.app.net.NetworkDiagnostics
import com.routerwizard.app.net.VerdictKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun DiagnosticsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val s = t
    var report by remember { mutableStateOf<DiagnosticReport?>(null) }
    var running by remember { mutableStateOf(true) }
    var refreshKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(refreshKey) {
        running = true
        report = withContext(Dispatchers.IO) { NetworkDiagnostics.run(context) }
        running = false
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = s.diagnosticsTitle,
                onBack = onBack,
                actions = {
                    IconButton(onClick = { if (!running) refreshKey++ }) {
                        Icon(Icons.Filled.Refresh, contentDescription = s.recheck)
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
            if (running) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(14.dp))
                            Text(s.checkingNetwork, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            report?.let { r ->
                item { VerdictCard(r) }
                item { SectionTitle(s.stepByStep) }
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    ) {
                        Column(Modifier.padding(vertical = 12.dp)) {
                            r.checks.forEachIndexed { index, check ->
                                CheckStep(
                                    check = check,
                                    isFirst = index == 0,
                                    isLast = index == r.checks.lastIndex,
                                    index = index + 1,
                                )
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = { if (!running) refreshKey++ },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    enabled = !running,
                ) {
                    Text(s.recheck, fontWeight = FontWeight.SemiBold)
                }
            }

            report?.let { r ->
                item {
                    OutlinedButton(
                        onClick = {
                            val text = buildReportText(context, s, r)
                            val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(android.content.Intent.EXTRA_SUBJECT, s.reportTitle)
                                putExtra(android.content.Intent.EXTRA_TEXT, text)
                            }
                            runCatching {
                                context.startActivity(
                                    android.content.Intent.createChooser(intent, s.shareReport)
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Text(s.shareReport, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

/** Формирует текстовый отчёт о диагностике для отправки в поддержку. */
private fun buildReportText(
    context: android.content.Context,
    s: Strings,
    report: DiagnosticReport,
): String {
    val version = try {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: ""
    } catch (e: Exception) {
        ""
    }
    val df = java.text.SimpleDateFormat("dd.MM.yyyy HH:mm", java.util.Locale.getDefault())
    val sb = StringBuilder()
    sb.appendLine("${s.reportTitle} (${context.getString(com.routerwizard.app.R.string.app_name)} v$version)")
    sb.appendLine(df.format(java.util.Date()))
    sb.appendLine()
    val verdict = when (report.verdict) {
        VerdictKind.NO_INTERNET -> s.verdictNoInternetT
        VerdictKind.BAD_WIFI -> s.verdictWifiT
        VerdictKind.SLOW_ROUTER -> s.verdictRouterT
        VerdictKind.SLOW_INTERNET -> s.verdictInternetT
        VerdictKind.OK -> s.verdictOkT
    }
    sb.appendLine("${s.diagnosticsTitle}: $verdict")
    sb.appendLine()
    report.checks.forEach { check ->
        val status = when (check.level) {
            com.routerwizard.app.net.DiagnosticLevel.GOOD -> "OK"
            com.routerwizard.app.net.DiagnosticLevel.WARN -> "WARN"
            com.routerwizard.app.net.DiagnosticLevel.BAD -> "FAIL"
            com.routerwizard.app.net.DiagnosticLevel.INFO -> "—"
        }
        sb.appendLine("• ${checkTitle(s, check.kind)}: ${checkValue(s, check)} [$status]")
    }
    return sb.toString()
}

private fun checkTitle(s: Strings, kind: DiagnosticKind): String = when (kind) {
    DiagnosticKind.CONNECTION -> s.dCheckConnection
    DiagnosticKind.VPN -> s.dVpn
    DiagnosticKind.WIFI_SIGNAL -> s.dWifiSignal
    DiagnosticKind.ROUTER -> s.dRouter
    DiagnosticKind.INTERNET -> s.dInternet
    DiagnosticKind.DNS -> s.dDns
}

private fun checkHint(s: Strings, check: DiagnosticCheck): String = when (check.kind) {
    DiagnosticKind.CONNECTION -> when {
        check.value.contains("VPN", ignoreCase = true) -> s.dVpnHint
        check.value.startsWith("Wi-Fi") -> s.dWifiGood
        check.value == "—" -> s.dInternetUnavailableHint
        else -> s.dCheckConnection
    }
    DiagnosticKind.VPN -> s.dVpnHint
    DiagnosticKind.WIFI_SIGNAL -> when (check.level) {
        DiagnosticLevel.GOOD -> s.dWifiGood
        DiagnosticLevel.WARN -> s.dWifiMedium
        else -> s.dWifiWeak
    }
    DiagnosticKind.ROUTER -> when (check.level) {
        DiagnosticLevel.GOOD -> s.dRouterFast
        DiagnosticLevel.WARN -> s.dRouterSlow
        else -> s.dRouterVerySlow
    }
    DiagnosticKind.INTERNET -> when (check.level) {
        DiagnosticLevel.GOOD -> s.dInternetFast
        DiagnosticLevel.WARN -> s.dInternetModerate
        else -> if (check.value.isBlank()) s.dInternetUnavailableHint else s.dInternetSlow
    }
    DiagnosticKind.DNS -> if (check.value.isBlank()) s.dDnsHint else s.dDnsCurrent
}

private fun checkValue(s: Strings, check: DiagnosticCheck): String = when (check.kind) {
    DiagnosticKind.INTERNET -> if (check.value.isBlank()) s.dInternetUnavailable else check.value
    DiagnosticKind.DNS -> if (check.value.isBlank()) s.dDnsAuto else check.value
    DiagnosticKind.VPN -> s.dVpnOn
    else -> check.value
}

@Composable
private fun VerdictCard(report: DiagnosticReport) {
    val s = t
    val overall = when {
        report.checks.any { it.level == DiagnosticLevel.BAD } -> DiagnosticLevel.BAD
        report.checks.any { it.level == DiagnosticLevel.WARN } -> DiagnosticLevel.WARN
        else -> DiagnosticLevel.GOOD
    }
    val accent = levelColor(overall)
    val (title, body) = when (report.verdict) {
        VerdictKind.NO_INTERNET -> s.verdictNoInternetT to s.verdictNoInternetB
        VerdictKind.BAD_WIFI -> s.verdictWifiT to s.verdictWifiB.format(report.wifiRssi ?: 0)
        VerdictKind.SLOW_ROUTER -> s.verdictRouterT to s.verdictRouterB
        VerdictKind.SLOW_INTERNET -> s.verdictInternetT to s.verdictInternetB
        VerdictKind.OK -> s.verdictOkT to s.verdictOkB
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.10f)),
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = when (overall) {
                            DiagnosticLevel.GOOD -> "✓"
                            DiagnosticLevel.WARN -> "!"
                            else -> "✕"
                        },
                        color = accent,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = accent,
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun CheckStep(
    check: DiagnosticCheck,
    isFirst: Boolean,
    isLast: Boolean,
    index: Int,
) {
    val s = t
    val accent = levelColor(check.level)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(32.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(10.dp)
                    .background(if (isFirst) Color.Transparent else MaterialTheme.colorScheme.outlineVariant),
            )
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = when (check.level) {
                        DiagnosticLevel.GOOD -> "✓"
                        DiagnosticLevel.WARN -> "!"
                        DiagnosticLevel.BAD -> "✕"
                        DiagnosticLevel.INFO -> index.toString()
                    },
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                )
            }
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(if (isLast) 0.dp else 44.dp)
                    .background(if (isLast) Color.Transparent else MaterialTheme.colorScheme.outlineVariant),
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = 4.dp, bottom = 6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = checkTitle(s, check.kind),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = checkValue(s, check),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = accent,
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = checkHint(s, check),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun levelColor(level: DiagnosticLevel): Color {
    val accents = appAccents()
    return when (level) {
        DiagnosticLevel.GOOD -> accents.good
        DiagnosticLevel.WARN -> accents.warn
        DiagnosticLevel.BAD -> accents.bad
        DiagnosticLevel.INFO -> accents.network
    }
}
