package com.github.kr328.clash.glasscompose

import android.app.Activity
import android.widget.ImageView
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.kr328.clash.R
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

/** About page built with the real miuix components (top.yukonga.miuix.kmp). */
object AboutCompose {
    fun create(activity: Activity, versionName: String): ComposeView {
        val view = ComposeView(activity)
        view.tag = "liuli_about_page"
        view.setBackgroundColor(android.graphics.Color.TRANSPARENT)
        view.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
        view.setContent {
            AboutScreen(versionName)
        }
        return view
    }

    @Composable
    private fun AboutScreen(versionName: String) {
        val controller = remember { ThemeController(ColorSchemeMode.System) }
        MiuixTheme(controller = controller) {
            val isDark = controller.isDark ?: isSystemInDarkTheme()
            val colors = MiuixTheme.colorScheme
            val uriHandler = LocalUriHandler.current
            val links = listOf(
                Triple("琉璃 Clash Pro 作者·忆星河", "https://github.com/csc751", "GitHub"),
                Triple("Clash Wiki", "https://github.com/Dreamacro/clash/wiki", "GitHub"),
                Triple("Clash Meta Core", "https://github.com/MetaCubeX/Clash.Meta", "GitHub"),
                Triple("Clash Meta for Android", "https://github.com/MetaCubeX/ClashMetaForAndroid", "GitHub"),
            )

            val time by produceState(0f) {
                while (true) {
                    withFrameNanos { }
                    value += 0.016f
                }
            }
            val shader = remember { Os3Background() }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        onDrawBehind {
                            val brush = shader.brush(size.width, size.height, time, isDark)
                            drawRect(colors.surface)
                            drawRect(brush, size = size)
                        }
                    }
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(top = 120.dp, bottom = 140.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(colors.surfaceContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    AndroidView(
                        factory = { ctx ->
                            ImageView(ctx).apply {
                                setImageResource(R.drawable.ic_launcher_full)
                                scaleType = ImageView.ScaleType.FIT_CENTER
                            }
                        },
                        modifier = Modifier.size(74.dp),
                    )
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = "琉璃 Clash Pro",
                    color = colors.onBackground,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "v$versionName",
                    color = colors.onSurfaceVariantSummary,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(28.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                ) {
                    links.forEach { (title, url, tag) ->
                        ArrowPreference(
                            title = title,
                            summary = url,
                            endActions = {
                                Text(
                                    text = tag,
                                    color = colors.onSurfaceVariantActions,
                                    fontSize = 14.sp,
                                )
                            },
                            onClick = { uriHandler.openUri(url) },
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    text = "开源项目与文档",
                    color = colors.onSurfaceVariantSummary,
                    fontSize = 12.sp,
                )
            }
        }
    }
}
