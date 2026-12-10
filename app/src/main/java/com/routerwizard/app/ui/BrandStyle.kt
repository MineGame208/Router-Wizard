package com.routerwizard.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Стилизованные иконки брендов: фирменный цвет + монограмма.
 * Официальные логотипы не используются из-за товарных знаков.
 */
private val brandColors = mapOf(
    "TP-Link" to Color(0xFF26A69A),
    "ASUS" to Color(0xFF1565C0),
    "Keenetic" to Color(0xFF0097D7),
    "MikroTik" to Color(0xFF37474F),
    "Xiaomi (Mi Wi-Fi)" to Color(0xFFFF6900),
    "D-Link" to Color(0xFF00853F),
    "NETGEAR" to Color(0xFF6B2C91),
    "Tenda" to Color(0xFFE53935),
    "Huawei" to Color(0xFFCF0A2C),
    "Zyxel" to Color(0xFF1A237E),
    "Mercusys" to Color(0xFF00A0E9),
    "Ubiquiti (UniFi / Edge)" to Color(0xFF0559C9),
    "Google Nest Wifi" to Color(0xFF4285F4),
    "eero" to Color(0xFF2C6BED),
    "OpenWrt" to Color(0xFF1793D1),
    "ZTE" to Color(0xFF0057B8),
    "Sercomm / Sagemcom (провайдеры)" to Color(0xFFE4581B),
    "Eltex" to Color(0xFF1C3F94),
    "Другой роутер" to Color(0xFF607D8B),
)

fun brandColor(name: String): Color = brandColors[name] ?: Color(0xFF546E7A)

fun brandMonogram(name: String): String {
    val letters = name.filter { it.isLetterOrDigit() }
    return if (letters.isEmpty()) "?" else letters.take(2).uppercase()
}

@Composable
fun BrandBadge(
    name: String,
    size: Dp = 44.dp,
) {
    val color = brandColor(name)
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(color, lerp(color, Color.Black, 0.32f)),
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = brandMonogram(name),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.34f).sp,
        )
    }
}
