package com.github.kr328.clash.glasscompose

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.kyant.shapes.Capsule

internal val LocalLiquidBottomTabScale =
    staticCompositionLocalOf { { 1f } }

internal val LocalLiquidBottomTabGhost =
    staticCompositionLocalOf { false }

internal data class LiquidBottomTabMask(
    val left: Float,
    val right: Float,
    val tabWidth: Float,
)

internal val LocalLiquidBottomTabMask =
    staticCompositionLocalOf<LiquidBottomTabMask?> { null }

@Composable
fun RowScope.LiquidBottomTab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tabIndex: Int = 0,
    content: @Composable ColumnScope.() -> Unit
) {
    val scale = LocalLiquidBottomTabScale.current
    val tabMask = LocalLiquidBottomTabMask.current
    Column(
        modifier
            .clip(Capsule())
            .clickable(
                interactionSource = null,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
            .fillMaxHeight()
            .weight(1f)
            .graphicsLayer {
                val scale = scale()
                scaleX = scale
                scaleY = scale
            }
            .drawWithContent {
                // Where the floating glass indicator covers this tab, the neutral content
                // is clipped away and only the refracted, tinted copy inside the glass shows.
                val mask = tabMask
                if (mask == null) {
                    drawContent()
                } else {
                    val origin = tabIndex * mask.tabWidth
                    val cutL = (mask.left - origin).coerceIn(0f, size.width)
                    val cutR = (mask.right - origin).coerceIn(0f, size.width)
                    if (cutR <= 0f || cutL >= size.width || cutR <= cutL) {
                        drawContent()
                    } else {
                        clipRect(0f, 0f, cutL, size.height) { this@drawWithContent.drawContent() }
                        clipRect(cutR, 0f, size.width, size.height) { this@drawWithContent.drawContent() }
                    }
                }
            },
        verticalArrangement = Arrangement.spacedBy(2f.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content
    )
}
