package com.routerwizard.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.routerwizard.app.data.AccentColor
import com.routerwizard.app.data.AppLanguage
import com.routerwizard.app.data.AppSettingsStore
import com.routerwizard.app.data.RouterBrand
import com.routerwizard.app.data.ThemeMode
import com.routerwizard.app.i18n.t

sealed interface Screen {
    data object Home : Screen
    data object Finder : Screen
    data object Brands : Screen
    data object WifiScan : Screen
    data object ChannelAnalysis : Screen
    data object Diagnostics : Screen
    data object InternetCheck : Screen
    data object LanDevices : Screen
    data object SignalMonitor : Screen
    data object Placement : Screen
    data object PasswordCheck : Screen
    data object MyNetwork : Screen
    data object ErrorGuide : Screen
    data object SpeedTest : Screen
    data object QrExport : Screen
    data object Providers : Screen
    data object Tips : Screen
    data object Settings : Screen
    data class BrandDetail(val brand: RouterBrand) : Screen
    data class Browser(val url: String) : Screen
}

@Composable
fun RouterWizardApp(
    startScreenId: String? = null,
    themeMode: ThemeMode = ThemeMode.LIGHT,
    onThemeChange: (ThemeMode) -> Unit = {},
    language: AppLanguage = AppLanguage.RU,
    onLanguageChange: (AppLanguage) -> Unit = {},
    accent: AccentColor = AccentColor.BLUE,
    onAccentChange: (AccentColor) -> Unit = {},
) {
    val context = LocalContext.current
    var stack by remember {
        mutableStateOf(
            when (startScreenId) {
                "internet_check" -> listOf(Screen.Home, Screen.InternetCheck)
                "qr_export" -> listOf(Screen.Home, Screen.QrExport)
                else -> listOf(Screen.Home)
            }
        )
    }
    val current = stack.last()

    var lastScreenKey by remember {
        mutableStateOf(
            if (AppSettingsStore.rememberLastScreen(context)) AppSettingsStore.lastScreenId(context) else null
        )
    }

    val push: (Screen) -> Unit = { target ->
        val id = screenIdOf(target)
        if (id != null) {
            if (AppSettingsStore.rememberLastScreen(context)) {
                AppSettingsStore.saveLastScreen(context, id)
                lastScreenKey = id
            }
        }
        stack = stack + target
    }
    val pop: () -> Unit = { if (stack.size > 1) stack = stack.dropLast(1) }

    val resumeTitle = lastScreenTitle(lastScreenKey, t)

    BackHandler(enabled = stack.size > 1 && current !is Screen.Browser) { pop() }

    // Анимация переходов: экраны выезжают справа при открытии и уходят
    // вправо при возврате. Браузер (веб-панель) открывается отдельно.
    AnimatedContent(
        targetState = stack,
        transitionSpec = {
            val forward = targetState.size >= initialState.size
            val spec = tween<androidx.compose.ui.unit.IntOffset>(durationMillis = 260)
            val slide = if (forward) {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, animationSpec = spec)
            } else {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, animationSpec = spec)
            }
            slide + fadeIn(tween(180)) togetherWith
                fadeOut(tween(120))
        },
        label = "screen-transition",
    ) { animatedStack ->
        val screen = animatedStack.last()
        when (screen) {
            Screen.Home -> HomeScreen(
            onOpenPanel = { url -> push(Screen.Browser(url)) },
            onFindRouter = { push(Screen.Finder) },
            onBrands = { push(Screen.Brands) },
            onWifiScan = { push(Screen.WifiScan) },
            onChannelAnalysis = { push(Screen.ChannelAnalysis) },
            onDiagnostics = { push(Screen.Diagnostics) },
            onInternetCheck = { push(Screen.InternetCheck) },
            onLanDevices = { push(Screen.LanDevices) },
            onSignalMonitor = { push(Screen.SignalMonitor) },
            onPlacement = { push(Screen.Placement) },
            onPasswordCheck = { push(Screen.PasswordCheck) },
            onMyNetwork = { push(Screen.MyNetwork) },
            onErrorGuide = { push(Screen.ErrorGuide) },
            onSpeedTest = { push(Screen.SpeedTest) },
            onQrExport = { push(Screen.QrExport) },
            onProviders = { push(Screen.Providers) },
            onTips = { push(Screen.Tips) },
            onSettings = { push(Screen.Settings) },
            resumeTitle = resumeTitle,
            onResume = {
                when (lastScreenKey) {
                    "wifi_scan" -> push(Screen.WifiScan)
                    "channel_analysis" -> push(Screen.ChannelAnalysis)
                    "diagnostics" -> push(Screen.Diagnostics)
                    "speed_test" -> push(Screen.SpeedTest)
                    "qr_export" -> push(Screen.QrExport)
                    "providers" -> push(Screen.Providers)
                    "tips" -> push(Screen.Tips)
                }
            },
        )

        Screen.Finder -> FinderScreen(
            onBack = pop,
            onOpen = { url -> push(Screen.Browser(url)) },
        )

        Screen.Brands -> BrandsScreen(
            onBack = pop,
            onBrand = { brand -> push(Screen.BrandDetail(brand)) },
        )

        is Screen.BrandDetail -> BrandDetailScreen(
            brand = screen.brand,
            onBack = pop,
            onOpen = { url -> push(Screen.Browser(url)) },
        )

        Screen.WifiScan -> WifiScanScreen(onBack = pop)

        Screen.ChannelAnalysis -> ChannelAnalysisScreen(onBack = pop)

        Screen.Diagnostics -> DiagnosticsScreen(onBack = pop)

        Screen.InternetCheck -> InternetCheckScreen(onBack = pop)

        Screen.LanDevices -> LanDevicesScreen(onBack = pop)

        Screen.SignalMonitor -> SignalMonitorScreen(onBack = pop)

        Screen.Placement -> PlacementScreen(onBack = pop)

        Screen.PasswordCheck -> PasswordCheckScreen(onBack = pop)

        Screen.MyNetwork -> MyNetworkScreen(onBack = pop)

        Screen.ErrorGuide -> ErrorGuideScreen(onBack = pop)

        Screen.SpeedTest -> SpeedTestScreen(onBack = pop)

        Screen.QrExport -> QrExportScreen(onBack = pop)

        Screen.Providers -> ProvidersScreen(onBack = pop)

        Screen.Tips -> TipsScreen(onBack = pop)

        Screen.Settings -> SettingsScreen(
            themeMode = themeMode,
            onThemeChange = onThemeChange,
            language = language,
            onLanguageChange = onLanguageChange,
            accent = accent,
            onAccentChange = onAccentChange,
            onBack = pop,
        )

        is Screen.Browser -> BrowserScreen(
            initialUrl = screen.url,
            onExit = pop,
        )
        }
    }
}

private fun screenIdOf(screen: Screen): String? = when (screen) {
    Screen.WifiScan -> "wifi_scan"
    Screen.ChannelAnalysis -> "channel_analysis"
    Screen.Diagnostics -> "diagnostics"
    Screen.SpeedTest -> "speed_test"
    Screen.QrExport -> "qr_export"
    Screen.Providers -> "providers"
    Screen.Tips -> "tips"
    else -> null
}

private fun lastScreenTitle(id: String?, t: com.routerwizard.app.i18n.Strings): String? = when (id) {
    "wifi_scan" -> t.wifiScanTitle
    "channel_analysis" -> t.channelAnalysisTitle
    "diagnostics" -> t.diagnosticsTitle
    "speed_test" -> t.speedTest
    "qr_export" -> t.qrTitle
    "providers" -> t.providerProfile
    "tips" -> t.tipsTitle
    else -> null
}
