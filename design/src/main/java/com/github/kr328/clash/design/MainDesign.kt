package com.github.kr328.clash.design

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.LayoutTransition
import android.animation.ObjectAnimator
import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.view.animation.AccelerateInterpolator
import androidx.appcompat.app.AlertDialog
import com.github.kr328.clash.core.model.TunnelState
import com.github.kr328.clash.core.util.trafficTotal
import com.github.kr328.clash.design.databinding.DesignAboutBinding
import com.github.kr328.clash.design.databinding.DesignMainBinding
import com.github.kr328.clash.design.util.layoutInflater
import com.github.kr328.clash.design.util.resolveThemedColor
import com.github.kr328.clash.design.util.root
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainDesign(context: Context) : Design<MainDesign.Request>(context) {
    enum class Request {
        ToggleStatus,
        OpenProxy,
        OpenProfiles,
        OpenProviders,
        OpenLogs,
        OpenSettings,
        OpenHelp,
        OpenAbout,
    }

    private val binding = DesignMainBinding
        .inflate(context.layoutInflater, context.root, false)

    override val root: View
        get() = binding.root

    /** Host for the Compose "running" card that replaces the two classic action cards. */
    val homeStatusCardHost: ViewGroup
        get() = binding.root.findViewById(R.id.home_status_card_host)

    /** Host for the two stat tiles shown below the expandable action cards. */
    val homeStatsRowHost: ViewGroup
        get() = binding.root.findViewById(R.id.home_stats_row_host)

    /** Host for the current-profile information card. */
    val homeConfigCardHost: ViewGroup
        get() = binding.root.findViewById(R.id.home_config_card_host)

    private val homeActionCards: View
        get() = binding.root.findViewById(R.id.home_action_cards)

    private var homeStatusExpanded = false

    /** Called by the Compose card to expand/collapse the classic action cards. */
    fun toggleHomeStatusExpanded() {
        homeStatusExpanded = !homeStatusExpanded
        if (homeStatusExpanded) {
            homeActionCards.visibility = View.VISIBLE
            homeActionCards.alpha = 0f
            homeActionCards.animate().alpha(1f).setDuration(220).start()
        } else {
            homeActionCards.animate().alpha(0f).setDuration(180).withEndAction {
                homeActionCards.visibility = View.GONE
            }.start()
        }
    }

    private fun setupExpandTransition() {
        val list = homeActionCards.parent as? ViewGroup ?: return
        val transition = LayoutTransition().apply {
            setDuration(260)
            enableTransitionType(LayoutTransition.CHANGING)
            enableTransitionType(LayoutTransition.APPEARING)
            enableTransitionType(LayoutTransition.DISAPPEARING)
        }
        list.layoutTransition = transition
    }

    var statusRunning: Boolean = false
        private set

    var statusMode: String = ""
        private set

    var statusVersion: String = ""
        private set

    suspend fun setProfileName(name: String?) {
        withContext(Dispatchers.Main) {
            binding.profileName = name
        }
    }

    suspend fun setClashRunning(running: Boolean) {
        withContext(Dispatchers.Main) {
            binding.clashRunning = running
            statusRunning = running
        }
    }

    suspend fun setStatusVersion(version: String) {
        withContext(Dispatchers.Main) {
            statusVersion = version
        }
    }

    suspend fun setForwarded(value: Long) {
        withContext(Dispatchers.Main) {
            binding.forwarded = value.trafficTotal()
            statusVersion = value.trafficTotal()
        }
    }

    suspend fun setMode(mode: TunnelState.Mode) {
        withContext(Dispatchers.Main) {
            statusMode = when (mode) {
                TunnelState.Mode.Direct -> context.getString(R.string.direct_mode)
                TunnelState.Mode.Global -> context.getString(R.string.global_mode)
                TunnelState.Mode.Rule -> context.getString(R.string.rule_mode)
                else -> context.getString(R.string.rule_mode)
            }
            binding.mode = when (mode) {
                TunnelState.Mode.Direct -> context.getString(R.string.direct_mode)
                TunnelState.Mode.Global -> context.getString(R.string.global_mode)
                TunnelState.Mode.Rule -> context.getString(R.string.rule_mode)
                else -> context.getString(R.string.rule_mode)
            }
        }
    }

    suspend fun setHasProviders(has: Boolean) {
        withContext(Dispatchers.Main) {
            binding.hasProviders = has
        }
    }

    suspend fun showAbout(versionName: String) {
        withContext(Dispatchers.Main) {
            val binding = DesignAboutBinding.inflate(context.layoutInflater).apply {
                this.versionName = versionName
            }

            AlertDialog.Builder(context)
                .setView(binding.root)
                .show()
        }
    }

    init {
        binding.self = this
        setupExpandTransition()

        binding.colorClashStarted = context.resolveThemedColor(com.google.android.material.R.attr.colorPrimary)
        binding.colorClashStopped = context.resolveThemedColor(R.attr.colorClashStopped)
    }

    fun request(request: Request) {
        requests.trySend(request)
    }
}