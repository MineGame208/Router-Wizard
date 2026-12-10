package com.routerwizard.app.i18n

/** Русские строки. */
val StringsRu: Strings by lazy { buildRu() }

private fun buildRu(): Strings = Strings().apply {
    applyCommonRu()
    applyHomeRu()
    applyWifiRu()
    applyChannelsRu()
    applyDiagRu()
    applySpeedRu()
    applyQrRu()
    applyFinderRu()
    applyBrandsRu()
    applyProvidersRu()
    applySettingsRu()
    applyRuPart2()
    applyRuPart3()
    applyRuPart4()
    applyRuPart5()
    applyRuPart6()
    applyRuPart7()
    applyRuPart8()
    applyRuPart9()
    applyRuPart10()
    applyRuPart11()
    applyRuPart12()
    applyRuPart13()
}

private fun Strings.applyCommonRu() {
    back = "Назад"
    settings = "Настройки"
    refresh = "Обновить"
    scan = "Сканировать"
    rescan = "Сканировать"
    allow = "Разрешить"
    openSettings = "Настройки"
    cancel = "Отмена"
    delete = "Удалить"
    copy = "Копировать"
    copied = "Скопировано"
    needsPermission = "Нужно разрешение"
}

private fun Strings.applyHomeRu() {
    homeTitle = "Мастер роутера"
    currentNetwork = "ТЕКУЩАЯ СЕТЬ"
    determining = "Определение…"
    networkNotDetected = "Сеть не определена"
    gateway = "Шлюз"
    myIp = "Мой IP"
    notFound = "не найден"
    panelAvailableByGateway = "Панель роутера обычно доступна по адресу шлюза."
    connectToWifiToFindPanel = "Подключитесь к Wi-Fi роутера, чтобы определить адрес панели."
    openRouterPanel = "Открыть панель роутера"
    continueWhereYouLeft = "Продолжить с места"
    overview = "Обзор сети"
    tools = "Инструменты"
    privacyNote = "Приложение не собирает и не передаёт ваши данные. Логины и пароли роутеров нигде не сохраняются — всё работает только на устройстве."
}

private fun Strings.applyWifiRu() {
    wifiNetworks = "Wi-Fi сети"
    wifiNetworksSub = "Сигнал и защита"
    channels = "Каналы"
    channelsSub = "Лучший канал"
    diagnostics = "Диагностика"
    diagnosticsSub = "Почему медленно"
    speedTest = "Тест скорости"
    speedTestSub = "Загрузка и отдача"
    wifiScanTitle = "Wi-Fi сети"
    noNetworks = "Сети не найдены"
    noNetworksHint = "Проверьте, что Wi-Fi включён, разрешения выданы, и повторите сканирование. Android ограничивает частоту сканирований."
    scanning = "Сканирование…"
    channelAdviceTitle = "Как выбрать канал"
    permissionWifiText = "Чтобы показать список Wi-Fi сетей, Android требует разрешение на геолокацию и устройства рядом. Приложение использует его только для отображения сетей и ничего не сохраняет."
}

private fun Strings.applyChannelsRu() {
    findRouter = "Найти роутер в сети"
    findRouterSub = "Сканирует адреса и определяет бренд"
    brandsPasswords = "Бренды и пароли"
    brandsPasswordsSub = "Адреса панелей и данные по умолчанию"
    wifiQr = "Wi-Fi в QR-код"
    wifiQrSub = "Поделиться сетью без ввода пароля"
    providerProfile = "Профиль провайдера"
    providerProfileSub = "Тип подключения и данные для настройки"
    setupTips = "Советы по настройке"
    setupTipsSub = "Пошаговые инструкции и сброс"
    popularPanelAddresses = "Популярные адреса панели"
    channelAdvice24 = "2,4 ГГц: лучше каналы 1, 6 или 11 — они не перекрывают друг друга."
    channelAdvice5 = "5 ГГц: обычно свободнее каналы 36–64 и 100–144."
    channelAdviceSignal = "Сигнал −30…−60 dBm — отлично, −70 dBm и ниже — слабо."
}

