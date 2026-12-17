package com.github.kr328.clash.glasscompose.settings

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import com.github.kr328.clash.design.AppSettingsDesign
import com.github.kr328.clash.design.Design
import com.github.kr328.clash.design.MetaFeatureSettingsDesign
import com.github.kr328.clash.design.NetworkSettingsDesign
import com.github.kr328.clash.design.OverrideSettingsDesign
import com.github.kr328.clash.design.SettingsDesign
import com.github.kr328.clash.design.model.Behavior
import com.github.kr328.clash.design.store.UiStore
import com.github.kr328.clash.design.R as DesignR
import com.github.kr328.clash.service.store.ServiceStore

/**
 * ComposeView-backed setting screens. Requests keep using the existing Design.Request
 * enums so activity navigation and persistence remain unchanged while every visible
 * control is rendered by real top.yukonga.miuix components.
 */
class SettingsMiuixDesign(
    context: Context,
    embedded: Boolean = false,
    darkMode: com.github.kr328.clash.design.model.DarkMode = com.github.kr328.clash.design.model.DarkMode.Auto,
    onBack: (() -> Unit)? = null,
) : Design<SettingsDesign.Request>(context) {
    val view = settingsComposeView(context, darkMode) {
        SettingsScreen(
            title = context.getString(DesignR.string.settings),
            embedded = embedded,
            onStartApp = { requests.trySend(SettingsDesign.Request.StartApp) },
            onStartNetwork = { requests.trySend(SettingsDesign.Request.StartNetwork) },
            onStartOverride = { requests.trySend(SettingsDesign.Request.StartOverride) },
            onStartMetaFeature = { requests.trySend(SettingsDesign.Request.StartMetaFeature) },
            onBack = onBack,
        )
    }

    override val root: android.view.View
        get() = view
}

class AppSettingsMiuixDesign(
    context: Context,
    uiStore: UiStore,
    serviceStore: ServiceStore,
    behavior: Behavior,
    running: Boolean,
    onHideIconChange: (Boolean) -> Unit,
    darkMode: com.github.kr328.clash.design.model.DarkMode,
    onBack: (() -> Unit)? = null,
) : Design<AppSettingsDesign.Request>(context) {
    val view = settingsComposeView(context, darkMode) {
        AppSettingsPage(
            uiStore = uiStore,
            serviceStore = serviceStore,
            running = running,
            getAutoRestart = { behavior.autoRestart },
            setAutoRestart = { behavior.autoRestart = it },
            onHideIconChange = onHideIconChange,
            onRecreateAll = { requests.trySend(AppSettingsDesign.Request.ReCreateAllActivities) },
            onBack = onBack,
        )
    }

    override val root: android.view.View
        get() = view
}

class NetworkSettingsMiuixDesign(
    context: Context,
    uiStore: UiStore,
    serviceStore: ServiceStore,
    running: Boolean,
    darkMode: com.github.kr328.clash.design.model.DarkMode,
    onBack: (() -> Unit)? = null,
) : Design<NetworkSettingsDesign.Request>(context) {
    val view = settingsComposeView(context, darkMode) {
        NetworkSettingsPage(
            uiStore = uiStore,
            serviceStore = serviceStore,
            running = running,
            onOpenAccessControl = {
                requests.trySend(NetworkSettingsDesign.Request.StartAccessControlList)
            },
            onBack = onBack,
        )
    }

    override val root: android.view.View
        get() = view
}

class OverrideSettingsMiuixDesign(
    context: Context,
    private val configuration: com.github.kr328.clash.core.model.ConfigurationOverride,
    darkMode: com.github.kr328.clash.design.model.DarkMode,
    onBack: (() -> Unit)? = null,
) : Design<OverrideSettingsDesign.Request>(context) {
    private var resetConfirm by mutableStateOf<kotlin.coroutines.Continuation<Boolean>?>(null)

    val view = settingsComposeView(context, darkMode) {
        OverrideSettingsPage(
            configuration = configuration,
            onReset = { requests.trySend(OverrideSettingsDesign.Request.ResetOverride) },
            onBack = onBack,
            resetConfirm = resetConfirm != null,
            onResetConfirm = { accepted ->
                val cont = resetConfirm
                resetConfirm = null
                cont?.resume(accepted)
            },
        )
    }

    override val root: android.view.View
        get() = view

    suspend fun requestResetConfirm(): Boolean = suspendCancellableCoroutine { cont ->
        resetConfirm = cont
        cont.invokeOnCancellation { if (resetConfirm === cont) resetConfirm = null }
    }
}

class MetaFeatureSettingsMiuixDesign(
    context: Context,
    private val configuration: com.github.kr328.clash.core.model.ConfigurationOverride,
    darkMode: com.github.kr328.clash.design.model.DarkMode,
    onBack: (() -> Unit)? = null,
) : Design<MetaFeatureSettingsDesign.Request>(context) {
    private var resetConfirm by mutableStateOf<kotlin.coroutines.Continuation<Boolean>?>(null)

    val view = settingsComposeView(context, darkMode) {
        var ageKeyHybrid by remember { mutableStateOf<Boolean?>(null) }
        MetaFeatureSettingsPage(
            configuration = configuration,
            onReset = { requests.trySend(MetaFeatureSettingsDesign.Request.ResetOverride) },
            onImportGeoIp = { requests.trySend(MetaFeatureSettingsDesign.Request.ImportGeoIp) },
            onImportGeoSite = { requests.trySend(MetaFeatureSettingsDesign.Request.ImportGeoSite) },
            onImportCountry = { requests.trySend(MetaFeatureSettingsDesign.Request.ImportCountry) },
            onImportAsn = { requests.trySend(MetaFeatureSettingsDesign.Request.ImportASN) },
            onAgeKey = { hybrid -> ageKeyHybrid = hybrid },
            onBack = onBack,
            ageKeyHybrid = ageKeyHybrid,
            onAgeKeyDismiss = { ageKeyHybrid = null },
            resetConfirm = resetConfirm != null,
            onResetConfirm = { accepted ->
                val cont = resetConfirm
                resetConfirm = null
                cont?.resume(accepted)
            },
        )
    }

    override val root: android.view.View
        get() = view

    suspend fun requestResetConfirm(): Boolean = suspendCancellableCoroutine { cont ->
        resetConfirm = cont
        cont.invokeOnCancellation { if (resetConfirm === cont) resetConfirm = null }
    }
}
