package com.routerwizard.app.i18n

/** Английские строки. */
val StringsEn: Strings by lazy { buildEn() }

private fun buildEn(): Strings = Strings().apply {
    applyCommonEn()
    applyHomeEn()
    applyWifiEn()
    applyChannelsEn()
    applyDiagEn()
    applySpeedEn()
    applyQrEn()
    applyFinderEn()
    applyBrandsEn()
    applyProvidersEn()
    applySettingsEn()
    applyEnPart2()
    applyEnPart3()
    applyEnPart4()
    applyEnPart5()
    applyEnPart6()
    applyEnPart7()
    applyEnPart8()
    applyEnPart9()
    applyEnPart10()
    applyEnPart11()
    applyEnPart12()
    applyEnPart13()
}

private fun Strings.applyCommonEn() {
    back = "Back"
    settings = "Settings"
    refresh = "Refresh"
    scan = "Scan"
    rescan = "Scan"
    allow = "Allow"
    openSettings = "Settings"
    cancel = "Cancel"
    delete = "Delete"
    copy = "Copy"
    copied = "Copied"
    needsPermission = "Permission required"
}

private fun Strings.applyHomeEn() {
    homeTitle = "Router Wizard"
    currentNetwork = "CURRENT NETWORK"
    determining = "Detecting…"
    networkNotDetected = "Network not detected"
    gateway = "Gateway"
    myIp = "My IP"
    notFound = "not found"
    panelAvailableByGateway = "The router panel is usually available at the gateway address."
    connectToWifiToFindPanel = "Connect to the router's Wi-Fi to find the panel address."
    openRouterPanel = "Open router panel"
    continueWhereYouLeft = "Continue where you left off"
    overview = "Network overview"
    tools = "Tools"
    privacyNote = "The app never collects or transmits your data. Router logins and passwords are never stored — everything works only on this device."
}

private fun Strings.applyWifiEn() {
    wifiNetworks = "Wi-Fi networks"
    wifiNetworksSub = "Signal and security"
    channels = "Channels"
    channelsSub = "Best channel"
    diagnostics = "Diagnostics"
    diagnosticsSub = "Why is it slow"
    speedTest = "Speed test"
    speedTestSub = "Download and upload"
    wifiScanTitle = "Wi-Fi networks"
    noNetworks = "No networks found"
    noNetworksHint = "Make sure Wi-Fi is on and permissions are granted, then scan again. Android limits the scan frequency."
    scanning = "Scanning…"
    channelAdviceTitle = "How to choose a channel"
    permissionWifiText = "To show the list of Wi-Fi networks, Android requires location and nearby-devices permission. The app uses it only to display networks and stores nothing."
}

private fun Strings.applyChannelsEn() {
    findRouter = "Find router on network"
    findRouterSub = "Scans addresses and detects the brand"
    brandsPasswords = "Brands and passwords"
    brandsPasswordsSub = "Panel addresses and default data"
    wifiQr = "Wi-Fi as QR code"
    wifiQrSub = "Share a network without typing a password"
    providerProfile = "Provider profile"
    providerProfileSub = "Connection type and setup data"
    setupTips = "Setup tips"
    setupTipsSub = "Step-by-step guides and reset"
    popularPanelAddresses = "Popular panel addresses"
    channelAdvice24 = "2.4 GHz: prefer channels 1, 6 or 11 — they do not overlap."
    channelAdvice5 = "5 GHz: channels 36–64 and 100–144 are usually freer."
    channelAdviceSignal = "Signal −30…−60 dBm is great, −70 dBm and below is weak."
}

private fun Strings.applyDiagEn() {
    myNetwork = "My network"
    band24 = "2.4 GHz"
    band5 = "5 GHz"
    band6 = "6 GHz"
    channel = "channel"
    channelAnalysisTitle = "Wi-Fi channel analysis"
    scanningAnalyzing = "Scanning and analyzing…"
    myNetworkLabel = "Your network"
    recommendedChannel = "Recommended channel"
    nonOverlapping = "Non-overlapping channels (1, 6, 11):"
    otherChannels = "Other channels:"
    topChannelsByLoad = "Top channels by load:"
    howToApply = "How to apply the recommendation"
    howToApply1 = "Open the router panel (button on the home screen)."
}

