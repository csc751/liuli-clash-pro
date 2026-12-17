package com.github.kr328.clash.glasscompose.settings

import android.content.Context
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import top.yukonga.miuix.kmp.basic.DropdownImpl
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.design.model.DarkMode
import com.github.kr328.clash.design.R as DesignR
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.window.WindowDialog
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.draw.clip
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.runtime.SideEffect
import android.view.WindowManager
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.basic.DropdownDefaults
import top.yukonga.miuix.kmp.basic.DropdownArrowEndAction
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import top.yukonga.miuix.kmp.basic.PopupPositionProvider
import top.yukonga.miuix.kmp.window.WindowListPopup
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.rememberNavigationEventDispatcherOwner

/** Horizontal breathing room between setting cards and the screen edge. */
val SettingsPageHorizontalPadding = 16.dp

/** ComposeView with transparent background so the BaseActivity wallpaper remains visible. */
fun settingsComposeView(
    context: Context,
    darkMode: DarkMode = DarkMode.Auto,
    content: @Composable () -> Unit,
): ComposeView = ComposeView(context).apply {
    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
    setBackgroundColor(AndroidColor.TRANSPARENT)
    val mode = when (darkMode) {
        DarkMode.Auto -> ColorSchemeMode.System
        DarkMode.ForceLight -> ColorSchemeMode.Light
        DarkMode.ForceDark -> ColorSchemeMode.Dark
    }
    setContent {
        val controller = remember { ThemeController(mode) }
        // miuix popup/dialog back handling needs a NavigationEventDispatcherOwner.
        // These legacy activities do not implement it, so provide a scoped root owner.
        val navigationOwner = rememberNavigationEventDispatcherOwner(parent = null)
        CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides navigationOwner) {
            MiuixTheme(controller = controller) { content() }
        }
    }
}

@Composable
fun SettingsScaffold(
    title: String,
    onBack: (() -> Unit)? = null,
    onReset: (() -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    val colors = MiuixTheme.colorScheme
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = title,
                color = Color.Transparent,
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
                    val reset = onReset
                    if (reset != null) {
                        IconButton(onClick = reset) {
                            Icon(
                                painter = painterResource(DesignR.drawable.ic_baseline_replay),
                                contentDescription = stringResource(DesignR.string.reset),
                                tint = colors.onSurface,
                            )
                        }
                    }
                },
            )
        },
    ) { innerPadding -> content(innerPadding) }
}

@Composable
fun SettingsGroup(
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
        if (title != null) {
            // Align the gray section label with the title text inside a preference row.
            // Row content starts 16dp from the card edge, while SmallTitle defaults to 28dp.
            SmallTitle(
                text = title,
                insideMargin = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
            )
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 16.dp,
            insideMargin = PaddingValues(0.dp),
            colors = CardDefaults.defaultColors(
                color = MiuixTheme.colorScheme.surfaceContainer,
                contentColor = MiuixTheme.colorScheme.onSurface,
            ),
        ) {
            Column(modifier = Modifier.fillMaxWidth(), content = content)
        }
    }
}

@Composable
fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = MiuixTheme.colorScheme.dividerLine,
    )
}

@Composable
fun SettingsSwitch(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    summary: String? = null,
    enabled: Boolean = true,
) {
    SwitchPreference(
        checked = checked,
        onCheckedChange = onCheckedChange,
        title = title,
        summary = summary,
        enabled = enabled,
    )
}

@Composable
fun SettingsArrow(
    title: String,
    summary: String? = null,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    ArrowPreference(
        title = title,
        summary = summary,
        onClick = onClick,
        enabled = enabled,
    )
}

/** Same 200-288dp intrinsic width calculation as miuix ListPopupColumn, without its scroll/overscroll. */
@Composable
private fun FixedPopupColumn(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val measurePolicy = remember {
        object : MeasurePolicy {
            override fun MeasureScope.measure(
                measurables: List<Measurable>,
                constraints: Constraints,
            ): MeasureResult {
                var maxWidth = 0
                measurables.forEach { measurable ->
                    val width = measurable.maxIntrinsicWidth(constraints.maxHeight)
                    if (width > maxWidth) maxWidth = width
                }
                val listWidth = maxWidth.coerceIn(200.dp.roundToPx(), 288.dp.roundToPx())
                val childConstraints = constraints.copy(minWidth = listWidth, maxWidth = listWidth, minHeight = 0)
                val placeables = measurables.map { it.measure(childConstraints) }
                val listHeight = placeables.sumOf { it.height }
                return layout(listWidth, listHeight) {
                    var currentY = 0
                    placeables.forEach { p ->
                        p.placeRelative(0, currentY)
                        currentY += p.height
                    }
                }
            }
        }
    }
    Layout(content = content, modifier = modifier, measurePolicy = measurePolicy)
}

