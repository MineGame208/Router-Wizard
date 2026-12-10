package com.routerwizard.app.data

import android.content.Context

enum class ThemeMode {
    LIGHT,
    DARK;
}

enum class AppLanguage {
    RU,
    EN;

    val code: String
        get() = if (this == RU) "ru" else "en"
}

/** Акцентная палитра приложения (пункт «Выбор цвета»). */
enum class AccentColor {
    BLUE,
    TEAL,
    GREEN,
    PURPLE,
    ORANGE,
    PINK;

    val code: String
        get() = when (this) {
            BLUE -> "blue"
            TEAL -> "teal"
            GREEN -> "green"
            PURPLE -> "purple"
            ORANGE -> "orange"
            PINK -> "pink"
        }

    companion object {
        fun from(code: String?): AccentColor =
            entries.firstOrNull { it.code == code } ?: BLUE
    }
}

object AppSettingsStore {

    private const val PREFS = "router_wizard_settings"

    fun loadTheme(context: Context): ThemeMode {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return if (prefs.getString("theme", "light") == "dark") ThemeMode.DARK else ThemeMode.LIGHT
    }

    fun saveTheme(context: Context, mode: ThemeMode) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString("theme", if (mode == ThemeMode.DARK) "dark" else "light")
            .apply()
    }

    /** Язык интерфейса. По умолчанию русский. */
    fun loadLanguage(context: Context): AppLanguage {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return if (prefs.getString("language", "ru") == "en") AppLanguage.EN else AppLanguage.RU
    }

    fun saveLanguage(context: Context, language: AppLanguage) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString("language", language.code)
            .apply()
    }

    fun loadAccent(context: Context): AccentColor {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return AccentColor.from(prefs.getString("accent", "blue"))
    }

    fun saveAccent(context: Context, accent: AccentColor) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString("accent", accent.code)
            .apply()
    }

    /** Запоминать последний открытый раздел. По умолчанию включено. */
    fun rememberLastScreen(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean("remember_last_screen", true)

    fun setRememberLastScreen(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean("remember_last_screen", enabled)
            .apply()
    }

    /** Показывать информационную плашку на главном экране. По умолчанию включено. */
    fun showHomeInfo(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean("show_home_info", true)

    fun setShowHomeInfo(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean("show_home_info", enabled)
            .apply()
    }

    /** Последний открытый раздел (id, см. RouterWizardApp.screenIdOf). */
    fun lastScreenId(context: Context): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("last_screen", null)

    fun saveLastScreen(context: Context, id: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString("last_screen", id)
            .apply()
    }
}
