package com.mavis.expired.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mavis.expired.ui.theme.BrandPrimary
import com.mavis.expired.ui.theme.Danger
import com.mavis.expired.ui.theme.DangerDark

/**
 * 过期进度圆环
 *
 * - trackColor 浅色背景环
 * - progress 0..1，进度部分渐变
 * - expired 为 true 时整圈变红
 */
@Composable
fun ExpireRing(
    progress: Float,
    expired: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    strokeWidth: Dp = 6.dp,
    animate: Boolean = true,
    content: @Composable () -> Unit = {}
) {
    val animated = remember { Animatable(0f) }
    LaunchedEffect(progress) {
        if (animate) {
            animated.animateTo(
                targetValue = progress.coerceIn(0f, 1f),
                animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
            )
        } else {
            animated.snapTo(progress.coerceIn(0f, 1f))
        }
    }

    val trackColor = if (expired) Danger.copy(alpha = 0.12f) else BrandPrimary.copy(alpha = 0.12f)
    val progressColor = if (expired) Danger else BrandPrimary

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = strokeWidth.toPx()
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            val topLeft = Offset(stroke / 2, stroke / 2)

            // 背景环
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )

            // 进度环
            if (animated.value > 0f) {
                val sweep = 360f * animated.value
                val brush = if (expired) {
                    Brush.sweepGradient(
                        0f to Danger,
                        1f to DangerDark
                    )
                } else {
                    Brush.sweepGradient(
                        0f to BrandPrimary,
                        1f to progressColor
                    )
                }
                drawArc(
                    brush = brush,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }
        content()
    }
}

/**
 * 装饰用空心圆环（无进度）
 */
@Composable
fun RingDeco(
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    strokeWidth: Dp = 2.dp,
    color: Color = BrandPrimary.copy(alpha = 0.2f),
    content: @Composable () -> Unit = {}
) {
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = strokeWidth.toPx()
            drawArc(
                color = color,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        content()
    }
}