private fun Strings.applySpeedEn() {
    howToApply2 = "Find the “Wireless” or “Wi-Fi” section."
    howToApply3 = "Select the recommended channel or “Auto”."
    howToApply4 = "2.4 GHz: use only channels 1, 6 or 11 — the rest overlap."
    howToApply5 = "5/6 GHz: channels are independent, pick any with low load."
    channelFree = "Free"
    channelModerate = "Moderate"
    channelBusy = "Busy"
    channelOverloaded = "Overloaded"
    channelPermissionText = "Channel analysis needs access to the Wi-Fi network list. The app uses it only on this screen."
    adviceFree = "Channel %d is almost free — recommended."
    adviceModerate = "Channel %d is relatively free — a good choice."
    adviceAllBusy = "All channels are busy. The best available is channel %d."
    myNetBest = "Your network is already on the freest channel %1\$d in the %2\$s band."
    myNetOkBut = "Your network is on channel %1\$d — acceptable load. The nearest freer one is %2\$d, but no change needed."
}

private fun Strings.applyQrEn() {
    myNetInterfering = "Your network is on channel %1\$d, which overlaps with neighbours. For 2.4 GHz, switch to %2\$d."
    myNetOverloaded = "Your network is on an overloaded channel %1\$d. We recommend switching the router to %2\$d."
    diagnosticsTitle = "Network diagnostics"
    recheck = "Check again"
    checkingNetwork = "Checking the network…"
    stepByStep = "Step-by-step check"
    dCheckConnection = "Connection"
    dDns = "DNS"
    dVpn = "VPN"
    dVpnOn = "On"
    dVpnHint = "Turn off VPN and run diagnostics again for an honest result."
    dWifiSignal = "Wi-Fi signal"
    dWifiGood = "Signal is excellent."
    dWifiMedium = "Signal is medium. Move closer to the router or raise it higher."
}

private fun Strings.applyFinderEn() {
    dWifiWeak = "Signal is weak — this may be limiting your speed. Move closer to the router or change the channel."
    dRouter = "Router (local network)"
    dRouterFast = "The router responds quickly."
    dRouterSlow = "Local latency is elevated — the router is loaded or the signal is weak."
    dRouterVerySlow = "The router responds slowly. Wi-Fi is weak or the network is overloaded — reboot the router and change the channel."
    dInternet = "Internet"
    dInternetFast = "The internet responds quickly."
    dInternetModerate = "Internet latency is moderate."
    dInternetSlow = "High internet latency — possibly a provider issue or an overloaded channel."
    dInternetUnavailable = "unavailable"
    dInternetUnavailableHint = "No internet access. Check the provider cable and balance."
    dDnsAuto = "automatic"
    dDnsCurrent = "Current DNS server."
    dDnsHint = "DNS is assigned automatically by the router or provider."
}

private fun Strings.applyBrandsEn() {
    verdictNoInternetT = "No internet"
    verdictNoInternetB = "The device is on the network but there is no internet. Check the cable and your provider balance, then reboot the router."
    verdictWifiT = "Blame the Wi-Fi signal"
    verdictWifiB = "Weak Wi-Fi signal (%d dBm). It is not the provider: move closer to the router, change the channel, or use 5 GHz."
    verdictRouterT = "Blame the router or Wi-Fi"
    verdictRouterB = "The internet responds fine, but the router is slow. Reboot the router and check the Wi-Fi channel."
    verdictInternetT = "Internet/provider issue"
    verdictInternetB = "The local network is fine, but the internet is slow. The provider channel may be overloaded or your plan limited. Run a speed test for details."
    verdictOkT = "All good"
    verdictOkB = "Network and internet work fine. If speed still feels low, check your plan and channel load."
    internetSpeed = "INTERNET SPEED"
    mbps = "Mbps"
    ms = "ms"
    ping = "Ping"
}

