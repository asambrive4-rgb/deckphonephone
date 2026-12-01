// 역할: 액션 카드 유형별 전용 경량 벡터 아이콘(문구 복사, 웹, 블루투스, 무선 디버깅) 컴포넌트
package com.example.deckphonephone.deck.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.deckphonephone.deck.domain.ActionCardOperation
import kotlin.math.sqrt

@Composable
internal fun CopyTextIcon(
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    Spacer(
        modifier = modifier
            .size(16.dp)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val strokeWidth = 1.5.dp.toPx()
                val corner = 2.dp.toPx()
                val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
                val cornerRadius = CornerRadius(corner, corner)
                val backPath = Path().apply {
                    moveTo(w * 0.36f, h * 0.12f)
                    lineTo(w * 0.88f - corner, h * 0.12f)
                    quadraticTo(w * 0.88f, h * 0.12f, w * 0.88f, h * 0.12f + corner)
                    lineTo(w * 0.88f, h * 0.66f - corner)
                    quadraticTo(w * 0.88f, h * 0.66f, w * 0.88f - corner, h * 0.66f)
                    lineTo(w * 0.70f, h * 0.66f)
                }
                val frontTopLeft = Offset(w * 0.12f, h * 0.26f)
                val frontSize = Size(w * 0.56f, h * 0.62f)
                val textStroke = 1.3.dp.toPx()
                val line1Start = Offset(w * 0.24f, h * 0.47f)
                val line1End = Offset(w * 0.56f, h * 0.47f)
                val line2Start = Offset(w * 0.24f, h * 0.67f)
                val line2End = Offset(w * 0.44f, h * 0.67f)

                onDrawBehind {
                    drawPath(path = backPath, color = tint, style = stroke)
                    drawRoundRect(
                        color = tint,
                        topLeft = frontTopLeft,
                        size = frontSize,
                        cornerRadius = cornerRadius,
                        style = stroke,
                    )
                    drawLine(
                        color = tint,
                        start = line1Start,
                        end = line1End,
                        strokeWidth = textStroke,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = tint,
                        start = line2Start,
                        end = line2End,
                        strokeWidth = textStroke,
                        cap = StrokeCap.Round,
                    )
                }
            },
    )
}

@Composable
internal fun WebIcon(
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    Spacer(
        modifier = modifier
            .size(16.dp)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val strokeWidth = 1.5.dp.toPx()
                val radius = w * 0.40f
                val center = Offset(w * 0.50f, h * 0.50f)
                val ovalWidth = radius * 0.90f
                val ovalTopLeft = Offset(center.x - ovalWidth / 2f, center.y - radius)
                val ovalSize = Size(ovalWidth, radius * 2f)
                val mainStroke = Stroke(width = strokeWidth)
                val latStroke = Stroke(width = strokeWidth * 0.85f, cap = StrokeCap.Round)
                val latYOffset = radius * 0.52f
                val latXSpan = sqrt((radius * radius - latYOffset * latYOffset).coerceAtLeast(0f))
                val topLatPath = Path().apply {
                    moveTo(center.x - latXSpan, center.y - latYOffset)
                    quadraticTo(center.x, center.y - latYOffset * 0.35f, center.x + latXSpan, center.y - latYOffset)
                }
                val bottomLatPath = Path().apply {
                    moveTo(center.x - latXSpan, center.y + latYOffset)
                    quadraticTo(center.x, center.y + latYOffset * 0.35f, center.x + latXSpan, center.y + latYOffset)
                }

                onDrawBehind {
                    drawCircle(color = tint, radius = radius, center = center, style = mainStroke)
                    drawLine(
                        color = tint,
                        start = Offset(center.x - radius, center.y),
                        end = Offset(center.x + radius, center.y),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round,
                    )
                    drawOval(
                        color = tint,
                        topLeft = ovalTopLeft,
                        size = ovalSize,
                        style = mainStroke,
                    )
                    drawPath(path = topLatPath, color = tint, style = latStroke)
                    drawPath(path = bottomLatPath, color = tint, style = latStroke)
                }
            },
    )
}

