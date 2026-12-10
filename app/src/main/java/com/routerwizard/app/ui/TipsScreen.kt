package com.routerwizard.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.routerwizard.app.i18n.LocalLanguage
import com.routerwizard.app.i18n.t
import com.routerwizard.app.data.AppLanguage

private data class TipSection(
    val title: String,
    val items: List<String>,
)

private fun tipSectionsRu(): List<TipSection> = listOf(
    TipSection(
        title = "Общая схема настройки",
        items = listOf(
            "Подключитесь к роутеру по Wi-Fi или кабелем в LAN-порт.",
            "Узнайте адрес панели: обычно 192.168.0.1 или 192.168.1.1, точный адрес есть на наклейке.",
            "Войдите с логином и паролем, указанными на наклейке.",
            "Запустите мастер быстрой настройки и выберите тип подключения провайдера.",
            "Задайте новое имя Wi-Fi и надёжный пароль не короче 12 символов.",
            "Смените пароль администратора роутера и обновите прошивку.",
        ),
    ),
    TipSection(
        title = "Если панель не открывается",
        items = listOf(
            "Убедитесь, что телефон подключён именно к этому роутеру, а не к мобильному интернету.",
            "Попробуйте открыть адрес и по http, и по https.",
            "Отключите VPN — он может блокировать локальную сеть.",
            "Проверьте адрес панели на наклейке: он может отличаться от стандартного.",
            "Если страница не отвечает, выполните сброс роутера к заводским настройкам.",
        ),
    ),
    TipSection(
        title = "Сброс к заводским настройкам",
        items = listOf(
            "Найдите кнопку Reset на корпусе (часто утоплена в отверстие).",
            "Включите роутер и зажмите Reset скрепкой на 10–15 секунд.",
            "Дождитесь перезагрузки — настройки, включая пароль Wi-Fi, вернутся к заводским.",
            "Подключитесь к сети с данными с наклейки и настройте роутер заново.",
        ),
    ),
    TipSection(
        title = "Настройка подключения к интернету",
        items = listOf(
            "Уточните у провайдера тип подключения: DHCP, PPPoE, PPTP, L2TP или статический IP.",
            "Для PPPoE/PPTP/L2TP понадобятся логин и пароль из договора.",
            "Для статического IP нужны адрес, маска, шлюз и DNS.",
            "Некоторым провайдерам требуется VLAN ID или привязка по MAC-адресу.",
            "Сохраните настройки и проверьте доступ в интернет на телефоне.",
        ),
    ),
    TipSection(
        title = "Безопасность Wi-Fi",
        items = listOf(
            "Используйте WPA2 или WPA3 — это современные стандарты шифрования.",
            "Не используйте короткие пароли и простые комбинации вроде 12345678.",
            "Отключите WPS: этот способ подключения легко подбирается.",
            "Смените пароль администратора роутера, если он остался стандартным.",
            "Регулярно устанавливайте обновления прошивки роутера.",
            "Для гостей включите отдельную гостевую сеть.",
        ),
    ),
    TipSection(
        title = "Слабый сигнал и обрывы",
        items = listOf(
            "Разместите роутер в центре квартиры, повыше и подальше от микроволновки и металла.",
            "Для 2,4 ГГц выбирайте каналы 1, 6 или 11.",
            "Для 5 ГГц используйте каналы 36–64 и 100–144.",
            "Проверьте загрузку каналов на экране «Wi-Fi сети».",
            "Для больших площадей рассмотрите Mesh-систему.",
        ),
    ),
)

private fun tipSectionsEn(): List<TipSection> = listOf(
    TipSection(
        title = "General setup steps",
        items = listOf(
            "Connect to the router over Wi-Fi or with a cable in a LAN port.",
            "Find the panel address: usually 192.168.0.1 or 192.168.1.1, the exact one is on the label.",
            "Log in with the login and password printed on the label.",
            "Run the quick setup wizard and pick your provider's connection type.",
            "Set a new Wi-Fi name and a strong password of at least 12 characters.",
            "Change the router admin password and update the firmware.",
        ),
    ),
    TipSection(
        title = "If the panel won't open",
        items = listOf(
            "Make sure the phone is connected to this router, not to mobile internet.",
            "Try opening the address over both http and https.",
            "Turn off VPN — it may block the local network.",
            "Check the panel address on the label: it may differ from the default.",
            "If the page does not respond, reset the router to factory settings.",
        ),
    ),
    TipSection(
        title = "Factory reset",
        items = listOf(
            "Find the Reset button on the case (often recessed in a hole).",
            "Power on the router and hold Reset with a paperclip for 10–15 seconds.",
            "Wait for the reboot — settings, including the Wi-Fi password, will revert to factory defaults.",
            "Connect to the network using the data on the label and set up the router again.",
        ),
    ),
    TipSection(
        title = "Setting up the internet connection",
        items = listOf(
            "Ask your provider for the connection type: DHCP, PPPoE, PPTP, L2TP or static IP.",
            "For PPPoE/PPTP/L2TP you need the login and password from the contract.",
            "For a static IP you need address, mask, gateway and DNS.",
            "Some providers require a VLAN ID or MAC address binding.",
            "Save the settings and check internet access on your phone.",
        ),
    ),
    TipSection(
        title = "Wi-Fi security",
        items = listOf(
            "Use WPA2 or WPA3 — these are modern encryption standards.",
            "Do not use short passwords or simple combinations like 12345678.",
            "Disable WPS: this connection method is easy to brute-force.",
            "Change the router admin password if it is still the default.",
            "Install router firmware updates regularly.",
        ),
    ),
    TipSection(
        title = "Weak signal and dropouts",
        items = listOf(
            "Place the router in the centre of the home, higher up and away from microwaves and metal.",
            "For 2.4 GHz, use channels 1, 6 or 11.",
            "For 5 GHz, use channels 36–64 and 100–144.",
            "Check channel load on the “Wi-Fi networks” screen.",
            "For large spaces, consider a Mesh system.",
        ),
    ),
)

@Composable
fun TipsScreen(onBack: () -> Unit) {
    val s = t
    val sections = if (LocalLanguage.current == AppLanguage.EN) tipSectionsEn() else tipSectionsRu()
    Scaffold(topBar = { AppTopBar(s.tipsTitle, onBack) }) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(sections) { section ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            text = section.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(8.dp))
                        section.items.forEachIndexed { index, item ->
                            NumberedStep(number = index + 1, text = item)
                        }
                    }
                }
            }
        }
    }
}
