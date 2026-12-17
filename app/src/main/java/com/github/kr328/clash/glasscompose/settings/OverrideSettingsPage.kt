package com.github.kr328.clash.glasscompose.settings

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.core.model.ConfigurationOverride
import com.github.kr328.clash.core.model.LogMessage
import com.github.kr328.clash.core.model.TunnelState
import com.github.kr328.clash.design.R as DesignR

private val modOptions = listOf(
    DesignR.string.dont_modify,
    DesignR.string.enabled,
    DesignR.string.disabled,
)

private fun selectedIndex(option: Int): Int = option.coerceIn(0, 2)

private fun selectedIndex(option: Boolean?): Int = when (option) {
    null -> 0
    true -> 1
    false -> 2
}

@Composable
private fun TriStateDropdown(
    titleRes: Int,
    value: Boolean?,
    onChange: (Boolean?) -> Unit,
    enabled: Boolean = true,
) {
    val context = LocalContext.current
    val labels = listOf(
        context.getString(DesignR.string.dont_modify),
        context.getString(DesignR.string.enabled),
        context.getString(DesignR.string.disabled),
    )
    SettingsDropdown(
        title = context.getString(titleRes),
        items = labels,
        selectedIndex = selectedIndex(value),
        enabled = enabled,
        onSelectedIndexChange = { onChange(listOf(null, true, false)[it]) },
    )
}

@Composable
private fun TextArrow(
    titleRes: Int,
    value: String?,
    placeholderRes: Int,
    emptyRes: Int? = null,
    enabled: Boolean = true,
    onEdit: () -> Unit,
) {
    val context = LocalContext.current
    val summary = when {
        value == null -> context.getString(placeholderRes)
        value.isEmpty() && emptyRes != null -> context.getString(emptyRes)
        else -> value
    }
    SettingsArrow(title = context.getString(titleRes), summary = summary, onClick = onEdit, enabled = enabled)
}

@Composable
private fun ListArrow(
    titleRes: Int,
    value: List<String>?,
    enabled: Boolean = true,
    onEdit: () -> Unit,
) {
    val context = LocalContext.current
    val summary = when {
        value == null -> context.getString(DesignR.string.dont_modify)
        value.isEmpty() -> context.getString(DesignR.string.empty)
        else -> context.getString(DesignR.string.format_elements, value.size)
    }
    SettingsArrow(title = context.getString(titleRes), summary = summary, onClick = onEdit, enabled = enabled)
}

@Composable
private fun MapArrow(
    titleRes: Int,
    value: Map<String, String>?,
    enabled: Boolean = true,
    onEdit: () -> Unit,
) {
    val context = LocalContext.current
    val summary = when {
        value == null -> context.getString(DesignR.string.dont_modify)
        value.isEmpty() -> context.getString(DesignR.string.empty)
        else -> context.getString(DesignR.string.format_elements, value.size)
    }
    SettingsArrow(title = context.getString(titleRes), summary = summary, onClick = onEdit, enabled = enabled)
}