@Composable
internal fun BluetoothIcon(
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    Spacer(
        modifier = modifier
            .size(16.dp)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val stroke = Stroke(
                    width = 1.6.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                )
                val cx = w * 0.50f
                val leftX = w * 0.24f
                val rightX = w * 0.76f
                val topY = h * 0.12f
                val bottomY = h * 0.88f
                val topQuarterY = h * 0.31f
                val bottomQuarterY = h * 0.69f

                // Bluetooth SIG 공식 표준 1-Path 대칭 벡터
                val path = Path().apply {
                    moveTo(leftX, topQuarterY)
                    lineTo(rightX, bottomQuarterY)
                    lineTo(cx, bottomY)
                    lineTo(cx, topY)
                    lineTo(rightX, topQuarterY)
                    lineTo(leftX, bottomQuarterY)
                }

                onDrawBehind {
                    drawPath(path = path, color = tint, style = stroke)
                }
            },
    )
}

@Composable
internal fun LaunchAppIcon(
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    Canvas(modifier = modifier.size(16.dp)) {
        val strokeWidth = 1.6.dp.toPx()
        val cell = size.width * 0.34f
        val gap = size.width * 0.14f
        val start = (size.width - cell * 2f - gap) / 2f
        val corner = CornerRadius(cell * 0.25f, cell * 0.25f)
        for (row in 0..1) {
            for (column in 0..1) {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(start + column * (cell + gap), start + row * (cell + gap)),
                    size = Size(cell, cell),
                    cornerRadius = corner,
                    style = Stroke(width = strokeWidth),
                )
            }
        }
    }
}

@Composable
internal fun WirelessDebuggingIcon(
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    Canvas(modifier = modifier.size(16.dp)) {
        val w = size.width
        val h = size.height
        val strokeWidth = 1.6.dp.toPx()

        val cx = w * 0.50f
        val cy = h * 0.78f

        // 1. 하단 솔리드 원형 닷
        val dotRadius = 1.7.dp.toPx()
        drawCircle(
            color = tint,
            radius = dotRadius,
            center = Offset(cx, cy),
        )

        // 2. 내부 Wi-Fi 동심원 호 (270도 기준 좌우 45도 정밀 대칭)
        val innerRadius = w * 0.26f
        drawArc(
            color = tint,
            startAngle = 225f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(cx - innerRadius, cy - innerRadius),
            size = Size(innerRadius * 2f, innerRadius * 2f),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )

        // 3. 외부 Wi-Fi 동심원 호 (270도 기준 좌우 45도 정밀 대칭)
        val outerRadius = w * 0.48f
        drawArc(
            color = tint,
            startAngle = 225f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(cx - outerRadius, cy - outerRadius),
            size = Size(outerRadius * 2f, outerRadius * 2f),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
    }
}

@Composable
internal fun ActionCardTypeIcon(
    type: ActionCardType,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    when (type) {
        ActionCardType.Text -> CopyTextIcon(modifier = modifier, tint = tint)
        ActionCardType.Web -> WebIcon(modifier = modifier, tint = tint)
        ActionCardType.Bluetooth -> BluetoothIcon(modifier = modifier, tint = tint)
        ActionCardType.LaunchApp -> LaunchAppIcon(modifier = modifier, tint = tint)
        ActionCardType.WirelessDebugging -> WirelessDebuggingIcon(modifier = modifier, tint = tint)
    }
}

@Composable
internal fun ActionCardTypeIcon(
    operation: ActionCardOperation,
    isEnabled: Boolean = true,
    modifier: Modifier = Modifier,
    tint: Color = if (isEnabled) DeckUiColors.actionLabel else DeckUiColors.disabledActionLabel,
) {
    val type = when (operation) {
        is ActionCardOperation.CopyText -> ActionCardType.Text
        is ActionCardOperation.OpenUrl -> ActionCardType.Web
        is ActionCardOperation.BluetoothDevice -> ActionCardType.Bluetooth
        is ActionCardOperation.LaunchApp -> ActionCardType.LaunchApp
        is ActionCardOperation.WirelessDebugging -> ActionCardType.WirelessDebugging
    }
    ActionCardTypeIcon(type = type, modifier = modifier, tint = tint)
}
