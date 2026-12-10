package com.routerwizard.app.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import com.routerwizard.app.data.AppLanguage

/** Текущий язык интерфейса, доступный всем composable-функциям. */
val LocalLanguage = staticCompositionLocalOf { AppLanguage.RU }

@Composable
fun ProvideLanguage(language: AppLanguage, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLanguage provides language, content = content)
}

/** Строки текущего языка: `t.homeTitle`, `t.openPanel` и т. д. */
val t: Strings
    @Composable
    get() = if (LocalLanguage.current == AppLanguage.EN) StringsEn else StringsRu

/** Локализованное название диапазона по значению из [WifiNetwork.band]. */
fun Strings.bandLabel(band: String): String = when (band) {
    "2,4 ГГц" -> this.band24
    "5 ГГц" -> this.band5
    "6 ГГц" -> this.band6
    else -> band
}
