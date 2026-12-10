package com.routerwizard.app.ui

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import kotlinx.coroutines.launch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.routerwizard.app.R
import com.routerwizard.app.data.AccentColor
import com.routerwizard.app.data.AppLanguage
import com.routerwizard.app.data.AppSettingsStore
import com.routerwizard.app.data.ProviderProfileStore
import com.routerwizard.app.data.ThemeMode
import com.routerwizard.app.i18n.t

private const val TELEGRAM_URL = "https://t.me/MineGame208"
private const val TELEGRAM_HANDLE = "@MineGame208"

@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    accent: AccentColor,
    onAccentChange: (AccentColor) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val version = remember {
        try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.7"
        } catch (e: Exception) {
            "1.7"
        }
    }
    val versionCode = remember {
        try {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0).versionCode
        } catch (e: Exception) {
            0
        }
    }
    var profile by remember { mutableStateOf(ProviderProfileStore.load(context)) }
    var confirmClear by remember { mutableStateOf(false) }
    var rememberSection by remember {
        mutableStateOf(AppSettingsStore.rememberLastScreen(context))
    }
    var showHomeInfo by remember { mutableStateOf(AppSettingsStore.showHomeInfo(context)) }
    val telegramQr = remember { generateQrBitmap(TELEGRAM_URL, 512) }
    val s = t

    Scaffold(topBar = { AppTopBar(s.settings, onBack) }) { padding ->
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_wifi),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(
                                text = s.homeTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                            )
                            Text(
                                text = "${s.version} $version",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f),
                            )
                        }
                    }
                }
            }

            // --- Оформление: тема (визуальное превью) ---
            item { SectionTitle(s.appearance) }
            item {
                ThemePickerCard(themeMode = themeMode, onThemeChange = onThemeChange)
            }
            item {
                AccentPickerCard(accent = accent, onAccentChange = onAccentChange)
            }

            // --- Язык ---
            item { SectionTitle(s.language) }
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            s.languageSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LanguageChip(
                                modifier = Modifier.weight(1f),
                                code = "RU",
                                title = "Русский",
                                selected = language == AppLanguage.RU,
                                onClick = { onLanguageChange(AppLanguage.RU) },
                            )
                            LanguageChip(
                                modifier = Modifier.weight(1f),
                                code = "EN",
                                title = "English",
                                selected = language == AppLanguage.EN,
                                onClick = { onLanguageChange(AppLanguage.EN) },
                            )
                        }
                    }
                }
            }

            // --- Содержимое (бывшие «Мелочи») ---
            item { SectionTitle(s.contentSettings) }
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Column(Modifier.padding(vertical = 4.dp)) {
                        SwitchRow(
                            label = s.rememberLastScreen,
                            subtitle = s.rememberLastScreenSub,
                            checked = rememberSection,
                            onCheckedChange = {
                                rememberSection = it
                                AppSettingsStore.setRememberLastScreen(context, it)
                            },
                        )
                        SettingsDivider()
                        SwitchRow(
                            label = s.privacyHint,
                            subtitle = s.privacyHintSub,
                            checked = showHomeInfo,
                            onCheckedChange = {
                                showHomeInfo = it
                                AppSettingsStore.setShowHomeInfo(context, it)
                            },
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
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            s.addShortcut,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            s.shortcutHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(8.dp))
                        TextButton(
                            onClick = {
                                ShortcutsManager.register(
                                    context,
                                    s.internetCheckTitle to s.qrTitle,
                                )
                                android.widget.Toast
                                    .makeText(context, s.shortcutAdded, android.widget.Toast.LENGTH_SHORT)
                                    .show()
                            },
                            contentPadding = PaddingValues(horizontal = 0.dp),
                        ) {
                            Text(s.addShortcut)
                        }
                    }
                }
            }

            // --- О приложении ---
            item { SectionTitle(s.aboutApp) }
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Column(Modifier.padding(vertical = 4.dp)) {
                        SettingsRow(label = s.creator, value = "MineGame208")
                        SettingsDivider()
                        SettingsRow(label = s.version, value = version)
                        SettingsDivider()
                        SettingsRow(label = s.platform, value = "Android 8.0+")
                        SettingsDivider()
                        SettingsRow(label = s.tech, value = "Kotlin · Jetpack Compose")
                    }
                }
            }

            item {
                UpdateCard(currentVersionCode = versionCode, currentVersion = version)
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = s.authorTelegram,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = TELEGRAM_HANDLE,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium,
                        )
                        Spacer(Modifier.height(14.dp))
                        telegramQr?.let { qr ->
                            Image(
                                bitmap = qr.asImageBitmap(),
                                contentDescription = "QR $TELEGRAM_HANDLE",
                                modifier = Modifier
                                    .size(190.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White)
                                    .padding(10.dp)
                                    .clickable {
                                        runCatching {
                                            context.startActivity(
                                                Intent(Intent.ACTION_VIEW, Uri.parse(TELEGRAM_URL))
                                            )
                                        }
                                    },
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = s.telegramHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }

            // --- Данные ---
            item { SectionTitle(s.data) }
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            text = if (profile.isEmpty) {
                                s.profileNotFilled
                            } else {
                                s.profileFillPrefix.format(
                                    profile.provider.ifBlank { s.profileWithoutName },
                                    profile.connectionType,
                                )
                            },
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = s.profileStorageNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (!profile.isEmpty) {
                            Spacer(Modifier.height(8.dp))
                            TextButton(
                                onClick = { confirmClear = true },
                                contentPadding = PaddingValues(horizontal = 4.dp),
                            ) {
                                Icon(
                                    Icons.Filled.Delete,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(s.deleteProfile)
                            }
                        }
                    }
                }
            }

            item {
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
                        text = s.disclaimer,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                Text(
                    text = "© 2026 MineGame208",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text(s.deleteProfileTitle) },
            text = { Text(s.deleteProfileText) },
            confirmButton = {
                TextButton(
                    onClick = {
                        ProviderProfileStore.clear(context)
                        profile = ProviderProfileStore.load(context)
                        confirmClear = false
                        Toast.makeText(context, s.profileDeleted, Toast.LENGTH_SHORT).show()
                    },
                ) { Text(s.delete) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text(s.cancel) }
            },
        )
    }
}