private fun Strings.applyProvidersEn() {
    download = "Download"
    upload = "Upload"
    readyForTest = "Ready to test"
    measuringPing = "Measuring latency…"
    measuringDownload = "Measuring download speed…"
    measuringUpload = "Measuring upload speed…"
    testDone = "Test complete"
    testStopped = "Test stopped"
    testError = "Error"
    testErrorGeneric = "check your internet connection"
    stop = "Stop"
    startTest = "Start test"
    repeatTest = "Repeat test"
    howItWorks = "How it works"
}

private fun Strings.applySettingsEn() {
    howItWorks1 = "Latency is measured with HTTP requests to a Cloudflare server."
    howItWorks2 = "Download measures a 20 MB download, upload sends 8 MB of test data."
    howItWorks3 = "Results depend on Wi-Fi, network load and your provider plan."
    howItWorks4 = "For accurate results, turn off VPN and close heavy apps."
    history = "Measurement history"
    uploadShort = "Upload"
    qrTitle = "Wi-Fi as QR code"
    qrNetworkName = "Network name (SSID)"
    qrPassword = "Password"
    qrSecurity = "Security"
    qrHidden = "Hidden network"
    qrGenerate = "Generate QR code"
    qrSavePng = "Save PNG"
    qrCopyData = "Copy data"
}

private fun Strings.applyEnPart2() {
    qrShare = "Share Wi-Fi"
    qrIntro = "Create a QR code that a guest's phone can use to join your network without typing a password. Data is never sent anywhere."
    qrPasswordLabel = "Wi-Fi password"
    qrPasswordHelp = "The password will be embedded in the QR code"
    qrSecurityType = "Security type"
    qrNoPassword = "No password"
    qrSaved = "QR code saved"
    qrSaveFailed = "Could not save the file"
    qrCreateFailed = "Could not create the QR code"
    qrScanHint = "Point your phone camera to connect"
    qrWarning = "The QR code contains your Wi-Fi password. Do not publish it publicly or send it to strangers."
    finderTitle = "Find router"
    finderIntro = "Scanning all subnet addresses for open web panels. May take up to a minute."
    finderScan = "Start search"
}

private fun Strings.applyEnPart3() {
    finderScanning = "Scanning…"
    finderFound = "Devices found: %d"
    finderOpen = "Open"
    finderNoGateway = "Could not determine the gateway. Connect to the router's Wi-Fi."
    allowed = "Allowed"
    finderPanelTitle = "Searching for the control panel"
    finderChecking = "Checking addresses %s.1–254. The router usually replies first."
    finderDetermining = "Detecting the gateway address on your network."
    finderChecked = "Checked %1\$d of %2\$d"
    finderNotFoundTitle = "No devices with a web panel found"
    finderNotFound1 = "Make sure you are connected to this router's Wi-Fi."
    finderNotFound2 = "Some routers only respond over HTTPS or on a non-standard port."
    finderNotFound3 = "The panel address is always on the label on the router's case."
    finderNotFound4 = "Try opening the popular addresses on the home screen."
}

private fun Strings.applyEnPart4() {
    finderScanAgain = "Scan again"
    finderLooksLike = "Looks like %s"
    finderBrandUnknown = "Brand not detected"
    finderPorts = "Ports: %s"
    brandsTitle = "Brands and passwords"
    brandsSearch = "Search brand"
    brandsNote = "Note"
    brandLogin = "Login"
    brandPassword = "Password"
    brandAdminUrls = "Panel addresses"
    brandOpen = "Open panel"
    brandSteps = "Step-by-step setup"
    brandNoPassword = "no password"
    brandSupport = "Support"
}

