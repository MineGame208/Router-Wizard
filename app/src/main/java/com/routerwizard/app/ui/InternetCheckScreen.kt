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
import com.routerwizard.app.net.InternetCheck
import com.routerwizard.app.net.InternetCheckKind
import com.routerwizard.app.net.InternetChecker
import com.routerwizard.app.net.InternetReport
import com.routerwizard.app.net.InternetVerdict
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun InternetCheckScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val s = t
    var report by remember { mutableStateOf<InternetReport?>(null) }
    var running by remember { mutableStateOf(true) }
    var key by remember { mutableIntStateOf(0) }

    LaunchedEffect(key) {
        running = true
        report = withContext(Dispatchers.IO) { InternetChecker.run(context) }
        running = false
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = s.internetCheckTitle,
                onBack = onBack,
                actions = {
                    IconButton(onClick = { if (!running) key++ }) {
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
                            Text(s.checkingInternet, style = MaterialTheme.typography.bodyMedium)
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
                        Column(Modifier.padding(vertical = 8.dp)) {
                            r.checks.forEach { check ->
                                CheckRow(check)
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = { if (!running) key++ },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    enabled = !running,
                ) {
                    Text(s.internetCheckBtn, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

private fun checkLabel(s: Strings, kind: InternetCheckKind): String = when (kind) {
    InternetCheckKind.WIFI -> s.icWifi
    InternetCheckKind.GATEWAY -> s.icGateway
    InternetCheckKind.INTERNET -> s.icInternet
    InternetCheckKind.DNS -> s.icDns
    InternetCheckKind.PORTAL -> s.icPortal
}

@Composable
private fun VerdictCard(report: InternetReport) {
    val s = t
    val accents = appAccents()
    val accent: Color
    val title: String
    val body: String
    when (report.verdict) {
        InternetVerdict.OK -> {
            accent = accents.good
            title = s.icVerdictOkT
            body = s.icVerdictOkB
        }
        InternetVerdict.NO_INTERNET -> {
            accent = accents.bad
            title = s.icVerdictNoT
            body = s.icVerdictNoB
        }
        InternetVerdict.CAPTIVE -> {
            accent = accents.warn
            title = s.icVerdictCaptiveT
            body = s.icVerdictCaptiveB
        }
        InternetVerdict.SLOW -> {
            accent = accents.warn
            title = s.icVerdictSlowT
            body = s.icVerdictSlowB
        }
        InternetVerdict.NOT_CONNECTED -> {
            accent = accents.bad
            title = s.icVerdictNotConnectedT
            body = s.icVerdictNotConnectedB
        }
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
                        text = when (report.verdict) {
                            InternetVerdict.OK -> "✓"
                            InternetVerdict.NO_INTERNET, InternetVerdict.NOT_CONNECTED -> "✕"
                            else -> "!"
                        },
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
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
private fun CheckRow(check: InternetCheck) {
    val s = t
    val accents = appAccents()
    val accent = if (check.ok) accents.good else accents.bad
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = if (check.ok) "✓" else "✕",
                color = accent,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = checkLabel(s, check.kind),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (check.detail.isNotBlank()) {
                Text(
                    text = check.detail,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline,
                )
            }
        }
        Text(
            text = if (check.ok) s.icOk else s.icFail,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = accent,
        )
    }
}