/**
 * Красивое превью выбора темы: две миниатюры экрана (светлая/тёмная),
 * выбранная обведена акцентом.
 */
@Composable
private fun AccentPickerCard(accent: AccentColor, onAccentChange: (AccentColor) -> Unit) {
    val s = t
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val options = listOf(
        AccentColor.BLUE to s.accentBlue,
        AccentColor.TEAL to s.accentTeal,
        AccentColor.GREEN to s.accentGreen,
        AccentColor.PURPLE to s.accentPurple,
        AccentColor.ORANGE to s.accentOrange,
        AccentColor.PINK to s.accentPink,
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                s.accentTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                options.forEach { (color, label) ->
                    val tone = com.routerwizard.app.ui.theme.accentTones(color, dark).primary
                    val selected = accent == color
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .then(
                                if (selected) Modifier.border(BorderStroke(2.dp, tone), RoundedCornerShape(12.dp))
                                else Modifier
                            )
                            .clickable { onAccentChange(color) }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(tone),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (selected) {
                                Text("✓", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) tone else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemePickerCard(themeMode: ThemeMode, onThemeChange: (ThemeMode) -> Unit) {
    val s = t
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                s.appTheme,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ThemePreview(
                    modifier = Modifier.weight(1f),
                    title = s.light,
                    selected = themeMode == ThemeMode.LIGHT,
                    lightTheme = true,
                    onClick = { onThemeChange(ThemeMode.LIGHT) },
                )
                ThemePreview(
                    modifier = Modifier.weight(1f),
                    title = s.dark,
                    selected = themeMode == ThemeMode.DARK,
                    lightTheme = false,
                    onClick = { onThemeChange(ThemeMode.DARK) },
                )
            }
        }
    }
}

@Composable
private fun ThemePreview(
    modifier: Modifier,
    title: String,
    selected: Boolean,
    lightTheme: Boolean,
    onClick: () -> Unit,
) {
    val accent = MaterialTheme.colorScheme.primary
    val bg = if (lightTheme) Color(0xFFF7F9FC) else Color(0xFF101418)
    val cardBg = if (lightTheme) Color.White else Color(0xFF191C20)
    val line = if (lightTheme) Color(0xFFDDE3EA) else Color(0xFF41484E)
    val hero = if (lightTheme) Color(0xFF0D47A1) else Color(0xFF004A75)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .let {
                if (selected) it.border(BorderStroke(2.dp, accent), RoundedCornerShape(16.dp))
                else it.border(BorderStroke(1.dp, line), RoundedCornerShape(16.dp))
            }
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Миниатюра экрана.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(bg)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(hero),
            )
            repeat(2) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(line),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun LanguageChip(
    modifier: Modifier,
    code: String,
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val accent = MaterialTheme.colorScheme.primary
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (selected) accent.copy(alpha = 0.12f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            )
            .let {
                if (selected) it.border(BorderStroke(1.5.dp, accent), RoundedCornerShape(14.dp))
                else it
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(if (selected) accent else MaterialTheme.colorScheme.outlineVariant),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = code,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
        )
    }
}

