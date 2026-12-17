package com.github.kr328.clash

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.PersistableBundle
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.github.kr328.clash.common.constants.Intents
import com.github.kr328.clash.common.util.intent
import com.github.kr328.clash.common.util.ticker
import com.github.kr328.clash.design.MainDesign
import com.github.kr328.clash.design.LogsDesign
import com.github.kr328.clash.glasscompose.settings.LogsMiuixDesign
import com.github.kr328.clash.design.SettingsDesign
import com.github.kr328.clash.design.ProxyDesign
import com.github.kr328.clash.design.model.LogFile
import com.github.kr328.clash.design.model.ProxyState
import com.github.kr328.clash.core.Clash
import com.github.kr328.clash.core.model.Proxy
import com.github.kr328.clash.glasscompose.LiquidGlassCompose
import com.github.kr328.clash.glasscompose.AboutCompose
import com.github.kr328.clash.glasscompose.HomeActiveStatusCard
import com.github.kr328.clash.glasscompose.HomeStatsRow
import com.github.kr328.clash.glasscompose.HomeCurrentConfigCard
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.github.kr328.clash.util.logsDir
import com.github.kr328.clash.common.util.setFileName
import com.github.kr328.clash.design.ui.ToastDuration
import com.github.kr328.clash.design.util.toBytesString
import com.github.kr328.clash.util.startClashService
import com.github.kr328.clash.util.stopClashService
import com.github.kr328.clash.util.withClash
import com.github.kr328.clash.util.withProfile
import com.github.kr328.clash.core.bridge.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.selects.select
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit
import com.github.kr328.clash.design.R as DesignR

class MainActivity : BaseActivity<MainDesign>() {
    private lateinit var pageHost: FrameLayout
    private lateinit var mainPage: MainDesign
    private var logsPage: LogsMiuixDesign? = null
    private var settingsPage: com.github.kr328.clash.glasscompose.settings.SettingsMiuixDesign? = null
    private var logsJob: Job? = null
    private var settingsJob: Job? = null
    private var aboutPage: android.view.View? = null
    private var proxyPage: ProxyDesign? = null
    private var proxyJob: Job? = null
    private var proxyNames: List<String> = emptyList()
    private var proxyVisible = false
    private var currentTab = 0
    private var tabHandle: LiquidGlassCompose.TabHandle? = null
    private val statusRunning = mutableStateOf(false)
    private val statusMode = mutableStateOf("")
    private val statusVersion = mutableStateOf("")
    private val profileCount = mutableStateOf(0)
    private val latestUpdate = mutableStateOf("-")
    private val configProfileName = mutableStateOf<String?>(null)
    private val configUsedTraffic = mutableStateOf("0 B")
    private val configExpireText = mutableStateOf("未设置")
    private val configIntervalText = mutableStateOf("未设置")

