package com.github.kr328.clash.glasscompose

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.kr328.clash.design.R
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/**
 * Home status card copied from SukiSU's ActiveStatusCard (Miuix) in HomeMiuix.kt.
 * Layout, spacing, corner radius, icon offset and colors follow the original; only the
 * text/data is Clash's (running state, mode tag, version/traffic line).
 */
@Composable
fun HomeActiveStatusCard(
    running: Boolean,
    workingMode: String,
    versionText: String,
    onClick: () -> Unit,
) {
    val isDark = isSystemInDarkTheme()
    val controller = remember { ThemeController(ColorSchemeMode.System) }
    MiuixTheme(controller = controller) {
    val colorScheme = MiuixTheme.colorScheme
    val accentColor = Color(0xFF36D167)
    val mode = workingMode.takeIf { it.isNotEmpty() }
    val cardShape = RoundedCornerShape(CardDefaults.CornerRadius)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = CardDefaults.CornerRadius,
            insideMargin = PaddingValues(0.dp),
            colors = CardDefaults.defaultColors(
                color = when {
                    running && isDark -> Color(0xFF1A3825)
                    isDark -> Color(0xFF3A2A2A)
                    running -> Color(0xFFDFFAE4)
                    else -> Color(0xFFF2F2F2)
                },
                contentColor = colorScheme.onSurface,
            ),
            onClick = onClick,
            showIndication = true,
            pressFeedbackType = PressFeedbackType.Tilt
        ) {
            BoxWithConstraints {
                Icon(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(27.dp, 31.dp)
                        .size(150.dp),
                    painter = painterResource(R.drawable.ic_outline_check_circle),
                    tint = accentColor,
                    contentDescription = null
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 188.dp)
                        .padding(22.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (mode != null) {
                            StatusTag(
                                label = mode,
                                contentColor = Color.White,
                                backgroundColor = accentColor,
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (running) "工作中" else "已停止",
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface,
                        )
                        Text(
                            text = versionText,
                            fontSize = 14.sp,
                            fontFamily = FontFamily.Monospace,
                            color = colorScheme.onSurfaceVariantSummary,
                        )
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun StatusTag(
    label: String,
    contentColor: Color,
    backgroundColor: Color,
) {
    Box(
        modifier = Modifier
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(6.dp)
            )
    ) {
        Text(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            text = label,
            color = contentColor,
            fontSize = 9.sp,
            fontWeight = FontWeight(750),
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
fun HomeStatsRow(
    profileCount: Int,
    latestUpdate: String,
    onProfilesClick: () -> Unit,
) {
    val isDark = isSystemInDarkTheme()
    val controller = remember { ThemeController(ColorSchemeMode.System) }
    MiuixTheme(controller = controller) {
        val colorScheme = MiuixTheme.colorScheme
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.defaultColors(
                    color = if (isDark) Color(0xFF1C1C1C) else Color(0xFFF2F2F2),
                    contentColor = colorScheme.onSurface,
                ),
                onClick = onProfilesClick,
                showIndication = true,
                pressFeedbackType = PressFeedbackType.Sink
            ) {
                Column(
                    modifier = Modifier
                        .height(88.dp)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = profileCount.toString(),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface,
                    )
                    Text(
                        text = "订阅数量",
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        color = colorScheme.onSurfaceVariantSummary,
                        maxLines = 1,
                    )
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.defaultColors(
                    color = if (isDark) Color(0xFF1C1C1C) else Color(0xFFF2F2F2),
                    contentColor = colorScheme.onSurface,
                ),
                showIndication = false
            ) {
                Column(
                    modifier = Modifier
                        .height(88.dp)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = latestUpdate,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "最新更新",
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        color = colorScheme.onSurfaceVariantSummary,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/**
 * "Current profile information" card in the style of SukiSU's info rows: a rounded card with
 * label on the left and value on the right, separated by thin dividers.
 */
@Composable
fun HomeCurrentConfigCard(
    profileName: String?,
    mode: String,
    usedTraffic: String,
    expireText: String,
    intervalText: String,
    onClick: () -> Unit,
) {
    val isDark = isSystemInDarkTheme()
    val controller = remember { ThemeController(ColorSchemeMode.System) }
    MiuixTheme(controller = controller) {
        val colorScheme = MiuixTheme.colorScheme
        val rows = listOf(
            "当前配置" to (profileName ?: "未选择"),
            "代理模式" to mode.ifEmpty { "-" },
            "已用流量" to usedTraffic,
            "到期时间" to expireText,
            "更新间隔" to intervalText,
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.defaultColors(
                color = if (isDark) Color(0xFF1C1C1C) else Color(0xFFF2F2F2),
                contentColor = colorScheme.onSurface,
            ),
            onClick = onClick,
            showIndication = true,
            pressFeedbackType = PressFeedbackType.Sink
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                rows.forEachIndexed { index, (label, value) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = label,
                            fontSize = 14.sp,
                            color = colorScheme.onSurfaceVariantSummary,
                        )
                        Text(
                            text = value,
                            fontSize = 14.sp,
                            color = colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 16.dp).weight(1f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.End,
                        )
                    }
                    if (index != rows.lastIndex) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .height(1.dp)
                                .background(colorScheme.dividerLine)
                        )
                    }
                }
            }
        }
    }
}
