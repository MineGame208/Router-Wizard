package com.routerwizard.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.routerwizard.app.data.AccentColor
import com.routerwizard.app.data.AppLanguage
import com.routerwizard.app.data.AppSettingsStore
import com.routerwizard.app.data.ThemeMode
import com.routerwizard.app.i18n.ProvideLanguage
import com.routerwizard.app.ui.LocalAccent
import com.routerwizard.app.ui.RouterWizardApp
import com.routerwizard.app.ui.theme.RouterWizardTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialTheme = AppSettingsStore.loadTheme(this)
        val initialLanguage = AppSettingsStore.loadLanguage(this)
        val initialAccent = AppSettingsStore.loadAccent(this)
        setContent {
            var themeMode by remember { mutableStateOf(initialTheme) }
            var language by remember { mutableStateOf(initialLanguage) }
            var accent by remember { mutableStateOf(initialAccent) }
            val startScreen = remember {
                when (intent?.action) {
                    "com.routerwizard.app.shortcut.INTERNET" -> "internet_check"
                    "com.routerwizard.app.shortcut.QR" -> "qr_export"
                    else -> null
                }
            }
            ProvideLanguage(language) {
                CompositionLocalProvider(LocalAccent provides accent) {
                    RouterWizardTheme(darkTheme = themeMode == ThemeMode.DARK, accent = accent) {
                        RouterWizardApp(
                            startScreenId = startScreen,
                            themeMode = themeMode,
                            onThemeChange = { mode ->
                                themeMode = mode
                                AppSettingsStore.saveTheme(this, mode)
                            },
                            language = language,
                            onLanguageChange = { lang: AppLanguage ->
                                language = lang
                                AppSettingsStore.saveLanguage(this, lang)
                            },
                            accent = accent,
                            onAccentChange = { a: AccentColor ->
                                accent = a
                                AppSettingsStore.saveAccent(this, a)
                            },
                        )
                    }
                }
            }
        }
    }
}