private fun Strings.applyEnPart5() {
    brandPasswordDefault = "Default credentials"
    brandPasswordsNote = "Default passwords may differ by model and firmware. If the data does not work, check the label on the router's case or perform a factory reset."
    copyDesc = "Copy"
    providersTitle = "Provider profile"
    providersSelect = "Select a provider"
    providersConnectionType = "Connection type"
    providersRequired = "What you'll need"
    providersTips = "Tips"
    profileSave = "Save profile"
    profileSaved = "Profile saved"
    profileLogin = "Login"
    profilePassword = "Password"
    profileServer = "Server"
    profileProvider = "Provider"
    profileNote = "Login and password are stored only on this device."
}

private fun Strings.applyEnPart6() {
    providersPopular = "Popular providers"
    providersIntro = "Pick a provider — the app will show which data you need to connect and help you save it to a profile."
    providersDisclaimer = "Connection type and credentials depend on your region and plan. The exact details are always in your contract or with provider support."
    providersTypeRegion = "Connection type and credentials depend on your region and plan."
    providersDeleteTitle = "Delete profile?"
    providersDeleteText = "Saved provider data will be deleted from this device."
    providersMyProfile = "My profile"
    providersEditProfile = "Edit profile"
    providersEmptyProfile = "The profile is empty. Save the connection type and provider data so they're at hand when setting up the router."
    providersFill = "Fill in profile"
    providersNotSet = "Provider not specified"
    providersConnectionPrefix = "Connection type: %s"
    loginCopied = "Login copied"
    passwordCopied = "Password copied"
    serverCopied = "Server copied"
}

private fun Strings.applyEnPart7() {
    edit = "Edit"
    providerField = "Provider"
    serverVlan = "Server / VLAN (optional)"
    storedOnDevice = "Data is stored only on this device in app settings, without encryption."
    save = "Save"
    staticIp = "Static IP"
    tipsTitle = "Setup tips"
    appearance = "Appearance"
    appTheme = "App theme"
    light = "Light"
    dark = "Dark"
    language = "Language"
    languageSub = "Русский / English"
    contentSettings = "Content"
}

private fun Strings.applyEnPart8() {
    rememberLastScreen = "Save the last opened section"
    rememberLastScreenSub = "A “Continue” button appears on the home screen"
    privacyHint = "Privacy hint"
    privacyHintSub = "Block at the bottom of the home screen"
    aboutApp = "About the app"
    creator = "Creator"
    version = "Version"
    platform = "Platform"
    tech = "Tech"
    authorTelegram = "Author's Telegram"
    telegramHint = "Point your camera or tap to open the chat"
    data = "Data"
    profileNotFilled = "Provider profile is empty."
    profileFillPrefix = "Provider profile: %1\$s (%2\$s)."
}

private fun Strings.applyEnPart9() {
    profileWithoutName = "no name"
    profileStorageNote = "Profile login and password are stored only on this device. The app never collects or stores router logins and passwords."
    deleteProfile = "Delete provider profile"
    deleteProfileTitle = "Delete profile?"
    deleteProfileText = "Provider login, password and settings will be deleted from this device."
    profileDeleted = "Profile deleted"
    disclaimer = "The app is made for configuring your own equipment. It is not affiliated with router manufacturers or providers. Brand names belong to their owners."
    secureConnection = "Local"
    insecureTitle = "Insecure connection"
    insecureText = "The device certificate could not be verified. This usually happens with routers using a self-signed certificate. Continue without verification?"
    continueAnyway = "Continue"
    loginTitle = "Panel login"
    signIn = "Sign in"
    pageBack = "Page back"
    pageForward = "Page forward"
    routerHome = "Router home"
    localLabel = "Local"
}

