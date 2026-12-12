package com.momentbox.app.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.momentbox.app.ui.theme.MomentTheme
import com.momentbox.app.ui.theme.Radius
import com.momentbox.app.ui.theme.Sizes
import com.momentbox.app.ui.theme.Spacing

/**
 * 空状态。
 *
 * 插画用 Canvas 画（一个半开的匣子），不引入插画库：
 * 矢量、无体积、深浅色自适应，四个空状态共用同一套线稿保证风格一致。
 */
@Composable
fun EmptyState(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val colors = MomentTheme.colors
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = Spacing.section),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        BoxIllustration()
        Spacer(Modifier.height(20.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(Radius.button),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                ),
                modifier = Modifier.height(Sizes.primaryButtonHeight),
            ) {
                Text(text = actionLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun BoxIllustration() {
    val accent = MomentTheme.colors.primary.copy(alpha = 0.55f)
    Canvas(modifier = Modifier.size(132.dp)) {
        val w = size.width
        val h = size.height
        val strokeWidth = 3.dp.toPx()

        // 匣身
        drawRoundRect(
            color = accent,
            topLeft = Offset(w * 0.18f, h * 0.42f),
            size = Size(w * 0.64f, h * 0.40f),
            cornerRadius = CornerRadius(w * 0.05f),
            style = Stroke(width = strokeWidth),
        )
        // 开盖的两条线
        drawLine(
            color = accent,
            start = Offset(w * 0.18f, h * 0.42f),
            end = Offset(w * 0.30f, h * 0.22f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = accent,
            start = Offset(w * 0.82f, h * 0.42f),
            end = Offset(w * 0.70f, h * 0.22f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        // 中间一枚标记
        drawCircle(
            color = accent,
            radius = w * 0.055f,
            center = Offset(w * 0.5f, h * 0.62f),
        )
    }
}

/** 占位页用的轻量空状态（无插画，避免两个空页面长得一样）。 */
@Composable
fun PlaceholderState(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
) {
    val colors = MomentTheme.colors
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = Spacing.section, vertical = 80.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
        )
    }
}
