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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.core.model.ConfigurationOverride
import com.github.kr328.clash.design.R as DesignR

private fun triTitle(res: Int) = res

@Composable
private fun MetaTri(
    titleRes: Int,
    value: Boolean?,
    enabled: Boolean = true,
    onChange: (Boolean?) -> Unit,
) {
    SettingsDropdown(
        title = stringResource(titleRes),
        summary = stringResource(
            when (value) {
                null -> DesignR.string.dont_modify
                true -> DesignR.string.enabled
                false -> DesignR.string.disabled
            }
        ),
        items = listOf(
            stringResource(DesignR.string.dont_modify),
            stringResource(DesignR.string.enabled),
            stringResource(DesignR.string.disabled),
        ),
        selectedIndex = when (value) {
            null -> 0
            true -> 1
            false -> 2
        },
        enabled = enabled,
        onSelectedIndexChange = { onChange(listOf(null, true, false)[it]) },
    )
}

@Composable
private fun MetaList(
    titleRes: Int,
    value: List<String>?,
    enabled: Boolean = true,
    onEdit: () -> Unit,
) {
    val summary = when {
        value == null -> stringResource(DesignR.string.dont_modify)
        value.isEmpty() -> stringResource(DesignR.string.empty)
        else -> stringResource(DesignR.string.format_elements, value.size)
    }
    SettingsArrow(
        title = stringResource(titleRes),
        summary = summary,
        enabled = enabled,
        onClick = onEdit,
    )
}

