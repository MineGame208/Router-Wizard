package com.routerwizard.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.routerwizard.app.R
import com.routerwizard.app.data.AppSettingsStore
import com.routerwizard.app.i18n.t
import com.routerwizard.app.net.NetworkInfo
import com.routerwizard.app.net.NetworkUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun HomeScreen(
    onOpenPanel: (String) -> Unit,
    onFindRouter: () -> Unit,
    onBrands: () -> Unit,
    onWifiScan: () -> Unit,
    onChannelAnalysis: () -> Unit,
    onDiagnostics: () -> Unit,
    onInternetCheck: () -> Unit,
    onLanDevices: () -> Unit,
    onSignalMonitor: () -> Unit,
    onPlacement: () -> Unit,
    onPasswordCheck: () -> Unit,
    onMyNetwork: () -> Unit,
    onErrorGuide: () -> Unit,
    onSpeedTest: () -> Unit,
    onQrExport: () -> Unit,
    onProviders: () -> Unit,
    onTips: () -> Unit,
    onSettings: () -> Unit,
    resumeTitle: String? = null,
    onResume: () -> Unit = {},
) {
    val context = LocalContext.current
    val accents = appAccents()
    val s = t
    val showInfo = remember { AppSettingsStore.showHomeInfo(context) }
    var info by remember { mutableStateOf(NetworkInfo(null, null, null)) }
    var loading by remember { mutableStateOf(true) }
    var vpnActive by remember { mutableStateOf(false) }
    var refreshKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(refreshKey) {
        loading = true
        info = withContext(Dispatchers.IO) { NetworkUtils.networkInfo(context) }
        vpnActive = withContext(Dispatchers.IO) { com.routerwizard.app.net.VpnDetector.isVpnActive(context) }
        loading = false
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = s.homeTitle,
                actions = {
                    IconButton(onClick = onSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = s.settings)
                    }
                    IconButton(onClick = { refreshKey++ }) {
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
            item { HeroCard(info = info, loading = loading, vpnActive = vpnActive) }

            item {
                Button(
                    onClick = {
                        val gateway = info.gateway
                        onOpenPanel(if (gateway != null) "http://$gateway" else "http://192.168.0.1")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Icon(Icons.Filled.Settings, contentDescription = null)
                    Spacer(Modifier.width(10.dp))
                    Text(s.openRouterPanel, fontWeight = FontWeight.SemiBold)
                }
            }

            if (resumeTitle != null) {
                item { ResumeCard(title = resumeTitle, onClick = onResume) }
            }

            // Основные инструменты — сетка 2×2 с крупными иконками.
            item { SectionTitle(s.overview) }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        GridTile(
                            modifier = Modifier.weight(1f),
                            icon = painterResource(R.drawable.ic_wifi),
                            title = s.wifiNetworks,
                            subtitle = s.wifiNetworksSub,
                            tint = accents.channel,
                            onClick = onWifiScan,
                        )
                        GridTile(
                            modifier = Modifier.weight(1f),
                            icon = painterResource(R.drawable.ic_wifi),
                            title = s.channels,
                            subtitle = s.channelsSub,
                            tint = accents.network,
                            onClick = onChannelAnalysis,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        GridTile(
                            modifier = Modifier.weight(1f),
                            icon = painterResource(R.drawable.ic_speed),
                            title = s.diagnostics,
                            subtitle = s.diagnosticsSub,
                            tint = accents.diagnostics,
                            onClick = onDiagnostics,
                        )
                        GridTile(
                            modifier = Modifier.weight(1f),
                            icon = painterResource(R.drawable.ic_speed),
                            title = s.speedTest,
                            subtitle = s.speedTestSub,
                            tint = accents.speed,
                            onClick = onSpeedTest,
                        )
                    }
                }
            }

            item { SectionTitle(s.tools) }

            item {
                ActionTile(
                    icon = painterResource(R.drawable.ic_speed),
                    title = s.internetCheckTitle,
                    subtitle = s.internetCheckBtn,
                    tint = accents.good,
                    onClick = onInternetCheck,
                )
            }
            item {
                ActionTile(
                    icon = rememberVectorPainter(Icons.Filled.Search),
                    title = s.findRouter,
                    subtitle = s.findRouterSub,
                    tint = accents.network,
                    onClick = onFindRouter,
                )
            }
            item {
                ActionTile(
                    icon = rememberVectorPainter(Icons.Filled.Lock),
                    title = s.brandsPasswords,
                    subtitle = s.brandsPasswordsSub,
                    tint = accents.share,
                    onClick = onBrands,
                )
            }
            item {
                ActionTile(
                    icon = painterResource(R.drawable.ic_qr),
                    title = s.wifiQr,
                    subtitle = s.wifiQrSub,
                    tint = accents.share,
                    onClick = onQrExport,
                )
            }
            item {
                ActionTile(
                    icon = rememberVectorPainter(Icons.Filled.Person),
                    title = s.providerProfile,
                    subtitle = s.providerProfileSub,
                    tint = accents.profile,
                    onClick = onProviders,
                )
            }
            item {
                ActionTile(
                    icon = rememberVectorPainter(Icons.Filled.Info),
                    title = s.setupTips,
                    subtitle = s.setupTipsSub,
                    tint = accents.profile,
                    onClick = onTips,
                )
            }

            item { SectionTitle(s.sectionMore) }
            item {
                ActionTile(
                    icon = painterResource(R.drawable.ic_wifi),
                    title = s.myNetworkTitle,
                    subtitle = s.tileMyNetworkSub,
                    tint = accents.diagnostics,
                    onClick = onMyNetwork,
                )
            }
            item {
                ActionTile(
                    icon = painterResource(R.drawable.ic_wifi),
                    title = s.lanTitle,
                    subtitle = s.tileLanSub,
                    tint = accents.network,
                    onClick = onLanDevices,
                )
            }
            item {
                ActionTile(
                    icon = painterResource(R.drawable.ic_wifi),
                    title = s.signalTitle,
                    subtitle = s.tileSignalSub,
                    tint = accents.channel,
                    onClick = onSignalMonitor,
                )
            }
            item {
                ActionTile(
                    icon = rememberVectorPainter(Icons.Filled.Lock),
                    title = s.passwordTitle,
                    subtitle = s.tilePasswordSub,
                    tint = accents.speed,
                    onClick = onPasswordCheck,
                )
            }
            item {
                ActionTile(
                    icon = rememberVectorPainter(Icons.Filled.Home),
                    title = s.placementTitle,
                    subtitle = s.tilePlacementSub,
                    tint = accents.share,
                    onClick = onPlacement,
                )
            }
            item {
                ActionTile(
                    icon = rememberVectorPainter(Icons.Filled.Warning),
                    title = s.errorsTitle,
                    subtitle = s.tileErrorsSub,
                    tint = accents.speed,
                    onClick = onErrorGuide,
                )
            }

            item { SectionTitle(s.popularPanelAddresses) }
            item { CommonAddressesCard(onOpenPanel) }

            if (showInfo) {
                item { DisclaimerCard() }
            }
        }
    }
}

