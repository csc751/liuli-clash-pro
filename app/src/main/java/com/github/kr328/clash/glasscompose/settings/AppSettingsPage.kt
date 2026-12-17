package com.github.kr328.clash.glasscompose.settings

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.github.kr328.clash.design.model.DarkMode
import com.github.kr328.clash.design.store.UiStore
import com.github.kr328.clash.service.store.ServiceStore
import top.yukonga.miuix.kmp.preference.OverlayDropdownPreference

@Composable
fun AppSettingsPage(
    uiStore: UiStore,
    serviceStore: ServiceStore,
    running: Boolean,
    getAutoRestart: () -> Boolean,
    setAutoRestart: (Boolean) -> Unit,
    onHideIconChange: (Boolean) -> Unit,
    onRecreateAll: () -> Unit,
    onBack: (() -> Unit)? = null,
) {
    val colors = stringResource(DesignR.string.app)
    val darkModes = remember { DarkMode.values() }
    var modeIndex by remember { mutableIntStateOf(uiStore.darkMode.ordinal.coerceAtLeast(0)) }
    var autoRestart by remember { mutableStateOf(getAutoRestart()) }
    var hideAppIcon by remember { mutableStateOf(uiStore.hideAppIcon) }
    var hideFromRecents by remember { mutableStateOf(uiStore.hideFromRecents) }
    var dynamicNotification by remember { mutableStateOf(serviceStore.dynamicNotification) }

    SettingsScaffold(title = colors, onBack = onBack) { innerPadding ->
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
                SettingsGroup(title = stringResource(DesignR.string.behavior)) {
                    SettingsSwitch(
                        title = stringResource(DesignR.string.auto_restart),
                        summary = stringResource(DesignR.string.allow_clash_auto_restart),
                        checked = autoRestart,
                        onCheckedChange = {
                            autoRestart = it
                            setAutoRestart(it)
                        },
                    )
                }
            }
            item {
                SettingsGroup(title = stringResource(DesignR.string.interface_)) {
                    SettingsDropdown(
                        title = stringResource(DesignR.string.dark_mode),
                        items = listOf(
                            stringResource(DesignR.string.follow_system_android_10),
                            stringResource(DesignR.string.always_light),
                            stringResource(DesignR.string.always_dark),
                        ),
                        selectedIndex = modeIndex,
                        onSelectedIndexChange = {
                            modeIndex = it
                            uiStore.darkMode = darkModes[it]
                            onRecreateAll()
                        },
                    )
                    SettingsDivider()
                    SettingsSwitch(
                        title = stringResource(DesignR.string.hide_app_icon_title),
                        summary = stringResource(DesignR.string.hide_app_icon_desc),
                        checked = hideAppIcon,
                        onCheckedChange = {
                            hideAppIcon = it
                            uiStore.hideAppIcon = it
                            onHideIconChange(it)
                        },
                    )
                    SettingsDivider()
                    SettingsSwitch(
                        title = stringResource(DesignR.string.hide_from_recents_title),
                        summary = stringResource(DesignR.string.hide_from_recents_desc),
                        checked = hideFromRecents,
                        onCheckedChange = {
                            hideFromRecents = it
                            uiStore.hideFromRecents = it
                            onRecreateAll()
                        },
                    )
                }
            }
            item {
                SettingsGroup(title = stringResource(DesignR.string.service)) {
                    SettingsSwitch(
                        title = stringResource(DesignR.string.show_traffic),
                        summary = stringResource(DesignR.string.show_traffic_summary),
                        checked = dynamicNotification,
                        enabled = !running,
                        onCheckedChange = {
                            dynamicNotification = it
                            serviceStore.dynamicNotification = it
                        },
                    )
                }
            }
        }
    }
}