private fun Strings.applyDiagRu() {
    myNetwork = "Моя сеть"
    band24 = "2,4 ГГц"
    band5 = "5 ГГц"
    band6 = "6 ГГц"
    channel = "канал"
    channelAnalysisTitle = "Анализ каналов Wi-Fi"
    scanningAnalyzing = "Сканирование и анализ…"
    myNetworkLabel = "Ваша сеть"
    recommendedChannel = "Рекомендуемый канал"
    nonOverlapping = "Незаходящие каналы (1, 6, 11):"
    otherChannels = "Остальные каналы:"
    topChannelsByLoad = "Топ каналов по загрузке:"
    howToApply = "Как применить рекомендацию"
    howToApply1 = "Откройте панель роутера (кнопка на главном экране)."
}

private fun Strings.applySpeedRu() {
    howToApply2 = "Найдите раздел «Беспроводная сеть» или «Wi-Fi»."
    howToApply3 = "Выберите рекомендованный канал или «Авто»."
    howToApply4 = "2,4 ГГц: используйте только каналы 1, 6 или 11 — остальные пересекаются."
    howToApply5 = "5/6 ГГц: каналы независимы, выбирайте любой с низкой загрузкой."
    channelFree = "Свободен"
    channelModerate = "Умеренно загружен"
    channelBusy = "Загружен"
    channelOverloaded = "Перегружен"
    channelPermissionText = "Для анализа каналов нужен доступ к списку Wi-Fi сетей. Приложение использует его только на этом экране."
    adviceFree = "Канал %d практически свободен — рекомендуем."
    adviceModerate = "Канал %d относительно свободен — подойдёт."
    adviceAllBusy = "Все каналы загружены. Лучший доступный — канал %d."
    myNetBest = "Ваша сеть уже на самом свободном канале %1\$d в диапазоне %2\$s."
    myNetOkBut = "Ваша сеть на канале %1\$d — загрузка приемлемая. Ближайший свободнее: %2\$d, но менять не обязательно."
}

private fun Strings.applyQrRu() {
    myNetInterfering = "Ваша сеть на канале %1\$d, который перекрывается с соседними. Для 2,4 ГГц лучше переключиться на %2\$d."
    myNetOverloaded = "Ваша сеть на перегруженном канале %1\$d. Рекомендуем переключить роутер на %2\$d."
    diagnosticsTitle = "Диагностика сети"
    recheck = "Перепроверить"
    checkingNetwork = "Проверяем сеть…"
    stepByStep = "Проверка по шагам"
    dCheckConnection = "Подключение"
    dDns = "DNS"
    dVpn = "VPN"
    dVpnOn = "Включён"
    dVpnHint = "Отключите VPN и повторите диагностику для честного результата."
    dWifiSignal = "Сигнал Wi-Fi"
    dWifiGood = "Сигнал отличный."
    dWifiMedium = "Сигнал средний. Отойдите ближе к роутеру или поднимите его выше."
}

private fun Strings.applyFinderRu() {
    dWifiWeak = "Сигнал слабый — именно это может ограничивать скорость. Подойдите к роутеру или поменяйте канал."
    dRouter = "Роутер (локальная сеть)"
    dRouterFast = "Роутер отвечает быстро."
    dRouterSlow = "Задержка внутри сети повышена — роутер нагружен или сигнал слабый."
    dRouterVerySlow = "Роутер отвечает медленно. Wi-Fi слабый или сеть перегружена — перезагрузите роутер и смените канал."
    dInternet = "Интернет"
    dInternetFast = "Интернет отвечает быстро."
    dInternetModerate = "Задержка в интернете умеренная."
    dInternetSlow = "Высокая задержка в интернете — возможно, проблемы у провайдера или перегружен канал."
    dInternetUnavailable = "недоступен"
    dInternetUnavailableHint = "Нет доступа в интернет. Проверьте кабель провайдера и баланс."
    dDnsAuto = "автоматически"
    dDnsCurrent = "Текущий DNS-сервер."
    dDnsHint = "DNS выдаётся автоматически роутером или провайдером."
}

