package com.github.kr328.clash.glasscompose.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.View
import android.widget.Toast
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.core.model.LogMessage
import com.github.kr328.clash.design.Design
import com.github.kr328.clash.design.LogcatDesign
import com.github.kr328.clash.design.LogsDesign
import com.github.kr328.clash.design.model.DarkMode
import com.github.kr328.clash.design.model.LogFile
import com.github.kr328.clash.design.util.format
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.coroutines.resume
import com.github.kr328.clash.design.R as DesignR
import com.github.kr328.clash.design.R as R

/** miuix log history screen backed by the existing [LogsDesign.Request] channel. */
class LogsMiuixDesign(
    context: Context,
    darkMode: DarkMode = DarkMode.Auto,
    private val embedded: Boolean = false,
    private val onBack: (() -> Unit)? = null,
) : Design<LogsDesign.Request>(context) {
    private var logs by mutableStateOf<List<LogFile>>(emptyList())
    private var pendingConfirm by mutableStateOf<kotlin.coroutines.Continuation<Boolean>?>(null)

    val view = settingsComposeView(context, darkMode) {
        LogsMiuixScreen(
            logs = logs,
            title = context.getString(DesignR.string.logs),
            embedded = embedded,
            onBack = onBack,
            pendingConfirm = pendingConfirm != null,
            onStartLogcat = { requests.trySend(LogsDesign.Request.StartLogcat) },
            onDeleteAll = { requests.trySend(LogsDesign.Request.DeleteAll) },
            onOpenFile = { requests.trySend(LogsDesign.Request.OpenFile(it)) },
            onConfirmResult = { accepted ->
                val c = pendingConfirm
                pendingConfirm = null
                c?.resume(accepted)
            },
        )
    }

    override val root: View
        get() = view

    suspend fun patchLogs(value: List<LogFile>) {
        logs = value.sortedByDescending { it.date.time }
    }

    suspend fun requestDeleteAll(): Boolean = withContext(Dispatchers.Main) {
        suspendCancellableCoroutine { ctx ->
            pendingConfirm = ctx
            ctx.invokeOnCancellation { pendingConfirm = null }
        }
    }
}

@Composable
private fun LogsMiuixScreen(
    logs: List<LogFile>,
    title: String,
    embedded: Boolean,
    onBack: (() -> Unit)?,
    pendingConfirm: Boolean,
    onStartLogcat: () -> Unit,
    onDeleteAll: () -> Unit,
    onOpenFile: (LogFile) -> Unit,
    onConfirmResult: (Boolean) -> Unit,
) {
    val colors = MiuixTheme.colorScheme
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = title,
                color = Color.Transparent,
                navigationIcon = {
                    if (!embedded && onBack != null) {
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
                    IconButton(onClick = onDeleteAll) {
                        Icon(
                            painter = painterResource(DesignR.drawable.ic_baseline_clear_all),
                            contentDescription = stringResource(DesignR.string.delete_all_logs),
                            tint = colors.onSurface,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        if (pendingConfirm) {
            ConfirmDialog(
                request = ConfirmRequest(
                    title = stringResource(DesignR.string.delete_all_logs),
                    summary = stringResource(DesignR.string.delete_all_logs_warn),
                    onResult = onConfirmResult,
                ),
                onDismiss = { onConfirmResult(false) },
            )
        }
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
                    ArrowPreference(
                        title = stringResource(DesignR.string.clash_logcat),
                        summary = stringResource(DesignR.string.tap_to_start),
                        onClick = onStartLogcat,
                        startAction = {
                            Icon(
                                painter = painterResource(DesignR.drawable.ic_baseline_adb),
                                contentDescription = null,
                                tint = colors.onSurface,
                            )
                        },
                    )
                }
            }
            item {
                SmallTitle(
                    text = stringResource(DesignR.string.history),
                    insideMargin = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                )
            }
            if (logs.isNotEmpty()) {
                itemsIndexed(logs, key = { _, file -> file.fileName }) { index, file ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 16.dp,
                        insideMargin = PaddingValues(0.dp),
                        colors = CardDefaults.defaultColors(
                            color = colors.surfaceContainer,
                            contentColor = colors.onSurface,
                        ),
                    ) {
                        ArrowPreference(
                            title = file.fileName,
                            summary = file.date.format(androidx.compose.ui.platform.LocalContext.current),
                            onClick = { onOpenFile(file) },
                        )
                        if (index != logs.lastIndex) {
                            SettingsDivider()
                        }
                    }
                }
            }
        }
    }
}

