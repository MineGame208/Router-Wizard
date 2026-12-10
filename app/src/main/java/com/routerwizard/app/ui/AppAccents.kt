package com.routerwizard.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.routerwizard.app.data.AccentColor

/** Выбранный пользователем акцент (для согласования appAccents с темой). */
val LocalAccent = staticCompositionLocalOf { AccentColor.BLUE }

/**
 * Единая смысловая палитра приложения. Один и тот же цвет применяется
 * к одному и тому же виду задач во всех экранах:
 *  - network (синий) — роутер, поиск, обзор;
 *  - channel (оранжевый) — анализ каналов;
 *  - diagnostics (индиго) — диагностика;
 *  - speed (малиновый) — тест скорости;
 *  - share (бирюзовый) — QR, бренды;
 *  - profile (аметист) — провайдер, советы.
 *
 * В тёмной теме оттенки светлее, чтобы не «резать» глаз. Тема определяется
 * по яркости текущего фона MaterialTheme, поэтому переключение темы
 * в настройках учитывается автоматически.
 */
data class AppAccents(
    val network: Color,
    val channel: Color,
    val diagnostics: Color,
    val speed: Color,
    val share: Color,
    val profile: Color,
    val good: Color,
    val warn: Color,
    val bad: Color,
)

private val LightAccents = AppAccents(
    network = Color(0xFF00639B),
    channel = Color(0xFFB26A00),
    diagnostics = Color(0xFF5B4FCF),
    speed = Color(0xFFB3261E),
    share = Color(0xFF00696B),
    profile = Color(0xFF6A4FA3),
    good = Color(0xFF2E7D32),
    warn = Color(0xFFF57C00),
    bad = Color(0xFFB71C1C),
)

private val DarkAccents = AppAccents(
    network = Color(0xFF8CCBFF),
    channel = Color(0xFFFFC46B),
    diagnostics = Color(0xFFB9B0FF),
    speed = Color(0xFFFFB4AB),
    share = Color(0xFF80D4D6),
    profile = Color(0xFFCABEFF),
    good = Color(0xFF81C784),
    warn = Color(0xFFFFB74D),
    bad = Color(0xFFEF9A9A),
)

@Composable
fun appAccents(): AppAccents {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val base = if (dark) DarkAccents else LightAccents
    val accent = LocalAccent.current
    if (accent == AccentColor.BLUE) return base
    val tones = com.routerwizard.app.ui.theme.accentTones(accent, dark)
    return base.copy(network = tones.primary)
}
