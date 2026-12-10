package com.routerwizard.app.data

/** Английские версии профилей популярных провайдеров. */
object ProvidersEn {

    val all: List<ProviderInfo> = listOf(
        ProviderInfo(
            name = "Rostelecom",
            connectionType = "PPPoE",
            summary = "Mostly PPPoE; in some regions — DHCP or a GPON terminal.",
            required = listOf(
                "PPPoE login and password from the contract",
                "Connection type (check with support)",
                "VLAN ID — if required in your region",
            ),
            tips = listOf(
                "PPPoE credentials are in the contract or your account page.",
                "If you have a GPON terminal, it is usually preconfigured by the provider.",
                "Sometimes MAC address cloning of the old router is needed.",
            ),
        ),
        ProviderInfo(
            name = "MTS",
            connectionType = "DHCP",
            summary = "Home internet usually works over DHCP, less often over PPPoE.",
            required = listOf(
                "Connection type (DHCP or PPPoE)",
                "Login and password — only for PPPoE",
            ),
            tips = listOf(
                "With DHCP, just plug the cable into WAN — data is assigned automatically.",
                "If PPPoE is needed, the login and password are in the contract.",
                "Check whether the internet is bound to the previous router's MAC.",
            ),
        ),
        ProviderInfo(
            name = "Beeline",
            connectionType = "PPPoE",
            summary = "Uses PPPoE or L2TP depending on region and plan.",
            required = listOf(
                "Connection type",
                "Login and password from the contract",
                "Access server — for L2TP",
            ),
            tips = listOf(
                "The login usually looks as shown in the contract (e.g. with your account number).",
                "For L2TP, get the server address from support or your account page.",
                "After changing the router, MAC binding may be required.",
            ),
        ),
        ProviderInfo(
            name = "MegaFon",
            connectionType = "DHCP",
            summary = "Home internet is usually over DHCP; PPPoE in some regions.",
            required = listOf(
                "Connection type",
                "Login and password — for PPPoE",
            ),
            tips = listOf(
                "Start with DHCP: plug the cable into WAN and check internet access.",
                "If there is no internet, ask support for the connection type.",
                "For PPPoE, take the data from the contract.",
            ),
        ),
        ProviderInfo(
            name = "Dom.ru",
            connectionType = "DHCP",
            summary = "Usually DHCP or PPPoE. Check the contract or support.",
            required = listOf(
                "Connection type",
                "Login and password — for PPPoE",
            ),
            tips = listOf(
                "Check the contract: it states the connection type and credentials.",
                "MAC address binding is sometimes used.",
                "In complex cases, provider support can configure the router remotely.",
            ),
        ),
        ProviderInfo(
            name = "MGTS",
            connectionType = "DHCP",
            summary = "A GPON terminal is often used, internet is provided over DHCP.",
            required = listOf(
                "Terminal data from the label",
                "Connection type (check with support)",
            ),
            tips = listOf(
                "Do not change the GPON terminal settings unless necessary — you may lose access.",
                "Replacing the router may require MAC address cloning.",
                "The panel login and password are usually on the terminal label.",
            ),
        ),
        ProviderInfo(
            name = "TTK",
            connectionType = "PPPoE",
            summary = "Mostly PPPoE; credentials are provided in the contract.",
            required = listOf(
                "PPPoE login and password",
                "Connection type (check with support)",
            ),
            tips = listOf(
                "Enter the PPPoE login and password in the router's WAN settings.",
                "If authorization fails, check the keyboard layout and case.",
                "When replacing the router, ask whether MAC binding is required.",
            ),
        ),
        ProviderInfo(
            name = "Yota",
            connectionType = "DHCP",
            summary = "Home internet usually connects over DHCP; modems are configured automatically.",
            required = listOf(
                "Connection type (usually DHCP)",
                "Modem data from the label",
            ),
            tips = listOf(
                "USB modems are usually configured in the Yota app.",
                "For a router with Yota SIM, settings are usually applied automatically.",
                "Check the balance and signal level.",
            ),
        ),
        ProviderInfo(
            name = "Other provider",
            connectionType = "DHCP",
            summary = "Universal option: start with DHCP, then confirm the connection type with your provider.",
            required = listOf(
                "Contract with the provider",
                "Connection type: DHCP, PPPoE, PPTP, L2TP or static IP",
                "Login, password, server or IP — depending on the type",
            ),
            tips = listOf(
                "The connection type and credentials are always in the contract.",
                "If there is no contract, call provider support.",
                "Do not share passwords with others or publish them.",
            ),
        ),
    )
}