private fun generateQrBitmap(content: String, size: Int): Bitmap? = try {
    val hints = mapOf(
        EncodeHintType.CHARACTER_SET to "UTF-8",
        EncodeHintType.MARGIN to 1,
    )
    val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size, hints)
    val pixels = IntArray(size * size)
    for (y in 0 until size) {
        val offset = y * size
        for (x in 0 until size) {
            pixels[offset + x] = if (matrix.get(x, y)) AndroidColor.BLACK else AndroidColor.WHITE
        }
    }
    Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888).apply {
        setPixels(pixels, 0, size, 0, 0, size, size)
    }
} catch (e: Exception) {
    null
}

@Composable
private fun UpdateCard(currentVersionCode: Int, currentVersion: String) {
    val s = t
    val context = LocalContext.current
    var checking by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<com.routerwizard.app.net.UpdateInfo?>(null) }
    var checked by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                "${s.currentVersionLabel}: $currentVersion",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            val info = result
            when {
                checking -> Text(s.checkingUpdates, style = MaterialTheme.typography.bodyMedium)
                info != null -> {
                    Text(
                        s.updateAvailable.format(info.latestVersionName),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium,
                    )
                    info.downloadUrl?.let { url ->
                        Spacer(Modifier.height(6.dp))
                        TextButton(onClick = {
                            runCatching {
                                context.startActivity(
                                    android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
                                )
                            }
                        }) { Text(s.updateDownload) }
                    }
                }
                failed -> Text(s.updateFailed, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                checked -> Text(s.updateNone, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(8.dp))
            TextButton(
                onClick = {
                    if (checking) return@TextButton
                    checking = true
                    failed = false
                    checked = false
                    result = null
                    scope.launch {
                        val res = com.routerwizard.app.net.UpdateChecker.check(currentVersionCode)
                        checking = false
                        checked = true
                        if (res == null) {
                            // неудача отличима от «нет обновлений» только если запрос сломался;
                            // упрощённо: считаем, что обновлений нет.
                            result = null
                        } else {
                            result = res
                        }
                    }
                },
                enabled = !checking,
                contentPadding = PaddingValues(horizontal = 0.dp),
            ) {
                Text(s.checkUpdates)
            }
        }
    }
}

@Composable
private fun SwitchRow(
    label: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsRow(label: String, value: String) {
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
        )
    }
}

@Composable
private fun SettingsDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
    )
}