/** miuix log detail screen; keeps the original [LogcatDesign.Request] channel. */
class LogcatMiuixDesign(
    context: Context,
    private val streaming: Boolean,
    darkMode: DarkMode = DarkMode.Auto,
    private val onBack: (() -> Unit)? = null,
) : Design<LogcatDesign.Request>(context) {
    private var messages by mutableStateOf<List<LogMessage>>(emptyList())
    private var version by mutableStateOf(0)

    val view = settingsComposeView(context, darkMode) {
        LogcatMiuixScreen(
            messages = messages,
            version = version,
            streaming = streaming,
            title = context.getString(DesignR.string.logcat),
            onBack = onBack,
            onDelete = { requests.trySend(LogcatDesign.Request.Delete) },
            onExport = { requests.trySend(LogcatDesign.Request.Export) },
            onClose = { requests.trySend(LogcatDesign.Request.Close) },
            onCopy = { message -> copyMessage(context, message) },
        )
    }

    override val root: View
        get() = view

    suspend fun patchMessages(messages: List<LogMessage>, removed: Int, appended: Int) {
        withContext(Dispatchers.Main) {
            this@LogcatMiuixDesign.messages = messages
            this@LogcatMiuixDesign.version++
        }
    }

    private fun copyMessage(context: Context, message: LogMessage) {
        val clipboard = context.getSystemService(ClipboardManager::class.java)
        clipboard?.setPrimaryClip(ClipData.newPlainText("log_message", message.message))
        Toast.makeText(context, DesignR.string.copied, Toast.LENGTH_SHORT).show()
    }
}

@Composable
private fun LogcatMiuixScreen(
    messages: List<LogMessage>,
    version: Int,
    streaming: Boolean,
    title: String,
    onBack: (() -> Unit)?,
    onDelete: () -> Unit,
    onExport: () -> Unit,
    onClose: () -> Unit,
    onCopy: (LogMessage) -> Unit,
) {
    val colors = MiuixTheme.colorScheme
    val listState = rememberLazyListState()
    LaunchedEffect(version, streaming) {
        if (streaming && messages.isNotEmpty()) {
            // Match the legacy reverseLayout list: newest appended entry sits at the top.
            listState.scrollToItem(messages.lastIndex)
        }
    }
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
                    if (!streaming) {
                        IconButton(onClick = onDelete) {
                            Icon(
                                painter = painterResource(DesignR.drawable.ic_baseline_delete),
                                contentDescription = stringResource(DesignR.string.delete),
                                tint = colors.onSurface,
                            )
                        }
                        IconButton(onClick = onExport) {
                            Icon(
                                painter = painterResource(DesignR.drawable.ic_baseline_publish),
                                contentDescription = stringResource(DesignR.string.export),
                                tint = colors.onSurface,
                            )
                        }
                    } else {
                        IconButton(onClick = onClose) {
                            Icon(
                                painter = painterResource(DesignR.drawable.ic_baseline_stop),
                                contentDescription = stringResource(R.string.shortcut_stop_short),
                                tint = colors.onSurface,
                            )
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            reverseLayout = streaming,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = SettingsPageHorizontalPadding,
                end = SettingsPageHorizontalPadding,
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding() + 24.dp,
            ),
        ) {
            itemsIndexed(messages, key = { index, _ -> "$version-$index" }) { _, message ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    cornerRadius = 16.dp,
                    insideMargin = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    colors = CardDefaults.defaultColors(
                        color = colors.surfaceContainer,
                        contentColor = colors.onSurface,
                    ),
                    onClick = { onCopy(message) },
                ) {
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = message.level.name,
                            fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                            color = colors.primary,
                        )
                        Text(
                            text = message.time.format(
                                androidx.compose.ui.platform.LocalContext.current,
                                includeDate = false,
                                includeTime = true,
                            ),
                            fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                            color = colors.primary,
                        )
                    }
                    Text(
                        text = message.message,
                        modifier = Modifier.padding(top = 4.dp),
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        color = colors.onSurface,
                    )
                }
            }
        }
    }
}
