package com.github.kr328.clash.glasscompose.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.design.R as DesignR
import top.yukonga.miuix.kmp.preference.ArrowPreference

@Composable
fun SettingsScreen(
    title: String,
    embedded: Boolean,
    onStartApp: () -> Unit,
    onStartNetwork: () -> Unit,
    onStartOverride: () -> Unit,
    onStartMetaFeature: () -> Unit,
    onBack: (() -> Unit)? = null,
) {
    SettingsScaffold(
        title = title,
        onBack = onBack,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = SettingsPageHorizontalPadding,
                end = SettingsPageHorizontalPadding,
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding() + if (embedded) 132.dp else 24.dp,
            ),
        ) {
            item {
                SettingsGroup {
                    SettingsEntry(
                        title = stringResource(DesignR.string.app),
                        summary = stringResource(DesignR.string.settings_app_summary),
                        icon = DesignR.drawable.ic_baseline_extension,
                        onClick = onStartApp,
                        iconSize = 22.dp,
                    )
                    SettingsDivider()
                    SettingsEntry(
                        title = stringResource(DesignR.string.network),
                        summary = stringResource(DesignR.string.settings_network_summary),
                        icon = DesignR.drawable.ic_baseline_dns,
                        onClick = onStartNetwork,
                        iconSize = 20.dp,
                    )
                    SettingsDivider()
                    SettingsEntry(
                        title = stringResource(DesignR.string.override),
                        summary = stringResource(DesignR.string.settings_override_summary),
                        icon = DesignR.drawable.ic_baseline_settings,
                        onClick = onStartOverride,
                        iconSize = 22.dp,
                    )
                    SettingsDivider()
                    SettingsEntry(
                        title = stringResource(DesignR.string.meta_features),
                        summary = stringResource(DesignR.string.settings_meta_feature_summary),
                        icon = DesignR.drawable.ic_baseline_meta,
                        onClick = onStartMetaFeature,
                        iconSize = 22.dp,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsEntry(
    title: String,
    summary: String,
    icon: Int,
    onClick: () -> Unit,
    iconSize: androidx.compose.ui.unit.Dp,
) {
    val tint = top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.onSurface
    ArrowPreference(
        title = title,
        summary = summary,
        onClick = onClick,
        startAction = {
            Box(modifier = Modifier.size(32.dp), contentAlignment = Alignment.Center) {
                top.yukonga.miuix.kmp.basic.Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(iconSize),
                )
            }
        },
    )
}
