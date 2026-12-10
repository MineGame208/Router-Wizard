package com.routerwizard.app.ui

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.routerwizard.app.R
import com.routerwizard.app.i18n.bandLabel
import com.routerwizard.app.i18n.t
import com.routerwizard.app.net.NetworkUtils
import com.routerwizard.app.net.WifiScanner
import com.routerwizard.app.net.WifiNetwork
import com.routerwizard.app.net.VpnDetector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class MyNetSnapshot(
    val network: WifiNetwork?,
    val gateway: String?,
    val localIp: String?,
    val dns: String?,
    val vpn: Boolean,
)

@Composable
fun MyNetworkScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val s = t
    val accents = appAccents()
    var snap by remember { mutableStateOf<MyNetSnapshot?>(null) }
    var refreshKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(refreshKey) {
        snap = withContext(Dispatchers.IO) { loadSnapshot(context) }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = s.myNetworkTitle,
                onBack = onBack,
                actions = {
                    IconButton(onClick = { refreshKey++ }) {
                        Icon(Icons.Filled.Refresh, contentDescription = s.refresh)
                    }
                },
            )
        },
    ) { padding ->
        val data = snap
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
                                listOf(accents.network, Color(0xFF00838F)),
                            )
                        )
                        .padding(20.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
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
                        Column {
                            Text(
                                text = s.currentNetwork,
                                color = Color.White.copy(alpha = 0.75f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.sp,
                            )
                            Text(
                                text = data?.network?.ssid ?: data?.gateway ?: s.mnNoWifi,
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            if (data != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    ) {
                        Column(Modifier.padding(vertical = 4.dp)) {
                            InfoRow(s.mnSsid, data.network?.ssid ?: s.mnUnknown)
                            divider()
                            InfoRow(
                                s.mnBand,
                                data.network?.let { s.bandLabel(it.band) } ?: s.mnUnknown,
                            )
                            divider()
                            InfoRow(s.mnStandard, data.network?.wifiStandard ?: s.mnUnknown)
                            divider()
                            InfoRow(s.mnChannel, data.network?.channel?.toString() ?: s.mnUnknown)
                            divider()
                            InfoRow(
                                s.mnSignal,
                                data.network?.let { "${it.rssi} dBm" } ?: s.mnUnknown,
                            )
                        }
                    }
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    ) {
                        Column(Modifier.padding(vertical = 4.dp)) {
                            InfoRow(s.mnGateway, data.gateway ?: s.mnUnknown, mono = true)
                            divider()
                            InfoRow(s.mnLocalIp, data.localIp ?: s.mnUnknown, mono = true)
                            divider()
                            InfoRow(s.mnDns, data.dns ?: s.mnUnknown, mono = true)
                            divider()
                            InfoRow(
                                s.mnVpn,
                                if (data.vpn) s.vpnOn else s.vpnOff,
                                color = if (data.vpn) accents.warn else accents.good,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String, mono: Boolean = false, color: Color? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            fontFamily = if (mono) FontFamily.Monospace else null,
            color = color ?: MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun divider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
    )
}

private fun loadSnapshot(context: Context): MyNetSnapshot {
    val info = NetworkUtils.networkInfo(context)
    val ssid = WifiScanner.connectedSsid(context)
    var network: WifiNetwork? = null
    if (ssid != null) {
        val rssi = WifiScanner.currentRssi(context) ?: -100
        val freq = WifiScanner.currentFrequency(context) ?: 0
        val caps = WifiScanner.results(context).firstOrNull { it.ssid == ssid }?.capabilities ?: ""
        network = WifiNetwork(ssid = ssid, bssid = "", rssi = rssi, frequency = freq, capabilities = caps)
    }
    val vpn = VpnDetector.isVpnActive(context)
    val dns = try {
        val cm = context.getSystemService(ConnectivityManager::class.java)
        val net = cm?.activeNetwork
        val lp = net?.let { cm?.getLinkProperties(it) }
        lp?.dnsServers?.firstOrNull()?.hostAddress
    } catch (e: Exception) {
        null
    }
    return MyNetSnapshot(
        network = network,
        gateway = info.gateway,
        localIp = info.localIp,
        dns = dns,
        vpn = vpn,
    )
}