@Composable
fun OverrideSettingsPage(
    configuration: ConfigurationOverride,
    onReset: () -> Unit,
    onBack: (() -> Unit)? = null,
    resetConfirm: Boolean = false,
    onResetConfirm: (Boolean) -> Unit = {},
) {
    val context = LocalContext.current
    var update by remember { mutableStateOf(0) }
    var textEdit by remember { mutableStateOf<TextEditRequest?>(null) }
    var listEdit by remember { mutableStateOf<ListEditRequest?>(null) }
    var mapEdit by remember { mutableStateOf<MapEditRequest?>(null) }
    var pendingConfirm by remember { mutableStateOf<ConfirmRequest?>(null) }
    fun refresh() = update++

    SettingsScaffold(
        title = context.getString(DesignR.string.override),
        onBack = onBack,
        onReset = { onReset() },
    ) { innerPadding ->
        /** Plain-state trick: read update so every lambda below sees fresh data. */
        @Suppress("UNUSED_VARIABLE") val touch = update
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = SettingsPageHorizontalPadding,
                end = SettingsPageHorizontalPadding,
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 24.dp,
            ),
        ) {
            item {
                SettingsGroup(title = context.getString(DesignR.string.general)) {
                    TextArrow(DesignR.string.http_port, configuration.httpPort?.let { if (it > 0) it.toString() else "" }, DesignR.string.dont_modify, DesignR.string.disabled, onEdit = {
                        textEdit = TextEditRequest(context.getString(DesignR.string.http_port), configuration.httpPort?.let { if (it > 0) it.toString() else "" }, context.getString(DesignR.string.http_port), true) { text ->
                            configuration.httpPort = when (text) {
                                null -> null
                                else -> text.toIntOrNull() ?: 0
                            }
                            refresh()
                        }
                    })
                    SettingsDivider()
                    TextArrow(DesignR.string.socks_port, configuration.socksPort?.let { if (it > 0) it.toString() else "" }, DesignR.string.dont_modify, DesignR.string.disabled, onEdit = {
                        textEdit = TextEditRequest(context.getString(DesignR.string.socks_port), configuration.socksPort?.let { if (it > 0) it.toString() else "" }, context.getString(DesignR.string.socks_port), true) { text ->
                            configuration.socksPort = when (text) { null -> null; else -> text.toIntOrNull() ?: 0 }
                            refresh()
                        }
                    })
                    SettingsDivider()
                    TextArrow(DesignR.string.redirect_port, configuration.redirectPort?.let { if (it > 0) it.toString() else "" }, DesignR.string.dont_modify, DesignR.string.disabled, onEdit = {
                        textEdit = TextEditRequest(context.getString(DesignR.string.redirect_port), configuration.redirectPort?.let { if (it > 0) it.toString() else "" }, context.getString(DesignR.string.redirect_port), true) { text ->
                            configuration.redirectPort = when (text) { null -> null; else -> text.toIntOrNull() ?: 0 }
                            refresh()
                        }
                    })
                    SettingsDivider()
                    TextArrow(DesignR.string.tproxy_port, configuration.tproxyPort?.let { if (it > 0) it.toString() else "" }, DesignR.string.dont_modify, DesignR.string.disabled, onEdit = {
                        textEdit = TextEditRequest(context.getString(DesignR.string.tproxy_port), configuration.tproxyPort?.let { if (it > 0) it.toString() else "" }, context.getString(DesignR.string.tproxy_port), true) { text ->
                            configuration.tproxyPort = when (text) { null -> null; else -> text.toIntOrNull() ?: 0 }
                            refresh()
                        }
                    })
                    SettingsDivider()
                    TextArrow(DesignR.string.mixed_port, configuration.mixedPort?.let { if (it > 0) it.toString() else "" }, DesignR.string.dont_modify, DesignR.string.disabled, onEdit = {
                        textEdit = TextEditRequest(context.getString(DesignR.string.mixed_port), configuration.mixedPort?.let { if (it > 0) it.toString() else "" }, context.getString(DesignR.string.mixed_port), true) { text ->
                            configuration.mixedPort = when (text) { null -> null; else -> text.toIntOrNull() ?: 0 }
                            refresh()
                        }
                    })
                    SettingsDivider()
                    ListArrow(DesignR.string.authentication, configuration.authentication, onEdit = {
                        listEdit = ListEditRequest(context.getString(DesignR.string.authentication), configuration.authentication) {
                            configuration.authentication = it
                            refresh()
                        }
                    })
                    SettingsDivider()
                    TriStateDropdown(DesignR.string.allow_lan, configuration.allowLan, { configuration.allowLan = it; refresh() })
                    SettingsDivider()
                    TriStateDropdown(DesignR.string.ipv6, configuration.ipv6, { configuration.ipv6 = it; refresh() })
                    SettingsDivider()
                    TextArrow(DesignR.string.bind_address, configuration.bindAddress, DesignR.string.dont_modify, DesignR.string.default_, onEdit = {
                        textEdit = TextEditRequest(context.getString(DesignR.string.bind_address), configuration.bindAddress, null, true) {
                            configuration.bindAddress = it; refresh()
                        }
                    })
                    SettingsDivider()
                    TextArrow(DesignR.string.external_controller, configuration.externalController, DesignR.string.dont_modify, DesignR.string.default_, onEdit = {
                        textEdit = TextEditRequest(context.getString(DesignR.string.external_controller), configuration.externalController, null, true) {
                            configuration.externalController = it; refresh()
                        }
                    })
                    SettingsDivider()
                    TextArrow(DesignR.string.external_controller_tls, configuration.externalControllerTLS, DesignR.string.dont_modify, DesignR.string.default_, onEdit = {
                        textEdit = TextEditRequest(context.getString(DesignR.string.external_controller_tls), configuration.externalControllerTLS, null, true) {
                            configuration.externalControllerTLS = it; refresh()
                        }
                    })
                    SettingsDivider()
                    ListArrow(DesignR.string.allow_origins, configuration.externalControllerCors.allowOrigins, onEdit = {
                        listEdit = ListEditRequest(context.getString(DesignR.string.allow_origins), configuration.externalControllerCors.allowOrigins) {
                            configuration.externalControllerCors.allowOrigins = it; refresh()
                        }
                    })
                    SettingsDivider()
                    TriStateDropdown(DesignR.string.allow_private_network, configuration.externalControllerCors.allowPrivateNetwork, { configuration.externalControllerCors.allowPrivateNetwork = it; refresh() })
                    SettingsDivider()
                    TextArrow(DesignR.string.secret, configuration.secret, DesignR.string.dont_modify, DesignR.string.default_, onEdit = {
                        textEdit = TextEditRequest(context.getString(DesignR.string.secret), configuration.secret, null, true) {
                            configuration.secret = it; refresh()
                        }
                    })
                    SettingsDivider()
                    SettingsDropdown(
                        title = context.getString(DesignR.string.mode),
                        items = listOf(
                            context.getString(DesignR.string.dont_modify),
                            context.getString(DesignR.string.direct_mode),
                            context.getString(DesignR.string.global_mode),
                            context.getString(DesignR.string.rule_mode),
                        ),
                        selectedIndex = when (configuration.mode) {
                            null -> 0; TunnelState.Mode.Direct -> 1; TunnelState.Mode.Global -> 2; TunnelState.Mode.Rule -> 3; else -> 0
                        },
                        onSelectedIndexChange = {
                            configuration.mode = listOf(null, TunnelState.Mode.Direct, TunnelState.Mode.Global, TunnelState.Mode.Rule)[it]
                            refresh()
                        },
                    )
                    SettingsDivider()
                    SettingsDropdown(
                        title = context.getString(DesignR.string.log_level),
                        items = listOf(
                            context.getString(DesignR.string.dont_modify),
                            context.getString(DesignR.string.info),
                            context.getString(DesignR.string.warning),
                            context.getString(DesignR.string.error),
                            context.getString(DesignR.string.debug),
                            context.getString(DesignR.string.silent),
                        ),
                        selectedIndex = when (configuration.logLevel) {
                            null -> 0; LogMessage.Level.Info -> 1; LogMessage.Level.Warning -> 2; LogMessage.Level.Error -> 3; LogMessage.Level.Debug -> 4; LogMessage.Level.Silent -> 5; else -> 0
                        },
                        onSelectedIndexChange = {
                            configuration.logLevel = listOf(null, LogMessage.Level.Info, LogMessage.Level.Warning, LogMessage.Level.Error, LogMessage.Level.Debug, LogMessage.Level.Silent)[it]
                            refresh()
                        },
                    )
                    SettingsDivider()
                    MapArrow(DesignR.string.hosts, configuration.hosts, onEdit = {
                        mapEdit = MapEditRequest(context.getString(DesignR.string.hosts), configuration.hosts) {
                            configuration.hosts = it; refresh()
                        }
                    })
                }
            }
            item {
                val dnsEnabled = configuration.dns.enable != false
                SettingsGroup(title = context.getString(DesignR.string.dns)) {
                    SettingsDropdown(
                        title = context.getString(DesignR.string.strategy),
                        items = listOf(
                            context.getString(DesignR.string.dont_modify),
                            context.getString(DesignR.string.force_enable),
                            context.getString(DesignR.string.use_built_in),
                        ),
                        selectedIndex = when (configuration.dns.enable) { null -> 0; true -> 1; false -> 2 },
                        onSelectedIndexChange = {
                            configuration.dns.enable = listOf(null, true, false)[it]; refresh()
                        },
                    )
                    SettingsDivider()
                    TriStateDropdown(DesignR.string.prefer_h3, configuration.dns.preferH3, { configuration.dns.preferH3 = it; refresh() }, dnsEnabled)
                    SettingsDivider()
                    TextArrow(DesignR.string.listen, configuration.dns.listen, DesignR.string.dont_modify, DesignR.string.disabled, dnsEnabled, onEdit = {
                        textEdit = TextEditRequest(context.getString(DesignR.string.listen), configuration.dns.listen, null, true) {
                            configuration.dns.listen = it; refresh()
                        }
                    })
                    SettingsDivider()
                    TriStateDropdown(DesignR.string.append_system_dns, configuration.app.appendSystemDns, { configuration.app.appendSystemDns = it; refresh() }, dnsEnabled)
                    SettingsDivider()
                    TriStateDropdown(DesignR.string.ipv6, configuration.dns.ipv6, { configuration.dns.ipv6 = it; refresh() }, dnsEnabled)
                    SettingsDivider()
                    TriStateDropdown(DesignR.string.use_hosts, configuration.dns.useHosts, { configuration.dns.useHosts = it; refresh() }, dnsEnabled)
                    SettingsDivider()
                    SettingsDropdown(
                        title = context.getString(DesignR.string.enhanced_mode),
                        items = listOf(
                            context.getString(DesignR.string.dont_modify),
                            context.getString(DesignR.string.disabled),
                            context.getString(DesignR.string.fakeip),
                            context.getString(DesignR.string.mapping),
                        ),
                        selectedIndex = when (configuration.dns.enhancedMode) {
                            null -> 0; ConfigurationOverride.DnsEnhancedMode.None -> 1; ConfigurationOverride.DnsEnhancedMode.FakeIp -> 2; ConfigurationOverride.DnsEnhancedMode.Mapping -> 3
                        },
                        enabled = dnsEnabled,
                        onSelectedIndexChange = {
                            configuration.dns.enhancedMode = listOf(null, ConfigurationOverride.DnsEnhancedMode.None, ConfigurationOverride.DnsEnhancedMode.FakeIp, ConfigurationOverride.DnsEnhancedMode.Mapping)[it]
                            refresh()
                        },
                    )
                    SettingsDivider()
                    ListArrow(DesignR.string.name_server, configuration.dns.nameServer, dnsEnabled, onEdit = {
                        listEdit = ListEditRequest(context.getString(DesignR.string.name_server), configuration.dns.nameServer) {
                            configuration.dns.nameServer = it; refresh()
                        }
                    })
                    SettingsDivider()
                    ListArrow(DesignR.string.fallback, configuration.dns.fallback, dnsEnabled, onEdit = {
                        listEdit = ListEditRequest(context.getString(DesignR.string.fallback), configuration.dns.fallback) {
                            configuration.dns.fallback = it; refresh()
                        }
                    })
                    SettingsDivider()
                    ListArrow(DesignR.string.default_name_server, configuration.dns.defaultServer, dnsEnabled, onEdit = {
                        listEdit = ListEditRequest(context.getString(DesignR.string.default_name_server), configuration.dns.defaultServer) {
                            configuration.dns.defaultServer = it; refresh()
                        }
                    })
                    SettingsDivider()
                    ListArrow(DesignR.string.fakeip_filter, configuration.dns.fakeIpFilter, dnsEnabled, onEdit = {
                        listEdit = ListEditRequest(context.getString(DesignR.string.fakeip_filter), configuration.dns.fakeIpFilter) {
                            configuration.dns.fakeIpFilter = it; refresh()
                        }
                    })
                    SettingsDivider()
                    SettingsDropdown(
                        title = context.getString(DesignR.string.fakeip_filter_mode),
                        items = listOf(
                            context.getString(DesignR.string.dont_modify),
                            context.getString(DesignR.string.blacklist),
                            context.getString(DesignR.string.whitelist),
                            context.getString(DesignR.string.rule),
                        ),
                        selectedIndex = when (configuration.dns.fakeIPFilterMode) {
                            null -> 0; ConfigurationOverride.FilterMode.BlackList -> 1; ConfigurationOverride.FilterMode.WhiteList -> 2; ConfigurationOverride.FilterMode.Rule -> 3
                        },
                        enabled = dnsEnabled,
                        onSelectedIndexChange = {
                            configuration.dns.fakeIPFilterMode = listOf(null, ConfigurationOverride.FilterMode.BlackList, ConfigurationOverride.FilterMode.WhiteList, ConfigurationOverride.FilterMode.Rule)[it]
                            refresh()
                        },
                    )
                    SettingsDivider()
                    TriStateDropdown(DesignR.string.geoip_fallback, configuration.dns.fallbackFilter.geoIp, { configuration.dns.fallbackFilter.geoIp = it; refresh() }, dnsEnabled)
                    SettingsDivider()
                    TextArrow(DesignR.string.geoip_fallback_code, configuration.dns.fallbackFilter.geoIpCode, DesignR.string.dont_modify, DesignR.string.raw_cn, dnsEnabled, onEdit = {
                        textEdit = TextEditRequest(context.getString(DesignR.string.geoip_fallback_code), configuration.dns.fallbackFilter.geoIpCode, null, true) {
                            configuration.dns.fallbackFilter.geoIpCode = it; refresh()
                        }
                    })
                    SettingsDivider()
                    ListArrow(DesignR.string.domain_fallback, configuration.dns.fallbackFilter.domain, dnsEnabled, onEdit = {
                        listEdit = ListEditRequest(context.getString(DesignR.string.domain_fallback), configuration.dns.fallbackFilter.domain) {
                            configuration.dns.fallbackFilter.domain = it; refresh()
                        }
                    })
                    SettingsDivider()
                    ListArrow(DesignR.string.ipcidr_fallback, configuration.dns.fallbackFilter.ipcidr, dnsEnabled, onEdit = {
                        listEdit = ListEditRequest(context.getString(DesignR.string.ipcidr_fallback), configuration.dns.fallbackFilter.ipcidr) {
                            configuration.dns.fallbackFilter.ipcidr = it; refresh()
                        }
                    })
                    SettingsDivider()
                    MapArrow(DesignR.string.name_server_policy, configuration.dns.nameserverPolicy, dnsEnabled, onEdit = {
                        mapEdit = MapEditRequest(context.getString(DesignR.string.name_server_policy), configuration.dns.nameserverPolicy) {
                            configuration.dns.nameserverPolicy = it; refresh()
                        }
                    })
                }
            }
        }
        SettingsDialogs(
            textEdit = textEdit,
            onDismissTextEdit = { textEdit = null },
            listEdit = listEdit,
            onDismissListEdit = { listEdit = null },
            mapEdit = mapEdit,
            onDismissMapEdit = { mapEdit = null },
            confirm = pendingConfirm,
            onDismissConfirm = { pendingConfirm = null },
        )
        if (resetConfirm) {
            ConfirmDialog(
                ConfirmRequest(
                    context.getString(DesignR.string.reset_override_settings),
                    context.getString(DesignR.string.reset_override_settings_message),
                ) { onResetConfirm(it) },
            ) { onResetConfirm(false) }
        }
    }
}
