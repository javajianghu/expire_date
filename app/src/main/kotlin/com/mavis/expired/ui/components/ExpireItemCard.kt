package com.mavis.expired.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mavis.expired.data.model.ExpireItem
import com.mavis.expired.ui.theme.Danger
import com.mavis.expired.ui.theme.Neutral100
import com.mavis.expired.ui.theme.Neutral600
import com.mavis.expired.ui.theme.Warning
import com.mavis.expired.util.TimeFormatter

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExpireItemCard(
    item: ExpireItem,
    now: Long,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val expired = item.remainingMillis(now) <= 0
    val accent = when {
        expired -> Danger
        item.remainingMillis(now) < 24 * 60 * 60 * 1000L -> Warning
        else -> MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ExpireRing(
                progress = item.progress(now),
                expired = expired,
                size = 64.dp,
                strokeWidth = 7.dp
            ) {
                Text(
                    text = if (expired) "!" else "${(item.progress(now) * 100).toInt()}",
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "总时长 ${item.durationValue} ${item.unitEnum().displayName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Neutral600
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "到期 ${TimeFormatter.formatDateTime(item.expireAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Neutral600
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // 右侧剩余/已过期 chip
            StatusChip(
                text = if (expired) "已过期" else TimeFormatter.formatPreciseRemaining(item.expireAt, now),
                accent = accent,
                danger = expired
            )
        }
    }
}

@Composable
private fun StatusChip(text: String, accent: Color, danger: Boolean) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (danger) Danger.copy(alpha = 0.1f) else accent.copy(alpha = 0.1f)
    ) {
        Box(
            modifier = Modifier
                .background(Color.Transparent)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = accent,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
