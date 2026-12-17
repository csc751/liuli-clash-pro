package com.github.kr328.clash.glasscompose.settings

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.design.AccessControlDesign
import com.github.kr328.clash.design.Design
import com.github.kr328.clash.design.R as DesignR
import com.github.kr328.clash.design.model.AppInfo
import com.github.kr328.clash.design.model.AppInfoSort
import com.github.kr328.clash.design.store.UiStore
import androidx.compose.ui.state.ToggleableState
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Checkbox
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.overlay.OverlayBottomSheet
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.preference.CheckboxPreference
import top.yukonga.miuix.kmp.preference.RadioButtonPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

private fun Drawable.toImageBitmap(): androidx.compose.ui.graphics.ImageBitmap {
    if (this is BitmapDrawable && bitmap != null) return bitmap.asImageBitmap()
    val width = intrinsicWidth.coerceAtLeast(1)
    val height = intrinsicHeight.coerceAtLeast(1)
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    setBounds(0, 0, width, height)
    draw(canvas)
    return bmp.asImageBitmap()
}

class AccessControlMiuixDesign(
    context: Context,
    private val uiStore: UiStore,
    private val selected: MutableSet<String>,
    darkMode: com.github.kr328.clash.design.model.DarkMode,
    onBack: (() -> Unit)? = null,
) : Design<AccessControlDesign.Request>(context) {
    private var appsState by mutableStateOf<List<AppInfo>>(emptyList())
    private var selectionVersion by mutableIntStateOf(0)

    val apps: List<AppInfo>
        get() = appsState

    fun patchApps(apps: List<AppInfo>) {
        appsState = apps
        selectionVersion++
    }

    fun rebindAll() {
        selectionVersion++
    }

    val view = settingsComposeView(context, darkMode) {
        AccessControlScreen(
            design = this,
            uiStore = uiStore,
            onBack = onBack,
            appsState = appsState,
            selectionVersion = selectionVersion,
            isSelected = { selected.contains(it) },
            toggleSelected = { pkg ->
                if (selected.contains(pkg)) selected.remove(pkg) else selected.add(pkg)
                selectionVersion++
            },
            sendRequest = { requests.trySend(it) },
        )
    }

    override val root: android.view.View
        get() = view
}

