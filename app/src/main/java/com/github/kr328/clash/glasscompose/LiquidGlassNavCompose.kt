package com.github.kr328.clash.glasscompose

import android.app.Activity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop

/** Host for the original Kyant0 LiquidBottomTabs on the native Clash home page. */
object LiquidGlassCompose {
    class TabHandle internal constructor(private val state: androidx.compose.runtime.MutableIntState) {
        fun select(index: Int) {
            state.intValue = index
        }
    }

    fun attach(
        container: ViewGroup,
        pageHost: View,
        initialTab: Int = 0,
        onTabSelected: (Int) -> Unit,
    ): TabHandle {
        val activity = container.context as Activity
        val barZonePx = 104f * activity.resources.displayMetrics.density
        var lastDownInBar = false
        val overlay = object : FrameLayout(activity) {
            override fun dispatchTouchEvent(event: android.view.MotionEvent): Boolean {
                // Only the floating bar area consumes touches; everything above must fall
                // through to the native page underneath this full-screen overlay.
                if (event.actionMasked == android.view.MotionEvent.ACTION_DOWN) {
                    lastDownInBar = event.y >= height - barZonePx
                }
                return if (lastDownInBar) super.dispatchTouchEvent(event) else false
            }
        }
        overlay.tag = "liuli_glass_overlay"
        val composeView = ComposeView(activity)
        composeView.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
        overlay.addView(
            composeView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT,
            ),
        )

        // Cover the whole page so the bar and its backdrop share one coordinate space; the
        // Compose root ignores touches except on the bar itself.
        container.addView(
            overlay,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT,
            ),
        )

        // Resolve the theme window background so transparent blanks in the page still
        // produce sensible pixels when sampled by the glass bar.
        val windowBg: android.graphics.drawable.Drawable? =
            activity.theme.obtainStyledAttributes(intArrayOf(android.R.attr.windowBackground)).let { ta ->
                val d = ta.getDrawable(0)
                ta.recycle()
                d
            }

        val tabState = mutableIntStateOf(initialTab)
        val handle = TabHandle(tabState)

        composeView.setContent {
            val dark = isSystemInDarkTheme()
            val backdrop = remember { LivePageBackdrop(pageHost, windowBg) }
            // The glass bar records its tinted tab copy into a layer backdrop; that layer can be
            // empty on the very first frame after a page switch, so invalidate once after the
            // host is laid out and again whenever the selected tab changes.
            val invalidator = remember { mutableIntStateOf(0) }
            androidx.compose.runtime.LaunchedEffect(tabState.intValue) {
                awaitFrame()
                invalidator.intValue++
            }
            Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                        .padding(bottom = 12.dp)
                ) {
                    LiquidBottomTabs(
                        selectedTabIndex = {
                            invalidator.intValue
                            tabState.value
                        },
                        onTabSelected = {
                            tabState.value = it
                            onTabSelected(it)
                        },
                        backdrop = backdrop,
                        tabsCount = 4,
                        redrawKey = invalidator.intValue,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(76.dp)
                            .padding(horizontal = 40.dp)
                            .align(Alignment.BottomCenter)
                    ) {
                        val titles = listOf("代理", "日志", "设置", "关于")
                        val iconRes = listOf(
                            com.github.kr328.clash.R.drawable.ic_tab_proxy,
                            com.github.kr328.clash.R.drawable.ic_tab_logs,
                            com.github.kr328.clash.R.drawable.ic_tab_settings,
                            com.github.kr328.clash.R.drawable.ic_tab_about,
                        )
                        titles.forEachIndexed { i, title ->
                            val contentColor = if (dark) Color.White else Color(0xFF1B1B1B)
                            LiquidBottomTab({
                                tabState.value = i
                                onTabSelected(i)
                            }, tabIndex = i) {
                                if (iconRes[i] != 0) {
                                    Image(
                                        painter = painterResource(iconRes[i]),
                                        contentDescription = title,
                                        modifier = Modifier.size(22.dp),
                                        colorFilter = ColorFilter.tint(contentColor),
                                    )
                                } else {
                                    Spacer(Modifier.size(22.dp))
                                }
                                BasicText(
                                    text = title,
                                    style = TextStyle(
                                        color = contentColor,
                                        fontSize = 11.sp,
                                        textAlign = TextAlign.Center,
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
        return handle
    }
}

/** Draws the built-in wallpaper center-cropped to fill the canvas without stretching. */
private fun drawWallpaper(canvas: android.graphics.Canvas, pageHost: View) {
    val ctx = pageHost.context
    val drawable = androidx.core.content.ContextCompat.getDrawable(ctx, com.github.kr328.clash.R.drawable.liuli_wallpaper) ?: return
    val iw = drawable.intrinsicWidth
    val ih = drawable.intrinsicHeight
    val w = pageHost.width.toFloat()
    val h = pageHost.height.toFloat()
    if (iw <= 0 || ih <= 0 || w <= 0f || h <= 0f) return
    val scale = maxOf(w / iw, h / ih)
    val dw = iw * scale
    val dh = ih * scale
    val left = (w - dw) / 2f
    val top = (h - dh) / 2f
    drawable.setBounds(left.toInt(), top.toInt(), (left + dw).toInt(), (top + dh).toInt())
    drawable.draw(canvas)
}

/**
 * Real-time backdrop: every time the glass bar draws, the native page host is redrawn into
 * the same canvas, so blur/lens sample current content (scrolling lists, page switches,
 * pressed state) instead of a stale bitmap.
 */
private class LivePageBackdrop(
    private val pageHost: View,
    private val windowBackground: android.graphics.drawable.Drawable?,
) : Backdrop {
    override val isCoordinatesDependent: Boolean = true

    override fun DrawScope.drawBackdrop(
        density: Density,
        coordinates: LayoutCoordinates?,
        layerBlock: (GraphicsLayerScope.() -> Unit)?
    ) {
        val coords = coordinates ?: return
        val origin = coords.positionInWindow()
        drawIntoCanvas { canvas ->
            val native = canvas.nativeCanvas
            val save = native.save()
            try {
                native.translate(-origin.x, -origin.y)
                val w = pageHost.width
                val h = pageHost.height
                if (w > 0 && h > 0) {
                    windowBackground?.let {
                        it.setBounds(0, 0, w, h)
                        it.draw(native)
                    }
                    // The page host sits above the full-screen wallpaper; draw the wallpaper
                    // first so the glass bar refracts what is actually visible on screen.
                    drawWallpaper(native, pageHost)
                    // Match BaseActivity's dark-theme scrim so the bar refracts the real screen.
                    val cfg = pageHost.context.resources.configuration
                    val isNight = (cfg.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
                        android.content.res.Configuration.UI_MODE_NIGHT_YES
                    if (isNight) {
                        native.drawColor(android.graphics.Color.argb(150, 0, 0, 0))
                    }
                    pageHost.draw(native)
                }
            } finally {
                native.restoreToCount(save)
            }
        }
    }
}