@Composable
fun SettingsDropdown(
    title: String,
    items: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    summary: String? = null,
    enabled: Boolean = true,
) {
    val actualEnabled = enabled && items.isNotEmpty()
    val actionColor = if (actualEnabled) MiuixTheme.colorScheme.onSurfaceVariantActions else MiuixTheme.colorScheme.disabledOnSecondaryVariant
    var expanded by remember { mutableStateOf(false) }
    val colors = DropdownDefaults.dropdownColors()

    Box(modifier = Modifier.fillMaxWidth()) {
        BasicComponent(
            title = title,
            summary = summary,
            enabled = actualEnabled,
            onClick = { if (actualEnabled) expanded = true },
            endActions = {
                if (actualEnabled && selectedIndex in items.indices) {
                    Text(
                        text = items[selectedIndex],
                        modifier = Modifier.padding(end = 8.dp).align(Alignment.CenterVertically).weight(1f, fill = false),
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        color = actionColor,
                        textAlign = TextAlign.End,
                    )
                }
                DropdownArrowEndAction(actionColor = actionColor)
            },
        )

        WindowListPopup(
            show = expanded,
            alignment = PopupPositionProvider.Align.End,
            enableWindowDim = true,
            onDismissRequest = { expanded = false },
            onDismissFinished = { expanded = false },
            minWidth = 200.dp,
        ) {
            // Measure the longest option (miuix's 200-288dp range), then force every
            // DropdownImpl row to that exact width so its pressed/selected background
            // spans the whole menu instead of only the text content.
            FixedPopupColumn(
                modifier = Modifier
                    .background(MiuixTheme.colorScheme.surfaceContainer, RoundedCornerShape(16.dp))
                    .pointerInput(items.size) { detectDragGestures { change, _ -> change.consume() } },
            ) {
                items.forEachIndexed { index, item ->
                    DropdownImpl(
                        text = item,
                        optionSize = items.size,
                        isSelected = selectedIndex == index,
                        index = index,
                        dropdownColors = colors,
                        onSelectedIndexChange = {
                            expanded = false
                            onSelectedIndexChange(it)
                        },
                    )
                }
            }
        }
    }
}

data class TextEditRequest(
    val title: String,
    val initial: String?,
    val hint: String?,
    val allowReset: Boolean,
    val onResult: (String?) -> Unit,
)

data class ListEditRequest(
    val title: String,
    val initial: List<String>?,
    val onResult: (List<String>?) -> Unit,
)

data class MapEditRequest(
    val title: String,
    val initial: Map<String, String>?,
    val onResult: (Map<String, String>?) -> Unit,
)

data class ConfirmRequest(
    val title: String,
    val summary: String?,
    val onResult: (Boolean) -> Unit,
)

@Composable
fun ConfirmDialog(request: ConfirmRequest, onDismiss: () -> Unit) {
    // Custom header spacing: lift the title and push the explanation down so the
    // title and message have balanced separation from the dialog edges and actions.
    // Use a real Dialog window so the confirm card (and its scrim) stays above the
    // floating bottom navigation, which lives in the activity content view.
    WindowDialog(
        show = true,
        title = null,
        summary = null,
        insideMargin = androidx.compose.ui.unit.DpSize(24.dp, 20.dp),
        onDismissRequest = onDismiss,
        content = {
            Column(modifier = Modifier.fillMaxWidth()) {
                top.yukonga.miuix.kmp.basic.Text(
                    text = request.title,
                    modifier = Modifier.fillMaxWidth().padding(top = 0.dp, bottom = 4.dp),
                    fontSize = top.yukonga.miuix.kmp.theme.MiuixTheme.textStyles.title4.fontSize,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    color = top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.onBackground,
                )
                if (request.summary != null) {
                    top.yukonga.miuix.kmp.basic.Text(
                        text = request.summary,
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 12.dp),
                        fontSize = top.yukonga.miuix.kmp.theme.MiuixTheme.textStyles.body1.fontSize,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        color = top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.onSurfaceSecondary,
                    )
                }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TextButton(
                    text = stringResource(DesignR.string.cancel),
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    text = stringResource(DesignR.string.ok),
                    onClick = {
                        request.onResult(true)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                )
            }
            }
        },
    )
}