private fun Strings.applyBrandsRu() {
    verdictNoInternetT = "Интернет недоступен"
    verdictNoInternetB = "Устройство в сети, но интернета нет. Проверьте кабель и баланс у провайдера, перезагрузите роутер."
    verdictWifiT = "Виноват Wi-Fi сигнал"
    verdictWifiB = "Слабый сигнал Wi-Fi (%d dBm). Дело не в провайдере: подойдите к роутеру, смените канал или используйте диапазон 5 ГГц."
    verdictRouterT = "Виноват роутер или Wi-Fi"
    verdictRouterB = "Интернет отвечает нормально, а до роутера — медленно. Перезагрузите роутер и проверьте канал Wi-Fi."
    verdictInternetT = "Проблема в интернете/провайдере"
    verdictInternetB = "Локальная сеть в порядке, но интернет медленный. Возможно, перегружен канал провайдера или тариф ограничен. Запустите тест скорости для деталей."
    verdictOkT = "Всё в порядке"
    verdictOkB = "Сеть и интернет работают нормально. Если скорость всё равно кажется низкой, проверьте тариф и загруженность канала."
    internetSpeed = "СКОРОСТЬ ИНТЕРНЕТА"
    mbps = "Мбит/с"
    ms = "мс"
    ping = "Задержка"
}

private fun Strings.applyProvidersRu() {
    download = "Загрузка"
    upload = "Отдача"
    readyForTest = "Готов к тесту"
    measuringPing = "Измеряем задержку…"
    measuringDownload = "Проверяем скорость загрузки…"
    measuringUpload = "Проверяем скорость отдачи…"
    testDone = "Тест завершён"
    testStopped = "Тест остановлен"
    testError = "Ошибка"
    testErrorGeneric = "проверьте подключение к интернету"
    stop = "Остановить"
    startTest = "Начать тест"
    repeatTest = "Повторить тест"
    howItWorks = "Как это работает"
}

private fun Strings.applySettingsRu() {
    howItWorks1 = "Задержка измеряется HTTP-запросами к серверу Cloudflare."
    howItWorks2 = "Загрузка — скачивание 20 МБ, отдача — отправка 8 МБ тестовых данных."
    howItWorks3 = "Результат зависит от Wi-Fi, загрузки сети и тарифа провайдера."
    howItWorks4 = "Для точного результата отключите VPN и закройте тяжёлые приложения."
    history = "История замеров"
    uploadShort = "Отдача"
    qrTitle = "Wi-Fi в QR-код"
    qrNetworkName = "Имя сети (SSID)"
    qrPassword = "Пароль"
    qrSecurity = "Защита"
    qrHidden = "Скрытая сеть"
    qrGenerate = "Сгенерировать QR-код"
    qrSavePng = "Сохранить PNG"
    qrCopyData = "Копировать данные"
}

private fun Strings.applyRuPart2() {
    qrShare = "Поделиться Wi-Fi"
    qrIntro = "Создайте QR-код, по которому телефон гостя подключится к вашей сети без ввода пароля. Данные никуда не отправляются."
    qrPasswordLabel = "Пароль Wi-Fi"
    qrPasswordHelp = "Пароль будет зашит в QR-код"
    qrSecurityType = "Тип защиты"
    qrNoPassword = "Без пароля"
    qrSaved = "QR-код сохранён"
    qrSaveFailed = "Не удалось сохранить файл"
    qrCreateFailed = "Не удалось создать QR-код"
    qrScanHint = "Наведите камеру телефона, чтобы подключиться"
    qrWarning = "В QR-коде хранится пароль от Wi-Fi. Не публикуйте код в открытом доступе и не отправляйте его незнакомым людям."
    finderTitle = "Поиск роутера"
    finderIntro = "Сканирование всех адресов подсети на открытые веб-панели. Может занять до минуты."
    finderScan = "Начать поиск"
    finderScanning = "Сканирование…"
    finderFound = "Найдено устройств: %d"
}