/** Крупная плитка сетки 2×2 на главном экране. */
@Composable
private fun GridTile(
    modifier: Modifier,
    icon: Painter,
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ResumeCard(title: String, onClick: () -> Unit) {
    val s = t
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Filled.Refresh,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = s.continueWhereYouLeft,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Icon(
                Icons.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

@Composable
private fun HeroCard(info: NetworkInfo, loading: Boolean, vpnActive: Boolean) {
    val s = t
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
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_wifi),
                        contentDescription = null,
                        tint = Color.White,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = s.currentNetwork,
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp,
                    )
                    if (loading) {
                        Text(s.determining, color = Color.White, style = MaterialTheme.typography.titleLarge)
                    } else {
                        Text(
                            text = info.ssid ?: s.networkNotDetected,
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                if (!loading) {
                    VpnBadge(active = vpnActive)
                }
            }

            Spacer(Modifier.height(18.dp))

            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.dp,
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HeroChip(label = s.gateway, value = info.gateway ?: s.notFound)
                    HeroChip(label = s.myIp, value = info.localIp ?: "—")
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (info.gateway != null) {
                        s.panelAvailableByGateway
                    } else {
                        s.connectToWifiToFindPanel
                    },
                    color = Color.White.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

/** Компактный значок состояния VPN в правом углу карточки сети. */
@Composable
private fun VpnBadge(active: Boolean) {
    val s = t
    val bg = if (active) Color(0xFFFFE0B2).copy(alpha = 0.25f) else Color.White.copy(alpha = 0.16f)
    val dot = if (active) Color(0xFFFFB74D) else Color(0xFFA5D6A7)
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dot),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = if (active) s.vpnOn else s.vpnOff,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun HeroChip(label: String, value: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.16f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Column {
            Text(
                text = label,
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 10.sp,
            )
            Text(
                text = value,
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun CommonAddressesCard(onOpen: (String) -> Unit) {
    val isEn = com.routerwizard.app.i18n.LocalLanguage.current == com.routerwizard.app.data.AppLanguage.EN
    val addresses = listOf(
        "192.168.0.1" to if (isEn) "TP-Link, D-Link, Tenda" else "TP-Link, D-Link, Tenda",
        "192.168.1.1" to "ASUS, Zyxel, Keenetic",
        "192.168.1.254" to if (isEn) "Some providers" else "Некоторые провайдеры",
        "192.168.31.1" to "Xiaomi",
        "192.168.88.1" to "MikroTik",
        "192.168.3.1" to "Huawei",
        "192.168.8.1" to if (isEn) "Huawei (modems)" else "Huawei (модемы)",
        "10.0.0.1" to if (isEn) "Ubiquiti and providers" else "Ubiquiti и провайдеры",
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column {
            addresses.forEachIndexed { index, (address, hint) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpen("http://$address") }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = address,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = hint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        Icons.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(18.dp),
                    )
                }
                if (index != addresses.lastIndex) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp)
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    )
                }
            }
        }
    }
}

@Composable
private fun DisclaimerCard() {
    val s = t
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            Icons.Filled.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = s.privacyNote,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