private fun Strings.applyEnPart10() {
    internetCheckTitle = "Internet check"
    internetCheckBtn = "Check internet"
    checkingInternet = "Checking internet…"
    icWifi = "Network connection"
    icGateway = "Router (gateway)"
    icInternet = "Internet access"
    icDns = "DNS server"
    icPortal = "Captive portal"
    icOk = "Works"
    icFail = "Unavailable"
    icVerdictOkT = "Internet works"
    icVerdictOkB = "All checks passed: network, router and internet access are fine."
    icVerdictNoT = "No internet"
    icVerdictNoB = "The device is connected, but there is no internet access. Check the provider cable and balance, then reboot the router."
    icVerdictCaptiveT = "Sign-in required"
    icVerdictCaptiveB = "Looks like a public network or portal: internet appears after signing in on the login page."
    icVerdictSlowT = "Router not responding"
    icVerdictSlowB = "Internet works, but the router does not respond on local ports. It may be configured differently or overloaded."
    icVerdictNotConnectedT = "Not connected"
    icVerdictNotConnectedB = "The device is not connected to a network. Turn on Wi-Fi or mobile data."
    shareReport = "Share report"
    reportTitle = "Network diagnostics report"
    vpnOn = "VPN on"
    vpnOff = "VPN off"
    online = "online"
    offline = "offline"
}

private fun Strings.applyEnPart11() {
    lanTitle = "Devices on network"
    lanIntro = "Scans your network addresses and shows connected devices. May take up to a minute."
    lanScan = "Scan network"
    lanScanning = "Scanning…"
    lanFound = "Devices found: %d"
    lanEmpty = "No devices found. Check the Wi-Fi connection."
    lanGateway = "Router"
    lanThisPhone = "This phone"
    lanDevice = "Device"
    lanVendorUnknown = "Vendor not detected"

    signalTitle = "Live signal"
    signalIntro = "Walk around the home and watch the signal level — this shows where it drops."
    signalExcellent = "Excellent signal"
    signalGood = "Good signal"
    signalFair = "Fair signal"
    signalWeak = "Weak signal"
    signalNoWifi = "Not connected to Wi-Fi"
    signalNow = "Now"

    placementTitle = "Where to place the router"
    placementIntro = "Pick your home parameters — the app will suggest how to place the router and whether you need a mesh system."
    placementArea = "Area"
    placementAreaSmall = "under 50 m²"
    placementAreaMedium = "50–90 m²"
    placementAreaLarge = "over 90 m²"
    placementWalls = "Walls"
    placementWallsThin = "thin / drywall"
    placementWallsNormal = "normal"
    placementWallsThick = "thick / concrete"
    placementResult = "Recommendation"
    placementMeshYes = "You likely need a mesh system: the signal won't reliably cover the whole area."
    placementMeshMaybe = "One router may struggle everywhere. A mesh or repeater will help."
    placementMeshNo = "A regular router is usually enough."
    placementTipCenter = "Place the router in the centre of the home, not by a wall or in a hallway."
    placementTipHigh = "Put it higher up (shelf, cabinet) — the signal spreads better."
    placementTip5 = "Use 5 GHz for speed, 2.4 GHz for range."
    placementTipMhz = "Keep the router away from microwaves, metal, mirrors and aquariums."
}