private fun Strings.applyRuPart3() {
    finderOpen = "Открыть"
    finderNoGateway = "Не удалось определить шлюз. Подключитесь к Wi-Fi роутера."
    allowed = "Разрешено"
    finderPanelTitle = "Поиск панели управления"
    finderChecking = "Проверяются адреса %s.1–254. Роутер обычно отвечает первым."
    finderDetermining = "Определяем адрес шлюза в вашей сети."
    finderChecked = "Проверено %1\$d из %2\$d"
    finderNotFoundTitle = "Устройства с веб-панелью не найдены"
    finderNotFound1 = "Убедитесь, что вы подключены к Wi-Fi именно этого роутера."
    finderNotFound2 = "Некоторые роутеры отвечают только по HTTPS или на нестандартном порту."
    finderNotFound3 = "Адрес панели всегда указан на наклейке на корпусе роутера."
    finderNotFound4 = "Попробуйте открыть популярные адреса на главном экране."
    finderScanAgain = "Сканировать снова"
    finderLooksLike = "Похоже на %s"
}

private fun Strings.applyRuPart4() {
    finderBrandUnknown = "Бренд не определён"
    finderPorts = "Порты: %s"
    brandsTitle = "Бренды и пароли"
    brandsSearch = "Поиск бренда"
    brandsNote = "Примечание"
    brandLogin = "Логин"
    brandPassword = "Пароль"
    brandAdminUrls = "Адреса панели"
    brandOpen = "Открыть панель"
    brandSteps = "Пошаговая настройка"
    brandNoPassword = "без пароля"
    brandSupport = "Поддержка"
    brandPasswordDefault = "Данные по умолчанию"
    brandPasswordsNote = "Пароли по умолчанию могут отличаться в зависимости от модели и прошивки. Если данные не подходят, посмотрите наклейку на корпусе роутера или выполните сброс к заводским настройкам."
    copyDesc = "Скопировать"
}

private fun Strings.applyRuPart5() {
    providersTitle = "Профиль провайдера"
    providersSelect = "Выберите провайдера"
    providersConnectionType = "Тип подключения"
    providersRequired = "Что понадобится"
    providersTips = "Подсказки"
    profileSave = "Сохранить профиль"
    profileSaved = "Профиль сохранён"
    profileLogin = "Логин"
    profilePassword = "Пароль"
    profileServer = "Сервер"
    profileProvider = "Провайдер"
    profileNote = "Логин и пароль хранятся только на этом устройстве."
    providersPopular = "Популярные провайдеры"
    providersIntro = "Выберите провайдера — приложение покажет, какие данные нужны для подключения, и поможет сохранить их в профиль."
}

private fun Strings.applyRuPart6() {
    providersDisclaimer = "Тип подключения и данные авторизации зависят от региона и тарифа. Точную информацию всегда можно уточнить в договоре или поддержке провайдера."
    providersTypeRegion = "Тип подключения и данные авторизации зависят от региона и тарифа."
    providersDeleteTitle = "Удалить профиль?"
    providersDeleteText = "Сохранённые данные провайдера будут удалены с этого устройства."
    providersMyProfile = "Мой профиль"
    providersEditProfile = "Изменить профиль"
    providersEmptyProfile = "Профиль пока не заполнен. Сохраните тип подключения и данные от провайдера, чтобы они были под рукой при настройке роутера."
    providersFill = "Заполнить профиль"
    providersNotSet = "Провайдер не указан"
    providersConnectionPrefix = "Тип подключения: %s"
    loginCopied = "Логин скопирован"
    passwordCopied = "Пароль скопирован"
    serverCopied = "Сервер скопирован"
    edit = "Изменить"
    providerField = "Провайдер"
}

private fun Strings.applyRuPart7() {
    serverVlan = "Сервер / VLAN (необязательно)"
    storedOnDevice = "Данные хранятся только на устройстве в настройках приложения, без шифрования."
    save = "Сохранить"
    staticIp = "Статический IP"
    tipsTitle = "Советы по настройке"
    appearance = "Оформление"
    appTheme = "Тема приложения"
    light = "Светлая"
    dark = "Тёмная"
    language = "Язык"
    languageSub = "Русский / English"
    contentSettings = "Содержимое"
    rememberLastScreen = "Сохранять последний открытый раздел"
}