    override suspend fun main() {
        val design = MainDesign(this)

        setContentDesign(design)

        mainPage = design

        val openLogsOnCreate = consumeOpenLogsHistoryIntent(intent)

        // Host the three bottom-tab pages inside this Activity so the floating bar stays visible.
        val parent = design.root.parent as ViewGroup
        parent.removeView(design.root)

        pageHost = FrameLayout(this)
        pageHost.layoutParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT,
        )
        // The wallpaper ImageView is at index 0, so the page host must sit above it.
        parent.addView(pageHost, parent.childCount)
        pageHost.addView(design.root, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT,
        ))

        // Mount the unmodified Kyant0 Compose tabs once, on top of the page host.
        // pageHost is passed in so the tabs can sample its live drawing content as backdrop.
        tabHandle = LiquidGlassCompose.attach(parent, pageHost) { index ->
            switchPage(index)
        }

        if (openLogsOnCreate) {
            switchPage(1, allowLiveLogcat = false)
        }

        // Host the SukiSU-style "running" status card inside the home page and bind live state.
        val statusCardHost = composeView(design.homeStatusCardHost)
        statusCardHost.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
        statusCardHost.setContent {
            HomeActiveStatusCard(
                running = statusRunning.value,
                workingMode = statusMode.value,
                versionText = statusVersion.value,
                onClick = { design.toggleHomeStatusExpanded() },
            )
        }

        val statsRowHost = composeView(design.homeStatsRowHost)
        statsRowHost.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
        statsRowHost.setContent {
            HomeStatsRow(
                profileCount = profileCount.value,
                latestUpdate = latestUpdate.value,
                onProfilesClick = { startActivity(ProfilesActivity::class.intent) },
            )
        }

        val configCardHost = composeView(design.homeConfigCardHost)
        configCardHost.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
        configCardHost.setContent {
            HomeCurrentConfigCard(
                profileName = configProfileName.value,
                mode = statusMode.value,
                usedTraffic = configUsedTraffic.value,
                expireText = configExpireText.value,
                intervalText = configIntervalText.value,
                onClick = { startActivity(ProfilesActivity::class.intent) },
            )
        }

        design.fetch()

        val ticker = ticker(TimeUnit.SECONDS.toMillis(1))

        while (isActive) {
            select<Unit> {
                events.onReceive {
                    when (it) {
                        Event.ActivityStart -> {
                            design.fetch()
                            refreshLogsIfVisible()
                        }
                        Event.ServiceRecreated,
                        Event.ClashStop, Event.ClashStart -> design.fetch()
                        Event.ProfileLoaded, Event.ProfileChanged -> {
                            design.fetch()
                            reloadProxyGroupsIfVisible()
                        }
                        else -> Unit
                    }
                }
                design.requests.onReceive {
                    when (it) {
                        MainDesign.Request.ToggleStatus -> {
                            if (clashRunning)
                                stopClashService()
                            else
                                design.startClash()
                        }
                        MainDesign.Request.OpenProxy ->
                            openProxyPage()
                        MainDesign.Request.OpenProfiles ->
                            startActivity(ProfilesActivity::class.intent)
                        MainDesign.Request.OpenProviders ->
                            startActivity(ProvidersActivity::class.intent)
                        MainDesign.Request.OpenLogs ->
                            switchPage(1)
                        MainDesign.Request.OpenSettings ->
                            switchPage(2)
                        MainDesign.Request.OpenHelp ->
                            startActivity(HelpActivity::class.intent)
                        MainDesign.Request.OpenAbout ->
                            design.showAbout(queryAppVersionName())
                    }
                }
                if (clashRunning) {
                    ticker.onReceive {
                        design.fetchTraffic()
                    }
                }
            }
        }
    }

    private fun switchPage(index: Int, allowLiveLogcat: Boolean = true) {
        if (currentTab == index) {
            if (index == 0 && proxyVisible) {
                closeProxyPage()
            }
            if (index == 1 && !allowLiveLogcat) {
                logsPage?.let { refreshLogs(it) }
            }
            return
        }
        currentTab = index
        tabHandle?.select(index)

        if (index != 0) hideProxyPage()

        when (index) {
            0 -> showPage(mainPage.root)
            1 -> {
                // If logcat recording is running, tapping Logs should return to the live
                // capture screen rather than showing the history page.
                if (allowLiveLogcat && LogcatService.running) {
                    tabHandle?.select(0)
                    currentTab = 0
                    startActivity(LogcatActivity::class.intent)
                    return
                }
                val page = logsPage ?: LogsMiuixDesign(this, darkMode = uiStore.darkMode, embedded = true).also { logs ->
                    logsPage = logs
                    logs.root.visibility = View.GONE
                    hideBackArrow(logs.root)
                    pageHost.addView(logs.root, FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT,
                    ))
                    logsJob = launch {
                        while (isActive) {
                            when (val request = logs.requests.receive()) {
                                LogsDesign.Request.StartLogcat -> {
                                    stopLogsWatcher()
                                    startActivity(LogcatActivity::class.intent)
                                    switchPage(0)
                                }
                                LogsDesign.Request.DeleteAll -> {
                                    if (logs.requestDeleteAll()) {
                                        withContext(Dispatchers.IO) { logsDir.deleteRecursively() }
                                        loadLogs(logs)
                                    }
                                }
                                is LogsDesign.Request.OpenFile -> {
                                    startActivity(LogcatActivity::class.intent.setFileName(request.file.fileName))
                                    switchPage(0)
                                }
                            }
                        }
                    }
                }
                showPage(page.root)
                refreshLogs(page)
            }
            2 -> {
                val page = settingsPage ?: com.github.kr328.clash.glasscompose.settings.SettingsMiuixDesign(this, true, darkMode = uiStore.darkMode).also { settings ->
                    settingsPage = settings
                    settings.root.visibility = View.GONE
                    hideBackArrow(settings.root)
                    pageHost.addView(settings.root, FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT,
                    ))
                    settingsJob = launch {
                        while (isActive) {
                            when (settings.requests.receive()) {
                                SettingsDesign.Request.StartApp ->
                                    startActivity(AppSettingsActivity::class.intent)
                                SettingsDesign.Request.StartNetwork ->
                                    startActivity(NetworkSettingsActivity::class.intent)
                                SettingsDesign.Request.StartOverride ->
                                    startActivity(OverrideSettingsActivity::class.intent)
                                SettingsDesign.Request.StartMetaFeature ->
                                    startActivity(MetaFeatureSettingsActivity::class.intent)
                            }
                        }
                    }
                }
                showPage(page.root)
            }
            3 -> {
                val page = aboutPage ?: AboutCompose.create(this, currentVersionName()).also { about ->
                    aboutPage = about
                    about.visibility = View.GONE
                    pageHost.addView(about, FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT,
                    ))
                }
                showPage(page)
            }
        }
    }

    private fun showPage(view: View) {
        val showProxy = proxyVisible && view === mainPage.root
        mainPage.root.visibility = if (view === mainPage.root && !showProxy) View.VISIBLE else View.GONE
        proxyPage?.root?.visibility = if (showProxy) View.VISIBLE else View.GONE
        logsPage?.root?.visibility = if (view === logsPage?.root) View.VISIBLE else View.GONE
        settingsPage?.root?.visibility = if (view === settingsPage?.root) View.VISIBLE else View.GONE
        aboutPage?.visibility = if (view === aboutPage) View.VISIBLE else View.GONE
    }

    private suspend fun openProxyPage() {
        if (proxyVisible) return
        val page = proxyPage ?: ProxyDesign(
            this,
            withClash { queryOverride(Clash.OverrideSlot.Session).mode },
            withClash { queryProxyGroupNames(uiStore.proxyExcludeNotSelectable) }.also { proxyNames = it },
            uiStore,
        ).also { design ->
            proxyPage = design
            design.root.visibility = View.GONE
            hideBackArrow(design.root)
            pageHost.addView(design.root, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT,
            ))
            proxyJob = launch { runProxyLoop(design) }
        }
        proxyVisible = true
        showPage(mainPage.root)
        page.requests.trySend(ProxyDesign.Request.ReloadAll)
    }

    private fun closeProxyPage() {
        proxyVisible = false
        proxyPage?.root?.visibility = View.GONE
        mainPage.root.visibility = View.VISIBLE
    }

    private fun hideProxyPage() {
        proxyVisible = false
        proxyPage?.root?.visibility = View.GONE
    }

    private suspend fun reloadProxyGroupsIfVisible() {
        val page = proxyPage ?: return
        val newNames = withClash { queryProxyGroupNames(uiStore.proxyExcludeNotSelectable) }
        if (newNames != proxyNames) {
            proxyJob?.cancel()
            proxyJob = null
            pageHost.removeView(page.root)
            proxyPage = null
            proxyVisible = false
            if (currentTab == 0) showPage(mainPage.root)
        }
    }

    private suspend fun runProxyLoop(design: ProxyDesign) {
        val names = proxyNames
        val states = List(names.size) { ProxyState("?") }
        val unorderedStates = names.indices.map { names[it] to states[it] }.toMap()
        val reloadLock = Semaphore(10)

        while (isActive) {
            when (val request = design.requests.receive()) {
                ProxyDesign.Request.ReLaunch -> {
                    val newNames = withClash { queryProxyGroupNames(uiStore.proxyExcludeNotSelectable) }
                    if (newNames != names) {
                        proxyJob?.cancel()
                        proxyPage?.let { pageHost.removeView(it.root) }
                        proxyPage = null
                        proxyVisible = false
                        showPage(mainPage.root)
                    } else {
                        design.requests.trySend(ProxyDesign.Request.ReloadAll)
                    }
                }
                ProxyDesign.Request.ReloadAll -> {
                    names.indices.forEach { idx ->
                        design.requests.trySend(ProxyDesign.Request.Reload(idx))
                    }
                }
                is ProxyDesign.Request.Reload -> {
                    launch {
                        val group = reloadLock.withPermit {
                            withClash { queryProxyGroup(names[request.index], uiStore.proxySort) }
                        }
                        val state = states[request.index]
                        state.now = group.now
                        design.updateGroup(
                            request.index,
                            group.proxies,
                            group.type == "Selector",
                            state,
                            unorderedStates,
                        )
                    }
                }
                is ProxyDesign.Request.Select -> {
                    withClash {
                        patchSelector(names[request.index], request.name)
                        states[request.index].now = request.name
                    }
                    design.requestRedrawVisible()
                }
                is ProxyDesign.Request.UrlTest -> {
                    launch {
                        withClash { healthCheck(names[request.index]) }
                        design.requests.send(ProxyDesign.Request.Reload(request.index))
                    }
                }
                is ProxyDesign.Request.PatchMode -> {
                    design.showModeSwitchTips()
                    withClash {
                        val o = queryOverride(Clash.OverrideSlot.Session)
                        o.mode = request.mode
                        patchOverride(Clash.OverrideSlot.Session, o)
                    }
                }
            }
        }
    }

    private fun stopLogsWatcher() {
        logsJob?.cancel()
        logsJob = null
        logsPage?.let { logsPage = null; pageHost.removeView(it.root) }
    }

    private fun refreshLogsIfVisible() {
        if (currentTab == 1) {
            logsPage?.let { refreshLogs(it) }
        }
    }

    private fun refreshLogs(design: LogsMiuixDesign) {
        launch(Dispatchers.IO) {
            val files = cacheDir.resolve("logs").listFiles()?.toList()
                ?.mapNotNull { LogFile.parseFromFileName(it.name) }
                ?: emptyList()
            withContext(Dispatchers.Main) { design.patchLogs(files) }
        }
    }

    private fun loadLogs(design: LogsMiuixDesign) {
        launch(Dispatchers.IO) {
            val files = cacheDir.resolve("logs").listFiles()?.toList()
                ?.mapNotNull { LogFile.parseFromFileName(it.name) }
                ?: emptyList()
            withContext(Dispatchers.Main) { design.patchLogs(files) }
        }
    }

    private fun hideBackArrow(root: View) {
        root.findViewById<View>(DesignR.id.activity_bar_close_view)?.apply {
            alpha = 0f
            isClickable = false
            isFocusable = false
            // Slightly narrower than the original 30dp slot so the title sits a bit further left.
            layoutParams = layoutParams.apply {
                width = (22 * resources.displayMetrics.density).toInt()
            }
        }
    }

    private fun consumeOpenLogsHistoryIntent(intent: Intent?): Boolean {
        if (intent?.getBooleanExtra(EXTRA_OPEN_LOGS_HISTORY, false) != true) return false
        intent.removeExtra(EXTRA_OPEN_LOGS_HISTORY)
        return true
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (::mainPage.isInitialized && tabHandle != null && consumeOpenLogsHistoryIntent(intent)) {
            switchPage(1, allowLiveLogcat = false)
        }
    }

    override fun onBackPressed() {
        if (currentTab == 0 && proxyVisible) {
            closeProxyPage()
        } else if (currentTab != 0) {
            switchPage(0)
        } else {
            @Suppress("DEPRECATION")
            super.onBackPressed()
        }
    }

    private suspend fun MainDesign.fetch() {
        setClashRunning(clashRunning)

        val state = withClash {
            queryTunnelState()
        }
        val providers = withClash {
            queryProviders()
        }

        setMode(state.mode)
        setHasProviders(providers.isNotEmpty())

        withProfile {
            val active = queryActive()
            setProfileName(active?.name)
            val profiles = queryAll()
            withContext(Dispatchers.Main) {
                this@MainActivity.profileCount.value = profiles.size
                this@MainActivity.latestUpdate.value = formatLatestUpdate(profiles.map { it.updatedAt }.maxOrNull() ?: -1L)
                this@MainActivity.configProfileName.value = active?.name
                this@MainActivity.configUsedTraffic.value = formatUsedTraffic(active)
                this@MainActivity.configExpireText.value = formatExpire(active?.expire ?: 0L)
                this@MainActivity.configIntervalText.value = formatInterval(active?.interval ?: 0L)
            }
        }

        this@MainActivity.statusRunning.value = clashRunning
        this@MainActivity.statusMode.value = statusMode
        withContext(Dispatchers.Main) {
            this@MainActivity.statusVersion.value = currentVersionName()
        }
    }

    private suspend fun MainDesign.fetchTraffic() {
        withClash {
            setForwarded(queryTrafficTotal())
        }
        withContext(Dispatchers.Main) {
            this@MainActivity.statusVersion.value = currentVersionName()
        }
    }

    private fun formatUsedTraffic(profile: com.github.kr328.clash.service.model.Profile?): String {
        if (profile == null) return "0 B"
        val used = (profile.upload + profile.download).coerceAtLeast(0L)
        val usedText = used.toBytesString()
        return if (profile.total > 0L) {
            "$usedText / ${profile.total.toBytesString()}"
        } else usedText
    }

    private fun formatExpire(expire: Long): String {
        if (expire <= 0L) return "未设置"
        val now = System.currentTimeMillis()
        if (expire < now) return "已过期"
        val fmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        return fmt.format(java.util.Date(expire))
    }

    private fun formatInterval(intervalMs: Long): String {
        if (intervalMs <= 0L) return "手动更新"
        val minutes = intervalMs / 60_000
        return when {
            minutes < 60 -> "每 ${minutes} 分钟"
            minutes % 60 == 0L -> "每 ${minutes / 60} 小时"
            else -> "每 ${minutes / 60} 小时 ${minutes % 60} 分钟"
        }
    }

    private fun formatLatestUpdate(timestamp: Long): String {
        if (timestamp <= 0) return "-"
        val now = System.currentTimeMillis()
        val diff = now - timestamp
        val minutes = diff / 60_000
        val hours = diff / 3_600_000
        val days = diff / 86_400_000
        return when {
            diff < 60_000 -> "${diff / 1000}s前"
            minutes < 60 -> "${minutes}m前"
            hours < 24 -> "${hours}h前"
            days < 365 -> "${days}d前"
            else -> {
                val fmt = java.text.SimpleDateFormat("yy/MM/dd", java.util.Locale.getDefault())
                fmt.format(java.util.Date(timestamp))
            }
        }
    }

    private fun composeView(host: ViewGroup): ComposeView {
        host.removeAllViews()
        val view = ComposeView(this)
        host.addView(
            view,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
            ),
        )
        return view
    }

    private suspend fun MainDesign.startClash() {
        val active = withProfile { queryActive() }

        if (active == null || !active.imported) {
            showToast(DesignR.string.no_profile_selected, ToastDuration.Long) {
                setAction(DesignR.string.profiles) {
                    startActivity(ProfilesActivity::class.intent)
                }
            }

            return
        }

        val vpnRequest = startClashService()

        try {
            if (vpnRequest != null) {
                val result = startActivityForResult(
                    ActivityResultContracts.StartActivityForResult(),
                    vpnRequest
                )

                if (result.resultCode == RESULT_OK)
                    startClashService()
            }
        } catch (e: Exception) {
            design?.showToast(DesignR.string.unable_to_start_vpn, ToastDuration.Long)
        }
    }

    private fun currentVersionName(): String {
        return try {
            packageManager.getPackageInfo(packageName, 0).versionName ?: ""
        } catch (_: Throwable) {
            ""
        }
    }

    private suspend fun queryAppVersionName(): String {
        return withContext(Dispatchers.IO) {
            packageManager.getPackageInfo(packageName, 0).versionName + "\n" + Bridge.nativeCoreVersion().replace("_", "-")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val requestPermissionLauncher =
                registerForActivityResult(RequestPermission()
                ) { isGranted: Boolean ->
                }
            if (ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        setupShortcuts()
    }

    private fun setupShortcuts() {
        // Skip dynamic shortcut setup when the app icon is hidden.
        if (uiStore.hideAppIcon) return

        val flags = Intent.FLAG_ACTIVITY_NEW_TASK or
            Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS or
            Intent.FLAG_ACTIVITY_NO_ANIMATION

        val toggle = ShortcutInfoCompat.Builder(this, "toggle_clash")
            .setShortLabel(getString(DesignR.string.shortcut_toggle_short))
            .setLongLabel(getString(DesignR.string.shortcut_toggle_long))
            .setIcon(IconCompat.createWithResource(this, R.drawable.ic_toggle_all))
            .setIntent(
                Intent(Intents.ACTION_TOGGLE_CLASH)
                    .setClassName(this, ExternalControlActivity::class.java.name)
                    .addFlags(flags)
            )
            .setRank(0)
            .build()

        val start = ShortcutInfoCompat.Builder(this, "start_clash")
            .setShortLabel(getString(DesignR.string.shortcut_start_short))
            .setLongLabel(getString(DesignR.string.shortcut_start_long))
            .setIcon(IconCompat.createWithResource(this, R.drawable.ic_toggle_on))
            .setIntent(
                Intent(Intents.ACTION_START_CLASH)
                    .setClassName(this, ExternalControlActivity::class.java.name)
                    .addFlags(flags)
            )
            .setRank(1)
            .build()

        val stop = ShortcutInfoCompat.Builder(this, "stop_clash")
            .setShortLabel(getString(DesignR.string.shortcut_stop_short))
            .setLongLabel(getString(DesignR.string.shortcut_stop_long))
            .setIcon(IconCompat.createWithResource(this, R.drawable.ic_toggle_off))
            .setIntent(
                Intent(Intents.ACTION_STOP_CLASH)
                    .setClassName(this, ExternalControlActivity::class.java.name)
                    .addFlags(flags)
            )
            .setRank(2)
            .build()

        ShortcutManagerCompat.setDynamicShortcuts(this, listOf(toggle, start, stop))
    }

    companion object {
        const val EXTRA_OPEN_LOGS_HISTORY = "com.github.kr328.clash.extra.OPEN_LOGS_HISTORY"
    }
}