private fun Strings.applyEnPart12() {
    passwordTitle = "How strong is the password"
    passwordIntro = "Enter the Wi-Fi password to check its strength. The password is never sent anywhere."
    passwordVeryWeak = "Very weak"
    passwordWeak = "Weak"
    passwordMedium = "Medium"
    passwordStrong = "Strong"
    passwordVeryStrong = "Very strong"
    passwordTip = "A good password: at least 12 characters, with upper and lower case letters, digits and symbols."
    issueTooShort = "Too short (at least 8, preferably 12)."
    issueOnlyDigits = "Digits only."
    issueCommon = "Contains a common word."
    issueRepeated = "Has repeated characters (e.g. aaa, 111)."
    issueSequence = "Has sequences (1234, abcd)."
    issueNoVariety = "Too few character types — add digits and symbols."
    issueNoDigits = "No digits or symbols."
    issueNoLetters = "No letters."

    quickStartTitle = "Quick start"
    qsStep1 = "Connect to the router"
    qsStep1Body = "Connect your phone to the router's Wi-Fi or with a cable into a LAN port."
    qsStep2 = "Find the panel address"
    qsStep2Body = "Usually 192.168.0.1 or 192.168.1.1; the exact one is on the label."
    qsStep3 = "Sign in to the panel"
    qsStep3Body = "The default login and password are also on the label."
    qsStep4 = "Set up the internet"
    qsStep4Body = "Choose your provider's connection type: DHCP, PPPoE, PPTP or L2TP."
    qsStep5 = "Set up and secure Wi-Fi"
    qsStep5Body = "Set a network name and a strong password, and change the admin password."
    qsDone = "Done"
    qsMarkDone = "Mark as done"

    errorsTitle = "Error guide"
    errorsIntro = "Pick a problem — the app will suggest possible causes and what to do."
    errNoInternet = "No internet access"
    errNoInternetBody = "Check the provider cable and balance. Reboot the router. Confirm the connection type (DHCP/PPPoE) in the contract. If everyone in the building is offline, contact the provider."
    errPageNotOpen = "Router panel won't open"
    errPageNotOpenBody = "Make sure you're connected to this router's Wi-Fi, not mobile data. Try http and https. Turn off VPN. Check the address on the label."
    errWrongPassword = "Admin password doesn't work"
    errWrongPasswordBody = "The default credentials may have been changed. Try the label password, then your usual ones. If it fails, reset the router with the Reset button for 10–15 seconds."
    errSlow = "Slow internet"
    errSlowBody = "Run a speed test and diagnostics. Find the bottleneck: Wi-Fi signal, router or provider. Change the channel, use 5 GHz."
    errDrops = "Connection keeps dropping"
    errDropsBody = "Weak signal or an overloaded channel. Move the router towards the centre, check channels, update firmware. Sometimes it's overheating — let it cool."
    errLoginLoop = "Panel keeps looping the login"
    errLoginLoopBody = "Disable VPN and blockers. Allow cookies for the panel address. Try another browser (the built-in one). Reset the router to clear its data."

    checkUpdates = "Check for updates"
    checkingUpdates = "Checking for updates…"
    updateAvailable = "New version %s is available"
    updateDownload = "Download update"
    updateNone = "You have the latest version"
    updateFailed = "Could not check for updates"
    currentVersionLabel = "Current version"
    tileLanSub = "Who is on your network"
    tileSignalSub = "Walk around and watch the level"
    tilePasswordSub = "How strong is the Wi-Fi password"
    tileQuickStartSub = "Step-by-step for beginners"
    tileErrorsSub = "What to do when it doesn't work"
    tilePlacementSub = "Where to place the router"
    sectionMore = "More"
    applyEnPart13()
}

private fun Strings.applyEnPart13() {
    myNetworkTitle = "My network"
    tileMyNetworkSub = "All connection details"
    mnSsid = "Network (SSID)"
    mnBand = "Band"
    mnStandard = "Standard"
    mnChannel = "Channel"
    mnSignal = "Signal"
    mnGateway = "Gateway (router)"
    mnLocalIp = "Your IP"
    mnDns = "DNS"
    mnVpn = "VPN"
    mnNoWifi = "Not connected to Wi-Fi"
    mnUnknown = "—"
    addShortcut = "Add home screen shortcut"
    shortcutAdded = "Shortcut added"
    shortcutHint = "Quick access to the internet check and Wi-Fi QR code."
    accentTitle = "App color"
    accentBlue = "Blue"
    accentTeal = "Teal"
    accentGreen = "Green"
    accentPurple = "Purple"
    accentOrange = "Orange"
    accentPink = "Pink"
    placementPosition = "Router position"
    placementDragHint = "Drag the router around the home — the map shows coverage"
    placementCoverGood = "Good"
    placementCoverFair = "Fair"
    placementCoverPoor = "Poor"
    placementCoverageLabel = "Coverage by area"
    placementMeshYesShort = "Mesh system needed"
    placementMeshMaybeShort = "Near the limit"
    placementMeshNoShort = "Router is enough"
}