@Composable
private fun AccessControlScreen(
    design: AccessControlMiuixDesign,
    uiStore: UiStore,
    onBack: (() -> Unit)?,
    appsState: List<AppInfo>,
    selectionVersion: Int,
    isSelected: (String) -> Boolean,
    toggleSelected: (String) -> Unit,
    sendRequest: (AccessControlDesign.Request) -> Unit,
) {
    val colors = MiuixTheme.colorScheme
    var showSearch by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var showMenu by remember { mutableStateOf(false) }
    var systemApps by remember { mutableStateOf(uiStore.accessControlSystemApp) }
    var reverse by remember { mutableStateOf(uiStore.accessControlReverse) }
    var sort by remember { mutableStateOf(uiStore.accessControlSort) }
    val filtered = if (query.isBlank()) appsState else appsState.filter {
        it.label.contains(query, ignoreCase = true) || it.packageName.contains(query, ignoreCase = true)
    }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            TopAppBar(
                title = stringResource(DesignR.string.access_control_packages),
                color = androidx.compose.ui.graphics.Color.Transparent,
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(
                                painter = painterResource(DesignR.drawable.ic_baseline_arrow_back),
                                contentDescription = stringResource(DesignR.string.close),
                                tint = colors.onSurface,
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { showSearch = true }) {
                        Icon(
                            painter = painterResource(DesignR.drawable.ic_baseline_search),
                            contentDescription = stringResource(DesignR.string.search),
                            tint = colors.onSurface,
                        )
                    }
                    IconButton(onClick = { showMenu = true }) {
                        Icon(
                            painter = painterResource(DesignR.drawable.ic_baseline_more_vert),
                            contentDescription = stringResource(DesignR.string.more),
                            tint = colors.onSurface,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = SettingsPageHorizontalPadding,
                end = SettingsPageHorizontalPadding,
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 24.dp,
            ),
        ) {
            items(filtered, key = { it.packageName }) { app ->
                // selectionVersion read through isSelected ensures recomposition after set changes.
                @Suppress("UNUSED_VARIABLE") val v = selectionVersion
                val checked = isSelected(app.packageName)
                val bitmap = remember(app.icon) { app.icon.toImageBitmap() }
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    cornerRadius = 14.dp,
                    insideMargin = PaddingValues(0.dp),
                    colors = CardDefaults.defaultColors(
                        color = if (checked) colors.primaryContainer else colors.surfaceContainer,
                        contentColor = colors.onSurface,
                    ),
                ) {
                    BasicComponent(
                        title = app.label,
                        summary = app.packageName,
                        onClick = { toggleSelected(app.packageName) },
                        startAction = {
                            Image(
                                bitmap = bitmap,
                                contentDescription = app.label,
                                modifier = Modifier.size(36.dp),
                            )
                        },
                        endActions = {
                            Checkbox(
                                state = if (checked) ToggleableState.On else ToggleableState.Off,
                                onClick = { toggleSelected(app.packageName) },
                            )
                        },
                    )
                }
            }
        }

        if (showSearch) {
            KeyboardAwareDialog(
                title = stringResource(DesignR.string.search),
                onDismissRequest = { showSearch = false },
                content = {
                    Column(Modifier.fillMaxWidth()) {
                        TextField(
                            value = query,
                            onValueChange = { query = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = stringResource(DesignR.string.search),
                            useLabelAsPlaceholder = true,
                            singleLine = true,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End,
                        ) {
                            TextButton(
                                text = stringResource(DesignR.string.reset),
                                onClick = { query = "" },
                            )
                            TextButton(
                                text = stringResource(DesignR.string.ok),
                                onClick = { showSearch = false },
                            )
                        }
                    }
                },
            )
        }

        if (showMenu) {
            OverlayBottomSheet(
                show = true,
                title = stringResource(DesignR.string.more),
                onDismissRequest = { showMenu = false },
                content = {
                    Column(Modifier.fillMaxWidth()) {
                        SmallTitle(text = stringResource(DesignR.string.external))
                        SettingsGroup {
                            SettingsArrow(
                                title = stringResource(DesignR.string.select_all),
                                onClick = {
                                    sendRequest(AccessControlDesign.Request.SelectAll)
                                    showMenu = false
                                },
                            )
                            SettingsDivider()
                            SettingsArrow(
                                title = stringResource(DesignR.string.select_none),
                                onClick = {
                                    sendRequest(AccessControlDesign.Request.SelectNone)
                                    showMenu = false
                                },
                            )
                            SettingsDivider()
                            SettingsArrow(
                                title = stringResource(DesignR.string.select_invert),
                                onClick = {
                                    sendRequest(AccessControlDesign.Request.SelectInvert)
                                    showMenu = false
                                },
                            )
                        }
                        SettingsGroup {
                            SettingsArrow(
                                title = stringResource(DesignR.string.import_from_clipboard),
                                onClick = {
                                    sendRequest(AccessControlDesign.Request.Import)
                                    showMenu = false
                                },
                            )
                            SettingsDivider()
                            SettingsArrow(
                                title = stringResource(DesignR.string.export_to_clipboard),
                                onClick = {
                                    sendRequest(AccessControlDesign.Request.Export)
                                    showMenu = false
                                },
                            )
                        }
                        SmallTitle(text = stringResource(DesignR.string.filter))
                        SettingsGroup {
                            CheckboxPreference(
                                title = stringResource(DesignR.string.system_apps),
                                checked = systemApps,
                                onCheckedChange = {
                                    systemApps = it
                                    uiStore.accessControlSystemApp = it
                                    sendRequest(AccessControlDesign.Request.ReloadApps)
                                },
                            )
                        }
                        SmallTitle(text = stringResource(DesignR.string.sort))
                        SettingsGroup {
                            RadioButtonPreference(
                                title = stringResource(DesignR.string.name),
                                selected = sort == AppInfoSort.Label,
                                onClick = {
                                    sort = AppInfoSort.Label
                                    uiStore.accessControlSort = AppInfoSort.Label
                                    sendRequest(AccessControlDesign.Request.ReloadApps)
                                },
                            )
                            SettingsDivider()
                            RadioButtonPreference(
                                title = stringResource(DesignR.string.package_name),
                                selected = sort == AppInfoSort.PackageName,
                                onClick = {
                                    sort = AppInfoSort.PackageName
                                    uiStore.accessControlSort = AppInfoSort.PackageName
                                    sendRequest(AccessControlDesign.Request.ReloadApps)
                                },
                            )
                            SettingsDivider()
                            RadioButtonPreference(
                                title = stringResource(DesignR.string.install_time),
                                selected = sort == AppInfoSort.InstallTime,
                                onClick = {
                                    sort = AppInfoSort.InstallTime
                                    uiStore.accessControlSort = AppInfoSort.InstallTime
                                    sendRequest(AccessControlDesign.Request.ReloadApps)
                                },
                            )
                            SettingsDivider()
                            RadioButtonPreference(
                                title = stringResource(DesignR.string.update_time),
                                selected = sort == AppInfoSort.UpdateTime,
                                onClick = {
                                    sort = AppInfoSort.UpdateTime
                                    uiStore.accessControlSort = AppInfoSort.UpdateTime
                                    sendRequest(AccessControlDesign.Request.ReloadApps)
                                },
                            )
                            SettingsDivider()
                            CheckboxPreference(
                                title = stringResource(DesignR.string.reverse),
                                checked = reverse,
                                onCheckedChange = {
                                    reverse = it
                                    uiStore.accessControlReverse = it
                                    sendRequest(AccessControlDesign.Request.ReloadApps)
                                },
                            )
                        }
                    }
                },
            )
        }
    }
}
