package com.routerwizard.app.data

import android.content.Context

data class ProviderInfo(
    val name: String,
    val connectionType: String,
    val summary: String,
    val required: List<String>,
    val tips: List<String>,
)

object Providers {

    val all: List<ProviderInfo> = listOf(
        ProviderInfo(
            name = "Ростелеком",
            connectionType = "PPPoE",
            summary = "Чаще всего используется PPPoE, в отдельных регионах — DHCP или GPON-терминал.",
            required = listOf(
                "Логин и пароль PPPoE из договора",
                "Тип подключения (уточните в поддержке)",
                "VLAN ID — если он требуется в вашем регионе",
            ),
            tips = listOf(
                "Данные для PPPoE указаны в договоре или в личном кабинете.",
                "Если установлен GPON-терминал, его настройки обычно уже выполнены провайдером.",
                "Иногда требуется клонирование MAC-адреса старого роутера.",
            ),
        ),
        ProviderInfo(
            name = "МТС",
            connectionType = "DHCP",
            summary = "Домашний интернет обычно работает по DHCP, реже — по PPPoE.",
            required = listOf(
                "Тип подключения (DHCP или PPPoE)",
                "Логин и пароль — только для PPPoE",
            ),
            tips = listOf(
                "При DHCP достаточно подключить кабель в WAN — данные выдаются автоматически.",
                "Если нужен PPPoE, логин и пароль есть в договоре.",
                "Проверьте, не привязан ли интернет к MAC-адресу предыдущего роутера.",
            ),
        ),
        ProviderInfo(
            name = "Билайн",
            connectionType = "PPPoE",
            summary = "Используется PPPoE или L2TP в зависимости от региона и тарифа.",
            required = listOf(
                "Тип подключения",
                "Логин и пароль из договора",
                "Сервер доступа — для L2TP",
            ),
            tips = listOf(
                "Логин обычно имеет вид, указанный в договоре (например, с номером лицевого счёта).",
                "Для L2TP адрес сервера уточните в поддержке или личном кабинете.",
                "После смены роутера может потребоваться привязка MAC-адреса.",
            ),
        ),
        ProviderInfo(
            name = "МегаФон",
            connectionType = "DHCP",
            summary = "Домашний интернет, как правило, по DHCP; в части регионов — PPPoE.",
            required = listOf(
                "Тип подключения",
                "Логин и пароль — для PPPoE",
            ),
            tips = listOf(
                "Начните с DHCP: подключите кабель в WAN и проверьте доступ в интернет.",
                "Если интернета нет, уточните тип подключения в поддержке.",
                "Для PPPoE возьмите данные из договора.",
            ),
        ),
        ProviderInfo(
            name = "Дом.ру",
            connectionType = "DHCP",
            summary = "Обычно DHCP или PPPoE. Уточняется в договоре или поддержке.",
            required = listOf(
                "Тип подключения",
                "Логин и пароль — для PPPoE",
            ),
            tips = listOf(
                "Проверьте договор: там указан тип подключения и данные авторизации.",
                "Иногда используется привязка по MAC-адресу.",
                "В сложных случаях поддержка провайдера может настроить роутер удалённо.",
            ),
        ),
        ProviderInfo(
            name = "МГТС",
            connectionType = "DHCP",
            summary = "Часто используется GPON-терминал, интернет выдаётся по DHCP.",
            required = listOf(
                "Данные терминала с наклейки",
                "Тип подключения (уточните в поддержке)",
            ),
            tips = listOf(
                "Не меняйте настройки GPON-терминала без необходимости — можно потерять доступ.",
                "Для замены роутера может понадобиться клонирование MAC-адреса.",
                "Логин и пароль панели обычно указаны на наклейке терминала.",
            ),
        ),
        ProviderInfo(
            name = "ТТК",
            connectionType = "PPPoE",
            summary = "Чаще всего PPPoE, данные авторизации выдаются в договоре.",
            required = listOf(
                "Логин и пароль PPPoE",
                "Тип подключения (уточните в поддержке)",
            ),
            tips = listOf(
                "Введите логин и пароль PPPoE в настройках WAN роутера.",
                "Если авторизация не проходит, проверьте раскладку и регистр символов.",
                "При замене роутера уточните необходимость привязки MAC.",
            ),
        ),
        ProviderInfo(
            name = "Yota",
            connectionType = "DHCP",
            summary = "Домашний интернет обычно подключается по DHCP, модемы настраиваются автоматически.",
            required = listOf(
                "Тип подключения (обычно DHCP)",
                "Данные модема с наклейки",
            ),
            tips = listOf(
                "Для USB-модемов настройка чаще выполняется в приложении Yota.",
                "Для роутера с поддержкой Yota SIM настройки обычно приходят автоматически.",
                "Проверьте баланс и уровень сигнала.",
            ),
        ),
        ProviderInfo(
            name = "Другой провайдер",
            connectionType = "DHCP",
            summary = "Универсальный вариант: начните с DHCP, затем уточните тип подключения у провайдера.",
            required = listOf(
                "Договор с провайдером",
                "Тип подключения: DHCP, PPPoE, PPTP, L2TP или статический IP",
                "Логин, пароль, сервер или IP-адрес — по типу подключения",
            ),
            tips = listOf(
                "Тип подключения и данные авторизации всегда указаны в договоре.",
                "Если договора нет, позвоните в поддержку провайдера.",
                "Не сообщайте пароли посторонним и не публикуйте их.",
            ),
        ),
    )

    /** Список провайдеров для указанного языка. */
    fun forLanguage(english: Boolean): List<ProviderInfo> =
        if (english) ProvidersEn.all else all
}

data class ProviderProfile(
    val provider: String = "",
    val connectionType: String = "DHCP",
    val login: String = "",
    val password: String = "",
    val server: String = "",
) {
    val isEmpty: Boolean
        get() = provider.isBlank() && login.isBlank() && password.isBlank() && server.isBlank()
}

object ProviderProfileStore {

    private const val PREFS = "router_wizard_profile"

    fun load(context: Context): ProviderProfile {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return ProviderProfile(
            provider = prefs.getString("provider", "") ?: "",
            connectionType = prefs.getString("connectionType", "DHCP") ?: "DHCP",
            login = prefs.getString("login", "") ?: "",
            password = prefs.getString("password", "") ?: "",
            server = prefs.getString("server", "") ?: "",
        )
    }

    fun save(context: Context, profile: ProviderProfile) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString("provider", profile.provider)
            .putString("connectionType", profile.connectionType)
            .putString("login", profile.login)
            .putString("password", profile.password)
            .putString("server", profile.server)
            .apply()
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }
}