private fun Strings.applyRuPart8() {
    rememberLastScreenSub = "На главном появится кнопка «Продолжить»"
    privacyHint = "Подсказка о приватности"
    privacyHintSub = "Блок внизу главного экрана"
    aboutApp = "О приложении"
    creator = "Создатель"
    version = "Версия"
    platform = "Платформа"
    tech = "Технологии"
    authorTelegram = "Telegram автора"
    telegramHint = "Наведите камеру или коснитесь, чтобы открыть чат"
    data = "Данные"
    profileNotFilled = "Профиль провайдера не заполнен."
    profileFillPrefix = "Профиль провайдера: %1\$s (%2\$s)."
    profileWithoutName = "без названия"
}

private fun Strings.applyRuPart9() {
    profileStorageNote = "Логин и пароль профиля хранятся только на этом устройстве. Логины и пароли роутеров приложение не собирает и не сохраняет."
    deleteProfile = "Удалить профиль провайдера"
    deleteProfileTitle = "Удалить профиль?"
    deleteProfileText = "Логин, пароль и настройки провайдера будут удалены с этого устройства."
    profileDeleted = "Профиль удалён"
    disclaimer = "Приложение создано для настройки собственного оборудования. Оно не связано с производителями роутеров и провайдерами. Названия брендов принадлежат их владельцам."
    secureConnection = "Локально"
    insecureTitle = "Небезопасное соединение"
    insecureText = "Сертификат устройства не удалось проверить. Обычно так бывает у роутеров с самоподписанным сертификатом. Продолжить без проверки?"
    continueAnyway = "Продолжить"
    loginTitle = "Вход в панель"
    signIn = "Войти"
    pageBack = "На страницу назад"
    pageForward = "На страницу вперёд"
    routerHome = "На главную роутера"
    localLabel = "Локально"
}

private fun Strings.applyRuPart10() {
    internetCheckTitle = "Проверка интернета"
    internetCheckBtn = "Проверить интернет"
    checkingInternet = "Проверяем интернет…"
    icWifi = "Подключение к сети"
    icGateway = "Роутер (шлюз)"
    icInternet = "Доступ в интернет"
    icDns = "DNS-сервер"
    icPortal = "Каптивный портал"
    icOk = "Работает"
    icFail = "Недоступно"
    icVerdictOkT = "Интернет работает"
    icVerdictOkB = "Все проверки пройдены: сеть, роутер и доступ в интернет в порядке."
    icVerdictNoT = "Интернета нет"
    icVerdictNoB = "Устройство подключено, но доступ в интернет отсутствует. Проверьте кабель и баланс у провайдера, перезагрузите роутер."
    icVerdictCaptiveT = "Нужен вход в сеть"
    icVerdictCaptiveB = "Похоже на общественную сеть или портал: интернет появится после авторизации на странице входа."
    icVerdictSlowT = "Роутер не отвечает"
    icVerdictSlowB = "Интернет работает, но роутер не отвечает на локальные порты. Возможно, у него другая настройка или он перегружен."
    icVerdictNotConnectedT = "Нет подключения"
    icVerdictNotConnectedB = "Устройство не подключено к сети. Включите Wi-Fi или мобильный интернет."
    shareReport = "Поделиться отчётом"
    reportTitle = "Отчёт диагностики сети"
    vpnOn = "VPN включён"
    vpnOff = "VPN выключен"
    online = "онлайн"
    offline = "офлайн"
}

