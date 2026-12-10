package com.routerwizard.app.ui

import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import com.routerwizard.app.MainActivity
import com.routerwizard.app.R

/**
 * «Ярлыки на рабочий стол» (пункт 12): регистрирует динамические ярлыки,
 * открывающие проверку интернета и QR-код Wi-Fi.
 *
 * Ярлыки поддерживаются Android 7.1+ (minSdk 26). На многих launcher'ах их
 * можно вынести на рабочий стол долгим нажатием на иконку приложения.
 */
object ShortcutsManager {

    const val ACTION_INTERNET = "com.routerwizard.app.shortcut.INTERNET"
    const val ACTION_QR = "com.routerwizard.app.shortcut.QR"

    fun register(context: Context, labels: Pair<String, String>) {
        try {
            val sm = context.getSystemService(ShortcutManager::class.java) ?: return
            val internet = ShortcutInfo.Builder(context, "internet")
                .setShortLabel(labels.first)
                .setLongLabel(labels.first)
                .setIcon(Icon.createWithResource(context, R.drawable.ic_speed))
                .setIntent(
                    Intent(context, MainActivity::class.java)
                        .setAction(ACTION_INTERNET)
                )
                .build()
            val qr = ShortcutInfo.Builder(context, "qr")
                .setShortLabel(labels.second)
                .setLongLabel(labels.second)
                .setIcon(Icon.createWithResource(context, R.drawable.ic_qr))
                .setIntent(
                    Intent(context, MainActivity::class.java)
                        .setAction(ACTION_QR)
                )
                .build()
            sm.dynamicShortcuts = listOf(internet, qr)
        } catch (e: Exception) {
            // launcher может не поддерживать ярлыки
        }
    }
}
