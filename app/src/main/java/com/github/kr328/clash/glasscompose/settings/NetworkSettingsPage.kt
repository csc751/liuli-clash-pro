package com.github.kr328.clash.glasscompose.settings

import android.os.Build
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.design.R as DesignR
import com.github.kr328.clash.design.store.UiStore
import com.github.kr328.clash.service.model.AccessControlMode
import com.github.kr328.clash.service.store.ServiceStore

@Composable
fun NetworkSettingsPage(
    uiStore: UiStore,
    serviceStore: ServiceStore,
    running: Boolean,
    onOpenAccessControl: () -> Unit,
    onBack: (() -> Unit)? = null,
) {
    val vpnEnabled = remember { mutableStateOf(uiStore.enableVpn) }
    val bypassPrivate = remember { mutableStateOf(serviceStore.bypassPrivateNetwork) }
    val dnsHijacking = remember { mutableStateOf(serviceStore.dnsHijacking) }
    val allowBypass = remember { mutableStateOf(serviceStore.allowBypass) }
    val allowIpv6 = remember { mutableStateOf(serviceStore.allowIpv6) }
    val systemProxy = remember { mutableStateOf(serviceStore.systemProxy) }
    val tunStacks = remember { listOf("system", "gvisor", "mixed", "mips") }
    var tunIndex by remember { mutableIntStateOf(tunStacks.indexOf(serviceStore.tunStackMode).coerceAtLeast(0)) }
    val modes = remember { AccessControlMode.values() }
    var modeIndex by remember { mutableIntStateOf(serviceStore.accessControlMode.ordinal) }
    val optionsEnabled = !running && vpnEnabled.value

    SettingsScaffold(title = stringResource(DesignR.string.network), onBack = onBack) { innerPadding ->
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
                SettingsGroup {
                    SettingsSwitch(
                        title = stringResource(DesignR.string.route_system_traffic),
                        summary = stringResource(DesignR.string.routing_via_vpn_service),
                        checked = vpnEnabled.value,
                        enabled = !running,
                        onCheckedChange = {
                            vpnEnabled.value = it
                            uiStore.enableVpn = it
                        },
                    )
                }
            }
            item {
                SettingsGroup(title = stringResource(DesignR.string.vpn_service_options)) {
                    SettingsSwitch(
                        title = stringResource(DesignR.string.bypass_private_network),
                        summary = stringResource(DesignR.string.bypass_private_network_summary),
                        checked = bypassPrivate.value,
                        enabled = optionsEnabled,
                        onCheckedChange = {
                            bypassPrivate.value = it
                            serviceStore.bypassPrivateNetwork = it
                        },
                    )
                    SettingsDivider()
                    SettingsSwitch(
                        title = stringResource(DesignR.string.dns_hijacking),
                        summary = stringResource(DesignR.string.dns_hijacking_summary),
                        checked = dnsHijacking.value,
                        enabled = optionsEnabled,
                        onCheckedChange = {
                            dnsHijacking.value = it
                            serviceStore.dnsHijacking = it
                        },
                    )
                    SettingsDivider()
                    SettingsSwitch(
                        title = stringResource(DesignR.string.allow_bypass),
                        summary = stringResource(DesignR.string.allow_bypass_summary),
                        checked = allowBypass.value,
                        enabled = optionsEnabled,
                        onCheckedChange = {
                            allowBypass.value = it
                            serviceStore.allowBypass = it
                        },
                    )
                    SettingsDivider()
                    SettingsSwitch(
                        title = stringResource(DesignR.string.allow_ipv6),
                        summary = stringResource(DesignR.string.allow_ipv6_summary),
                        checked = allowIpv6.value,
                        enabled = optionsEnabled,
                        onCheckedChange = {
                            allowIpv6.value = it
                            serviceStore.allowIpv6 = it
                        },
                    )
                    if (Build.VERSION.SDK_INT >= 29) {
                        SettingsDivider()
                        SettingsSwitch(
                            title = stringResource(DesignR.string.system_proxy),
                            summary = stringResource(DesignR.string.system_proxy_summary),
                            checked = systemProxy.value,
                            enabled = optionsEnabled,
                            onCheckedChange = {
                                systemProxy.value = it
                                serviceStore.systemProxy = it
                            },
                        )
                    }
                    SettingsDivider()
                    SettingsDropdown(
                        title = stringResource(DesignR.string.tun_stack_mode),
                        items = listOf(
                            stringResource(DesignR.string.tun_stack_system),
                            stringResource(DesignR.string.tun_stack_gvisor),
                            stringResource(DesignR.string.tun_stack_mixed),
                            stringResource(DesignR.string.tun_stack_mips),
                        ),
                        selectedIndex = tunIndex,
                        enabled = optionsEnabled,
                        onSelectedIndexChange = {
                            tunIndex = it
                            serviceStore.tunStackMode = tunStacks[it]
                        },
                    )
                    SettingsDivider()
                    SettingsDropdown(
                        title = stringResource(DesignR.string.access_control_mode),
                        items = listOf(
                            stringResource(DesignR.string.allow_all_apps),
                            stringResource(DesignR.string.allow_selected_apps),
                            stringResource(DesignR.string.deny_selected_apps),
                        ),
                        selectedIndex = modeIndex,
                        enabled = optionsEnabled,
                        onSelectedIndexChange = {
                            modeIndex = it
                            serviceStore.accessControlMode = modes[it]
                        },
                    )
                    SettingsDivider()
                    SettingsArrow(
                        title = stringResource(DesignR.string.access_control_packages),
                        summary = stringResource(DesignR.string.access_control_packages_summary),
                        enabled = optionsEnabled,
                        onClick = onOpenAccessControl,
                    )
                }
            }
        }
    }
}