@Composable
fun MetaFeatureSettingsPage(
    configuration: ConfigurationOverride,
    onBack: (() -> Unit)? = null,
    onReset: () -> Unit,
    onImportGeoIp: () -> Unit,
    onImportGeoSite: () -> Unit,
    onImportCountry: () -> Unit,
    onImportAsn: () -> Unit,
    onAgeKey: (Boolean) -> Unit,
    ageKeyHybrid: Boolean? = null,
    onAgeKeyDismiss: () -> Unit = {},
    resetConfirm: Boolean = false,
    onResetConfirm: (Boolean) -> Unit = {},
) {
    val context = LocalContext.current
    var update by remember { mutableStateOf(0) }
    var listEdit by remember { mutableStateOf<ListEditRequest?>(null) }
    var confirm by remember { mutableStateOf<ConfirmRequest?>(null) }
    fun refresh() = update++

    SettingsScaffold(
        title = stringResource(DesignR.string.meta_features),
        onBack = onBack,
        onReset = { onReset() },
    ) { innerPadding ->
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
                SettingsGroup(title = stringResource(DesignR.string.age_key_category)) {
                    SettingsArrow(
                        title = stringResource(DesignR.string.age_key_type_x25519),
                        summary = stringResource(DesignR.string.age_key_generate_summary),
                        onClick = { onAgeKey(false) },
                    )
                    SettingsDivider()
                    SettingsArrow(
                        title = stringResource(DesignR.string.age_key_type_hybrid),
                        summary = stringResource(DesignR.string.age_key_generate_summary),
                        onClick = { onAgeKey(true) },
                    )
                }
            }
            item {
                SettingsGroup(title = stringResource(DesignR.string.settings)) {
                    MetaTri(DesignR.string.unified_delay, configuration.unifiedDelay) { configuration.unifiedDelay = it; refresh() }
                    SettingsDivider()
                    MetaTri(DesignR.string.geodata_mode, configuration.geodataMode) { configuration.geodataMode = it; refresh() }
                    SettingsDivider()
                    MetaTri(DesignR.string.tcp_concurrent, configuration.tcpConcurrent) { configuration.tcpConcurrent = it; refresh() }
                    SettingsDivider()
                    SettingsDropdown(
                        title = stringResource(DesignR.string.find_process_mode),
                        items = listOf(
                            stringResource(DesignR.string.dont_modify),
                            stringResource(DesignR.string.off),
                            stringResource(DesignR.string.strict),
                            stringResource(DesignR.string.always),
                        ),
                        selectedIndex = when (configuration.findProcessMode) {
                            null -> 0
                            ConfigurationOverride.FindProcessMode.Off -> 1
                            ConfigurationOverride.FindProcessMode.Strict -> 2
                            ConfigurationOverride.FindProcessMode.Always -> 3
                        },
                        onSelectedIndexChange = {
                            configuration.findProcessMode = listOf(
                                null,
                                ConfigurationOverride.FindProcessMode.Off,
                                ConfigurationOverride.FindProcessMode.Strict,
                                ConfigurationOverride.FindProcessMode.Always,
                            )[it]
                            refresh()
                        },
                    )
                }
            }
            item {
                val snifferEnabled = configuration.sniffer.enable != false
                SettingsGroup(title = stringResource(DesignR.string.sniffer_setting)) {
                    SettingsDropdown(
                        title = stringResource(DesignR.string.strategy),
                        items = listOf(
                            stringResource(DesignR.string.dont_modify),
                            stringResource(DesignR.string.enabled),
                            stringResource(DesignR.string.disabled),
                        ),
                        selectedIndex = when (configuration.sniffer.enable) {
                            null -> 0
                            true -> 1
                            false -> 2
                        },
                        onSelectedIndexChange = {
                            configuration.sniffer.enable = listOf(null, true, false)[it]
                            refresh()
                        },
                    )
                    SettingsDivider()
                    MetaList(DesignR.string.sniff_http_ports, configuration.sniffer.sniff.http.ports, snifferEnabled) {
                        listEdit = ListEditRequest(context.getString(DesignR.string.sniff_http_ports), configuration.sniffer.sniff.http.ports) {
                            configuration.sniffer.sniff.http.ports = it; refresh()
                        }
                    }
                    SettingsDivider()
                    MetaTri(DesignR.string.sniff_http_override_destination, configuration.sniffer.sniff.http.overrideDestination, snifferEnabled) {
                        configuration.sniffer.sniff.http.overrideDestination = it; refresh()
                    }
                    SettingsDivider()
                    MetaList(DesignR.string.sniff_tls_ports, configuration.sniffer.sniff.tls.ports, snifferEnabled) {
                        listEdit = ListEditRequest(context.getString(DesignR.string.sniff_tls_ports), configuration.sniffer.sniff.tls.ports) {
                            configuration.sniffer.sniff.tls.ports = it; refresh()
                        }
                    }
                    SettingsDivider()
                    MetaTri(DesignR.string.sniff_tls_override_destination, configuration.sniffer.sniff.tls.overrideDestination, snifferEnabled) {
                        configuration.sniffer.sniff.tls.overrideDestination = it; refresh()
                    }
                    SettingsDivider()
                    MetaList(DesignR.string.sniff_quic_ports, configuration.sniffer.sniff.quic.ports, snifferEnabled) {
                        listEdit = ListEditRequest(context.getString(DesignR.string.sniff_quic_ports), configuration.sniffer.sniff.quic.ports) {
                            configuration.sniffer.sniff.quic.ports = it; refresh()
                        }
                    }
                    SettingsDivider()
                    MetaTri(DesignR.string.sniff_quic_override_destination, configuration.sniffer.sniff.quic.overrideDestination, snifferEnabled) {
                        configuration.sniffer.sniff.quic.overrideDestination = it; refresh()
                    }
                    SettingsDivider()
                    MetaTri(DesignR.string.force_dns_mapping, configuration.sniffer.forceDnsMapping, snifferEnabled) {
                        configuration.sniffer.forceDnsMapping = it; refresh()
                    }
                    SettingsDivider()
                    MetaTri(DesignR.string.parse_pure_ip, configuration.sniffer.parsePureIp, snifferEnabled) {
                        configuration.sniffer.parsePureIp = it; refresh()
                    }
                    SettingsDivider()
                    MetaTri(DesignR.string.override_destination, configuration.sniffer.overrideDestination, snifferEnabled) {
                        configuration.sniffer.overrideDestination = it; refresh()
                    }
                    SettingsDivider()
                    MetaList(DesignR.string.force_domain, configuration.sniffer.forceDomain, snifferEnabled) {
                        listEdit = ListEditRequest(context.getString(DesignR.string.force_domain), configuration.sniffer.forceDomain) {
                            configuration.sniffer.forceDomain = it; refresh()
                        }
                    }
                    SettingsDivider()
                    MetaList(DesignR.string.skip_domain, configuration.sniffer.skipDomain, snifferEnabled) {
                        listEdit = ListEditRequest(context.getString(DesignR.string.skip_domain), configuration.sniffer.skipDomain) {
                            configuration.sniffer.skipDomain = it; refresh()
                        }
                    }
                    SettingsDivider()
                    MetaList(DesignR.string.skip_src_address, configuration.sniffer.skipSrcAddress, snifferEnabled) {
                        listEdit = ListEditRequest(context.getString(DesignR.string.skip_src_address), configuration.sniffer.skipSrcAddress) {
                            configuration.sniffer.skipSrcAddress = it; refresh()
                        }
                    }
                    SettingsDivider()
                    MetaList(DesignR.string.skip_dst_address, configuration.sniffer.skipDstAddress, snifferEnabled) {
                        listEdit = ListEditRequest(context.getString(DesignR.string.skip_dst_address), configuration.sniffer.skipDstAddress) {
                            configuration.sniffer.skipDstAddress = it; refresh()
                        }
                    }
                }
            }
            item {
                SettingsGroup(title = stringResource(DesignR.string.geox_files)) {
                    SettingsArrow(
                        title = stringResource(DesignR.string.import_geoip_file),
                        summary = stringResource(DesignR.string.press_to_import),
                        onClick = onImportGeoIp,
                    )
                    SettingsDivider()
                    SettingsArrow(
                        title = stringResource(DesignR.string.import_geosite_file),
                        summary = stringResource(DesignR.string.press_to_import),
                        onClick = onImportGeoSite,
                    )
                    SettingsDivider()
                    SettingsArrow(
                        title = stringResource(DesignR.string.import_country_file),
                        summary = stringResource(DesignR.string.press_to_import),
                        onClick = onImportCountry,
                    )
                    SettingsDivider()
                    SettingsArrow(
                        title = stringResource(DesignR.string.import_asn_file),
                        summary = stringResource(DesignR.string.press_to_import),
                        onClick = onImportAsn,
                    )
                }
            }
        }
        listEdit?.let { request ->
            ListInputDialog(request) { listEdit = null }
        }
        confirm?.let { request ->
            ConfirmDialog(request) { confirm = null }
        }
        ageKeyHybrid?.let { hybrid ->
            AgeKeyDialog(hybrid = hybrid, onDismiss = onAgeKeyDismiss)
        }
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