private fun Strings.applyRuPart11() {
    lanTitle = "Устройства в сети"
    lanIntro = "Сканирует адреса вашей сети и показывает подключённые устройства. Может занять до минуты."
    lanScan = "Сканировать сеть"
    lanScanning = "Сканирование…"
    lanFound = "Найдено устройств: %d"
    lanEmpty = "Устройства не найдены. Проверьте подключение к Wi-Fi."
    lanGateway = "Роутер"
    lanThisPhone = "Этот телефон"
    lanDevice = "Устройство"
    lanVendorUnknown = "Производитель не определён"

    signalTitle = "Сигнал в реальном времени"
    signalIntro = "Ходите по квартире и наблюдайте за уровнем сигнала — так видно, где он слабеет."
    signalExcellent = "Отличный сигнал"
    signalGood = "Хороший сигнал"
    signalFair = "Средний сигнал"
    signalWeak = "Слабый сигнал"
    signalNoWifi = "Нет подключения к Wi-Fi"
    signalNow = "Сейчас"

    placementTitle = "Куда поставить роутер"
    placementIntro = "Подберите параметры квартиры — приложение подскажет, как разместить роутер и нужна ли Mesh-система."
    placementArea = "Площадь"
    placementAreaSmall = "до 50 м²"
    placementAreaMedium = "50–90 м²"
    placementAreaLarge = "больше 90 м²"
    placementWalls = "Стены"
    placementWallsThin = "тонкие / гипсокартон"
    placementWallsNormal = "обычные"
    placementWallsThick = "толстые / бетон"
    placementResult = "Рекомендация"
    placementMeshYes = "Скорее всего нужна Mesh-система: сигнал не пройдёт надёжно на всю площадь."
    placementMeshMaybe = "Один роутер может не везде справляться. Поможет Mesh или репитер."
    placementMeshNo = "Обычного роутера обычно достаточно."
    placementTipCenter = "Ставьте роутер в центре квартиры, а не у стены и не в коридоре."
    placementTipHigh = "Поднимите его повыше (полка, шкаф) — так сигнал лучше распространяется."
    placementTip5 = "Для скорости используйте диапазон 5 ГГц, для дальности — 2,4 ГГц."
    placementTipMhz = "Уберите роутер подальше от микроволновки, металла, зеркал и аквариума."
}