@Composable
internal fun KeyboardAwareDialog(
    title: String?,
    onDismissRequest: () -> Unit,
    content: @Composable () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = true,
        ),
    ) {
        val view = LocalView.current
        // Keep adjustResize after DialogWrapper.updateParameters() resets softInputMode.
        SideEffect {
            val window = (view.parent as? DialogWindowProvider)?.window
            window?.apply {
                WindowCompat.setDecorFitsSystemWindows(this, true)
                setSoftInputMode(
                    WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or
                        WindowManager.LayoutParams.SOFT_INPUT_STATE_UNCHANGED
                )
            }
        }
        val colors = MiuixTheme.colorScheme
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 12.dp)
                .pointerInput(Unit) { detectTapGestures(onTap = { onDismissRequest() }) },
            contentAlignment = Alignment.BottomCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(32.dp))
                    .background(colors.background)
                    .padding(horizontal = 24.dp, vertical = 20.dp)
                    .pointerInput(Unit) { detectTapGestures { } },
            ) {
                if (title != null) {
                    Text(
                        text = title,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        fontSize = MiuixTheme.textStyles.title4.fontSize,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        color = colors.onBackground,
                    )
                }
                content()
            }
        }
    }
}

@Composable
fun TextInputDialog(request: TextEditRequest, onDismiss: () -> Unit) {
    var value by remember(request) { mutableStateOf(request.initial ?: "") }
    KeyboardAwareDialog(
        title = request.title,
        onDismissRequest = onDismiss,
        content = {
            Column(Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextField(
                        value = value,
                        onValueChange = { value = it },
                        modifier = Modifier.weight(1f),
                        label = request.hint ?: "",
                        useLabelAsPlaceholder = true,
                        singleLine = true,
                    )
                    if (request.allowReset) {
                        TextButton(
                            text = stringResource(DesignR.string.reset),
                            onClick = {
                                request.onResult(null)
                                onDismiss()
                            },
                            modifier = Modifier.widthIn(min = 72.dp),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TextButton(
                        text = stringResource(DesignR.string.cancel),
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(
                        text = stringResource(DesignR.string.ok),
                        onClick = {
                            request.onResult(value)
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.textButtonColorsPrimary(),
                    )
                }
            }
        },
    )
}

@Composable
fun ListInputDialog(request: ListEditRequest, onDismiss: () -> Unit) {
    var items by remember(request) {
        mutableStateOf<MutableList<String>>(request.initial?.toMutableList() ?: mutableListOf())
    }
    KeyboardAwareDialog(
        title = request.title,
        onDismissRequest = onDismiss,
        content = {
            Column(Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items.forEachIndexed { index, item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            TextField(
                                value = item,
                                onValueChange = { newValue ->
                                    items = items.toMutableList().also { it[index] = newValue }
                                },
                                modifier = Modifier.weight(1f),
                                label = request.title,
                                useLabelAsPlaceholder = true,
                                singleLine = true,
                            )
                            TextButton(
                                text = stringResource(DesignR.string.delete),
                                onClick = {
                                    items = items.toMutableList().also { it.removeAt(index) }
                                },
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    TextButton(
                        text = "＋",
                        onClick = { items = items.toMutableList().also { it.add("") } },
                    )
                    TextButton(
                        text = stringResource(DesignR.string.reset),
                        onClick = {
                            request.onResult(null)
                            onDismiss()
                        },
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TextButton(
                        text = stringResource(DesignR.string.cancel),
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(
                        text = stringResource(DesignR.string.ok),
                        onClick = {
                            request.onResult(items.filter { it.isNotBlank() })
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.textButtonColorsPrimary(),
                    )
                }
            }
        },
    )
}

@Composable
fun MapInputDialog(request: MapEditRequest, onDismiss: () -> Unit) {
    var entries by remember(request) {
        mutableStateOf<MutableList<Pair<String, String>>>(
            request.initial?.entries?.map { it.key to it.value }?.toMutableList() ?: mutableListOf()
        )
    }
    KeyboardAwareDialog(
        title = request.title,
        onDismissRequest = onDismiss,
        content = {
            Column(Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    entries.forEachIndexed { index, pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            TextField(
                                value = pair.first,
                                onValueChange = { newValue ->
                                    entries = entries.toMutableList().also { it[index] = newValue to pair.second }
                                },
                                modifier = Modifier.weight(1f),
                                label = "Key",
                                useLabelAsPlaceholder = true,
                                singleLine = true,
                            )
                            TextField(
                                value = pair.second,
                                onValueChange = { newValue ->
                                    entries = entries.toMutableList().also { it[index] = pair.first to newValue }
                                },
                                modifier = Modifier.weight(1f),
                                label = "Value",
                                useLabelAsPlaceholder = true,
                                singleLine = true,
                            )
                            TextButton(
                                text = stringResource(DesignR.string.delete),
                                onClick = {
                                    entries = entries.toMutableList().also { it.removeAt(index) }
                                },
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    TextButton(
                        text = "＋",
                        onClick = { entries = entries.toMutableList().also { it.add("" to "") } },
                    )
                    TextButton(
                        text = stringResource(DesignR.string.reset),
                        onClick = {
                            request.onResult(null)
                            onDismiss()
                        },
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TextButton(
                        text = stringResource(DesignR.string.cancel),
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(
                        text = stringResource(DesignR.string.ok),
                        onClick = {
                            request.onResult(entries.filter { it.first.isNotBlank() && it.second.isNotBlank() }.toMap())
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.textButtonColorsPrimary(),
                    )
                }
            }
        },
    )
}

@Composable
fun SettingsDialogs(
    textEdit: TextEditRequest?,
    onDismissTextEdit: () -> Unit,
    listEdit: ListEditRequest?,
    onDismissListEdit: () -> Unit,
    mapEdit: MapEditRequest?,
    onDismissMapEdit: () -> Unit,
    confirm: ConfirmRequest?,
    onDismissConfirm: () -> Unit,
) {
    textEdit?.let { TextInputDialog(it, onDismissTextEdit) }
    listEdit?.let { ListInputDialog(it, onDismissListEdit) }
    mapEdit?.let { MapInputDialog(it, onDismissMapEdit) }
    confirm?.let { ConfirmDialog(it, onDismissConfirm) }
}

@Composable
fun AgeKeyDialog(
    hybrid: Boolean,
    onDismiss: () -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var secretKey by remember { mutableStateOf("") }
    var publicKey by remember { mutableStateOf("") }
    val colors = top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme
    fun copy(label: String, value: String) {
        if (value.isBlank()) return
        val clipboard = context.getSystemService(android.content.ClipboardManager::class.java)
        clipboard?.setPrimaryClip(android.content.ClipData.newPlainText(label, value))
        android.widget.Toast.makeText(context, DesignR.string.copied, android.widget.Toast.LENGTH_SHORT).show()
    }
    KeyboardAwareDialog(
        title = context.getString(if (hybrid) DesignR.string.age_key_type_hybrid else DesignR.string.age_key_type_x25519),
        onDismissRequest = onDismiss,
        content = {
            Column(Modifier.fillMaxWidth()) {
                TextField(
                    value = secretKey,
                    onValueChange = { secretKey = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = context.getString(DesignR.string.age_secret_key),
                    useLabelAsPlaceholder = true,
                    singleLine = true,
                )
                val secretValid = secretKey.isBlank() || com.github.kr328.clash.core.Clash.veritySecretKeys(secretKey)
                if (!secretValid) {
                    top.yukonga.miuix.kmp.basic.Text(
                        text = context.getString(DesignR.string.age_secret_key_error),
                        color = colors.error,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    TextButton(
                        text = context.getString(DesignR.string.age_key_generate),
                        onClick = {
                            val pair = if (hybrid) {
                                com.github.kr328.clash.core.Clash.genHybridKeyPair()
                            } else {
                                com.github.kr328.clash.core.Clash.genX25519KeyPair()
                            }
                            secretKey = pair.secretKey
                            publicKey = pair.publicKey
                        },
                    )
                    TextButton(
                        text = context.getString(DesignR.string.age_key_copy),
                        onClick = { copy("age_secret_key", secretKey) },
                    )
                }
                TextField(
                    value = publicKey,
                    onValueChange = { publicKey = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = context.getString(DesignR.string.age_public_key),
                    useLabelAsPlaceholder = true,
                    singleLine = true,
                )
                val publicValid = publicKey.isBlank() || com.github.kr328.clash.core.Clash.verityPublicKeys(publicKey)
                if (!publicValid) {
                    top.yukonga.miuix.kmp.basic.Text(
                        text = context.getString(DesignR.string.age_public_key_error),
                        color = colors.error,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    TextButton(
                        text = context.getString(DesignR.string.age_key_to_public),
                        onClick = {
                            publicKey = com.github.kr328.clash.core.Clash.toPublicKeys(secretKey).firstOrNull() ?: ""
                        },
                    )
                    TextButton(
                        text = context.getString(DesignR.string.age_key_copy),
                        onClick = { copy("age_public_key", publicKey) },
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(
                        text = context.getString(DesignR.string.close),
                        onClick = onDismiss,
                        colors = ButtonDefaults.textButtonColorsPrimary(),
                    )
                }
            }
        },
    )
}
