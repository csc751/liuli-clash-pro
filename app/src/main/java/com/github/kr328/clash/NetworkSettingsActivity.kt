package com.github.kr328.clash

import com.github.kr328.clash.common.util.intent
import com.github.kr328.clash.service.store.ServiceStore
import kotlinx.coroutines.isActive
import kotlinx.coroutines.selects.select

class NetworkSettingsActivity : BaseActivity<com.github.kr328.clash.glasscompose.settings.NetworkSettingsMiuixDesign>() {
    override suspend fun main() {
        val design = com.github.kr328.clash.glasscompose.settings.NetworkSettingsMiuixDesign(
            this,
            uiStore,
            ServiceStore(this),
            clashRunning,
            darkMode = uiStore.darkMode,
            onBack = { finish() },
        )

        setContentDesign(design)

        while (isActive) {
            select<Unit> {
                events.onReceive {
                    when (it) {
                        Event.ClashStart, Event.ClashStop, Event.ServiceRecreated ->
                            recreate()
                        else -> Unit
                    }
                }
                design.requests.onReceive {
                    when (it) {
                        com.github.kr328.clash.design.NetworkSettingsDesign.Request.StartAccessControlList ->
                            startActivity(AccessControlActivity::class.intent)
                    }
                }
            }
        }
    }

}
