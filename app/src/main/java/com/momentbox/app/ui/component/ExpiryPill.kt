package com.momentbox.app.ui.component

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.momentbox.app.core.time.Remaining
import com.momentbox.app.ui.theme.MomentTheme

/**
 * 剩余时间胶囊。
 *
 * 颜色按紧迫度分档：>24h 中性、<24h 橙、<1h 红。
 * 这是整个列表里唯一的"彩色信号"，所以只用小面积。
 */
@Composable
fun ExpiryPill(
    remaining: Remaining,
    modifier: Modifier = Modifier,
) {
    val colors = MomentTheme.colors
    val (background: Color, foreground: Color) = when (remaining) {
        Remaining.Permanent -> colors.surfaceAlt to colors.textSecondary
        Remaining.Archived -> colors.surfaceAlt to colors.textTertiary
        Remaining.Soon -> colors.dangerContainer to colors.dangerText
        is Remaining.Minutes -> colors.dangerContainer to colors.dangerText
        is Remaining.Hours -> colors.warningContainer to colors.warning
        is Remaining.Days -> colors.surfaceAlt to colors.textSecondary
    }

    Surface(
        color = background,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier,
    ) {
        Text(
            text = remainingLabel(remaining),
            style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
            color = foreground,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}