private fun Strings.applyRuPart12() {
    passwordTitle = "Насколько надёжен пароль"
    passwordIntro = "Введите пароль Wi-Fi, чтобы узнать его стойкость. Пароль никуда не отправляется."
    passwordVeryWeak = "Очень слабый"
    passwordWeak = "Слабый"
    passwordMedium = "Средний"
    passwordStrong = "Надёжный"
    passwordVeryStrong = "Очень надёжный"
    passwordTip = "Хороший пароль: не короче 12 символов, с буквами разного регистра, цифрами и символами."
    issueTooShort = "Слишком короткий (нужно не меньше 8, лучше 12)."
    issueOnlyDigits = "Состоит только из цифр."
    issueCommon = "Содержит распространённое слово."
    issueRepeated = "Есть повторы подряд (например, aaa, 111)."
    issueSequence = "Есть последовательности (1234, abcd)."
    issueNoVariety = "Мало разных типов символов — добавьте цифры и символы."
    issueNoDigits = "Нет цифр или символов."
    issueNoLetters = "Нет букв."

    quickStartTitle = "Быстрый старт"
    qsStep1 = "Подключитесь к роутеру"
    qsStep1Body = "Соедините телефон с Wi-Fi роутера или кабелем в LAN-порт."
    qsStep2 = "Найдите адрес панели"
    qsStep2Body = "Обычно 192.168.0.1 или 192.168.1.1; точный адрес есть на наклейке."
    qsStep3 = "Войдите в панель"
    qsStep3Body = "Логин и пароль по умолчанию тоже указаны на наклейке."
    qsStep4 = "Настройте интернет"
    qsStep4Body = "Выберите тип подключения провайдера: DHCP, PPPoE, PPTP или L2TP."
    qsStep5 = "Настройте и защитите Wi-Fi"
    qsStep5Body = "Задайте имя сети и надёжный пароль, смените пароль администратора."
    qsDone = "Готово"
    qsMarkDone = "Отметить выполненным"

    errorsTitle = "Гид по ошибкам"
    errorsIntro = "Выберите проблему — приложение подскажет возможные причины и что сделать."
    errNoInternet = "Нет доступа к интернету"
    errNoInternetBody = "Проверьте кабель от провайдера и баланс. Перезагрузите роутер. Уточните тип подключения (DHCP/PPPoE) в договоре. Если у всех в доме нет связи — вопрос к провайдеру."
    errPageNotOpen = "Не открывается панель роутера"
    errPageNotOpenBody = "Убедитесь, что вы подключены к Wi-Fi именно этого роутера, а не к мобильному интернету. Попробуйте http и https. Отключите VPN. Проверьте адрес на наклейке."
    errWrongPassword = "Не подходит пароль администратора"
    errWrongPasswordBody = "Данные по умолчанию могли быть изменены. Попробуйте пароль с наклейки, затем привычные варианты. Если не выходит — сбросьте роутер кнопкой Reset на 10–15 секунд."
    errSlow = "Медленный интернет"
    errSlowBody = "Запустите тест скорости и диагностику. Проверьте, где узкое место: Wi-Fi сигнал, роутер или провайдер. Смените канал, используйте 5 ГГц."
    errDrops = "Связь постоянно обрывается"
    errDropsBody = "Слабый сигнал или перегрузка канала. Переставьте роутер ближе к центру, проверьте каналы, обновите прошивку. Иногда виноват перегрев — дайте роутеру остыть."
    errLoginLoop = "Панель зацикливает вход"
    errLoginLoopBody = "Отключите VPN и блокировщики. Разрешите cookie для адреса панели. Попробуйте другой браузер (встроенный в приложение). Очистите данные роутера сбросом."

    checkUpdates = "Проверить обновления"
    checkingUpdates = "Проверяем обновления…"
    updateAvailable = "Доступна новая версия %s"
    updateDownload = "Скачать обновление"
    updateNone = "У вас последняя версия"
    updateFailed = "Не удалось проверить обновления"
    currentVersionLabel = "Текущая версия"
    tileLanSub = "Кто подключён к вашей сети"
    tileSignalSub = "Ходите по квартире и смотрите уровень"
    tilePasswordSub = "Насколько надёжен пароль Wi-Fi"
    tileQuickStartSub = "Пошагово для новичка"
    tileErrorsSub = "Что делать, если не работает"
    tilePlacementSub = "Где лучше поставить роутер"
    sectionMore = "Полезное"
    applyRuPart13()
}

private fun Strings.applyRuPart13() {
    myNetworkTitle = "Моя сеть"
    tileMyNetworkSub = "Все параметры подключения"
    mnSsid = "Сеть (SSID)"
    mnBand = "Диапазон"
    mnStandard = "Стандарт"
    mnChannel = "Канал"
    mnSignal = "Сигнал"
    mnGateway = "Шлюз (роутер)"
    mnLocalIp = "Ваш IP"
    mnDns = "DNS"
    mnVpn = "VPN"
    mnNoWifi = "Нет подключения к Wi-Fi"
    mnUnknown = "—"
    addShortcut = "Добавить ярлык на рабочий стол"
    shortcutAdded = "Ярлык добавлен"
    shortcutHint = "Быстрый доступ к проверке интернета и QR-коду для Wi-Fi."
    accentTitle = "Цвет приложения"
    accentBlue = "Синий"
    accentTeal = "Бирюзовый"
    accentGreen = "Зелёный"
    accentPurple = "Фиолетовый"
    accentOrange = "Оранжевый"
    accentPink = "Розовый"
    placementPosition = "Положение роутера"
    placementDragHint = "Перетащите роутер по квартире — карта покажет покрытие"
    placementCoverGood = "Хорошо"
    placementCoverFair = "Средне"
    placementCoverPoor = "Плохо"
    placementCoverageLabel = "Покрытие по площади"
    placementMeshYesShort = "Нужна Mesh-система"
    placementMeshMaybeShort = "Будет на пределе"
    placementMeshNoShort = "Достаточно роутера"
}
