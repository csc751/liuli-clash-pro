package com.github.kr328.clash

import com.github.kr328.clash.common.util.intent
import com.github.kr328.clash.glasscompose.settings.SettingsMiuixDesign
import kotlinx.coroutines.isActive
import kotlinx.coroutines.selects.select

class SettingsActivity : BaseActivity<SettingsMiuixDesign>() {
    override suspend fun main() {
        val design = SettingsMiuixDesign(this, darkMode = uiStore.darkMode, onBack = { finish() })

        setContentDesign(design)

        while (isActive) {
            select<Unit> {
                events.onReceive {
                }
                design.requests.onReceive {
                    when (it) {
                        com.github.kr328.clash.design.SettingsDesign.Request.StartApp ->
                            startActivity(AppSettingsActivity::class.intent)
                        com.github.kr328.clash.design.SettingsDesign.Request.StartNetwork ->
                            startActivity(NetworkSettingsActivity::class.intent)
                        com.github.kr328.clash.design.SettingsDesign.Request.StartOverride ->
                            startActivity(OverrideSettingsActivity::class.intent)
                        com.github.kr328.clash.design.SettingsDesign.Request.StartMetaFeature ->
                            startActivity(MetaFeatureSettingsActivity::class.intent)
                    }
                }
            }
        }
    }
}
