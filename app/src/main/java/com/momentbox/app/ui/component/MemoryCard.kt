package com.momentbox.app.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.momentbox.app.R
import com.momentbox.app.core.text.TextUtils
import com.momentbox.app.core.time.TimeFormatter
import com.momentbox.app.domain.model.Memory
import com.momentbox.app.domain.model.RecordType
import com.momentbox.app.ui.theme.MomentTheme
import com.momentbox.app.ui.theme.Radius
import com.momentbox.app.ui.theme.Sizes

/**
 * 首页/时间线共用的记忆卡片。
 *
 * 视觉规则：白底 + 1dp 描边（不用阴影），内容左对齐，右侧最多一张 64dp 缩略图。
 * 一屏最多出现 3 种颜色：类型图标灰、剩余时间胶囊、置顶徽标。
 */
@Composable
fun MemoryCard(
    memory: Memory,
    now: Long,
    categoryName: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filesDirPath: String? = null,
) {
    val colors = MomentTheme.colors
    val remaining = TimeFormatter.remaining(
        expiresAt = memory.expiresAt,
        now = now,
        archived = memory.status != com.momentbox.app.domain.model.MemoryStatus.ACTIVE,
    )

    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Radius.card),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.hairline),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MemoryTypeIcon(type = memory.recordType)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = TextUtils.displayTitle(memory.title, memory.content),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (memory.isPinned) {
                        Spacer(Modifier.width(8.dp))
                        PinBadge()
                    }
                }

                if (memory.summary.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = memory.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ExpiryPill(remaining = remaining)
                    if (!categoryName.isNullOrBlank()) {
                        Text(
                            text = categoryName,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textTertiary,
                        )
                    }
                    Text(
                        text = TimeFormatter.dateTime(memory.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textTertiary,
                        maxLines = 1,
                    )
                }
            }

            val cover = memory.coverPath
            if (cover != null && filesDirPath != null) {
                Spacer(Modifier.width(12.dp))
                AsyncImage(
                    model = java.io.File(filesDirPath, cover),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(Sizes.thumbnail)
                        .clip(RoundedCornerShape(Radius.thumb)),
                )
            }
        }
    }
}

@Composable
private fun MemoryTypeIcon(type: RecordType) {
    val painter: Painter = when (type) {
        RecordType.TEXT -> painterResource(R.drawable.ic_type_text)
        RecordType.IMAGE -> painterResource(R.drawable.ic_type_image)
        RecordType.AUDIO -> painterResource(R.drawable.ic_type_audio)
    }
    Icon(
        painter = painter,
        contentDescription = null,
        tint = MomentTheme.colors.textTertiary,
        modifier = Modifier.size(16.dp),
    )
}

@Composable
private fun PinBadge() {
    val colors = MomentTheme.colors
    Surface(
        color = colors.primaryContainer,
        shape = RoundedCornerShape(6.dp),
    ) {
        Text(
            text = stringResource(R.string.detail_pin),
            style = MaterialTheme.typography.labelSmall,
            color = colors.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}

/** 详情页等场景复用的类型图标，供外部调用。 */
@Composable
fun MemoryTypeIconLarge(type: RecordType) {
    val painter: Painter = when (type) {
        RecordType.TEXT -> painterResource(R.drawable.ic_type_text)
        RecordType.IMAGE -> painterResource(R.drawable.ic_type_image)
        RecordType.AUDIO -> painterResource(R.drawable.ic_type_audio)
    }
    Icon(
        painter = painter,
        contentDescription = null,
        tint = MomentTheme.colors.primary,
        modifier = Modifier.size(18.dp),
    )
}
